package com.example.login_app.ui.login
// Importación de bibliotecas necesarias para trabajar con la interfaz de usuario y la lógica de la aplicación
import android.app.Application
import android.content.Context
import android.location.LocationManager
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.login_app.R
import com.example.login_app.RetrofitInstance
import com.example.login_app.data.AuthRepository
import com.example.login_app.utils.SessionManager
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.IconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
//Importación para vista en Kotlin
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.input.VisualTransformation


//Funcion para activar la ubicacion
fun isLocationEnabled(context: Context): Boolean {
    val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    return locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
            locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
}

// Composable principal para la pantalla de inicio de sesión
@Composable
fun LoginScreen(
    navController: NavHostController,  // Controlador de navegación
    sessionManager: SessionManager  // Gestión de la sesión para almacenar el token de autenticación
) {
    val context = LocalContext.current  // Contexto local para acceso a recursos
    val application = LocalContext.current.applicationContext as Application

    val viewModel: LoginViewModel = viewModel(
        factory = LoginViewModelFactory(
            application,
            AuthRepository(RetrofitInstance.api, sessionManager)
        )
    )
    val loginState by viewModel.loginState.collectAsStateWithLifecycle()  // Estado del inicio de sesión

    // Variables para almacenar los valores de nombre de usuario y contraseña
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isPasswordVisible by remember { mutableStateOf(false)}

    // Crea un modifier para manejar el ajuste del contenido cuando el teclado aparece
    val scrollState = rememberScrollState()

        // Box para contener todos los elementos de la UI


    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.primary)
    ) {



        // Card que contiene los elementos de la UI de inicio de sesión
        Card(
            modifier = Modifier
                .padding(16.dp)  // Espaciado interno
                .fillMaxWidth()  // Ocupa todo el ancho disponible
                .align(Alignment.Center),  // Centrado en la pantalla
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)  // Color de fondo con opacidad
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)  // Sombra para darle un efecto de profundidad
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)  // Espaciado interno
                    .fillMaxWidth()  // Ocupa todo el ancho disponible
                    .verticalScroll(scrollState), //Hace la columna desplazable
                horizontalAlignment = Alignment.CenterHorizontally,  // Alineación horizontal al centro
                verticalArrangement = Arrangement.spacedBy(16.dp)  // Espaciado entre elementos
            ) {
                // Logo de la aplicación centrado
                Image(
                    painter = painterResource(id = R.drawable.logo2),  // Cargar el logo de recursos
                    contentDescription = "Logo",
                    contentScale = ContentScale.Fit,  // Recorta la imagen para que se ajuste bien
                    modifier = Modifier
                        .size(130.dp)  // Tamaño de la imagen
                        .clip(CircleShape)  // Forma circular
//                        .border(
//                            width = 2.dp,
//                            color = MaterialTheme.colorScheme.primary,  // Borde de color primario
//                            shape = CircleShape  // Forma circular del borde
//                        )
                        .shadow(elevation = 4.dp, shape = CircleShape)  // Sombra para el logo
                        .scale(1.1f)  // Escala ligeramente más grande
                )

                // Título de la pantalla
                Text(
                    text = "Iniciar Sesión",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary
                )

                // Campo para ingresar el nombre de usuario
                OutlinedTextField(
                    value = username,  // El valor ingresado
                    onValueChange = { username = it },  // Actualizar el valor cuando cambie
                    label = { Text("Nombre de Usuario") },  // Etiqueta del campo
                    modifier = Modifier.fillMaxWidth(),  // Ocupa todo el ancho
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Gray,  // Color del borde cuando está enfocado
                        unfocusedBorderColor = Color.Gray,  // Borde gris cuando no está enfocado
                        focusedLabelColor = Color.Gray,  // Color de la etiqueta cuando está enfocada
                        unfocusedLabelColor = Color.Gray  // Color de la etiqueta cuando no está enfocada
                    )
                )

                // Campo para ingresar la contraseña (con máscara)
                OutlinedTextField(
                    value = password,  // El valor ingresado
                    onValueChange = { password = it },  // Actualizar el valor cuando cambie
                    label = { Text("Contraseña") },  // Etiqueta del campo
                    visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),  // Toggle para mostrar/ocultar la contraseña
                    modifier = Modifier
                        .fillMaxWidth(),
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
                        focusedBorderColor = Color.Gray,  // Borde transparente
                        unfocusedBorderColor = Color.Gray,  // Borde transparente
                        focusedLabelColor = Color.Gray,  // Color de la etiqueta cuando está enfocada
                        unfocusedLabelColor = Color.Gray  // Color de la etiqueta cuando no está enfocada
                    )
                )



                // Botón para iniciar sesión
                Button(
                    onClick = {
                        // Validar que los campos no estén vacíos
                        if (username.isBlank() || password.isBlank()) {
                            Toast.makeText(context, "Por favor, completa todos los campos", Toast.LENGTH_LONG).show()
                            return@Button
                        }

                        // Verificar si la ubicación está activada
                        if (!isLocationEnabled(context)) {
                            Toast.makeText(context, "Debes activar la ubicación para iniciar sesión", Toast.LENGTH_LONG).show()
                            return@Button
                        }

                        // Llamar al método de inicio de sesión del ViewModel
                        viewModel.login(username, password)
                    },
                    modifier = Modifier
                        .fillMaxWidth() // Ojo, si no quieres que ocupe todo el ancho, puedes eliminar esta línea o cambiarla
                        .height(48.dp), // Ajusta la altura del botón
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary  // Color de fondo del botón
                    ),
                    enabled = loginState !is LoginState.Loading  // Deshabilitar botón si está en estado de carga
                ) {
                    if (loginState is LoginState.Loading) {
                        // Mostrar un indicador de carga cuando está en proceso de inicio de sesión
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(24.dp)
                        )
                    } else {
                        // Mostrar el texto cuando no está en carga
                        Text("Iniciar Sesión", color = Color(0xFFFFFFFF))
                    }
                }

                //Boton login con comparacion
                Button(
                    onClick = {
                        navController.navigate("comparisonFaceLogin")
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp), // Puedes ajustar este valor si lo quieres más alto o bajo
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text("Verificar Rostro", color = Color(0xFFFFFFFF))
                }

            }
        }

        // Efecto de lanzamiento cuando cambia el estado de inicio de sesión
        LaunchedEffect(loginState) {
            when (loginState) {
                is LoginState.Success -> {
                    // Si el inicio de sesión es exitoso, guardar el token, nombre de usuario y rol en la sesión
                    val successState = loginState as LoginState.Success
                    sessionManager.saveAuthToken(successState.token)
                    sessionManager.saveUsername(successState.username)
                    sessionManager.saveRole(successState.rol) // Guardar el rol en la sesión
                    Toast.makeText(context, "Inicio de sesión exitoso", Toast.LENGTH_LONG).show()

                    // Comprobar el rol y navegar a diferentes pantallas
                    if (successState.rol == "admin") {
                        // Si el usuario es admin, navegar a la pantalla de admin
                        navController.navigate("HomeScreen") {
                            popUpTo("login") { inclusive = true }  // Limpiar la pila de navegación
                        }
                    } else {
                        // Si el usuario es normal, navegar a la pantalla principal
                        navController.navigate("homeuser") {
                            popUpTo("login") { inclusive = true }  // Limpiar la pila de navegación
                        }
                    }
                }
                is LoginState.Error -> {
                    // Si hay un error, mostrar un mensaje
                    Toast.makeText(
                        context,
                        (loginState as LoginState.Error).message,
                        Toast.LENGTH_LONG
                    ).show()
                }
                else -> {}
            }
        }
    }
}








