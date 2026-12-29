package com.konolin.idontknow.core.storage

import androidx.sqlite.SQLiteException
import co.touchlab.kermit.Logger
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import okio.IOException

/**
 * Runs [block], and answers [failed] if the database or the file system refuses. Every repository and `AddonData` puts
 * this around its use of [AddonDatabaseHolder], so that a full or locked disk is an answer the screen can show. Any
 * other exception is a bug and goes through.
 *
 * [task] says in the log what failed, such as "notes: save". It never holds user data.
 */
public inline fun <R> answerStorageFailure(
    log: Logger,
    task: String,
    failed: R,
    block: () -> R,
): R =
    try {
        block()
    } catch (error: SQLiteException) {
        log.e(error) { "$task failed" }
        failed
    } catch (error: IOException) {
        log.e(error) { "$task failed" }
        failed
    }

/** The same for something observed: [failed] is the last value, so collect again to try again. */
public fun <R> Flow<R>.answerStorageFailure(
    log: Logger,
    task: String,
    failed: R,
): Flow<R> =
    catch { error ->
        if (error !is SQLiteException && error !is IOException) throw error
        log.e(error) { "$task failed" }
        emit(failed)
    }
