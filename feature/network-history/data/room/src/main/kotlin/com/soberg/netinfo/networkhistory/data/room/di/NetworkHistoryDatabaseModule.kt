package com.soberg.netinfo.networkhistory.data.room.di

import android.content.Context
import androidx.room.Room
import com.soberg.netinfo.domain.history.NetworkHistoryRepository
import com.soberg.netinfo.networkhistory.data.room.NetworkHistoryDao
import com.soberg.netinfo.networkhistory.data.room.NetworkHistoryDatabase
import com.soberg.netinfo.networkhistory.data.room.RoomNetworkHistoryRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@InstallIn(SingletonComponent::class)
@Module
internal abstract class NetworkHistoryDatabaseModule {
    companion object {
        @Provides
        @Singleton
        fun provideNetworkHistoryDatabase(
            @ApplicationContext context: Context,
        ): NetworkHistoryDatabase = Room.databaseBuilder(
            context,
            NetworkHistoryDatabase::class.java,
            "network_history.db",
        ).build()

        @Provides
        fun provideNetworkHistoryDao(database: NetworkHistoryDatabase): NetworkHistoryDao =
            database.networkHistoryDao()
    }

    @Binds
    abstract fun provideNetworkHistoryRepository(
        repository: RoomNetworkHistoryRepository,
    ): NetworkHistoryRepository
}
