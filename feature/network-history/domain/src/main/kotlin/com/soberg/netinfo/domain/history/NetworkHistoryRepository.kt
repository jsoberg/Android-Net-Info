package com.soberg.netinfo.domain.history

import androidx.paging.PagingData
import com.soberg.netinfo.base.type.network.NetworkInterface
import com.soberg.netinfo.domain.wan.model.WanInfo
import kotlinx.coroutines.flow.Flow

interface NetworkHistoryRepository {
    /** Persists a snapshot unless it matches the latest stored record. */
    suspend fun record(lan: NetworkInterface?, wan: WanInfo?)

    fun pagedHistory(pageSize: Int = 20): Flow<PagingData<NetworkHistoryRecord>>
}
