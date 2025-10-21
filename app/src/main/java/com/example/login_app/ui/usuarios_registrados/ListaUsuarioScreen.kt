package com.example.login_app.ui.usuarios_registrados

import ListaUsuarioViewModel
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.login_app.R
import com.example.login_app.ui.theme.WindowsXpBlue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.login_app.data.models.Usuario
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.runtime.collectAsState


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UsuariosRegistradosScreen(navController: NavHostController) {
    ListaUsuarioScreen(navController)
}

@Composable
fun FloatingActionButton(navController: NavHostController) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = 16.dp, end = 16.dp),
        contentAlignment = Alignment.BottomEnd
    ) {
        FloatingActionButton(
            onClick = { navController.navigate("agregar_usuario") }, // Solo navega a "agregar_usuario"
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = Color.White,
            shape = CircleShape
        ) {
            Icon(
                painter = painterResource(id = R.drawable.plus),
                contentDescription = "Agregar Equipo"
            )
        }
    }
}
//ListaUsuarioScreen.kt
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListaUsuarioScreen(navController: NavHostController, viewModel: ListaUsuarioViewModel = viewModel()) {
    val usuarios by viewModel.usuarios.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.cargarUsuarios()
        Log.d("Usuarios", "Usuarios cargados: ${viewModel.usuarios.value}")
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        "Usuarios",
                        style = MaterialTheme.typography.headlineMedium,
                        color = WindowsXpBlue,
                        fontSize = 25.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            painter = painterResource(id = R.drawable.back),
                            contentDescription = "Volver"
                        )
                    }
                }
            )
        },
        floatingActionButton = { FloatingActionButton(navController) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .background(Color.White)
        ) {
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            } else {
                usuarios.forEach { usuario ->
                    UsuarioCard(usuario = usuario)
                }
            }
        }
    }
}

@Composable
fun UsuarioCard(usuario: Usuario) {
    val cardColor = Color(0xFF1565C0)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = cardColor)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = "ID: ${usuario.id}", style = MaterialTheme.typography.bodyMedium,color = Color.White)
            Text(text = "Nombre: ${usuario.nombre} ${usuario.apellidos}", style = MaterialTheme.typography.bodyLarge,color = Color.White)
            Text(text = "Área: ${usuario.equipo}", style = MaterialTheme.typography.bodyMedium,color = Color.White)
        }
    }
}
