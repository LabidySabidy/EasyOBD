package com.easyobd.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.easyobd.core.database.dao.DtcDao
import com.easyobd.core.database.dao.FreezeFrameDao
import com.easyobd.core.database.dao.ReadingDao
import com.easyobd.core.database.dao.SessionDao
import com.easyobd.core.database.dao.ThresholdRuleDao
import com.easyobd.core.database.dao.VehicleDao
import com.easyobd.core.database.entity.DtcEntity
import com.easyobd.core.database.entity.FreezeFrameEntity
import com.easyobd.core.database.entity.ReadingEntity
import com.easyobd.core.database.entity.SessionEntity
import com.easyobd.core.database.entity.ThresholdRuleEntity
import com.easyobd.core.database.entity.VehicleEntity

@Database(
    entities = [
        VehicleEntity::class,
        SessionEntity::class,
        ReadingEntity::class,
        DtcEntity::class,
        FreezeFrameEntity::class,
        ThresholdRuleEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun vehicleDao(): VehicleDao
    abstract fun sessionDao(): SessionDao
    abstract fun readingDao(): ReadingDao
    abstract fun dtcDao(): DtcDao
    abstract fun freezeFrameDao(): FreezeFrameDao
    abstract fun thresholdRuleDao(): ThresholdRuleDao
}
