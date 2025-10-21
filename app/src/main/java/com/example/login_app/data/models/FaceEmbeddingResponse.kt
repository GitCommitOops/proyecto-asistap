package com.example.login_app.data.models

data class FaceEmbeddingResponse(
    val matched: Boolean,
    val username: String?,
    val similarity: Double?
)