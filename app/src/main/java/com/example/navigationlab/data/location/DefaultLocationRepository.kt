package com.example.navigationlab.data.location

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.Priority
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await

class DefaultLocationRepository(
    private val context: Context,
    private val client: FusedLocationProviderClient
) : LocationRepository {

    override suspend fun getCurrentLocation(): Result<DeviceLocation> {
        val fineGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarseGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (!fineGranted && !coarseGranted) {
            return Result.failure(IllegalStateException("Izin lokasi belum diberikan"))
        }

        return try {
            val priority = if (fineGranted) {
                Priority.PRIORITY_HIGH_ACCURACY
            } else {
                Priority.PRIORITY_BALANCED_POWER_ACCURACY
            }
            val location = client.getCurrentLocation(priority, null).await()
                ?: error("Lokasi belum tersedia. Pastikan Location aktif lalu coba lagi.")

            Result.success(
                DeviceLocation(
                    latitude = location.latitude,
                    longitude = location.longitude,
                    accuracy = location.accuracy,
                    updatedAtMillis = System.currentTimeMillis()
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: SecurityException) {
            Result.failure(IllegalStateException("Izin lokasi tidak tersedia. Minta izin lalu coba lagi.", e))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
