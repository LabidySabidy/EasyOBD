package com.easyobd.core.data.di

import android.content.Context
import com.easyobd.core.obd.Elm327DataSource
import com.easyobd.core.obd.VehicleDataSource
import com.easyobd.core.obd.transport.TransportFactory
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DataSourceModule {

    @Provides
    @Singleton
    fun provideVehicleDataSource(@ApplicationContext context: Context): VehicleDataSource {
        return Elm327DataSource(
            transportFactory = { config, ctx -> TransportFactory.create(config, ctx) },
            context = context
        )
    }
}
