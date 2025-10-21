package com.example.login_app.ui.home
//Cambios Guardados 123 .
// Importación de bibliotecas necesarias para trabajar con la interfaz de usuario y lógica de la aplicación
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.rememberLottieComposition
import com.example.login_app.RetrofitInstance
import com.example.login_app.data.AuthRepository
import com.example.login_app.ui.theme.WindowsXpBlue
import com.example.login_app.ui.theme.WindowsXpGrass
import com.example.login_app.ui.theme.WindowsXpSky
import com.example.login_app.utils.SessionManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.ui.res.painterResource
//Importacion para vista en kotlin
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.rememberNavController
import com.example.login_app.R
import androidx.compose.runtime.*
import com.airbnb.lottie.compose.*

// Se requiere la API O para este código, por lo que se verifica la versión del sistema.
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun HomeScreen(
    navController: NavHostController,  // Controlador de navegación
    username: String?,  // Nombre del usuario que se muestra en pantalla
    sessionManager: SessionManager = SessionManager(LocalContext.current)  // Objeto de sesión para manejo de usuario
) {
    val context = LocalContext.current
    val currentUsername = remember { mutableStateOf(username) }  // Estado para almacenar el nombre de usuario
    val repository = AuthRepository(RetrofitInstance.api, sessionManager)  // Instancia del repositorio de autenticación
    val scope = rememberCoroutineScope()  // Se utiliza para ejecutar tareas asincrónicas
    // Estado para controlar si el menú está expandido o no
    val expanded = remember { mutableStateOf(false) }

    // Cargar la animación Lottie desde una URL externa
    val composition by rememberLottieComposition(
        LottieCompositionSpec.Asset("welcome.json")
    )

    // Animación de Lottie
    val progress by animateLottieCompositionAsState(
        composition = composition,
        iterations = LottieConstants.IterateForever,
        isPlaying = true
    )

    // Vista principal de la pantalla
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White) // Fondo blanco

    )

    {


        Column(
            modifier = Modifier
                .fillMaxSize()  // Ocupa todo el espacio disponible
                .padding(16.dp),  // Espaciado interno
            horizontalAlignment = Alignment.CenterHorizontally,  // Alineación de los elementos en horizontal
            verticalArrangement = Arrangement.Center  // Alineación de los elementos en vertical
        ) {
            // Animación de Lottie en el centro de la pantalla
            LottieAnimation(
                composition = composition,
                progress = { progress },
                modifier = Modifier
                    .size(200.dp)  // Tamaño de la animación
                    .padding(bottom = 16.dp)  // Espaciado debajo de la animación
            )

            // Mostrar el nombre del usuario en la pantalla
            Text(
                text = "¡Bienvenido ${currentUsername.value ?: ""}!",  // Si no hay nombre, no se muestra nada
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center,
                color = WindowsXpBlue,  // Color personalizado
                modifier = Modifier.padding(bottom = 8.dp)  // Espaciado debajo del texto
            )

            // Mostrar la fecha y hora de la sesión iniciada
            Text(
                text = "Sesión iniciada: ${
                    java.time.LocalDateTime.now()
                        .format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
                }",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                color = WindowsXpBlue,  // Color personalizado
                modifier = Modifier.padding(bottom = 16.dp)  // Espaciado debajo del texto
            )

            // Botones de interacción con la app
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {


                //Botón para registrar rostro
                //Button(
                //    onClick = {
                //        navController.navigate("faceRegister")  // Navegar a la pantalla de registro de rostro
                //    },
                //    modifier = Modifier
                //       .width(250.dp)  // Ancho del botón
                //        .height(60.dp),  // Altura del botón
                //    colors = ButtonDefaults.buttonColors(
                //        containerColor = WindowsXpBlue,  // Color de fondo del botón
                //       contentColor = Color.White  // Color del texto en el botón
                //   ),

                // ) {
                //    Text("Registrar Rostro")  // Texto en el botón
                //}

                //Spacer(modifier = Modifier.height(8.dp))  // Espaciado entre los botones

//                // Botón para registrar asistencia
//                Button(
//                    onClick = {
//                        navController.navigate("location_catch")  // Navegar a la pantalla de registro de asistencia
//                    },
//                    modifier = Modifier
//                        .width(250.dp)
//                        .height(60.dp),
//                    colors = ButtonDefaults.buttonColors(
//                        containerColor = WindowsXpBlue,
//                        contentColor = Color.White
//                    ),
//
//                ) {
//                    Text("Registrar Asistencia")
//                }

                Button(
                    onClick = {
                        navController.navigate("location_catch/entrada") // Navegar a la pantalla de registro de asistencia
                    },
                    modifier = Modifier
                        .width(250.dp)
                        .height(60.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = WindowsXpBlue,
                        contentColor = Color.White
                    ),
                ) {
                    Text("Registrar Entrada")
                }

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = {
                        navController.navigate("location_catch/salida") // Navegar a la pantalla de registro de asistencia
                    },
                    modifier = Modifier
                        .width(250.dp)
                        .height(60.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = WindowsXpBlue,
                        contentColor = Color.White
                    ),
                ) {
                    Text("Registrar Salida")
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Botón para ver record de asistencias
                Button(
                    onClick = {
                        navController.navigate("location_catch")  // Navegar a la pantalla de registro de asistencia
                    },
                    modifier = Modifier
                        .width(250.dp)
                        .height(60.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = WindowsXpBlue,
                        contentColor = Color.White
                    ),

                    ) {
                    Text("Record de Asistencias")
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Botón para ver agregar usuario
                Button(
                    onClick = {
                        navController.navigate("visualizar_usuario")  // Navegar a la pantalla de registro de asistencia
                    },
                    modifier = Modifier
                        .width(250.dp)
                        .height(60.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = WindowsXpBlue,
                        contentColor = Color.White
                    ),

                    ) {
                    Text("Agregar Usuario")
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Botón para cerrar sesión (solo texto)
                TextButton(
                    onClick = {
                        navController.navigate("login") {
                            popUpTo(0) { inclusive = true }
                        }
                        scope.launch {
                            delay(100)
                            sessionManager.clearSession()
                        }
                    }
                ) {
                    Text("Cerrar sesión", color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}



