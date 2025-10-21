package com.example.login_app.ui.register

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.login_app.RetrofitInstance
import com.example.login_app.data.AuthRepository
import com.example.login_app.utils.SessionManager
//Importación para vista en Kotlin
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.VisualTransformation
import com.example.login_app.R

@Composable
fun RegisterScreen(
    navController: NavHostController, // Para la navegación entre pantallas
    sessionManager: SessionManager // Para manejar la sesión del usuario
) {
    val context = LocalContext.current // Obtiene el contexto de la aplicación
    // ViewModel que gestiona la lógica de negocio y la comunicación con el repositorio
    val viewModel: RegisterViewModel = viewModel(
        factory = RegisterViewModelFactory(
            AuthRepository(RetrofitInstance.api, sessionManager)
        )
    )

    // Variables para los campos de entrada del formulario
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var isPasswordVisible by remember { mutableStateOf(false) }
    var passwordConfirm by remember { mutableStateOf("") }


    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.primary)
    ) {


        // Se crea una tarjeta con padding y algunos efectos visuales
        Card(
            modifier = Modifier
                .padding(16.dp) // Se agrega padding alrededor de la tarjeta
                .fillMaxWidth() // La tarjeta ocupa todo el ancho de la pantalla
                .align(Alignment.Center), // Se alinea en el centro de la pantalla
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f) // Color de fondo de la tarjeta
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp) // Elevación para darle un efecto de sombra
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp) // Padding alrededor de los elementos dentro de la tarjeta
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally, // Alineación horizontal centrada
                verticalArrangement = Arrangement.spacedBy(16.dp) // Espaciado entre los elementos
            ) {
                // Título de la pantalla
                Text(
                    text = "Registra una cuenta",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary // Color del texto
                )

                // Campo de texto para el nombre de usuario
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it }, // Al cambiar el valor del campo, se actualiza la variable
                    label = { Text("Nombre de Usuario") },
                    modifier = Modifier.fillMaxWidth(), // Campo de texto ocupa todo el ancho
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Gray,  // Color del borde cuando está enfocado
                        unfocusedBorderColor = Color.Gray,  // Borde gris cuando no está enfocado
                        focusedLabelColor = Color.Gray,  // Color de la etiqueta cuando está enfocada
                        unfocusedLabelColor = Color.Gray  // Color de la etiqueta cuando no está enfocada
                    )
                )

                // Campo de texto para el email
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Gray,  // Color del borde cuando está enfocado
                        unfocusedBorderColor = Color.Gray,  // Borde gris cuando no está enfocado
                        focusedLabelColor = Color.Gray,  // Color de la etiqueta cuando está enfocada
                        unfocusedLabelColor = Color.Gray  // Color de la etiqueta cuando no está enfocada
                    )
                )

                // Campo de texto para la contraseña (con visualización oculta)
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Contraseña") },
                    visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(), // Cambia según la visibilidad
                    modifier = Modifier.fillMaxWidth(),
                    trailingIcon = {
                        IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                            Icon(
                                imageVector = if (isPasswordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                                contentDescription = if (isPasswordVisible) "Ocultar Contraseña" else "Mostrar Contraseña",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Gray,
                        unfocusedBorderColor = Color.Gray,
                        focusedLabelColor = Color.Gray,
                        unfocusedLabelColor = Color.Gray
                    )
                )

                // Campo de texto para confirmar contraseña
                OutlinedTextField(
                    value = passwordConfirm,
                    onValueChange = { passwordConfirm = it },
                    label = { Text("Contraseña") },
                    visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(), // Cambia según la visibilidad
                    modifier = Modifier.fillMaxWidth(),
                    trailingIcon = {
                        IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                            Icon(
                                imageVector = if (isPasswordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                                contentDescription = if (isPasswordVisible) "Ocultar Contraseña" else "Mostrar Contraseña",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Gray,
                        unfocusedBorderColor = Color.Gray,
                        focusedLabelColor = Color.Gray,
                        unfocusedLabelColor = Color.Gray
                    )
                )


                // Botón para registrar
                Button(
                    onClick = {
                        // Verifica si todos los campos están llenos
                        if (username.isBlank() || password.isBlank() || email.isBlank()) {
                            Toast.makeText(context, "Por favor, completa todos los campos", Toast.LENGTH_LONG).show()
                            return@Button
                        }
                        // Llama al método de registro del ViewModel
                        viewModel.register(username, password, email) { response, error ->
                            // Si el registro es exitoso, muestra un mensaje y navega al login
                            if (response != null) {
                                Toast.makeText(context, "Registro exitoso", Toast.LENGTH_LONG).show()
                                navController.navigate("login")
                            } else {
                                // Si hay un error, muestra un mensaje de error
                                Toast.makeText(context, "Error en el registro: $error", Toast.LENGTH_LONG).show()
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text("Registrarse", color = Color.White) // Texto del botón
                }

                // Botón para navegar al login si ya tiene cuenta
                TextButton(
                    onClick = { navController.navigate("login") },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text("¿Ya tienes cuenta? Inicia sesión")
                }
            }
        }
    }
}