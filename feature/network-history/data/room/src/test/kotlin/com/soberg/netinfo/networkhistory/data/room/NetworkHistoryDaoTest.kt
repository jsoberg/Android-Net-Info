package com.soberg.netinfo.networkhistory.data.room

import androidx.paging.PagingSource
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEqualTo
import com.soberg.netinfo.base.type.network.NetworkInterface
import com.soberg.netinfo.base.type.network.NetworkInterfaceTestFixtures
import com.soberg.netinfo.domain.history.NetworkHistoryRecordTestFixtures
import com.soberg.netinfo.networkhistory.data.room.entity.toEntity
import com.soberg.netinfo.networkhistory.data.room.entity.toGeoEntity
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.time.Instant

@RunWith(RobolectricTestRunner::class)
internal class NetworkHistoryDaoTest {

    private lateinit var database: NetworkHistoryDatabase
    private lateinit var dao: NetworkHistoryDao

    @Before
    fun setUp() {
        database = createTestDatabase()
        dao = database.networkHistoryDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `latest returns most recently recorded entry`() = runTest {
        val older = NetworkHistoryRecordTestFixtures.get(recordedAt = Instant.fromEpochMilliseconds(1_000L)).toEntity()
        val newer = NetworkHistoryRecordTestFixtures.get(recordedAt = Instant.fromEpochMilliseconds(2_000L)).toEntity()
        dao.insert(older)
        val newerId = dao.insert(newer)

        assertThat(dao.latest()?.entity).isEqualTo(newer.copy(id = newerId))
    }

    @Test
    fun `latest joins geo row`() = runTest {
        val record = NetworkHistoryRecordTestFixtures.get(
            recordedAt = Instant.fromEpochMilliseconds(2_000L),
        )
        val geo = requireNotNull(record.toGeoEntity())
        val geoId = dao.insertGeo(geo)
        val id = dao.insert(record.toEntity(geoId = geoId))

        val latest = requireNotNull(dao.latest())
        assertThat(latest.entity.id).isEqualTo(id)
        assertThat(latest.entity.geoId).isEqualTo(geoId)
        assertThat(latest.geo).isEqualTo(geo.copy(id = geoId))
    }

    @Test
    fun `paging source returns entries newest first`() = runTest {
        val firstId = dao.insert(
            NetworkHistoryRecordTestFixtures.get(recordedAt = Instant.fromEpochMilliseconds(1_000L)).toEntity()
        )
        val secondId = dao.insert(
            NetworkHistoryRecordTestFixtures.get(recordedAt = Instant.fromEpochMilliseconds(3_000L)).toEntity()
        )
        val thirdId = dao.insert(
            NetworkHistoryRecordTestFixtures.get(recordedAt = Instant.fromEpochMilliseconds(2_000L)).toEntity()
        )

        val page = dao.pagingSource().load(
            PagingSource.LoadParams.Refresh(
                key = null,
                loadSize = 10,
                placeholdersEnabled = false,
            )
        ) as PagingSource.LoadResult.Page

        assertThat(page.data.map { it.entity.id }).containsExactly(secondId, thirdId, firstId)
    }

    @Test
    fun `connection type round trips for every value`() = runTest {
        val types = NetworkInterface.Type.entries + null
        types.forEachIndexed { index, type ->
            val record = NetworkHistoryRecordTestFixtures.get(
                recordedAt = Instant.fromEpochMilliseconds(index.toLong()),
                lan = type?.let { NetworkInterfaceTestFixtures.get(type = it) },
            )
            dao.insert(record.toEntity())

            assertThat(dao.latest()?.entity?.type).isEqualTo(type)
        }
    }
}
