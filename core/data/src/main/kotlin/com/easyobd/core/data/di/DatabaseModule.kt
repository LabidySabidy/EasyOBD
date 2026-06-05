package com.easyobd.core.data.di

import android.content.Context
import androidx.room.Room
import com.easyobd.core.database.AppDatabase
import com.easyobd.core.database.dao.DtcDao
import com.easyobd.core.database.dao.FreezeFrameDao
import com.easyobd.core.database.dao.ReadingDao
import com.easyobd.core.database.dao.SessionDao
import com.easyobd.core.database.dao.ThresholdRuleDao
import com.easyobd.core.database.dao.VehicleDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(context, AppDatabase::class.java, "easyobd.db")
            .addMigrations(AppDatabase.MIGRATION_1_2)
            .build()
    }

    @Provides
    fun provideVehicleDao(db: AppDatabase): VehicleDao = db.vehicleDao()

    @Provides
    fun provideSessionDao(db: AppDatabase): SessionDao = db.sessionDao()

    @Provides
    fun provideReadingDao(db: AppDatabase): ReadingDao = db.readingDao()

    @Provides
    fun provideDtcDao(db: AppDatabase): DtcDao = db.dtcDao()

    @Provides
    fun provideFreezeFrameDao(db: AppDatabase): FreezeFrameDao = db.freezeFrameDao()

    @Provides
    fun provideThresholdRuleDao(db: AppDatabase): ThresholdRuleDao = db.thresholdRuleDao()
}
