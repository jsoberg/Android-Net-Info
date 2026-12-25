package com.soberg.netinfo.networkhistory.data.room.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "network_geo_location",
    indices = [
        Index(
            value = [
                "country_name",
                "country_iso",
                "region_name",
                "region_code",
                "zip_code",
                "city_name",
                "latitude",
                "longitude",
            ],
            unique = true,
        ),
    ],
)
internal data class NetworkGeoLocationEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Long = 0L,
    @ColumnInfo(name = "country_name")
    val countryName: String,
    @ColumnInfo(name = "country_iso")
    val countryIso: String,
    @ColumnInfo(name = "region_name")
    val regionName: String,
    @ColumnInfo(name = "region_code")
    val regionCode: String,
    @ColumnInfo(name = "zip_code")
    val zipCode: String,
    @ColumnInfo(name = "city_name")
    val cityName: String,
    @ColumnInfo(name = "latitude")
    val latitude: Double,
    @ColumnInfo(name = "longitude")
    val longitude: Double,
)