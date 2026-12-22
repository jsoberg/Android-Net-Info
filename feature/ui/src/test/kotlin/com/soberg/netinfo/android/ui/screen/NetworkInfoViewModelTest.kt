package com.soberg.netinfo.android.ui.screen

import com.soberg.netinfo.android.infra.android.services.clipboard.CopyToClipboardUseCase
import com.soberg.netinfo.android.infra.android.services.intent.LaunchMapsIntentUseCase
import com.soberg.netinfo.android.ui.screen.state.NetworkInfoViewState
import com.soberg.netinfo.base.type.network.NetworkInterfaceTestFixtures
import com.soberg.netinfo.domain.lan.NetworkConnectionRepository
import com.soberg.netinfo.domain.model.WanInfoTestFixtures
import com.soberg.netinfo.domain.wan.WanInfoRepository
import com.soberg.netinfo.domain.wan.model.WanIspInfo
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import org.orbitmvi.orbit.test.testWithExternalState
import com.soberg.netinfo.feature.resources.strings.R as StringsR

internal class NetworkInfoViewModelTest {

    private val connectionFlow = MutableSharedFlow<NetworkConnectionRepository.State>(replay = 1)
    private val connectionRepository = mockk<NetworkConnectionRepository> {
        every { activeConnectionStateFlow } returns connectionFlow
    }
    private val wanInfoRepository = mockk<WanInfoRepository>()
    private val launchMapsIntent = mockk<LaunchMapsIntentUseCase>(relaxed = true)
    private val copyToClipboard = mockk<CopyToClipboardUseCase>(relaxed = true)

    @Test
    fun `connected network exposes ready state and copy side effects`() = runTest {
        val netInterface = NetworkInterfaceTestFixtures.get()
        val wanInfo = WanInfoTestFixtures.get()
        coEvery { wanInfoRepository.loadWanInfo() } returns WanInfoRepository.Result.Success(wanInfo)

        createViewModel().testWithExternalState(this) {
            runOnCreate()
            connectionFlow.emit(NetworkConnectionRepository.State.Connected(netInterface))

            expectExternalState(
                NetworkInfoViewState.Ready(
                    lan = NetworkInfoViewState.Ready.Lan.Connected(
                        ipAddress = "192.168.0.2",
                        interfaceName = "eth0",
                        dnsServers = listOf("8.8.8.8"),
                        type = NetworkInfoViewState.Ready.Lan.ConnectionType.Ethernet,
                        isConnectedToVpn = false,
                    ),
                    wan = NetworkInfoViewState.Ready.Wan.Connected(
                        ipAddress = "192.168.1.1",
                        locationText = "Topeka KS, US",
                        ispAsnText = null,
                    ),
                )
            )

            containerHost.onAction(NetworkInfoViewModel.Action.CopyLanIpAddress)
            expectSideEffect(NetworkInfoViewModel.Event.LanIpCopySuccess)
            containerHost.onAction(NetworkInfoViewModel.Action.CopyWanIpAddress)
            expectSideEffect(NetworkInfoViewModel.Event.WanIpCopySuccess)

            cancelAndIgnoreRemainingItems()
        }

        verify {
            copyToClipboard(
                labelResId = StringsR.string.local_ip_content_header,
                valueToCopy = "192.168.0.2"
            )
            copyToClipboard(
                labelResId = StringsR.string.external_ip_content_header,
                valueToCopy = "192.168.1.1"
            )
        }
    }

    @Test
    fun `no active connection clears cached data`() = runTest {
        coEvery { wanInfoRepository.loadWanInfo() } returns WanInfoRepository.Result.Error
        createViewModel().testWithExternalState(this) {
            runOnCreate()
            connectionFlow.emit(
                NetworkConnectionRepository.State.Connected(
                    NetworkInterfaceTestFixtures.get()
                )
            )
            expectExternalState(
                NetworkInfoViewState.Ready(
                    lan = NetworkInfoViewState.Ready.Lan.Connected(
                        ipAddress = "192.168.0.2",
                        interfaceName = "eth0",
                        dnsServers = listOf("8.8.8.8"),
                        type = NetworkInfoViewState.Ready.Lan.ConnectionType.Ethernet,
                        isConnectedToVpn = false,
                    ),
                    wan = NetworkInfoViewState.Ready.Wan.CannotConnect,
                )
            )

            connectionFlow.emit(NetworkConnectionRepository.State.NoActiveConnection)
            expectExternalState(NetworkInfoViewState.NoConnectionsFound)
            containerHost.onAction(NetworkInfoViewModel.Action.CopyLanIpAddress)
            expectNoItems()

            cancelAndIgnoreRemainingItems()
        }
    }

    @Test
    fun `format ISP and ASN together when both present`() = testWanIspAsn(
        ispInfo = WanIspInfo(asn = "AS3737", organization = "PenTeleData Inc."),
        expectedText = "PenTeleData Inc. (AS3737)",
    )

    @Test
    fun `format only ASN when organization missing`() = testWanIspAsn(
        ispInfo = WanIspInfo(asn = "AS3737", organization = null),
        expectedText = "AS3737",
    )

    @Test
    fun `format only organization when ASN missing`() = testWanIspAsn(
        ispInfo = WanIspInfo(asn = null, organization = "PenTeleData Inc."),
        expectedText = "PenTeleData Inc.",
    )

    @Test
    fun `omit ISP and ASN text when isp info missing`() = testWanIspAsn(
        ispInfo = null,
        expectedText = null,
    )

    private fun testWanIspAsn(ispInfo: WanIspInfo?, expectedText: String?) = runTest {
        val wanInfo = WanInfoTestFixtures.get(ispInfo = ispInfo)
        coEvery { wanInfoRepository.loadWanInfo() } returns WanInfoRepository.Result.Success(wanInfo)

        createViewModel().testWithExternalState(this) {
            runOnCreate()
            connectionFlow.emit(
                NetworkConnectionRepository.State.Connected(
                    NetworkInterfaceTestFixtures.get()
                )
            )

            expectExternalState(
                NetworkInfoViewState.Ready(
                    lan = NetworkInfoViewState.Ready.Lan.Connected(
                        ipAddress = "192.168.0.2",
                        interfaceName = "eth0",
                        dnsServers = listOf("8.8.8.8"),
                        type = NetworkInfoViewState.Ready.Lan.ConnectionType.Ethernet,
                        isConnectedToVpn = false,
                    ),
                    wan = NetworkInfoViewState.Ready.Wan.Connected(
                        ipAddress = "192.168.1.1",
                        locationText = "Topeka KS, US",
                        ispAsnText = expectedText,
                    ),
                )
            )

            cancelAndIgnoreRemainingItems()
        }
    }

    private fun createViewModel() = NetworkInfoViewModel(
        connectionRepository = connectionRepository,
        wanInfoRepository = wanInfoRepository,
        launchMapsIntent = launchMapsIntent,
        copyToClipboard = copyToClipboard,
    )
}
