package com.easyobd.logging

import com.easyobd.model.AppLogger
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object LoggingModule {

    @Provides
    @Singleton
    fun provideAppLogger(): AppLogger = FileAppLogger
}

/** Bridges the [AppLogger] interface to [CrashLogger]'s file output. */
private object FileAppLogger : AppLogger {
    override fun log(tag: String, message: String) {
        CrashLogger.log(tag, message)
    }
}
