package com.soberg.netinfo.networkhistory.data.room

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import com.soberg.netinfo.networkhistory.data.room.entity.NetworkGeoLocationEntity
import com.soberg.netinfo.networkhistory.data.room.entity.NetworkHistoryEntity
import com.soberg.netinfo.networkhistory.data.room.entity.NetworkInterfaceEntity
import com.soberg.netinfo.networkhistory.data.room.entity.NetworkIspEntity

@Dao
internal interface NetworkHistoryDao {
    @Insert
    suspend fun insert(entity: NetworkHistoryEntity): Long

    @Insert
    suspend fun insertGeo(entity: NetworkGeoLocationEntity): Long

    @Insert
    suspend fun insertIsp(entity: NetworkIspEntity): Long

    @Insert
    suspend fun insertInterface(entity: NetworkInterfaceEntity): Long

    @Query(
        """
        SELECT * FROM network_geo_location
        WHERE country_name = :countryName
          AND country_iso = :countryIso
          AND region_name = :regionName
          AND region_code = :regionCode
          AND zip_code = :zipCode
          AND city_name = :cityName
          AND latitude = :latitude
          AND longitude = :longitude
        LIMIT 1
        """
    )
    suspend fun findGeo(
        countryName: String,
        countryIso: String,
        regionName: String,
        regionCode: String,
        zipCode: String,
        cityName: String,
        latitude: Double,
        longitude: Double,
    ): NetworkGeoLocationEntity?

    @Query(
        """
        SELECT * FROM network_isp
        WHERE asn IS :asn
          AND organization IS :organization
        LIMIT 1
        """
    )
    suspend fun findIsp(
        asn: String?,
        organization: String?,
    ): NetworkIspEntity?

    @Query(
        """
        SELECT * FROM network_interface
        WHERE name = :name
        LIMIT 1
        """
    )
    suspend fun findInterface(name: String): NetworkInterfaceEntity?

    @Query(
        """
        SELECT * FROM network_history
        ORDER BY recorded_at_epoch_millis DESC, id DESC
        """
    )
    @Transaction
    fun pagingSource(): PagingSource<Int, NetworkHistoryWithGeo>

    @Query(
        """
        SELECT * FROM network_history
        ORDER BY recorded_at_epoch_millis DESC, id DESC
        LIMIT 1
        """
    )
    @Transaction
    suspend fun latest(): NetworkHistoryWithGeo?
}
