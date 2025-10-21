package com.example.login_app.ui.location

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.LocationManager
import android.os.Looper
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.navigation.compose.rememberNavController
import com.example.login_app.RetrofitInstance
import com.example.login_app.data.models.AttendanceRequest
import com.example.login_app.ui.home.HomeScreen
import com.google.android.gms.location.*
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.PolyUtil
import com.google.maps.android.compose.*
import kotlinx.coroutines.launch

@Composable
fun LocationCatchScreen(
    context: Context,
    tipo: String,
    onLocationVerified: (Boolean) -> Unit
) {
    // Estado de la ubicación del usuario
    var userLocation by remember { mutableStateOf<LatLng?>(null) }

    // Estado del diálogo
    var showDialog by remember { mutableStateOf(false) }
    var dialogMessage by remember { mutableStateOf("") }

    // Permiso de ubicación
    val hasLocationPermission = remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    // Polígono de referencia (ejemplo: Fibertel)
    val FibertelPolygon = listOf(
        LatLng(-16.345429, -71.545713),
        LatLng(-16.345480, -71.545651),
        LatLng(-16.345537, -71.545700),
        LatLng(-16.345490, -71.545762)
    )

    // Cliente de ubicación
    val fusedLocationClient by rememberUpdatedState(
        LocationServices.getFusedLocationProviderClient(context)
    )

    // Configuración de la solicitud de ubicación
    val locationRequest = remember {
        LocationRequest.Builder(
            Priority.PRIORITY_HIGH_ACCURACY,
            5000L // 5 segundos
        )
            .setMinUpdateIntervalMillis(3000L) // 3 segundos
            .build()
    }

    // Callback de ubicación
    val locationCallback = remember {
        object : LocationCallback() {
            override fun onLocationResult(locationResult: LocationResult) {
                locationResult.lastLocation?.let {
                    userLocation = LatLng(it.latitude, it.longitude)
                }
            }
        }
    }

    // Lanzador de permisos
    val locationPermissionLauncher =
        rememberLauncherForActivityResult(contract = ActivityResultContracts.RequestPermission()) { isGranted ->
            hasLocationPermission.value = isGranted
            if (isGranted) {
                checkAndRequestLocationUpdates(context, fusedLocationClient, locationRequest, locationCallback)
            }
        }

    // Solicitar permisos al iniciar
    LaunchedEffect(hasLocationPermission.value) {
        if (!hasLocationPermission.value) {
            locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        } else {
            checkAndRequestLocationUpdates(context, fusedLocationClient, locationRequest, locationCallback)
        }
    }

    // Limpiar actualizaciones al salir
    DisposableEffect(Unit) {
        onDispose {
            fusedLocationClient.removeLocationUpdates(locationCallback)
        }
    }

    // Posición inicial (Arequipa si no hay ubicación)
    val ArequipaLocation = LatLng(-16.4040102, -71.559611)
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(userLocation ?: ArequipaLocation, 18f)
    }

    // Intento inicial de obtener la última ubicación
    LaunchedEffect(Unit) {
        fusedLocationClient.lastLocation.addOnSuccessListener { location ->
            location?.let {
                userLocation = LatLng(it.latitude, it.longitude)
            } ?: run {
                checkAndRequestLocationUpdates(context, fusedLocationClient, locationRequest, locationCallback)
            }
        }
    }

    // UI
    Box(modifier = Modifier.fillMaxSize()) {
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState,
            properties = remember {
                MapProperties(
                    isMyLocationEnabled = hasLocationPermission.value,
                    mapType = MapType.NORMAL
                )
            }
        ) {
            Polygon(
                points = FibertelPolygon,
                strokeColor = Color.Red,
                fillColor = Color.Blue.copy(alpha = 0.3f),
                strokeWidth = 5f
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.Bottom,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Button(
                onClick = {
                    userLocation?.let { location ->
                        val isInside = PolyUtil.containsLocation(
                            location.latitude,
                            location.longitude,
                            FibertelPolygon,
                            true
                        )
                        if (isInside) {
                            dialogMessage = "Ubicación verificada"
                            onLocationVerified(true)
                        } else {
                            dialogMessage = "Asegúrate de estar dentro del área de trabajo"
                            showDialog = true
                        }
                    }
                }
            ) {
                Text("Verificar Ubicación")
            }
        }
    }
}

// --- Funciones auxiliares ---

private fun checkAndRequestLocationUpdates(
    context: Context,
    fusedLocationClient: FusedLocationProviderClient,
    locationRequest: LocationRequest,
    locationCallback: LocationCallback
) {
    val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    val isGpsEnabled = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)

    if (isGpsEnabled) {
        if (ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            fusedLocationClient.requestLocationUpdates(locationRequest, locationCallback, Looper.getMainLooper())
        }
    } else {
        context.startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))
    }
}

private fun computeDistanceBetween(point1: LatLng, point2: LatLng): Double {
    val R = 6371000 // Radio de la Tierra en metros
    val lat1 = Math.toRadians(point1.latitude)
    val lat2 = Math.toRadians(point2.latitude)
    val dLat = Math.toRadians(point2.latitude - point1.latitude)
    val dLng = Math.toRadians(point2.longitude - point1.longitude)
    val a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
            Math.cos(lat1) * Math.cos(lat2) *
            Math.sin(dLng / 2) * Math.sin(dLng / 2)
    val c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))
    return R * c
}

fun getUserId(context: Context): Int? {
    val sharedPreferences = context.getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
    return if (sharedPreferences.contains("user_id")) {
        sharedPreferences.getInt("user_id", -1)
    } else {
        null
    }
}


