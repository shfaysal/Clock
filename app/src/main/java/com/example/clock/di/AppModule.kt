package com.example.clock.di

import android.content.Context
import com.example.clock.alarm.AlarmScheduler
import com.example.clock.data.AlarmRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideAlarmScheduler(
        @ApplicationContext context: Context
    ): AlarmScheduler = AlarmScheduler(context)

    @Provides
    @Singleton
    fun provideAlarmRepository(
        @ApplicationContext context: Context,
        scheduler: AlarmScheduler
    ): AlarmRepository = AlarmRepository(context, scheduler)
}
