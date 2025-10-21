package com.example.login_app.ui.login

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

class TestUbicacionWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        Log.d("TestWorker", "Worker ejecutándose ✅")

        // Simula ubicación (solo para debug)
        val lat = 0.0
        val lng = 0.0
        Log.d("TestWorker", "Lat: $lat, Lng: $lng")

        return Result.success()
    }
}
