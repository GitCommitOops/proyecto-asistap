package com.example.login_app.ui.login

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.util.Log
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.login_app.data.models.UbicacionRequest
import com.example.login_app.RetrofitInstance
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.tasks.await

class UbicacionWorker(
    private val context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        // 1. Verificar permiso de ubicación
        val hasPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (!hasPermission) {
            Log.e("UbicacionWorker", "No tiene permiso de ubicación")
            return Result.failure()  // o Result.retry() si quieres intentar después
        }

        // 2. Obtener ubicación
        val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)

        return try {
            val location = fusedLocationClient.getCurrentLocation(
                Priority.PRIORITY_HIGH_ACCURACY,
                null
            ).await()

            location?.let {
                enviarUbicacionAlBackend(it.latitude, it.longitude)
            }

            Result.success()
        } catch (e: Exception) {
            Log.e("UbicacionWorker", "Error obteniendo ubicación: ${e.message}")
            Result.retry()
        }
    }

    // 3. Enviar ubicación al backend con Retrofit
    private suspend fun enviarUbicacionAlBackend(lat: Double, lng: Double) {
        try {
            val token = obtenerToken()
            val userId = obtenerUserId()

            Log.d("UbicacionWorker", "Token actual: $token")
            Log.d("UbicacionWorker", "User ID actual: $userId")

            val request = UbicacionRequest(lat, lng, token, userId)
            Log.d("UbicacionWorker", "Enviando request: $request")

            val response = RetrofitInstance.api.enviarUbicacion(request)

            if (response.isSuccessful) {
                Log.d("UbicacionWorker", "Ubicación enviada correctamente")
            } else {
                Log.e("UbicacionWorker", "Error al enviar ubicación: ${response.code()} ${response.errorBody()?.string()}")
            }
        } catch (e: Exception) {
            Log.e("UbicacionWorker", "Error en la petición Retrofit: ${e.message}")
        }
    }

    // 4. Obtener token guardado (ejemplo SharedPreferences)
    private fun obtenerToken(): String {
        val sharedPref = applicationContext.getSharedPreferences("my_prefs", Context.MODE_PRIVATE)
        return sharedPref.getString("access_token", null) ?: ""
    }

    private fun obtenerUserId(): Int {
        val sharedPref = applicationContext.getSharedPreferences("my_prefs", Context.MODE_PRIVATE)
        return sharedPref.getInt("user_id", -1)
    }
}
