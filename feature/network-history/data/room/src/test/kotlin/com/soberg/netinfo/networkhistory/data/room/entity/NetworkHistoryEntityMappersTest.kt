package com.soberg.netinfo.networkhistory.data.room.entity

import assertk.assertThat
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isNotNull
import assertk.assertions.isNull
import com.soberg.netinfo.base.type.geodetic.GeodeticInformationTestFixtures
import com.soberg.netinfo.base.type.geodetic.Location
import com.soberg.netinfo.base.type.network.IpAddress
import com.soberg.netinfo.base.type.network.NetworkInterface
import com.soberg.netinfo.base.type.network.NetworkInterfaceTestFixtures
import com.soberg.netinfo.domain.history.NetworkHistoryRecord
import com.soberg.netinfo.domain.history.NetworkHistoryRecordTestFixtures
import com.soberg.netinfo.domain.model.WanInfoTestFixtures
import com.soberg.netinfo.domain.wan.model.WanIspInfo
import com.soberg.netinfo.networkhistory.data.room.NetworkHistoryWithGeo
import org.junit.Test
import kotlin.time.Instant

internal class NetworkHistoryEntityMappersTest {

    @Test
    fun `round trip full snapshot`() {
        val entry = NetworkHistoryRecordTestFixtures.get(
            id = 42L,
            recordedAt = Instant.fromEpochMilliseconds(1_234L),
            lan = NetworkInterfaceTestFixtures.get(
                name = "wlan0",
                ipAddress = IpAddress("192.168.0.2"),
                dnsServers = listOf(IpAddress("8.8.8.8"), IpAddress("1.1.1.1")),
                type = NetworkInterface.Type.Wifi,
                properties = setOf(
                    NetworkInterface.Properties.Internet,
                    NetworkInterface.Properties.VPN,
                ),
            ),
            wan = WanInfoTestFixtures.get(
                ip = IpAddress("109.123.654.321"),
                ispGeoInfo = GeodeticInformationTestFixtures.get(),
                ispInfo = WanIspInfo(asn = "AS3737", organization = "PenTeleData Inc."),
            ),
        )

        assertThat(entry.toWithGeo().toDomain()).isEqualTo(entry)
    }

    @Test
    fun `round trip loss snapshot`() {
        val entry = NetworkHistoryRecordTestFixtures.get(
            recordedAt = Instant.fromEpochMilliseconds(2_000L),
            lan = null,
            wan = null,
        )

        val entity = entry.toEntity()

        assertThat(entity.type).isNull()
        assertThat(entity.dnsServers).isEmpty()
        assertThat(entity.properties).isEmpty()
        assertThat(entry.toGeoEntity()).isNull()
        assertThat(entry.toWithGeo().toDomain()).isEqualTo(entry)
    }

    @Test
    fun `round trip snapshot with null wan`() {
        val entry = NetworkHistoryRecordTestFixtures.get(
            recordedAt = Instant.fromEpochMilliseconds(3_000L),
            wan = null,
        )

        val entity = entry.toEntity()

        assertThat(entity.wanIp).isNull()
        assertThat(entry.toWithGeo().toDomain()).isEqualTo(entry)
    }

    @Test
    fun `round trip snapshot with null geo`() {
        val entry = NetworkHistoryRecordTestFixtures.get(
            recordedAt = Instant.fromEpochMilliseconds(4_000L),
            wan = WanInfoTestFixtures.get(
                ispGeoInfo = null,
                ispInfo = WanIspInfo(asn = "AS3737", organization = "PenTeleData Inc."),
            ),
        )

        val entity = entry.toEntity()

        assertThat(entry.toGeoEntity()).isNull()
        assertThat(entry.toWithGeo().toDomain()).isEqualTo(entry)
        assertThat(entity.wanIp).isNotNull()
    }

    @Test
    fun `round trip snapshot with empty dns and properties`() {
        val entry = NetworkHistoryRecordTestFixtures.get(
            recordedAt = Instant.fromEpochMilliseconds(5_000L),
            lan = NetworkInterfaceTestFixtures.get(
                name = null,
                ipAddress = null,
                dnsServers = emptyList(),
                properties = emptySet(),
            ),
        )

        val entity = entry.toEntity()

        assertThat(entity.dnsServers).isEmpty()
        assertThat(entity.properties).isEmpty()
        assertThat(entry.toWithGeo().toDomain()).isEqualTo(entry)
    }

    @Test
    fun `geo location rounds to six decimal places`() {
        val entry = NetworkHistoryRecordTestFixtures.get(
            wan = WanInfoTestFixtures.get(
                ispGeoInfo = GeodeticInformationTestFixtures.get(
                    location = Location(
                        latitude = 39.0473123456,
                        longitude = -95.6752876543,
                    ),
                ),
            ),
        )

        val geo = requireNotNull(entry.toGeoEntity())

        assertThat(geo.latitude).isEqualTo(39.047312)
        assertThat(geo.longitude).isEqualTo(-95.675288)
    }
}

private fun NetworkHistoryRecord.toWithGeo(): NetworkHistoryWithGeo {
    val networkInterface = toInterfaceEntity()
    val geo = toGeoEntity()
    val isp = toIspEntity()
    return NetworkHistoryWithGeo(
        entity = toEntity(
            interfaceId = networkInterface?.id,
            geoId = geo?.id,
            ispId = isp?.id,
        ),
        networkInterface = networkInterface,
        geo = geo,
        isp = isp,
    )
}
