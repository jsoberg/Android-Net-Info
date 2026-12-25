package com.soberg.netinfo.networkhistory.data.room.entity

import com.soberg.netinfo.base.type.geodetic.Country
import com.soberg.netinfo.base.type.geodetic.GeodeticInformation
import com.soberg.netinfo.base.type.geodetic.Location
import com.soberg.netinfo.base.type.geodetic.Region
import com.soberg.netinfo.base.type.geodetic.ZipCode
import com.soberg.netinfo.base.type.network.IpAddress
import com.soberg.netinfo.base.type.network.NetworkInterface
import com.soberg.netinfo.domain.history.NetworkHistoryRecord
import com.soberg.netinfo.domain.wan.model.WanInfo
import com.soberg.netinfo.domain.wan.model.WanIspInfo
import com.soberg.netinfo.networkhistory.data.room.NetworkHistoryWithGeo
import kotlin.math.roundToLong
import kotlin.time.Instant

internal fun NetworkHistoryRecord.toEntity(
    interfaceId: Long? = null,
    geoId: Long? = null,
    ispId: Long? = null
): NetworkHistoryEntity =
    NetworkHistoryEntity(
        id = id,
        recordedAtEpochMillis = recordedAt.toEpochMilliseconds(),
        geoId = geoId,
        interfaceId = interfaceId,
        localIp = lan?.ipAddress?.value,
        dnsServers = lan?.dnsServers?.map { it.value }.orEmpty(),
        type = lan?.type,
        properties = lan?.properties.orEmpty(),
        wanIp = wan?.ip?.value,
        ispId = ispId,
    )

internal fun NetworkHistoryRecord.toInterfaceEntity(): NetworkInterfaceEntity? =
    lan?.name?.let { NetworkInterfaceEntity(name = it) }

internal fun NetworkHistoryRecord.toGeoEntity(): NetworkGeoLocationEntity? =
    wan?.ispGeoInfo?.let { geo ->
        NetworkGeoLocationEntity(
            countryName = geo.country.name,
            countryIso = geo.country.iso,
            regionName = geo.region.name,
            regionCode = geo.region.code,
            zipCode = geo.zipCode.value,
            cityName = geo.cityName,
            latitude = geo.location.latitude.roundToHighPrecision(),
            longitude = geo.location.longitude.roundToHighPrecision(),
        )
    }

internal fun NetworkHistoryRecord.toIspEntity(): NetworkIspEntity? {
    val isp = wan?.ispInfo ?: return null
    if (isp.asn == null && isp.organization == null) return null
    return NetworkIspEntity(
        asn = isp.asn,
        organization = isp.organization,
    )
}

internal fun NetworkHistoryWithGeo.toDomain(): NetworkHistoryRecord {
    val entity = entity
    val lan = entity.type?.let { type ->
        NetworkInterface(
            name = networkInterface?.name,
            ipAddress = entity.localIp?.let(::IpAddress),
            dnsServers = entity.dnsServers.map(::IpAddress),
            type = type,
            properties = entity.properties,
        )
    }
    val geo = geo?.toGeodeticInformation()
    val wan = entity.wanIp?.let { ip ->
        WanInfo(
            ip = IpAddress(ip),
            ispGeoInfo = geo,
            ispInfo = isp?.toWanIspInfo(),
        )
    }
    return NetworkHistoryRecord(
        id = entity.id,
        recordedAt = Instant.fromEpochMilliseconds(entity.recordedAtEpochMillis),
        lan = lan,
        wan = wan,
    )
}

private fun NetworkGeoLocationEntity.toGeodeticInformation(): GeodeticInformation =
    GeodeticInformation(
        country = Country(name = countryName, iso = countryIso),
        region = Region(name = regionName, code = regionCode),
        zipCode = ZipCode(zipCode),
        cityName = cityName,
        location = Location(latitude = latitude, longitude = longitude),
    )

private fun NetworkIspEntity.toWanIspInfo(): WanIspInfo =
    WanIspInfo(asn = asn, organization = organization)

/** Rounds to 6 decimal places, Roughly 111mm to 43mm precision and more than we'd need for ISP location. */
private fun Double.roundToHighPrecision(): Double =
    (this * 1_000_000).roundToLong() / 1_000_000.0
