package com.soberg.netinfo.android.ui.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.soberg.netinfo.android.ui.core.pulltorefresh.PullToRefreshContainer
import com.soberg.netinfo.android.ui.screen.NetworkInfoViewModel.Action
import com.soberg.netinfo.android.ui.screen.state.NetworkInfoViewState
import com.soberg.netinfo.android.ui.screen.state.toDrawableResId
import com.soberg.netinfo.android.ui.screen.state.toTextStringResId
import com.soberg.netinfo.feature.resources.drawables.R as DrawablesR
import com.soberg.netinfo.feature.resources.strings.R as StringsR

@Composable
internal fun NetworkInfoList(
    state: NetworkInfoViewState.Ready,
    onAction: (Action) -> Unit,
    modifier: Modifier = Modifier,
) {
    PullToRefreshContainer(
        onRefreshStarted = { onAction(Action.PullToRefresh) },
        modifier = modifier,
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
        ) {
            when (val lanState = state.lan) {
                is NetworkInfoViewState.Ready.Lan.Connected -> {
                    connectedLanListItems(
                        state = lanState,
                        onAction = onAction,
                    )

                    wanListItems(
                        state = state.wan,
                        dnsServers = lanState.dnsServers,
                        onAction = onAction,
                    )
                }

                is NetworkInfoViewState.Ready.Lan.Unknown -> {
                    // TODO: Show error/unknown state
                }
            }
        }
    }
}

private fun LazyListScope.connectedLanListItems(
    state: NetworkInfoViewState.Ready.Lan.Connected,
    onAction: (Action) -> Unit,
) {
    item {
        NetworkListItem(
            titleText = stringResource(StringsR.string.connection_type_content_header),
            contentText = stringResource(state.type.toTextStringResId()),
            iconDrawableRes = state.type.toDrawableResId(),
        )
    }

    state.interfaceName?.takeIf { it.isNotBlank() }?.let { interfaceName ->
        item {
            NetworkListItem(
                titleText = stringResource(StringsR.string.interface_name_content_header),
                contentText = interfaceName,
                iconDrawableRes = DrawablesR.drawable.ic_settings_ethernet,
            )
        }
    }

    val connectedToVpnContentTextRes = if (state.isConnectedToVpn) {
        StringsR.string.vpn_connection_active
    } else {
        StringsR.string.vpn_connection_inactive
    }

    val connectedToVpnIconRes = if (state.isConnectedToVpn) {
        DrawablesR.drawable.ic_vpn_lock
    } else {
        DrawablesR.drawable.ic_lock_open
    }

    item {
        NetworkListItem(
            titleText = stringResource(StringsR.string.connected_to_vpn_content_header),
            contentText = stringResource(id = connectedToVpnContentTextRes),
            iconDrawableRes = connectedToVpnIconRes,
        )
    }

    item {
        NetworkListItem(
            modifier = Modifier
                .clickable { onAction(Action.CopyLanIpAddress) },
            titleText = stringResource(StringsR.string.local_ip_content_header),
            contentText = state.ipAddress,
            iconDrawableRes = DrawablesR.drawable.ic_content_copy,
        )
    }
}

private fun LazyListScope.wanListItems(
    state: NetworkInfoViewState.Ready.Wan,
    dnsServers: List<String>,
    onAction: (Action) -> Unit,
) {
    when (state) {
        is NetworkInfoViewState.Ready.Wan.Connected -> {
            connectedWanListItems(
                state = state,
                dnsServers = dnsServers,
                onAction = onAction,
            )
        }

        is NetworkInfoViewState.Ready.Wan.CannotConnect
            -> {
            // TODO: Show can't connect content
        }
    }
}

private fun LazyListScope.connectedWanListItems(
    state: NetworkInfoViewState.Ready.Wan.Connected,
    dnsServers: List<String>,
    onAction: (Action) -> Unit,
) {
    item {
        NetworkListItem(
            modifier = Modifier
                .clickable { onAction(Action.CopyWanIpAddress) },
            titleText = stringResource(StringsR.string.external_ip_content_header),
            contentText = state.ipAddress,
            iconDrawableRes = DrawablesR.drawable.ic_content_copy,
        )
    }

    if (dnsServers.isNotEmpty()) {
        item {
            NetworkListItem(
                titleText = stringResource(StringsR.string.dns_servers_content_header),
                contentText = dnsServers.joinToString(", "),
                iconDrawableRes = DrawablesR.drawable.ic_dns,
            )
        }
    }

    state.locationText?.let { locationText ->
        item {
            NetworkListItem(
                modifier = Modifier
                    .clickable { onAction(Action.LaunchMapsAtLocation) },
                titleText = stringResource(StringsR.string.ip_geolocation_content_header),
                contentText = locationText,
                iconDrawableRes = DrawablesR.drawable.ic_my_location,
            )
        }
    }

    state.ispAsnText?.let { ispAsnText ->
        item {
            NetworkListItem(
                titleText = stringResource(StringsR.string.isp_asn_content_header),
                contentText = ispAsnText,
                iconDrawableRes = DrawablesR.drawable.ic_business,
            )
        }
    }
}