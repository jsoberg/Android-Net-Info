package com.soberg.netinfo.android.ui.screen

import android.util.Log
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.soberg.netinfo.android.infra.compose.ext.event.CollectComposableEventFlow
import com.soberg.netinfo.android.infra.compose.ext.preview.A11yPreview
import com.soberg.netinfo.android.shared.ui.preview.ThemedPreview
import com.soberg.netinfo.android.ui.screen.NetworkInfoViewModel.Action
import com.soberg.netinfo.android.ui.screen.NetworkInfoViewModel.Event
import com.soberg.netinfo.android.ui.screen.loading.NetworkInfoLoading
import com.soberg.netinfo.android.ui.screen.state.NetworkInfoViewState

private const val Tag = "NetworkInfoScreen"

@Composable
fun NetworkInfoScreen(
    viewModel: NetworkInfoViewModel,
) {
    viewModel.container.refCountSideEffectFlow.CollectComposableEventFlow { event ->
        handleEvent(event)
    }

    val state by viewModel.container.externalRefCountStateFlow.collectAsState()
    NetworkInfoScreen(
        state = state,
        onAction = viewModel::onAction,
    )
}

private fun handleEvent(event: Event) {
    when (event) {
        is Event.WanIpCopySuccess -> {
            Log.d(Tag, "WAN IP Copied")
        }

        is Event.LanIpCopySuccess -> {
            Log.d(Tag, "LAN IP Copied")
        }
    }
}

@Composable
private fun NetworkInfoScreen(
    state: NetworkInfoViewState,
    onAction: (Action) -> Unit,
) {
    when (state) {
        is NetworkInfoViewState.NoConnectionsFound,
        is NetworkInfoViewState.Loading -> {
            NetworkInfoLoading(
                modifier = Modifier.fillMaxSize(),
            )
        }

        is NetworkInfoViewState.Ready -> {
            NetworkInfoList(
                state = state,
                onAction = onAction,
            )
        }
    }
}

@A11yPreview
@Composable
private fun NetworkInfoScreenPreview() = ThemedPreview {
    NetworkInfoScreen(
        state = NetworkInfoViewState.Ready(
            lan = NetworkInfoViewState.Ready.Lan.Connected(
                ipAddress = "192.168.0.1",
                interfaceName = "wlan0",
                dnsServers = listOf("8.8.8.8", "1.1.1.1"),
                type = NetworkInfoViewState.Ready.Lan.ConnectionType.Cellular,
                isConnectedToVpn = true,
            ),
            wan = NetworkInfoViewState.Ready.Wan.Connected(
                ipAddress = "109.123.654.321",
                locationText = "New York NY, US",
                ispAsnText = "PenTeleData Inc. (AS3737)",
            ),
        ),
        onAction = { },
    )
}