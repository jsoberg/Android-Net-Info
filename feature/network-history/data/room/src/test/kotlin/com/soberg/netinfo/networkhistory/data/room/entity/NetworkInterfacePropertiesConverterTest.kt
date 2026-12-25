package com.soberg.netinfo.networkhistory.data.room.entity

import assertk.assertThat
import assertk.assertions.isEqualTo
import com.soberg.netinfo.base.type.network.NetworkInterface
import org.junit.Test

internal class NetworkInterfacePropertiesConverterTest {

    private val converter = NetworkInterfacePropertiesConverter()

    @Test
    fun `encodes each property as its own bit`() {
        assertThat(converter.fromNetworkInterfaceProperties(emptySet())).isEqualTo(0L)
        assertThat(
            converter.fromNetworkInterfaceProperties(setOf(NetworkInterface.Properties.VPN))
        ).isEqualTo(1L)
        assertThat(
            converter.fromNetworkInterfaceProperties(setOf(NetworkInterface.Properties.Internet))
        ).isEqualTo(2L)
        assertThat(
            converter.fromNetworkInterfaceProperties(NetworkInterface.Properties.entries.toSet())
        ).isEqualTo(3L)
    }

    @Test
    fun `round trips every subset of properties`() {
        val properties = NetworkInterface.Properties.entries
        for (mask in 0 until (1 shl properties.size)) {
            val expected = properties.filterIndexed { index, _ -> mask and (1 shl index) != 0 }.toSet()

            val encoded = converter.fromNetworkInterfaceProperties(expected)

            assertThat(encoded).isEqualTo(mask.toLong())
            assertThat(converter.toNetworkInterfaceProperties(encoded)).isEqualTo(expected)
        }
    }
}
