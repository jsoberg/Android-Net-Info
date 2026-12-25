package com.soberg.netinfo.networkhistory.data.room

import androidx.room.Embedded
import androidx.room.Relation
import com.soberg.netinfo.networkhistory.data.room.entity.NetworkGeoLocationEntity
import com.soberg.netinfo.networkhistory.data.room.entity.NetworkHistoryEntity
import com.soberg.netinfo.networkhistory.data.room.entity.NetworkInterfaceEntity
import com.soberg.netinfo.networkhistory.data.room.entity.NetworkIspEntity

internal data class NetworkHistoryWithGeo(
    @Embedded
    val entity: NetworkHistoryEntity,
    @Relation(parentColumn = "interface_id", entityColumn = "id")
    val networkInterface: NetworkInterfaceEntity?,
    @Relation(parentColumn = "geo_id", entityColumn = "id")
    val geo: NetworkGeoLocationEntity?,
    @Relation(parentColumn = "isp_id", entityColumn = "id")
    val isp: NetworkIspEntity?,
)
