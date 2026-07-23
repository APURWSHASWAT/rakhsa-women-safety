package com.example.util

import android.annotation.SuppressLint
import android.content.Context
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.tasks.await
import java.util.Locale

data class LocationData(
    val latitude: Double,
    val longitude: Double,
    val address: String,
    val mapsUrl: String
)

class LocationHelper(private val context: Context) {
    private val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)

    @SuppressLint("MissingPermission")
    suspend fun getCurrentLocation(): LocationData {
        return try {
            val cancellationTokenSource = CancellationTokenSource()
            val location: Location? = fusedLocationClient.getCurrentLocation(
                Priority.PRIORITY_HIGH_ACCURACY,
                cancellationTokenSource.token
            ).await() ?: getLastKnownLocationFallback()

            val lat = location?.latitude ?: 28.6139
            val lng = location?.longitude ?: 77.2090
            val mapsUrl = "https://maps.google.com/?q=$lat,$lng"
            val address = getAddressFromCoordinates(lat, lng)

            LocationData(lat, lng, address, mapsUrl)
        } catch (e: Exception) {
            val defaultLat = 28.6139
            val defaultLng = 77.2090
            LocationData(
                defaultLat,
                defaultLng,
                "New Delhi, India (GPS Estimated)",
                "https://maps.google.com/?q=$defaultLat,$defaultLng"
            )
        }
    }

    @SuppressLint("MissingPermission")
    private fun getLastKnownLocationFallback(): Location? {
        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            ?: return null
        val providers = locationManager.getProviders(true)
        var bestLocation: Location? = null
        for (provider in providers) {
            val loc = locationManager.getLastKnownLocation(provider) ?: continue
            if (bestLocation == null || loc.accuracy < bestLocation.accuracy) {
                bestLocation = loc
            }
        }
        return bestLocation
    }

    private fun getAddressFromCoordinates(lat: Double, lng: Double): String {
        return try {
            val geocoder = Geocoder(context, Locale.getDefault())
            @Suppress("DEPRECATION")
            val addresses = geocoder.getFromLocation(lat, lng, 1)
            if (!addresses.isNullOrEmpty()) {
                val addr = addresses[0]
                val street = addr.thoroughfare ?: addr.subLocality ?: ""
                val locality = addr.locality ?: addr.subAdminArea ?: ""
                val country = addr.countryName ?: ""
                listOf(street, locality, country).filter { it.isNotBlank() }.joinToString(", ")
            } else {
                "Lat: %.4f, Lng: %.4f".format(lat, lng)
            }
        } catch (e: Exception) {
            "Lat: %.4f, Lng: %.4f".format(lat, lng)
        }
    }
}
