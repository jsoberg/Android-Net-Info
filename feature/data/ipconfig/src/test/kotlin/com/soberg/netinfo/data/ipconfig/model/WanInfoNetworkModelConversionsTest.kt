package com.soberg.netinfo.data.ipconfig.model

import assertk.assertThat
import assertk.assertions.hasMessage
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import assertk.assertions.isTrue
import com.soberg.netinfo.base.type.geodetic.Country
import com.soberg.netinfo.base.type.geodetic.GeodeticInformation
import com.soberg.netinfo.base.type.geodetic.Location
import com.soberg.netinfo.base.type.geodetic.Region
import com.soberg.netinfo.base.type.geodetic.ZipCode
import com.soberg.netinfo.base.type.network.IpAddress
import com.soberg.netinfo.domain.wan.model.WanInfo
import com.soberg.netinfo.domain.wan.model.WanIspInfo
import org.junit.jupiter.api.Test

internal class WanInfoNetworkModelConversionsTest {

    @Test
    fun `convert to expected values successfully when all values present`() {
        val result = WanInfoNetworkModelTestFixtures.get(
            ip = "10.9.8.7",
            country = "Netherlands",
            countryIso = "NL",
            regionName = "North Holland",
            regionCode = "NH",
            zipCode = "1012",
            city = "Amsterdam",
            latitude = 52.3759,
            longitude = 4.8975,
        ).toDomain()
        assertThat(result.isSuccess).isTrue()

        val expected = WanInfo(
            ip = IpAddress("10.9.8.7"),
            ispGeoInfo = GeodeticInformation(
                country = Country(
                    name = "Netherlands",
                    iso = "NL",
                ),
                region = Region(
                    name = "North Holland",
                    code = "NH",
                ),
                zipCode = ZipCode("1012"),
                cityName = "Amsterdam",
                Location(
                    latitude = 52.3759,
                    longitude = 4.8975,
                )
            )
        )
        assertThat(result.getOrThrow()).isEqualTo(expected)
    }

    @Test
    fun `convert to expected values successfully when only IP present`() {
        val result = WanInfoNetworkModelTestFixtures.get(
            ip = "10.9.8.7",
            country = null,
            countryIso = null,
            regionName = null,
            regionCode = null,
            zipCode = null,
            city = null,
            latitude = null,
            longitude = null,
        ).toDomain()
        assertThat(result.isSuccess).isTrue()

        val expected = WanInfo(
            ip = IpAddress("10.9.8.7"),
            ispGeoInfo = null,
        )
        assertThat(result.getOrThrow()).isEqualTo(expected)
    }

    @Test
    fun `not include geodetic info when one geodetic data point isn't included`() {
        val result = WanInfoNetworkModelTestFixtures.get(
            ip = "10.9.8.7",
            country = null,
        ).toDomain()
        assertThat(result.isSuccess).isTrue()

        val expected = WanInfo(
            ip = IpAddress("10.9.8.7"),
            ispGeoInfo = null,
        )
        assertThat(result.getOrThrow()).isEqualTo(expected)
    }

    @Test
    fun `fail to convert if IP address not present`() {
        val result = WanInfoNetworkModelTestFixtures.get(
            ip = null,
        ).toDomain()
        assertThat(result.isFailure).isTrue()
        assertThat(result.exceptionOrNull()!!)
            .hasMessage("IP address must be present")
    }

    @Test
    fun `include ISP info when both ASN and organization present`() {
        val result = WanInfoNetworkModelTestFixtures.get(
            ip = "10.9.8.7",
            asn = "AS3737",
            asnOrg = "PenTeleData Inc.",
        ).toDomain()
        assertThat(result.getOrThrow().ispInfo)
            .isEqualTo(WanIspInfo(asn = "AS3737", organization = "PenTeleData Inc."))
    }

    @Test
    fun `include ISP info when only ASN present`() {
        val result = WanInfoNetworkModelTestFixtures.get(
            ip = "10.9.8.7",
            asn = "AS3737",
            asnOrg = null,
        ).toDomain()
        assertThat(result.getOrThrow().ispInfo)
            .isEqualTo(WanIspInfo(asn = "AS3737", organization = null))
    }

    @Test
    fun `include ISP info when only organization present`() {
        val result = WanInfoNetworkModelTestFixtures.get(
            ip = "10.9.8.7",
            asn = null,
            asnOrg = "PenTeleData Inc.",
        ).toDomain()
        assertThat(result.getOrThrow().ispInfo)
            .isEqualTo(WanIspInfo(asn = null, organization = "PenTeleData Inc."))
    }

    @Test
    fun `omit ISP info when both ASN and organization missing`() {
        val result = WanInfoNetworkModelTestFixtures.get(
            ip = "10.9.8.7",
            asn = null,
            asnOrg = null,
        ).toDomain()
        assertThat(result.isSuccess).isTrue()
        assertThat(result.getOrThrow().ispInfo).isNull()
    }

    @Test
    fun `omit ISP info when ASN and organization are blank`() {
        val result = WanInfoNetworkModelTestFixtures.get(
            ip = "10.9.8.7",
            asn = "   ",
            asnOrg = "",
        ).toDomain()
        assertThat(result.isSuccess).isTrue()
        assertThat(result.getOrThrow().ispInfo).isNull()
    }
}