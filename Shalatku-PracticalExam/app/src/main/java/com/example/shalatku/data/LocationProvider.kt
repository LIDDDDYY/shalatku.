
/**
 * @author      masjohncook
 * @version     1.0.0
 * @copyright   (C) Copyright 2026
 * @license     None
 * @maintainer  masjohncook
 * @status      Exam starter -- see EXAM.md, Task 4 (Location access)
 */
package com.example.shalatku.data

import android.annotation.SuppressLint
import android.content.Context
import android.location.Geocoder
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import java.util.Locale
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

// Seam for testability: ShalatkuViewModel depends on this interface, not the concrete
// Play-Services-backed class, so unit tests can substitute a plain in-memory fake.
/**
 * Abstraction over "get the device's last known location" so callers don't
 * depend on a concrete Play Services implementation.
 */
interface LocationSource {
    /**
     * Returns the device's last known location.
     *
     * @return a (latitude, longitude) pair, or null if unavailable/denied.
     */
    suspend fun getLastLocation(): Pair<Double, Double>?

    /**
     * Reverse-geocodes [lat] and [lon] into a human-readable city/region name
     * (e.g. "Yogyakarta, Indonesia"). Returns a fallback string on failure.
     */
    suspend fun getLocationName(lat: Double, lon: Double): String
}

// Device location for the real prayer schedule / Qibla direction. Requires
// ACCESS_COARSE_LOCATION to already be granted by the caller before use.
/**
 * Play-Services-backed [LocationSource] used to power the real prayer
 * schedule and Qibla direction features.
 *
 * EXAM TASK 4 (Location access): both functions below are stubs that always
 * return the fallback location/name, so the app currently never uses the
 * device's real GPS position. Implement them for real credit. You will need:
 *   - LocationServices.getFusedLocationProviderClient(context)
 *   - client.getCurrentLocation(request, cancellationToken) or client.lastLocation
 *     (both return a Play Services Task -- wrap it in suspendCancellableCoroutine,
 *     or add the kotlinx-coroutines-play-services dependency and use .await())
 *   - android.location.Geocoder for getLocationName()
 * The ACCESS_COARSE_LOCATION permission request is already wired up in
 * MainActivity.kt -- you only need to implement the actual fetch here.
 *
 * @param context application/activity context used to obtain the fused
 * location provider client.
 */
class LocationProvider(private val context: Context) : LocationSource {

    @SuppressLint("MissingPermission")
    /**
     * TODO(Exam Task 4): implement a real location fetch.
     * Currently always returns [FALLBACK_LOCATION] -- the app only ever shows
     * Yogyakarta's schedule, never the device's actual location.
     *
     * @return a (latitude, longitude) pair, or null on failure/no fix.
     */
    override suspend fun getLastLocation(): Pair<Double, Double>? {
        // TODO(Exam Task 4): replace this stub with a real fused-location-provider
        // fetch (see the class doc comment above for the APIs you'll need).
        return try {
            suspendCancellableCoroutine { continuation ->
                val client = LocationServices.getFusedLocationProviderClient(context)
                val cancellationTokenSource = CancellationTokenSource()

                continuation.invokeOnCancellation {
                    cancellationTokenSource.cancel()
                }

                client.getCurrentLocation(
                    Priority.PRIORITY_BALANCED_POWER_ACCURACY,
                    cancellationTokenSource.token
                )
                    .addOnSuccessListener { location ->
                        if (continuation.isActive) {
                            continuation.resume(
                                location?.let {
                                    it.latitude to it.longitude
                                }
                            )
                        }
                    }
                    .addOnFailureListener {
                        if (continuation.isActive) {
                            continuation.resume(null)
                        }
                    }
            }
        } catch (e: Exception) {
            null
        }
    }

    /**
     * TODO(Exam Task 4): implement reverse geocoding.
     * Currently always returns a formatted lat/lon string instead of a real
     * place name, no matter what coordinates are passed in.
     */
    override suspend fun getLocationName(lat: Double, lon: Double): String {
        // TODO(Exam Task 4): replace this stub with a real android.location.Geocoder
        // lookup (see the class doc comment above).
        return try {
            if (!Geocoder.isPresent()) {
                return String.format(Locale.US, "%.3f, %.3f", lat, lon)
            }

            val geocoder = Geocoder(context, Locale.getDefault())
            val addresses = geocoder.getFromLocation(lat, lon, 1)

            val address = addresses?.firstOrNull()

            if (address != null) {
                val city = address.locality
                    ?: address.subAdminArea
                    ?: address.adminArea

                val country = address.countryName

                when {
                    city != null && country != null -> "$city, $country"
                    city != null -> city
                    country != null -> country
                    else -> String.format(Locale.US, "%.3f, %.3f", lat, lon)
                }
            } else {
                String.format(Locale.US, "%.3f, %.3f", lat, lon)
            }
        } catch (e: Exception) {
            String.format(Locale.US, "%.3f, %.3f", lat, lon)
        }
    }

    companion object {
        // Fallback used when location permission isn't granted or the fetch fails:
        // Yogyakarta, so the schedule/Qibla features still work out of the box.
        val FALLBACK_LOCATION = -7.7956 to 110.3695
    }
}
