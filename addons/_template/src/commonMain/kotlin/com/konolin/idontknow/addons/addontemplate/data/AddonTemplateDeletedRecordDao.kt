package com.konolin.idontknow.addons.addontemplate.data

import androidx.room3.Dao
import com.konolin.idontknow.core.storage.DeletedRecordDao

/** The addon's own name for the access to `deleted_record`; [DeletedRecordDao] says why. */
@Dao
interface AddonTemplateDeletedRecordDao : DeletedRecordDao
