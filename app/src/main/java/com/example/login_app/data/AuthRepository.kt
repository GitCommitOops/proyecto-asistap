package com.example.login_app.data

import android.util.Log
import com.example.login_app.data.models.AuthLoginRequest
import com.example.login_app.data.models.AuthRegisterRequest
import com.example.login_app.data.models.AuthResponse
import com.example.login_app.data.models.ErrorResponse
import com.google.gson.Gson
import retrofit2.HttpException


// Esta clase maneja las operaciones relacionadas con la autenticación
class AuthRepository(
    private val api: AuthService, // Instancia del servicio de autenticación
    private val sessionManager: com.example.login_app.utils.SessionManager // Instancia del gestor de sesión
) {

    suspend fun login(username: String, password: String): Result<AuthResponse> {
        if (username.isEmpty() || password.isEmpty()) {
            return Result.failure(Exception("Username and password cannot be empty"))
        }

        return try {
            val response = api.login(AuthLoginRequest(username, password))

// Verifica si la respuesta fue exitosa
            if (response.isSuccessful) {
                val authResponse = response.body()
                Log.d("LoginResponse", "Response Body: $authResponse")
                if (authResponse?.access != null) {
                    sessionManager.saveAuthToken(authResponse.access)
                    sessionManager.saveUsername(username)
                    return Result.success(authResponse)
                } else {
                    return Result.failure(Exception("Error: No access token in response. Respuesta: $authResponse"))
                }
            } else {
                val errorBody = response.errorBody()?.string()
                return Result.failure(Exception("Error HTTP: ${response.code()} - $errorBody"))
            }
        } catch (e: HttpException) {
            val errorBody = e.response()?.errorBody()?.string()
            val errorResponse = try {
                Gson().fromJson(errorBody, ErrorResponse::class.java)
            } catch (e: Exception) {
                null
            }
            Result.failure(Exception(errorResponse?.error ?: "Error del servidor: ${e.code()}"))
        } catch (e: Exception) {
            Result.failure(Exception("Error de conexión: ${e.message}"))
        }
    }

    // Función para registrar un nuevo usuario
    suspend fun register(username: String, password: String, email: String): Result<AuthResponse> {
        return try {
            // Llama a la API para registrar al nuevo usuario
            val response = api.register(AuthRegisterRequest(username, password, email))
            Result.success(response)
        } catch (e: HttpException) {
            // En caso de error HTTP, intenta parsear el error
            val errorBody = e.response()?.errorBody()?.string()
            val errorResponse = try {
                Gson().fromJson(errorBody, ErrorResponse::class.java)
            } catch (e: Exception) {
                null
            }
            // Devuelve el error si no se puede parsear el cuerpo del error
            Result.failure(Exception(errorResponse?.error ?: "Error en el registro: ${e.message()}"))
        } catch (e: Exception) {
            // En caso de error inesperado
            Result.failure(Exception("Error inesperado: ${e.message}"))
        }
    }

    // Función para cerrar sesión
    fun logout() {
        sessionManager.clearSession() // Limpia la sesión almacenada
    }



    // Función para verificar si el usuario está logueado
    fun isLoggedIn(): Boolean = sessionManager.isLoggedIn()
}
