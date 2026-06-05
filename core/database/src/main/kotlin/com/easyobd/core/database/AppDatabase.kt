package com.easyobd.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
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
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun vehicleDao(): VehicleDao
    abstract fun sessionDao(): SessionDao
    abstract fun readingDao(): ReadingDao
    abstract fun dtcDao(): DtcDao
    abstract fun freezeFrameDao(): FreezeFrameDao
    abstract fun thresholdRuleDao(): ThresholdRuleDao

    companion object {
        /** Migration v1→v2: Add spec FK columns to sessions, connection profile fields to vehicles */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE sessions ADD COLUMN alignment_spec_id INTEGER DEFAULT NULL")
                db.execSQL("ALTER TABLE sessions ADD COLUMN suspension_spec_id INTEGER DEFAULT NULL")
                db.execSQL("ALTER TABLE vehicles ADD COLUMN adapter_address TEXT DEFAULT NULL")
                db.execSQL("ALTER TABLE vehicles ADD COLUMN adapter_type TEXT DEFAULT NULL")
                db.execSQL("ALTER TABLE vehicles ADD COLUMN protocol_override TEXT DEFAULT NULL")
                db.execSQL("ALTER TABLE vehicles ADD COLUMN auto_connect INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE vehicles ADD COLUMN default_channels_json TEXT DEFAULT NULL")
            }
        }
    }
}
