package com.soberg.netinfo.domain.history

import com.soberg.netinfo.base.type.network.NetworkInterface
import com.soberg.netinfo.base.type.network.NetworkInterfaceTestFixtures
import com.soberg.netinfo.domain.model.WanInfoTestFixtures
import com.soberg.netinfo.domain.wan.model.WanInfo
import kotlin.time.Instant

object NetworkHistoryRecordTestFixtures {
    fun get(
        id: Long = 0L,
        recordedAt: Instant = Instant.fromEpochMilliseconds(1_700_000_000_000L),
        lan: NetworkInterface? = NetworkInterfaceTestFixtures.get(),
        wan: WanInfo? = WanInfoTestFixtures.get(),
    ) = NetworkHistoryRecord(
        id = id,
        recordedAt = recordedAt,
        lan = lan,
        wan = wan,
    )
}
