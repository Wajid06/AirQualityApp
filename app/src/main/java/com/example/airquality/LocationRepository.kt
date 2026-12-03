package com.example.airquality

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class LocationPermissionException : Exception("Location permission not granted")
class LocationUnavailableException : Exception("Location not available")

fun hasLocationPermission(context: Context): Boolean =
    ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED

class LocationRepository(context: Context) {
    private val appContext = context.applicationContext
    private val client = LocationServices.getFusedLocationProviderClient(appContext)

    @SuppressLint("MissingPermission") // permission is checked just below
    suspend fun getCurrentLocation(): Location {
        if (!hasLocationPermission(appContext)) throw LocationPermissionException()

        val tokenSource = CancellationTokenSource()
        return suspendCancellableCoroutine { continuation ->
            continuation.invokeOnCancellation { tokenSource.cancel() }
            client.getCurrentLocation(
                Priority.PRIORITY_HIGH_ACCURACY,
                tokenSource.token
            )
                .addOnSuccessListener { location ->
                    if (location != null) {
                        continuation.resume(location)
                    } else {
                        // Fall back to the last known position
                        client.lastLocation
                            .addOnSuccessListener { last ->
                                if (last != null) {
                                    continuation.resume(last)
                                } else {
                                    continuation.resumeWithException(LocationUnavailableException())
                                }
                            }
                            .addOnFailureListener { continuation.resumeWithException(it) }
                    }
                }
        }
    }
}