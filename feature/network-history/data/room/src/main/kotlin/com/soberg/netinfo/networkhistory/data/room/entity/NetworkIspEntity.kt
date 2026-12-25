package com.soberg.netinfo.networkhistory.data.room.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "network_isp",
    indices = [
        Index(
            value = [
                "asn",
                "organization",
            ],
            unique = true,
        ),
    ],
)
internal data class NetworkIspEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Long = 0L,
    @ColumnInfo(name = "asn")
    val asn: String?,
    @ColumnInfo(name = "organization")
    val organization: String?,
)