package com.soberg.netinfo.domain.history

import com.soberg.netinfo.base.type.network.NetworkInterface
import com.soberg.netinfo.domain.wan.model.WanInfo
import kotlin.time.Instant

data class NetworkHistoryRecord(
    val id: Long,
    val recordedAt: Instant,
    val lan: NetworkInterface?,
    val wan: WanInfo?,
)
