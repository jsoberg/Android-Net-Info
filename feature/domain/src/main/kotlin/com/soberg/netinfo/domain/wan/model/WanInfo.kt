package com.soberg.netinfo.domain.wan.model

import com.soberg.netinfo.base.type.geodetic.GeodeticInformation
import com.soberg.netinfo.base.type.network.IpAddress

data class WanInfo(
    /** Required: WAN IPV4 Address for this device. */
    val ip: IpAddress,
    /** Optional: [GeodeticInformation] pertaining to the ISP supplying this WAN information. */
    val ispGeoInfo: GeodeticInformation?,
    /** Optional: ISP organization and ASN for this WAN address. */
    val ispInfo: WanIspInfo? = null,
)

/**
 * Optional Internet Service Provider identification for a WAN address.
 * Both fields are nullable: a provider may return one, both, or neither.
 */
data class WanIspInfo(
    /** Autonomous System Number (ASN), e.g. "AS1234". */
    val asn: String?,
    /** Organization that owns the autonomous system, e.g. "Provider Inc.". */
    val organization: String?,
)
