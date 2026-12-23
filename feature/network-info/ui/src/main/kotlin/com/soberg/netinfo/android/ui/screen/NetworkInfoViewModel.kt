package com.soberg.netinfo.android.ui.screen

import androidx.lifecycle.ViewModel
import com.soberg.netinfo.android.infra.android.services.clipboard.CopyToClipboardUseCase
import com.soberg.netinfo.android.infra.android.services.intent.LaunchMapsIntentUseCase
import com.soberg.netinfo.android.ui.screen.NetworkInfoViewModel.Event
import com.soberg.netinfo.android.ui.screen.NetworkInfoViewModel.InternalState
import com.soberg.netinfo.android.ui.screen.state.NetworkInfoViewState
import com.soberg.netinfo.android.ui.screen.state.toViewState
import com.soberg.netinfo.base.type.geodetic.GeodeticInformation
import com.soberg.netinfo.base.type.network.NetworkInterface
import com.soberg.netinfo.domain.lan.NetworkConnectionRepository
import com.soberg.netinfo.domain.wan.WanInfoRepository
import com.soberg.netinfo.domain.wan.WanInfoRepository.Result
import com.soberg.netinfo.domain.wan.model.WanInfo
import com.soberg.netinfo.domain.wan.model.WanIspInfo
import dagger.hilt.android.lifecycle.HiltViewModel
import org.orbitmvi.orbit.OrbitContainerHost
import org.orbitmvi.orbit.viewmodel.orbitContainer
import javax.inject.Inject
import com.soberg.netinfo.feature.resources.strings.R as StringsR

@HiltViewModel
class NetworkInfoViewModel @Inject internal constructor(
    private val connectionRepository: NetworkConnectionRepository,
    private val wanInfoRepository: WanInfoRepository,
    private val launchMapsIntent: LaunchMapsIntentUseCase,
    private val copyToClipboard: CopyToClipboardUseCase,
) : ViewModel(),
    OrbitContainerHost<InternalState, NetworkInfoViewState, Event> {

    override val container = orbitContainer<InternalState, NetworkInfoViewState, Event>(
        initialState = InternalState.Loading,
        transformState = ::toViewState,
    ) {
        repeatOnSubscription {
            observeActiveConnection()
        }
    }

    private fun toViewState(state: InternalState): NetworkInfoViewState =
        when (state) {
            is InternalState.Loading -> NetworkInfoViewState.Loading
            is InternalState.NoConnectionsFound -> NetworkInfoViewState.NoConnectionsFound
            is InternalState.Loaded -> NetworkInfoViewState.Ready(
                lan = toLanState(state.lanInterface),
                wan = toWanState(state.wan),
            )
        }

    private fun toLanState(
        netInterface: NetworkInterface,
    ): NetworkInfoViewState.Ready.Lan =
        when (val ip = netInterface.ipAddress) {
            null -> NetworkInfoViewState.Ready.Lan.Unknown
            else -> NetworkInfoViewState.Ready.Lan.Connected(
                ipAddress = ip.value,
                interfaceName = netInterface.name,
                dnsServers = netInterface.dnsServers.map { it.value },
                type = netInterface.type.toViewState(),
                isConnectedToVpn = netInterface.isConnectedToVpn,
            )
        }

    private fun toWanState(wan: InternalState.Wan): NetworkInfoViewState.Ready.Wan =
        when (wan) {
            is InternalState.Wan.CannotConnect -> NetworkInfoViewState.Ready.Wan.CannotConnect
            is InternalState.Wan.Connected -> NetworkInfoViewState.Ready.Wan.Connected(
                ipAddress = wan.wanInfo.ip.value,
                locationText = wan.wanInfo.ispGeoInfo?.locationDisplayText(),
                ispAsnText = wan.wanInfo.ispInfo?.ispAsnDisplayText(),
            )
        }

    private fun GeodeticInformation.locationDisplayText(): String =
        "$cityName ${region.code}, ${country.iso}"

    private fun WanIspInfo.ispAsnDisplayText(): String? {
        val organization = organization?.takeIf { it.isNotBlank() }
        val asn = asn?.takeIf { it.isNotBlank() }
        return when {
            organization != null && asn != null -> "$organization ($asn)"
            organization != null -> organization
            else -> asn
        }
    }

    private fun observeActiveConnection() = intent {
        connectionRepository.activeConnectionStateFlow.collect { state ->
            when (state) {
                is NetworkConnectionRepository.State.NoActiveConnection -> {
                    reduce { InternalState.NoConnectionsFound }
                }

                is NetworkConnectionRepository.State.Connected -> {
                    val netInterface = state.netInterface
                    val wan = if (netInterface.canConnectToInternet) {
                        when (val wanResult = wanInfoRepository.loadWanInfo()) {
                            is Result.Error -> InternalState.Wan.CannotConnect
                            is Result.Success -> InternalState.Wan.Connected(wanResult.wanInfo)
                        }
                    } else {
                        InternalState.Wan.CannotConnect
                    }

                    reduce {
                        InternalState.Loaded(
                            lanInterface = netInterface,
                            wan = wan,
                        )
                    }
                }
            }
        }
    }

    fun onAction(action: Action) {
        when (action) {
            Action.PullToRefresh -> pullToRefresh()
            Action.LaunchMapsAtLocation -> launchMapsAtLocation()
            Action.CopyWanIpAddress -> copyWanIpAddress()
            Action.CopyLanIpAddress -> copyLanIpAddress()
        }
    }

    private fun pullToRefresh() {
        connectionRepository.restart()
    }

    private fun launchMapsAtLocation() = intent {
        runOn<InternalState.Loaded> {
            (state.wan as? InternalState.Wan.Connected)?.wanInfo?.ispGeoInfo?.let { geo ->
                launchMapsIntent(geo.location)
            }
        }
    }

    private fun copyWanIpAddress() = intent {
        runOn<InternalState.Loaded> {
            (state.wan as? InternalState.Wan.Connected)?.let {
                copyToClipboard(
                    labelResId = StringsR.string.external_ip_content_header,
                    valueToCopy = it.wanInfo.ip.value,
                )
                postSideEffect(Event.WanIpCopySuccess)
            }
        }
    }

    private fun copyLanIpAddress() = intent {
        runOn<InternalState.Loaded> {
            state.lanInterface.ipAddress?.let { ip ->
                copyToClipboard(
                    labelResId = StringsR.string.local_ip_content_header,
                    valueToCopy = ip.value,
                )
                postSideEffect(Event.LanIpCopySuccess)
            }
        }

    }

    sealed interface InternalState {
        data object Loading : InternalState
        data object NoConnectionsFound : InternalState

        data class Loaded(
            val lanInterface: NetworkInterface,
            val wan: Wan,
        ) : InternalState

        sealed interface Wan {
            data object CannotConnect : Wan

            data class Connected(
                val wanInfo: WanInfo,
            ) : Wan
        }
    }

    sealed interface Event {
        data object LanIpCopySuccess : Event
        data object WanIpCopySuccess : Event
    }

    sealed interface Action {
        data object PullToRefresh : Action
        data object LaunchMapsAtLocation : Action
        data object CopyLanIpAddress : Action
        data object CopyWanIpAddress : Action
    }
}
