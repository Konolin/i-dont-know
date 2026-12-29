package com.konolin.idontknow.core.addonapi

import kotlin.time.Instant

/**
 * What the shell may do with an addon's data. Koin builds it, bound with `named(addon.id.value)`.
 *
 * Expected failures are answers, never exceptions. No function here may create a file, or open a database that doesn't
 * exist yet: an addon the user never added leaves no trace.
 */
public interface AddonData {
    /** Whether there is anything to export. */
    public suspend fun exportable(): Exportable

    /** Every record of the addon, unencrypted. The shell encrypts it before anything is written to disk (ADR-0019). */
    public suspend fun export(): ExportResult

    /**
     * Removes every row and file the addon owns, its database file included. Safe to call again: after a failure the
     * next call finishes the job, and with nothing left it answers [DeleteResult.Deleted].
     */
    public suspend fun deleteAllData(): DeleteResult

    /**
     * Whether the user did something in this addon today, which is the current date in the phone's time zone. Says only
     * that and when, never a value, because Home and Today are the screens other people are most likely to see.
     */
    public suspend fun today(): TodayStatus
}

/** Answer of [AddonData.exportable]. */
public enum class Exportable {
    /** There is at least one record. */
    YES,

    /** There is no record, or no database at all. */
    NOTHING,

    /** The addon has a database that can't be read right now. */
    UNKNOWN,
}

/** Answer of [AddonData.export]. */
public sealed interface ExportResult {
    /** The whole export. */
    public class Success(
        /** UTF-8 JSON with a `formatVersion`. Personal data: keep it in memory only. */
        public val json: ByteArray,
    ) : ExportResult

    /** Nothing was exported. */
    public data class Failure(
        /** What went wrong, for the log. */
        val reason: AddonDataFailure,
    ) : ExportResult
}

/** Answer of [AddonData.deleteAllData]. */
public sealed interface DeleteResult {
    /** Nothing the addon stored is left. */
    public data object Deleted : DeleteResult

    /** Some data may be left. Calling [AddonData.deleteAllData] again tries to finish. */
    public data class Failure(
        /** What went wrong, for the log. */
        val reason: AddonDataFailure,
    ) : DeleteResult
}

/** Answer of [AddonData.today]. */
public sealed interface TodayStatus {
    /** The user did something today. */
    public data class Done(
        /** When, for the latest one. */
        val latest: Instant,
    ) : TodayStatus

    /** Nothing yet today. */
    public data object NotYet : TodayStatus

    /** The addon can't tell, because its data can't be read right now. */
    public data object Unknown : TodayStatus
}

/** Why an addon couldn't export or delete. Goes to the log, so it names a kind of problem and never holds user data. */
public enum class AddonDataFailure {
    /** The addon's database or another of its files couldn't be read, written or deleted. */
    STORAGE,

    /** The records were read, but couldn't be turned into an export. */
    ENCODING,
}
