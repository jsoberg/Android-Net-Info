package com.soberg.netinfo.networkhistory.data.room

import androidx.room.Database
import androidx.room.RoomDatabase
import com.soberg.netinfo.networkhistory.data.room.entity.NetworkGeoLocationEntity
import com.soberg.netinfo.networkhistory.data.room.entity.NetworkHistoryEntity
import com.soberg.netinfo.networkhistory.data.room.entity.NetworkInterfaceEntity
import com.soberg.netinfo.networkhistory.data.room.entity.NetworkIspEntity

@Database(
    entities = [
        NetworkHistoryEntity::class,
        NetworkGeoLocationEntity::class,
        NetworkIspEntity::class,
        NetworkInterfaceEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
internal abstract class NetworkHistoryDatabase : RoomDatabase() {
    abstract fun networkHistoryDao(): NetworkHistoryDao
}
