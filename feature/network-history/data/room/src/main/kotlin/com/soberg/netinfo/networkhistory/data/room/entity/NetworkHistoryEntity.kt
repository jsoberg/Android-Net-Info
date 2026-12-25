package com.soberg.netinfo.networkhistory.data.room.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.soberg.netinfo.base.type.network.NetworkInterface

@Entity(
    tableName = "network_history",
    foreignKeys = [
        ForeignKey(
            entity = NetworkGeoLocationEntity::class,
            parentColumns = ["id"],
            childColumns = ["geo_id"],
            onDelete = ForeignKey.SET_NULL,
        ),
        ForeignKey(
            entity = NetworkIspEntity::class,
            parentColumns = ["id"],
            childColumns = ["isp_id"],
            onDelete = ForeignKey.SET_NULL,
        ),
        ForeignKey(
            entity = NetworkInterfaceEntity::class,
            parentColumns = ["id"],
            childColumns = ["interface_id"],
            onDelete = ForeignKey.SET_NULL,
        ),
    ],
    indices = [
        Index("recorded_at_epoch_millis"),
        Index("interface_id"),
        Index("geo_id"),
        Index("isp_id"),
    ],
)
internal data class NetworkHistoryEntity(
    @PrimaryKey(autoGenerate = true) @ColumnInfo(name = "id") val id: Long = 0L,

    // Mapped tables (more likely to have duplicate entries)

    @ColumnInfo(name = "recorded_at_epoch_millis") val recordedAtEpochMillis: Long,
    @ColumnInfo(name = "interface_id") val interfaceId: Long?,
    @ColumnInfo(name = "geo_id") val geoId: Long?,
    @ColumnInfo(name = "isp_id") val ispId: Long?,

    // Per-record fields (more likely to change with each record)

    @ColumnInfo(name = "type") @TypeConverters(NetworkInterfaceTypeConverter::class) val type: NetworkInterface.Type?,
    @ColumnInfo(name = "local_ip") val localIp: String?,
    @ColumnInfo(name = "dns_servers") @TypeConverters(StringListConverters::class) val dnsServers: List<String>,
    @ColumnInfo(name = "properties") @TypeConverters(NetworkInterfacePropertiesConverter::class) val properties: Set<NetworkInterface.Properties>,
    @ColumnInfo(name = "wan_ip") val wanIp: String?,
)

internal class NetworkInterfaceTypeConverter {
    @TypeConverter
    fun toNetworkInterfaceType(value: Byte): NetworkInterface.Type = when (value) {
        0.toByte() -> NetworkInterface.Type.Cellular
        1.toByte() -> NetworkInterface.Type.Ethernet
        2.toByte() -> NetworkInterface.Type.Wifi
        3.toByte() -> NetworkInterface.Type.Unknown
        else -> NetworkInterface.Type.Unknown
    }

    @TypeConverter
    fun fromNetworkInterfaceType(value: NetworkInterface.Type): Byte = when (value) {
        NetworkInterface.Type.Cellular -> 0
        NetworkInterface.Type.Ethernet -> 1
        NetworkInterface.Type.Wifi -> 2
        NetworkInterface.Type.Unknown -> 3
    }
}

// Bitmask encoder, vs storing comma-separated String
internal class NetworkInterfacePropertiesConverter {
    @TypeConverter
    fun fromNetworkInterfaceProperties(value: Set<NetworkInterface.Properties>): Long =
        value.fold(0L) { mask, property -> mask or property.bitmask }

    @TypeConverter
    fun toNetworkInterfaceProperties(value: Long): Set<NetworkInterface.Properties> =
        NetworkInterface.Properties.entries.filterTo(HashSet()) { property ->
            property.bitmask and value != 0L
        }

    private val NetworkInterface.Properties.bitmask: Long
        get() = when (this) {
            NetworkInterface.Properties.VPN -> 1L
            NetworkInterface.Properties.Internet -> 1L shl 1
        }
}

internal class StringListConverters {
    @TypeConverter
    fun listToString(value: List<String>): String = value.joinToString(",")

    @TypeConverter
    fun stringToList(value: String): List<String> =
        if (value.isEmpty()) emptyList() else value.split(",")
}
