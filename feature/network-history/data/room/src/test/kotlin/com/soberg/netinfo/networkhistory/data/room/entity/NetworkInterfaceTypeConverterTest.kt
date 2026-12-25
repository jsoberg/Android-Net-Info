package com.soberg.netinfo.networkhistory.data.room.entity

import assertk.assertThat
import assertk.assertions.isEqualTo
import com.soberg.netinfo.base.type.network.NetworkInterface
import org.junit.Test

internal class NetworkInterfaceTypeConverterTest {

    private val converter = NetworkInterfaceTypeConverter()

    @Test
    fun `round trips every type`() {
        val expectedValues = mapOf(
            NetworkInterface.Type.Cellular to 0.toByte(),
            NetworkInterface.Type.Ethernet to 1.toByte(),
            NetworkInterface.Type.Wifi to 2.toByte(),
            NetworkInterface.Type.Unknown to 3.toByte(),
        )

        expectedValues.forEach { (type, encoded) ->
            assertThat(converter.fromNetworkInterfaceType(type)).isEqualTo(encoded)
            assertThat(converter.toNetworkInterfaceType(encoded)).isEqualTo(type)
        }
    }

    @Test
    fun `unknown byte decodes as unknown type`() {
        assertThat(converter.toNetworkInterfaceType(4.toByte())).isEqualTo(NetworkInterface.Type.Unknown)
        assertThat(converter.toNetworkInterfaceType((-1).toByte())).isEqualTo(NetworkInterface.Type.Unknown)
    }
}
