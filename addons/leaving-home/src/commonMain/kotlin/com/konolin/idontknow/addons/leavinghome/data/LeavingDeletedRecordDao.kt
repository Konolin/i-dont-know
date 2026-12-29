package com.konolin.idontknow.addons.leavinghome.data

import androidx.room3.Dao
import com.konolin.idontknow.core.storage.DeletedRecordDao

/** The addon's own name for the access to `deleted_record`; [DeletedRecordDao] says why. */
@Dao
interface LeavingDeletedRecordDao : DeletedRecordDao
