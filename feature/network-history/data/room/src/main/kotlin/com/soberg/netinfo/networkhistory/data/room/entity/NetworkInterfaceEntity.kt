package com.soberg.netinfo.networkhistory.data.room.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "network_interface",
    indices = [
        Index(
            value = ["name"],
            unique = true,
        ),
    ],
)
internal data class NetworkInterfaceEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Long = 0L,
    @ColumnInfo(name = "name")
    val name: String,
)
