package com.soberg.netinfo.networkhistory.data.room

import androidx.paging.PagingSource
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEqualTo
import assertk.assertions.isNotNull
import assertk.assertions.isTrue
import com.soberg.netinfo.base.type.network.IpAddress
import com.soberg.netinfo.base.type.network.NetworkInterfaceTestFixtures
import com.soberg.netinfo.domain.history.NetworkHistoryRecordTestFixtures
import com.soberg.netinfo.domain.model.WanInfoTestFixtures
import com.soberg.netinfo.domain.wan.model.WanIspInfo
import com.soberg.netinfo.networkhistory.data.room.entity.toGeoEntity
import com.soberg.netinfo.networkhistory.data.room.entity.toInterfaceEntity
import com.soberg.netinfo.networkhistory.data.room.entity.toIspEntity
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
internal class RoomNetworkHistoryRepositoryTest {

    private val ioDispatcher = UnconfinedTestDispatcher()
    private lateinit var database: NetworkHistoryDatabase
    private lateinit var dao: NetworkHistoryDao
    private lateinit var repository: RoomNetworkHistoryRepository

    @Before
    fun setUp() {
        database = createTestDatabase()
        dao = database.networkHistoryDao()
        repository = RoomNetworkHistoryRepository(
            ioDispatcher = ioDispatcher,
            database = database,
        )
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `record identical snapshot twice stores one row`() = runTest(ioDispatcher) {
        val snapshot = NetworkHistoryRecordTestFixtures.get()

        repository.record(lan = snapshot.lan, wan = snapshot.wan)
        repository.record(lan = snapshot.lan, wan = snapshot.wan)

        assertThat(allEntries().size).isEqualTo(1)
    }

    @Test
    fun `record changed snapshot stores new row`() = runTest(ioDispatcher) {
        val snapshot = NetworkHistoryRecordTestFixtures.get()

        repository.record(lan = snapshot.lan, wan = snapshot.wan)
        repository.record(
            lan = snapshot.lan,
            wan = WanInfoTestFixtures.get(ip = IpAddress("10.0.0.1")),
        )

        assertThat(allEntries().size).isEqualTo(2)
    }

    @Test
    fun `record assigns timestamp at insert time`() = runTest(ioDispatcher) {
        val snapshot = NetworkHistoryRecordTestFixtures.get()
        val before = System.currentTimeMillis()

        repository.record(lan = snapshot.lan, wan = snapshot.wan)

        val after = System.currentTimeMillis()
        val stored = allEntries().single()
        assertThat(stored.entity.recordedAtEpochMillis in before..after).isTrue()
    }

    @Test
    fun `record consecutive loss entries stores one row`() = runTest(ioDispatcher) {
        repository.record(lan = null, wan = null)
        repository.record(lan = null, wan = null)

        assertThat(allEntries().size).isEqualTo(1)
    }

    @Test
    fun `record loss then connected then loss stores three rows`() = runTest(ioDispatcher) {
        val snapshot = NetworkHistoryRecordTestFixtures.get()

        repository.record(lan = null, wan = null)
        repository.record(lan = snapshot.lan, wan = snapshot.wan)
        repository.record(lan = null, wan = null)

        assertThat(allEntries().size).isEqualTo(3)
    }

    @Test
    fun `record persists interface info in separate table`() = runTest(ioDispatcher) {
        val snapshot = NetworkHistoryRecordTestFixtures.get(
            lan = NetworkInterfaceTestFixtures.get(name = "wlan0"),
        )

        repository.record(lan = snapshot.lan, wan = snapshot.wan)

        val stored = allEntries().single()
        assertThat(stored.networkInterface).isNotNull()
        assertThat(stored.entity.interfaceId).isEqualTo(stored.networkInterface?.id)
        assertThat(stored.networkInterface?.copy(id = 0L)).isEqualTo(snapshot.toInterfaceEntity())
    }

    @Test
    fun `record reuses interface row for identical interface name`() = runTest(ioDispatcher) {
        val snapshot = NetworkHistoryRecordTestFixtures.get(
            lan = NetworkInterfaceTestFixtures.get(name = "wlan0"),
        )

        repository.record(lan = snapshot.lan, wan = snapshot.wan)
        repository.record(
            lan = snapshot.lan,
            wan = WanInfoTestFixtures.get(ip = IpAddress("10.0.0.1")),
        )

        val entries = allEntries()
        assertThat(entries.size).isEqualTo(2)
        assertThat(entries.map { it.entity.interfaceId }.distinct().size).isEqualTo(1)
    }

    @Test
    fun `record persists geo info in separate table`() = runTest(ioDispatcher) {
        val snapshot = NetworkHistoryRecordTestFixtures.get()

        repository.record(lan = snapshot.lan, wan = snapshot.wan)

        val stored = allEntries().single()
        assertThat(stored.geo).isNotNull()
        assertThat(stored.entity.geoId).isEqualTo(stored.geo?.id)
        assertThat(stored.geo?.copy(id = 0L)).isEqualTo(snapshot.toGeoEntity())
    }

    @Test
    fun `record reuses geo row for identical geo info`() = runTest(ioDispatcher) {
        val snapshot = NetworkHistoryRecordTestFixtures.get()

        repository.record(lan = snapshot.lan, wan = snapshot.wan)
        repository.record(
            lan = snapshot.lan,
            wan = WanInfoTestFixtures.get(ip = IpAddress("10.0.0.1")),
        )

        val entries = allEntries()
        assertThat(entries.size).isEqualTo(2)
        val geoId = entries.first().geo!!.id
        assertThat(entries.map { it.geo!!.id }).containsExactly(geoId, geoId)
    }

    @Test
    fun `record persists isp info in separate table`() = runTest(ioDispatcher) {
        val snapshot = NetworkHistoryRecordTestFixtures.get(
            wan = WanInfoTestFixtures.get(
                ispInfo = WanIspInfo(asn = "AS3737", organization = "PenTeleData Inc."),
            ),
        )

        repository.record(lan = snapshot.lan, wan = snapshot.wan)

        val stored = allEntries().single()
        assertThat(stored.isp).isNotNull()
        assertThat(stored.entity.ispId).isEqualTo(stored.isp?.id)
        assertThat(stored.isp?.copy(id = 0L)).isEqualTo(snapshot.toIspEntity())
    }

    @Test
    fun `record reuses isp row for identical isp info`() = runTest(ioDispatcher) {
        val ispInfo = WanIspInfo(asn = "AS3737", organization = "PenTeleData Inc.")
        val snapshot = NetworkHistoryRecordTestFixtures.get(
            wan = WanInfoTestFixtures.get(ispInfo = ispInfo),
        )

        repository.record(lan = snapshot.lan, wan = snapshot.wan)
        repository.record(
            lan = snapshot.lan,
            wan = WanInfoTestFixtures.get(ip = IpAddress("10.0.0.1"), ispInfo = ispInfo),
        )

        val entries = allEntries()
        assertThat(entries.size).isEqualTo(2)
        assertThat(entries.all { it.entity.ispId != null }).isTrue()
        assertThat(entries.map { it.entity.ispId }.distinct().size).isEqualTo(1)
    }

    @Test
    fun `record reuses isp row when asn is null`() = runTest(ioDispatcher) {
        val ispInfo = WanIspInfo(asn = null, organization = "PenTeleData Inc.")
        val snapshot = NetworkHistoryRecordTestFixtures.get(
            wan = WanInfoTestFixtures.get(ispInfo = ispInfo),
        )

        repository.record(lan = snapshot.lan, wan = snapshot.wan)
        repository.record(
            lan = snapshot.lan,
            wan = WanInfoTestFixtures.get(ip = IpAddress("10.0.0.1"), ispInfo = ispInfo),
        )

        val entries = allEntries()
        assertThat(entries.size).isEqualTo(2)
        assertThat(entries.map { it.entity.ispId }.distinct().size).isEqualTo(1)
    }

    private suspend fun allEntries(): List<NetworkHistoryWithGeo> {
        val page = dao.pagingSource().load(
            PagingSource.LoadParams.Refresh(
                key = null,
                loadSize = 100,
                placeholdersEnabled = false,
            )
        ) as PagingSource.LoadResult.Page
        return page.data
    }
}
