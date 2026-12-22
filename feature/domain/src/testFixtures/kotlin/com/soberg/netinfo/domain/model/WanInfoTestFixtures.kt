package com.soberg.netinfo.domain.model

import com.soberg.netinfo.base.type.geodetic.GeodeticInformation
import com.soberg.netinfo.base.type.geodetic.GeodeticInformationTestFixtures
import com.soberg.netinfo.base.type.network.IpAddress
import com.soberg.netinfo.domain.wan.model.WanInfo
import com.soberg.netinfo.domain.wan.model.WanIspInfo

object WanInfoTestFixtures {

    fun get(
        ip: IpAddress = IpAddress("192.168.1.1"),
        ispGeoInfo: GeodeticInformation? = GeodeticInformationTestFixtures.get(),
        ispInfo: WanIspInfo? = null,
    ) = WanInfo(
        ip = ip,
        ispGeoInfo = ispGeoInfo,
        ispInfo = ispInfo,
    )
}