package com.easyobd.core.data.di

import com.easyobd.core.obd.Elm327DataSource
import com.easyobd.core.obd.VehicleDataSource
import com.easyobd.core.obd.transport.TransportFactory
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DataSourceModule {

    @Provides
    @Singleton
    fun provideVehicleDataSource(): VehicleDataSource {
        return Elm327DataSource { config -> TransportFactory.create(config) }
    }
}
