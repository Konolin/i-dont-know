package com.konolin.idontknow.core.notifications

import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** Asks the user to let the app show notifications. */
public fun interface NotificationPermission {
    /** Asks, if notifications aren't allowed yet, and answers whether they are allowed afterwards. */
    public suspend fun request(): Boolean
}

/** The system's prompt for notifications, which belongs to a screen. */
public fun interface NotificationPrompt {
    /** Shows the prompt and returns at once. A phone that won't show it answers all the same. */
    public fun show()
}

/**
 * [NotificationPermission] for a phone where a screen shows the prompt, as on Android. The screen comes and goes, so it
 * calls [attach], [detach] and [onAnswer], all on the main thread, as [request] must be too.
 */
public class ScreenNotificationPermission(
    private val isAllowed: () -> Boolean,
) : NotificationPermission {
    private val oneAtATime = Mutex()
    private val prompt = MutableStateFlow<NotificationPrompt?>(null)

    /** The request that waits for the user. */
    private var waiting: Channel<Unit>? = null

    /** [prompt] can be shown from now on, because its screen is visible. */
    public fun attach(prompt: NotificationPrompt) {
        this.prompt.value = prompt
    }

    /** [prompt] can't be shown any more, unless another one was attached since. An open one can still answer. */
    public fun detach(prompt: NotificationPrompt) {
        this.prompt.compareAndSet(prompt, null)
    }

    /**
     * The user answered the prompt, or it was broken off. Also call this when the app is closed for good: an open
     * prompt can't answer then, and the request that waits for it would block every later one.
     */
    public fun onAnswer() {
        waiting?.trySend(Unit)
        waiting = null
    }

    override suspend fun request(): Boolean =
        oneAtATime.withLock {
            if (isAllowed()) return@withLock true
            val visible = prompt.filterNotNull().first()
            val answer = Channel<Unit>(capacity = 1)
            waiting = answer
            try {
                visible.show()
                answer.receive()
                isAllowed()
            } finally {
                if (waiting === answer) waiting = null
            }
        }
}
