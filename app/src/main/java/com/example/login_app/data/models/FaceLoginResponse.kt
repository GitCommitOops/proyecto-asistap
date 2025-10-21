package com.example.login_app.data.models

data class FaceLoginResponse(
    val status: String,
    val user: UserData?
)

data class UserData(
    val id: Int,
    val username: String
)