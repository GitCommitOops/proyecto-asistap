package com.example.login_app.data.models

data class FaceEmbeddingLoginResponse(
    val success: Boolean,
    val user: Usuario?,
    val similarity: Float,
    val matched: Boolean,
    val username: String?
)
