package com.soberg.netinfo.networkhistory.data.room

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider

internal fun createTestDatabase(): NetworkHistoryDatabase =
    Room.inMemoryDatabaseBuilder(
        ApplicationProvider.getApplicationContext(),
        NetworkHistoryDatabase::class.java,
    )
        .allowMainThreadQueries()
        .setQueryExecutor { it.run() }
        .setTransactionExecutor { it.run() }
        .build()
