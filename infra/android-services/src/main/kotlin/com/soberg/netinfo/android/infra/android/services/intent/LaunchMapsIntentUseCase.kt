package com.soberg.netinfo.android.infra.android.services.intent

import android.content.Context
import android.content.Intent
import android.content.Intent.FLAG_ACTIVITY_NEW_TASK
import androidx.core.net.toUri
import com.soberg.netinfo.base.type.geodetic.Location
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class LaunchMapsIntentUseCase @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    operator fun invoke(location: Location) {
        val openMapUri = "geo:${location.latitude},${location.longitude}".toUri()
        val mapIntent = Intent(Intent.ACTION_VIEW, openMapUri).apply {
            flags = FLAG_ACTIVITY_NEW_TASK
        }
        context.startActivity(mapIntent)
    }
}