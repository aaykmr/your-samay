package com.yoursamay.app.di

import android.content.Context
import com.yoursamay.app.data.local.DatabaseProvider
import com.yoursamay.app.data.local.YourSamayDatabase
import com.yoursamay.app.data.remote.ApiClient
import com.yoursamay.app.data.remote.YourSamayApi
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
    fun provideDatabase(@ApplicationContext context: Context): YourSamayDatabase =
        DatabaseProvider.create(context)

    @Provides
    fun provideAppLimitDao(db: YourSamayDatabase) = db.appLimitDao()

    @Provides
    fun provideUsageSessionDao(db: YourSamayDatabase) = db.usageSessionDao()

    @Provides
    fun provideSyncQueueDao(db: YourSamayDatabase) = db.syncQueueDao()

    @Provides
    @Singleton
    fun provideApi(@ApplicationContext context: Context): YourSamayApi =
        ApiClient.create(context)
}
