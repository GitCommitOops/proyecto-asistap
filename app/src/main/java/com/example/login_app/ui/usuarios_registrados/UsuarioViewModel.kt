package com.example.login_app.ui.usuarios_registrados

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.login_app.data.AuthService
import com.example.login_app.data.models.Usuario
import kotlinx.coroutines.launch
import com.example.login_app.data.models.AuthResponse

class UsuarioViewModel(private val apiService: AuthService) : ViewModel() {

    fun registrarUsuario(usuario: Usuario, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            try {
                val response = apiService.registrarUsuario(usuario) // Esto devuelve Response<AuthResponse>
                if (response.isSuccessful) {
                    val authResponse = response.body()
                    if (authResponse?.access != null) {
                        onResult(true, "Usuario registrado con éxito")
                    } else {
                        onResult(false, authResponse?.error ?: "Error desconocido al registrar usuario")
                    }
                } else {
                    onResult(false, "Error: ${response.code()} - ${response.message()}")
                }
            } catch (e: Exception) {
                Log.e("RegistroUsuario", "Error: ${e.message}")
                onResult(false, "Error al registrar usuario")
            }
        }
    }
}