//-----------CODIGO SIN VERIFICACION DE UBICACION EN LOGIN----------
//package com.example.login_app.ui.login
//// Importación de bibliotecas necesarias para trabajar con la interfaz de usuario y la lógica de la aplicación
//import android.app.Application
//import android.widget.Toast
//import androidx.compose.foundation.BorderStroke
//import androidx.compose.foundation.Image
//import androidx.compose.foundation.background
//import androidx.compose.foundation.border
//import androidx.compose.foundation.layout.*
//import androidx.compose.foundation.rememberScrollState
//import androidx.compose.foundation.shape.CircleShape
//import androidx.compose.foundation.verticalScroll
//import androidx.compose.material3.*
//import androidx.compose.runtime.*
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.graphics.Brush
//import androidx.compose.ui.platform.LocalContext
//import androidx.compose.ui.text.input.PasswordVisualTransformation
//import androidx.compose.ui.unit.dp
//import androidx.lifecycle.viewmodel.compose.viewModel
//import androidx.navigation.NavHostController
//import androidx.lifecycle.compose.collectAsStateWithLifecycle
//import androidx.compose.ui.draw.clip
//import androidx.compose.ui.draw.scale
//import androidx.compose.ui.draw.shadow
//import androidx.compose.ui.layout.ContentScale
//import androidx.compose.ui.res.painterResource
//import com.example.login_app.R
//import com.example.login_app.RetrofitInstance
//import com.example.login_app.data.AuthRepository
//import com.example.login_app.utils.SessionManager
//import androidx.compose.material.icons.Icons
//import androidx.compose.material.icons.filled.Visibility
//import androidx.compose.material.icons.filled.VisibilityOff
//import androidx.compose.material3.OutlinedTextField
//import androidx.compose.material3.IconButton
//import androidx.compose.material3.Icon
//import androidx.compose.material3.Text
//import androidx.compose.runtime.*
////Importación para vista en Kotlin
//import androidx.compose.ui.graphics.Color
//import androidx.compose.ui.input.nestedscroll.nestedScroll
//import androidx.compose.ui.text.input.VisualTransformation
//
//
//
//
//// Composable principal para la pantalla de inicio de sesión
//@Composable
//fun LoginScreen(
//    navController: NavHostController,  // Controlador de navegación
//    sessionManager: SessionManager  // Gestión de la sesión para almacenar el token de autenticación
//) {
//    val context = LocalContext.current  // Contexto local para acceso a recursos
//    val application = LocalContext.current.applicationContext as Application
//
//    val viewModel: LoginViewModel = viewModel(
//        factory = LoginViewModelFactory(
//            application,
//            AuthRepository(RetrofitInstance.api, sessionManager)
//        )
//    )
//    val loginState by viewModel.loginState.collectAsStateWithLifecycle()  // Estado del inicio de sesión
//
//    // Variables para almacenar los valores de nombre de usuario y contraseña
//    var username by remember { mutableStateOf("") }
//    var password by remember { mutableStateOf("") }
//    var isPasswordVisible by remember { mutableStateOf(false)}
//
//    // Crea un modifier para manejar el ajuste del contenido cuando el teclado aparece
//    val scrollState = rememberScrollState()
//
//    // Box para contener todos los elementos de la UI
//
//
//    Box(
//        modifier = Modifier
//            .fillMaxSize()
//            .background(MaterialTheme.colorScheme.primary)
//    ) {
//
//
//
//        // Card que contiene los elementos de la UI de inicio de sesión
//        Card(
//            modifier = Modifier
//                .padding(16.dp)  // Espaciado interno
//                .fillMaxWidth()  // Ocupa todo el ancho disponible
//                .align(Alignment.Center),  // Centrado en la pantalla
//            colors = CardDefaults.cardColors(
//                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)  // Color de fondo con opacidad
//            ),
//            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)  // Sombra para darle un efecto de profundidad
//        ) {
//            Column(
//                modifier = Modifier
//                    .padding(24.dp)  // Espaciado interno
//                    .fillMaxWidth()  // Ocupa todo el ancho disponible
//                    .verticalScroll(scrollState), //Hace la columna desplazable
//                horizontalAlignment = Alignment.CenterHorizontally,  // Alineación horizontal al centro
//                verticalArrangement = Arrangement.spacedBy(16.dp)  // Espaciado entre elementos
//            ) {
//                // Logo de la aplicación centrado
//                Image(
//                    painter = painterResource(id = R.drawable.logo),  // Cargar el logo de recursos
//                    contentDescription = "Logo",
//                    contentScale = ContentScale.Crop,  // Recorta la imagen para que se ajuste bien
//                    modifier = Modifier
//                        .size(130.dp)  // Tamaño de la imagen
//                        .clip(CircleShape)  // Forma circular
//                        .border(
//                            width = 2.dp,
//                            color = MaterialTheme.colorScheme.primary,  // Borde de color primario
//                            shape = CircleShape  // Forma circular del borde
//                        )
//                        .shadow(elevation = 4.dp, shape = CircleShape)  // Sombra para el logo
//                        .scale(1.3f)  // Escala ligeramente más grande
//                )
//
//                // Título de la pantalla
//                Text(
//                    text = "Iniciar Sesión",
//                    style = MaterialTheme.typography.headlineMedium,
//                    color = MaterialTheme.colorScheme.primary
//                )
//
//                // Campo para ingresar el nombre de usuario
//                OutlinedTextField(
//                    value = username,  // El valor ingresado
//                    onValueChange = { username = it },  // Actualizar el valor cuando cambie
//                    label = { Text("Nombre de Usuario") },  // Etiqueta del campo
//                    modifier = Modifier.fillMaxWidth(),  // Ocupa todo el ancho
//                    colors = OutlinedTextFieldDefaults.colors(
//                        focusedBorderColor = Color.Gray,  // Color del borde cuando está enfocado
//                        unfocusedBorderColor = Color.Gray,  // Borde gris cuando no está enfocado
//                        focusedLabelColor = Color.Gray,  // Color de la etiqueta cuando está enfocada
//                        unfocusedLabelColor = Color.Gray  // Color de la etiqueta cuando no está enfocada
//                    )
//                )
//
//                // Campo para ingresar la contraseña (con máscara)
//                OutlinedTextField(
//                    value = password,  // El valor ingresado
//                    onValueChange = { password = it },  // Actualizar el valor cuando cambie
//                    label = { Text("Contraseña") },  // Etiqueta del campo
//                    visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),  // Toggle para mostrar/ocultar la contraseña
//                    modifier = Modifier
//                        .fillMaxWidth(),
//                    trailingIcon = {
//                        IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
//                            Icon(
//                                imageVector = if (isPasswordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
//                                contentDescription = if (isPasswordVisible) "Ocultar Contraseña" else "Mostrar Contraseña",
//                                tint = MaterialTheme.colorScheme.primary
//                            )
//                        }
//                    },
//                    colors = OutlinedTextFieldDefaults.colors(
//                        focusedBorderColor = Color.Gray,  // Borde transparente
//                        unfocusedBorderColor = Color.Gray,  // Borde transparente
//                        focusedLabelColor = Color.Gray,  // Color de la etiqueta cuando está enfocada
//                        unfocusedLabelColor = Color.Gray  // Color de la etiqueta cuando no está enfocada
//                    )
//                )
//
//
//
//                // Botón para iniciar sesión
//                Button(
//                    onClick = {
//                        // Validar que los campos no estén vacíos
//                        if (username.isBlank() || password.isBlank()) {
//                            Toast.makeText(context, "Por favor, completa todos los campos", Toast.LENGTH_LONG).show()
//                            return@Button
//                        }
//                        // Llamar al método de inicio de sesión del ViewModel
//                        viewModel.login(username, password)
//                    },
//                    modifier = Modifier
//                        .fillMaxWidth() // Ojo, si no quieres que ocupe todo el ancho, puedes eliminar esta línea o cambiarla
//                        .height(48.dp), // Ajusta la altura del botón
//                    colors = ButtonDefaults.buttonColors(
//                        containerColor = MaterialTheme.colorScheme.primary  // Color de fondo del botón
//                    ),
//                    enabled = loginState !is LoginState.Loading  // Deshabilitar botón si está en estado de carga
//                ) {
//                    if (loginState is LoginState.Loading) {
//                        // Mostrar un indicador de carga cuando está en proceso de inicio de sesión
//                        CircularProgressIndicator(
//                            color = MaterialTheme.colorScheme.onPrimary,
//                            modifier = Modifier.size(24.dp)
//                        )
//                    } else {
//                        // Mostrar el texto cuando no está en carga
//                        Text("Iniciar Sesión", color = Color(0xFFFFFFFF))
//                    }
//                }
//
//
//                // Enlace para redirigir a la pantalla de registro si no tiene cuenta
//                //TextButton(
//                // onClick = { navController.navigate("register") },
//                // colors = ButtonDefaults.textButtonColors(
//                //   contentColor = MaterialTheme.colorScheme.primary
//                //  )
//                // ) {
//                // Text("¿No tienes cuenta? Regístrate")
//                //}
//            }
//        }
//
//        // Efecto de lanzamiento cuando cambia el estado de inicio de sesión
//        LaunchedEffect(loginState) {
//            when (loginState) {
//                is LoginState.Success -> {
//                    // Si el inicio de sesión es exitoso, guardar el token, nombre de usuario y rol en la sesión
//                    val successState = loginState as LoginState.Success
//                    sessionManager.saveAuthToken(successState.token)
//                    sessionManager.saveUsername(successState.username)
//                    sessionManager.saveRole(successState.rol) // Guardar el rol en la sesión
//                    Toast.makeText(context, "Inicio de sesión exitoso", Toast.LENGTH_LONG).show()
//
//                    // Comprobar el rol y navegar a diferentes pantallas
//                    if (successState.rol == "admin") {
//                        // Si el usuario es admin, navegar a la pantalla de admin
//                        navController.navigate("HomeScreen") {
//                            popUpTo("login") { inclusive = true }  // Limpiar la pila de navegación
//                        }
//                    } else {
//                        // Si el usuario es normal, navegar a la pantalla principal
//                        navController.navigate("homeuser") {
//                            popUpTo("login") { inclusive = true }  // Limpiar la pila de navegación
//                        }
//                    }
//                }
//                is LoginState.Error -> {
//                    // Si hay un error, mostrar un mensaje
//                    Toast.makeText(
//                        context,
//                        (loginState as LoginState.Error).message,
//                        Toast.LENGTH_LONG
//                    ).show()
//                }
//                else -> {}
//            }
//        }
//    }
//}



