package com.konolin.idontknow.core.location

import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** Brings up the system's prompt for location, where the platform has the app do that. */
public fun interface LocationPermissionLauncher {
    /** Shows the prompt and answers once the user did. */
    public suspend fun request(): LocationPermissionState
}

/** The system's prompt for location, which belongs to a screen. */
public interface PermissionPrompt {
    /** Whether the system would explain the permission before asking again: true once refused, but not for good. */
    public fun wouldExplain(): Boolean

    /** Shows the prompt and returns at once. */
    public fun show()
}

/** What the user answered to the prompt. */
public data class PermissionAnswer(
    /** The exact position may be read. */
    val isPreciseGranted: Boolean,
    /** A rough position may be read. */
    val isApproximateGranted: Boolean,
    /** [PermissionPrompt.wouldExplain] after the answer. */
    val wouldExplain: Boolean,
)

/**
 * What the user answered, from [granted]: each permission that was asked for, with whether it is given. Null when it is
 * empty: Android broke the request off then, so the user hasn't refused anything.
 */
public fun permissionAnswer(
    granted: Map<String, Boolean>,
    precise: String,
    approximate: String,
    wouldExplain: Boolean,
): PermissionAnswer? =
    if (granted.isEmpty()) {
        null
    } else {
        PermissionAnswer(
            isPreciseGranted = granted[precise] == true,
            isApproximateGranted = granted[approximate] == true,
            wouldExplain = wouldExplain,
        )
    }

/**
 * [LocationPermissionLauncher] for a phone where a screen shows the prompt, as on Android. The screen comes and goes,
 * so it calls [attach], [detach] and [onAnswer], all on the main thread, as [request] must be too.
 */
public class ScreenPermissionLauncher : LocationPermissionLauncher {
    private val oneAtATime = Mutex()
    private val prompt = MutableStateFlow<PermissionPrompt?>(null)

    /** The request that waits for the user. */
    private var waiting: Channel<PermissionAnswer?>? = null

    /** [prompt] can be shown from now on, because its screen is visible. */
    public fun attach(prompt: PermissionPrompt) {
        this.prompt.value = prompt
    }

    /** [prompt] can't be shown any more, unless another one was attached since. An open one can still answer. */
    public fun detach(prompt: PermissionPrompt) {
        this.prompt.compareAndSet(prompt, null)
    }

    /**
     * The user answered the prompt. Also call this with null when the app is closed for good: an open prompt can't
     * answer then, and the request that waits for it would block every later one.
     */
    public fun onAnswer(answer: PermissionAnswer?) {
        waiting?.trySend(answer)
        waiting = null
    }

    override suspend fun request(): LocationPermissionState =
        oneAtATime.withLock {
            val visible = prompt.filterNotNull().first()
            val explainedBefore = visible.wouldExplain()
            val answer = Channel<PermissionAnswer?>(capacity = 1)
            waiting = answer
            try {
                visible.show()
                stateAfterAsking(answer.receive(), explainedBefore)
            } finally {
                if (waiting === answer) waiting = null
            }
        }
}

/**
 * A refusal that the system would explain neither before nor after was given without a prompt, or for good. Closing the
 * very first prompt looks the same, so this is not remembered: the next tap asks again.
 */
private fun stateAfterAsking(
    answer: PermissionAnswer?,
    explainedBefore: Boolean,
): LocationPermissionState =
    when {
        answer == null -> LocationPermissionState.CanAsk
        answer.isPreciseGranted -> LocationPermissionState.Granted(isPrecise = true)
        answer.isApproximateGranted -> LocationPermissionState.Granted(isPrecise = false)
        !explainedBefore && !answer.wouldExplain -> LocationPermissionState.Blocked
        else -> LocationPermissionState.CanAsk
    }
