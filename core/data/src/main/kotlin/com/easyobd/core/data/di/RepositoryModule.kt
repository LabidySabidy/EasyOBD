package com.easyobd.core.data.di

import com.easyobd.core.data.repository.DtcRepository
import com.easyobd.core.data.repository.RoomDtcRepository
import com.easyobd.core.data.repository.RoomSessionRepository
import com.easyobd.core.data.repository.RoomThresholdRuleRepository
import com.easyobd.core.data.repository.RoomVehicleRepository
import com.easyobd.core.data.repository.SessionRepository
import com.easyobd.core.data.repository.ThresholdRuleRepository
import com.easyobd.core.data.repository.VehicleRepository
import com.easyobd.core.rules.RuleEvaluator
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds @Singleton
    abstract fun bindVehicleRepository(impl: RoomVehicleRepository): VehicleRepository

    @Binds @Singleton
    abstract fun bindSessionRepository(impl: RoomSessionRepository): SessionRepository

    @Binds @Singleton
    abstract fun bindThresholdRuleRepository(impl: RoomThresholdRuleRepository): ThresholdRuleRepository

    @Binds @Singleton
    abstract fun bindDtcRepository(impl: RoomDtcRepository): DtcRepository

    companion object {
        @Provides @Singleton
        fun provideRuleEvaluator(): RuleEvaluator = RuleEvaluator()
    }
}
