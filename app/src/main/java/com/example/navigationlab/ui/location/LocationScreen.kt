package com.example.navigationlab.ui.location

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.navigationlab.data.location.DeviceLocation
import com.example.navigationlab.ui.screen.ScreenScaffold
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val COARSE_PERMISSION = Manifest.permission.ACCESS_COARSE_LOCATION
private const val FINE_PERMISSION = Manifest.permission.ACCESS_FINE_LOCATION

@Composable
fun LocationScreen(
    viewModel: LocationViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var hasFine by remember(context) { mutableStateOf(context.hasPermission(FINE_PERMISSION)) }
    var hasCoarse by remember(context) { mutableStateOf(context.hasPermission(COARSE_PERMISSION)) }

    fun syncPermissionState() {
        hasFine = context.hasPermission(FINE_PERMISSION)
        hasCoarse = context.hasPermission(COARSE_PERMISSION)
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        syncPermissionState()
        if (result[COARSE_PERMISSION] == true || result[FINE_PERMISSION] == true) {
            viewModel.refreshLocation()
        } else {
            viewModel.onPermissionDenied()
        }
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        syncPermissionState()
    }

    fun requestLocationPermission() {
        permissionLauncher.launch(arrayOf(COARSE_PERMISSION, FINE_PERMISSION))
    }

    ScreenScaffold(title = "Lokasi") { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                "Jenis akses: " + when {
                    hasFine -> "Precise"
                    hasCoarse -> "Approximate"
                    else -> "Belum diizinkan"
                }
            )

            if (uiState != LocationUiState.PermissionDenied) {
                Button(
                    onClick = {
                        if (hasFine || hasCoarse) viewModel.refreshLocation()
                        else requestLocationPermission()
                    },
                    enabled = uiState != LocationUiState.Loading,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        if (uiState is LocationUiState.Success || uiState is LocationUiState.Error) {
                            "Perbarui Lokasi"
                        } else {
                            "Ambil Lokasi Saya"
                        }
                    )
                }
            }

            when (val state = uiState) {
                LocationUiState.Idle -> Text("Lokasi belum diminta")
                LocationUiState.Loading -> CircularProgressIndicator()
                LocationUiState.PermissionDenied -> {
                    Text("Izin lokasi ditolak. Berikan izin agar aplikasi dapat menampilkan koordinat.")
                    Button(
                        onClick = ::requestLocationPermission,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Minta Izin Lagi")
                    }
                }
                is LocationUiState.Success -> LocationResult(state.location)
                is LocationUiState.Error -> Text(state.message)
            }

            Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
                Text("Kembali")
            }
        }
    }
}

@Composable
private fun LocationResult(location: DeviceLocation) {
    val updatedAt = remember(location.updatedAtMillis) {
        SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(location.updatedAtMillis))
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Latitude: ${location.latitude}")
        Text("Longitude: ${location.longitude}")
        Text("Akurasi: ${location.accuracy?.let { "%.0f".format(it) } ?: "-"} meter")
        Text("Terakhir diperbarui: $updatedAt")
    }
}

private fun Context.hasPermission(permission: String): Boolean =
    ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED
