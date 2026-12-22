package com.toyota.tlinkdashboard.util

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.Looper
import com.google.android.gms.common.ConnectionResult
import com.google.android.gms.common.GoogleApiAvailability
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.toyota.tlinkdashboard.data.model.SpeedState
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlin.math.roundToInt

/**
 * Monitor kecepatan GPS dalam km/jam menggunakan FusedLocationProviderClient,
 * dengan fallback otomatis ke Android LocationManager bila Google Play Services tidak tersedia.
 */
class SpeedMonitor(private val context: Context) {

    @SuppressLint("MissingPermission")
    fun observeSpeed(): Flow<SpeedState> = callbackFlow {
        if (!PermissionHelper.hasLocationPermission(context)) {
            trySend(SpeedState(hasPermission = false, isGpsActive = false))
            awaitClose {}
            return@callbackFlow
        }

        trySend(SpeedState(hasPermission = true, isGpsActive = false))

        fun emitLocation(location: Location) {
            val speedMs = if (location.hasSpeed()) location.speed else 0f
            val kmh = (speedMs * 3.6f).roundToInt().coerceAtLeast(0)
            // Filter noise kecepatan sangat kecil saat berhenti (< 2 km/jam)
            val displaySpeed = if (kmh < 2) 0 else kmh
            trySend(
                SpeedState(
                    speedKmh = displaySpeed,
                    hasPermission = true,
                    isGpsActive = true,
                    accuracyMeters = location.accuracy,
                    latitude = location.latitude,
                    longitude = location.longitude
                )
            )
        }

        val playServicesAvailable = runCatching {
            GoogleApiAvailability.getInstance().isGooglePlayServicesAvailable(context) == ConnectionResult.SUCCESS
        }.getOrDefault(false)

        if (playServicesAvailable) {
            val fusedClient = LocationServices.getFusedLocationProviderClient(context)
            val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 1000L)
                .setMinUpdateIntervalMillis(500L)
                .setWaitForAccurateLocation(false)
                .build()

            val callback = object : LocationCallback() {
                override fun onLocationResult(result: LocationResult) {
                    result.lastLocation?.let(::emitLocation)
                }
            }

            runCatching {
                fusedClient.requestLocationUpdates(request, callback, Looper.getMainLooper())
            }

            awaitClose {
                runCatching { fusedClient.removeLocationUpdates(callback) }
            }
        } else {
            val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            val listener = object : LocationListener {
                override fun onLocationChanged(location: Location) {
                    emitLocation(location)
                }

                @Deprecated("Deprecated in Java")
                override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
                override fun onProviderEnabled(provider: String) {}
                override fun onProviderDisabled(provider: String) {
                    trySend(SpeedState(hasPermission = true, isGpsActive = false))
                }
            }

            runCatching {
                if (lm?.isProviderEnabled(LocationManager.GPS_PROVIDER) == true) {
                    lm.requestLocationUpdates(
                        LocationManager.GPS_PROVIDER,
                        1000L,
                        0f,
                        listener,
                        Looper.getMainLooper()
                    )
                } else if (lm?.isProviderEnabled(LocationManager.NETWORK_PROVIDER) == true) {
                    lm.requestLocationUpdates(
                        LocationManager.NETWORK_PROVIDER,
                        1500L,
                        0f,
                        listener,
                        Looper.getMainLooper()
                    )
                }
            }

            awaitClose {
                runCatching { lm?.removeUpdates(listener) }
            }
        }
    }
}
