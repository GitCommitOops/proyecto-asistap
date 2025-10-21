package com.example.login_app.data.models

data class FaceApiResponse(
    val success: Boolean,
    val message: String?,
    // Otros campos que devuelva tu API
    val id: Int? = null
)