package com.konolin.idontknow.domain

import co.touchlab.kermit.Logger
import com.konolin.idontknow.core.addonapi.Addon
import com.konolin.idontknow.core.addonapi.ExportResult
import com.konolin.idontknow.core.security.ExportCipher
import com.konolin.idontknow.core.security.Passphrase
import com.konolin.idontknow.core.storage.FileSaveResult
import com.konolin.idontknow.core.storage.TemporaryExports
import com.konolin.idontknow.core.storage.UserFileSaver
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.toLocalDateTime
import okio.Path
import kotlin.time.Clock

/** The largest export file, because an import reads no more than this (AC-49, spec 002 AC-5). */
const val MAX_EXPORT_BYTES = 20_000_000

/** What is known about the last export. */
sealed interface ExportState {
    /** Nothing is being exported, and nothing happened that the user hasn't been told. */
    data object None : ExportState

    /** The data is being read and encrypted. */
    data object Preparing : ExportState

    /** The phone's save dialog is open, or the file is being copied to the place the user picked. */
    data object Saving : ExportState

    enum class Outcome : ExportState {
        SAVED,
        FAILED,

        /** Over [MAX_EXPORT_BYTES], so nothing was written (AC-49). */
        TOO_LARGE,
    }
}

/** Writes the data of an addon to a file the user picks. There is one per app, so an export outlives its screen. */
class Exporter(
    private val data: AddonDataSource,
    private val cipher: ExportCipher,
    private val temporary: TemporaryExports,
    private val saver: UserFileSaver,
    private val clock: Clock,
    private val log: Logger,
) {
    private val mutableState = MutableStateFlow<ExportState>(ExportState.None)
    val state: StateFlow<ExportState> = mutableState.asStateFlow()

    /**
     * Exports the data of [addon], locked with [passphrase]. [onPrepared] runs once the file is ready to be saved, or
     * can't be. One export at a time; a second one is ignored (AC-47).
     *
     * It also finishes when the caller is gone, so that no file is left cut off at the picked place.
     */
    suspend fun export(
        addon: Addon,
        passphrase: Passphrase,
        onPrepared: () -> Unit,
    ) {
        if (isRunning()) return
        mutableState.value = ExportState.Preparing
        withContext(NonCancellable) {
            val encrypted = encrypt(addon, passphrase)
            val isTooLarge = encrypted != null && encrypted.size > MAX_EXPORT_BYTES
            val file = if (encrypted == null || isTooLarge) null else temporary.write(encrypted)
            if (file != null) mutableState.value = ExportState.Saving
            onPrepared()
            mutableState.value =
                when {
                    file != null -> save(file, addon)
                    isTooLarge -> ExportState.Outcome.TOO_LARGE
                    else -> ExportState.Outcome.FAILED
                }
        }
    }

    /** Tells the user that nothing was saved when Android stopped the app behind the save dialog (AC-33). */
    suspend fun watchLostSaves() =
        saver.lostSaves.collect { if (!isRunning()) mutableState.value = ExportState.Outcome.FAILED }

    /** The user has been told about the [ExportState.Outcome]. */
    fun outcomeShown() = mutableState.update { if (it is ExportState.Outcome) ExportState.None else it }

    private suspend fun encrypt(
        addon: Addon,
        passphrase: Passphrase,
    ): ByteArray? =
        when (val result = data.of(addon).export()) {
            is ExportResult.Success -> {
                cipher.encrypt(addon.id, result.json, passphrase)
            }

            is ExportResult.Failure -> {
                log.e { "${addon.id}: export failed: ${result.reason}" }
                null
            }
        }

    private suspend fun save(
        file: Path,
        addon: Addon,
    ): ExportState {
        val today = clock.now().toLocalDateTime(TimeZoneContext.System.currentTimeZone()).date
        val result = saver.save(file, "idontknow-${addon.id}-$today.export")
        temporary.delete()
        return when (result) {
            FileSaveResult.SAVED -> ExportState.Outcome.SAVED
            FileSaveResult.CANCELLED -> ExportState.None
            FileSaveResult.FAILED -> ExportState.Outcome.FAILED
        }
    }

    private fun isRunning() = state.value.let { it == ExportState.Preparing || it == ExportState.Saving }
}
