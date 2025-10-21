package com.example.login_app.data.models

data class UbicacionRequest(
    val lat: Double,
    val lng: Double,
    val token: String,
    val user_id: Int
)