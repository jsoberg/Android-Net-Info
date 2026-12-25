package com.soberg.netinfo.networkhistory.data.room

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import androidx.room.withTransaction
import com.soberg.netinfo.base.annotation.IODispatcher
import com.soberg.netinfo.base.type.network.NetworkInterface
import com.soberg.netinfo.domain.history.NetworkHistoryRecord
import com.soberg.netinfo.domain.history.NetworkHistoryRepository
import com.soberg.netinfo.domain.wan.model.WanInfo
import com.soberg.netinfo.networkhistory.data.room.entity.NetworkGeoLocationEntity
import com.soberg.netinfo.networkhistory.data.room.entity.NetworkHistoryEntity
import com.soberg.netinfo.networkhistory.data.room.entity.NetworkInterfaceEntity
import com.soberg.netinfo.networkhistory.data.room.entity.NetworkIspEntity
import com.soberg.netinfo.networkhistory.data.room.entity.toDomain
import com.soberg.netinfo.networkhistory.data.room.entity.toEntity
import com.soberg.netinfo.networkhistory.data.room.entity.toGeoEntity
import com.soberg.netinfo.networkhistory.data.room.entity.toInterfaceEntity
import com.soberg.netinfo.networkhistory.data.room.entity.toIspEntity
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import kotlin.time.Clock

internal class RoomNetworkHistoryRepository @Inject constructor(
    @IODispatcher private val ioDispatcher: CoroutineDispatcher,
    private val database: NetworkHistoryDatabase,
) : NetworkHistoryRepository {

    private val dao = database.networkHistoryDao()

    override suspend fun record(lan: NetworkInterface?, wan: WanInfo?) = withContext(ioDispatcher) {
        val record = NetworkHistoryRecord(
            id = 0L,
            recordedAt = Clock.System.now(),
            lan = lan,
            wan = wan,
        )
        val networkInterface = record.toInterfaceEntity()
        val geo = record.toGeoEntity()
        val isp = record.toIspEntity()
        val entity = record.toEntity(
            interfaceId = networkInterface?.id,
            geoId = geo?.id,
            ispId = isp?.id,
        )
        database.withTransaction {
            if (!isSameAsLatestEntry(entity, networkInterface, geo, isp)) {
                val interfaceId = networkInterface?.let { interfaceEntity ->
                    dao.findInterface(name = interfaceEntity.name)?.id
                        ?: dao.insertInterface(interfaceEntity)
                }
                val geoId = geo?.let { geoEntity ->
                    dao.findGeo(
                        countryName = geoEntity.countryName,
                        countryIso = geoEntity.countryIso,
                        regionName = geoEntity.regionName,
                        regionCode = geoEntity.regionCode,
                        zipCode = geoEntity.zipCode,
                        cityName = geoEntity.cityName,
                        latitude = geoEntity.latitude,
                        longitude = geoEntity.longitude,
                    )?.id ?: dao.insertGeo(geoEntity)
                }
                val ispId = isp?.let { ispEntity ->
                    dao.findIsp(
                        asn = ispEntity.asn,
                        organization = ispEntity.organization,
                    )?.id ?: dao.insertIsp(ispEntity)
                }
                dao.insert(
                    record.toEntity(
                        interfaceId = interfaceId,
                        geoId = geoId,
                        ispId = ispId,
                    )
                )
            }
        }
    }

    private suspend fun isSameAsLatestEntry(
        entity: NetworkHistoryEntity,
        networkInterface: NetworkInterfaceEntity?,
        geo: NetworkGeoLocationEntity?,
        isp: NetworkIspEntity?,
    ): Boolean =
        dao.latest()?.withoutIdentity() ==
            NetworkHistoryWithGeo(entity, networkInterface, geo, isp).withoutIdentity()

    override fun pagedHistory(pageSize: Int): Flow<PagingData<NetworkHistoryRecord>> =
        Pager(
            config = PagingConfig(pageSize = pageSize),
            pagingSourceFactory = { dao.pagingSource() },
        ).flow.map { pagingData ->
            pagingData.map { it.toDomain() }
        }

    private fun NetworkHistoryWithGeo.withoutIdentity(): NetworkHistoryWithGeo =
        copy(
            entity = entity.copy(
                id = 0L,
                recordedAtEpochMillis = 0L,
                geoId = if (geo != null) 0L else null,
                interfaceId = if (networkInterface != null) 0L else null,
                ispId = if (isp != null) 0L else null,
            ),
            networkInterface = networkInterface?.copy(id = 0L),
            geo = geo?.copy(id = 0L),
            isp = isp?.copy(id = 0L),
        )
}
