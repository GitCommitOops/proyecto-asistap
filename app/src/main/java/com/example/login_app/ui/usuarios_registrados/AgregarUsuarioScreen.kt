package com.example.login_app.ui.usuarios_registrados

import android.app.DatePickerDialog
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.foundation.clickable
// Para el borde
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
// Para el diseño
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.filled.CheckCircle
// Para las unidades
import androidx.compose.ui.unit.dp
import java.util.Calendar

@Composable
fun FormularioRegistro(
    navController: NavHostController,
    onSave: () -> Unit = {},
    onCancel: () -> Unit = {}
) {
    val context = LocalContext.current
    val viewModel: UsuarioRegistroViewModel = viewModel()
    val savedStateHandle = navController.currentBackStackEntry?.savedStateHandle

    // Calendario para DatePicker
    val calendar = Calendar.getInstance()
    val year = calendar.get(Calendar.YEAR)
    val month = calendar.get(Calendar.MONTH)
    val day = calendar.get(Calendar.DAY_OF_MONTH)

    val datePickerDialog = remember {
        DatePickerDialog(
            context,
            { _, selectedYear, selectedMonth, selectedDay ->
                viewModel.fechaNacimiento = "${selectedDay.toString().padStart(2, '0')}/" +
                        "${(selectedMonth + 1).toString().padStart(2, '0')}/$selectedYear"
            },
            year, month, day
        ).apply {
            datePicker.minDate = Calendar.getInstance()
                .apply { add(Calendar.YEAR, -100) }.timeInMillis
            datePicker.maxDate = Calendar.getInstance().timeInMillis
        }
    }
    var fechaNacimiento by rememberSaveable {
        mutableStateOf(
            savedStateHandle?.get<String>("fechaNacimiento") ?: ""
        )
    }

    // Colores para los TextFields
    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = Color.Gray,
        unfocusedBorderColor = Color.Gray,
        focusedLabelColor = Color.Gray,
        unfocusedLabelColor = Color.Gray,
        disabledTextColor = Color.Black,
        disabledBorderColor = Color.Gray,
        disabledLabelColor = Color.Gray,
        disabledTrailingIconColor = Color.Gray
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Registrar nuevo usuario",
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center,
            color = Color(0xFF0078D7),
            modifier = Modifier.padding(bottom = 10.dp)
        )

        // Campos de texto
        OutlinedTextField(
            value = viewModel.nombre,
            onValueChange = { viewModel.nombre = it },
            label = { Text("Nombre") },
            modifier = Modifier.fillMaxWidth(),
            colors = textFieldColors
        )
        OutlinedTextField(
            value = viewModel.apellidos,
            onValueChange = { viewModel.apellidos = it },
            label = { Text("Apellidos") },
            modifier = Modifier.fillMaxWidth(),
            colors = textFieldColors
        )

        OutlinedTextField(
            value = viewModel.fechaNacimiento,
            onValueChange = { /* No se puede editar manualmente, o podés bloquearlo */ },
            label = { Text("Fecha de Nacimiento") },
            modifier = Modifier
                .fillMaxWidth()
                .clickable { datePickerDialog.show() },
            readOnly = true,  // para que el usuario no pueda escribir
            trailingIcon = {
                Icon(
                    imageVector = Icons.Filled.CalendarToday,
                    contentDescription = "Seleccionar fecha",
                    tint = Color.Gray,
                    modifier = Modifier.clickable { datePickerDialog.show() }
                )
            },
            colors = textFieldColors  // si querés usar tus colores personalizados
        )
        OutlinedTextField(
            value = viewModel.edad,
            onValueChange = { viewModel.edad = it },
            label = { Text("Edad") },
            modifier = Modifier.fillMaxWidth(),
            colors = textFieldColors
        )
        OutlinedTextField(
            value = viewModel.celular,
            onValueChange = { viewModel.celular = it },
            label = { Text("Celular") },
            modifier = Modifier.fillMaxWidth(),
            colors = textFieldColors
        )

        OutlinedTextField(
            value = viewModel.contraseña,
            onValueChange = { viewModel.contraseña = it },
            label = { Text("Contraseña") },
            visualTransformation = if (viewModel.passwordVisible) {
                VisualTransformation.None
            } else {
                PasswordVisualTransformation()
            },
            modifier = Modifier.fillMaxWidth(),
            colors = textFieldColors,
            trailingIcon = {
                IconButton(
                    onClick = { viewModel.passwordVisible = !viewModel.passwordVisible }
                ) {
                    Icon(
                        imageVector = if (viewModel.passwordVisible) {
                            Icons.Filled.Visibility
                        } else {
                            Icons.Filled.VisibilityOff
                        },
                        contentDescription = if (viewModel.passwordVisible) {
                            "Ocultar contraseña"
                        } else {
                            "Mostrar contraseña"
                        },
                        tint = Color.Gray
                    )
                }
            }
        )
        OutlinedTextField(
            value = viewModel.correo,
            onValueChange = { viewModel.correo = it },
            label = { Text("Correo") },
            modifier = Modifier.fillMaxWidth(),
            colors = textFieldColors
        )

        // Selector de Horario
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
                .clickable { viewModel.expandedHorario = true } // Hacer toda la caja clickeable
        ) {
            OutlinedTextField(
                value = viewModel.horario,
                onValueChange = { },
                label = { Text("Horario") },
                enabled = false, // Esto evita el cursor y entrada manual
                modifier = Modifier.fillMaxWidth(),
                trailingIcon = {
                    IconButton(onClick = { viewModel.expandedHorario = !viewModel.expandedHorario }) {
                        Icon(Icons.Filled.ArrowDropDown, contentDescription = "Elegir horario")
                    }
                },
                colors = textFieldColors // Usás tu color custom
            )

            DropdownMenu(
                expanded = viewModel.expandedHorario,
                onDismissRequest = { viewModel.expandedHorario = false },
                modifier = Modifier.fillMaxWidth()
            ) {
                viewModel.horarios.forEach { item ->
                    DropdownMenuItem(
                        text = { Text(item) },
                        onClick = {
                            viewModel.horario = item
                            viewModel.expandedHorario = false
                        }
                    )
                }
            }
        }

        // Selector de Equipo
        val interactionSource = remember { MutableInteractionSource() }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null // sin efecto ripple
                ) {
                    viewModel.expandedEquipo = true
                }
        ) {
            OutlinedTextField(
                value = viewModel.equipo,
                onValueChange = { },
                label = { Text("Equipo") },
                readOnly = true,
                enabled = false, // Esto evita el foco completamente
                modifier = Modifier.fillMaxWidth(),
                trailingIcon = {
                    Icon(Icons.Filled.ArrowDropDown, contentDescription = "Expandir menú")
                },
                colors = textFieldColors
            )

            DropdownMenu(
                expanded = viewModel.expandedEquipo,
                onDismissRequest = { viewModel.expandedEquipo = false },
                modifier = Modifier.fillMaxWidth()
            ) {
                viewModel.equipos.forEach { item ->
                    DropdownMenuItem(
                        text = { Text(item) },
                        onClick = {
                            viewModel.equipo = item
                            viewModel.expandedEquipo = false
                        }
                    )
                }
            }
        }


        Spacer(modifier = Modifier.height(16.dp))


        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Botón Guardar
            Button(
                onClick = {
                    try {
                        viewModel.registrarUsuario(navController) {
                            navController.currentBackStackEntry?.savedStateHandle?.set("userId", viewModel.idUsuario)
                            Toast.makeText(context, "Registro exitoso", Toast.LENGTH_SHORT).show()
                        }
                    } catch (e: Exception) {
                        Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.fillMaxWidth(0.8f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF0078D7),
                    contentColor = Color.White
                )
            ) {
                if (viewModel.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Guardar")
                }
            }

            // Botón Registro Facial
            Button(
                onClick = {
                    navController.navigate("faceRegister")
                },
                modifier = Modifier.fillMaxWidth(0.8f),
                enabled = viewModel.datosGuardados,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (viewModel.datosGuardados) Color(0xFF0078D7) else Color.Gray,
                    contentColor = Color.White
                )
            ) {
                Text("Continuar con Registro Facial")
            }

            // Botón Volver al final
            Button(
                onClick = { onCancel() },
                modifier = Modifier.fillMaxWidth(0.8f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF0078D7),
                    contentColor = Color.White
                )
            ) {
                Text("Volver")
            }


        }
    }
}

//import android.graphics.Bitmap
//import android.util.Log
//import android.widget.Toast
//import androidx.compose.foundation.layout.*
//import androidx.compose.material3.*
//import androidx.compose.runtime.*
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.graphics.Color
//import androidx.compose.ui.unit.dp
//import androidx.navigation.NavHostController
//import androidx.compose.foundation.rememberScrollState
//import androidx.compose.foundation.verticalScroll
//import androidx.compose.ui.platform.LocalContext
//import androidx.compose.ui.text.style.TextAlign
//import androidx.compose.ui.text.input.PasswordVisualTransformation
//import com.example.login_app.RetrofitInstance
//import com.example.login_app.data.models.Usuario
//import kotlinx.coroutines.launch
//import androidx.compose.runtime.saveable.rememberSaveable
//import androidx.compose.foundation.clickable
//import androidx.compose.material.icons.Icons
//import androidx.compose.material.icons.filled.ArrowDropDown
//import androidx.compose.material.icons.filled.Visibility
//import androidx.compose.material.icons.filled.VisibilityOff
//import androidx.compose.ui.text.input.VisualTransformation
//import androidx.compose.material3.IconButton
//import androidx.compose.material3.Icon
//import androidx.compose.material3.DropdownMenuItem
//import androidx.compose.material3.OutlinedTextField
//import androidx.compose.foundation.text.BasicTextField
//import androidx.compose.ui.text.input.TextFieldValue
//import java.util.Calendar
//import android.app.DatePickerDialog
//import androidx.compose.runtime.remember
//import androidx.compose.foundation.border
//import androidx.compose.material.icons.filled.CalendarToday
//import java.text.SimpleDateFormat
//import java.util.Locale
//
//fun formatDateToMySQL(date: String): String {
//    return try {
//        val inputFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
//        val outputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
//        val parsedDate = inputFormat.parse(date)
//        outputFormat.format(parsedDate)
//    } catch (e: Exception) {
//        ""
//    }
//}
//
//@Composable
//fun FormularioRegistro(navController: NavHostController, onSave: () -> Unit, onCancel: () -> Unit) {
//    val context = LocalContext.current
//    val savedStateHandle = navController.currentBackStackEntry?.savedStateHandle
//
//    // Estado de campos de texto
//    var nombre by rememberSaveable { mutableStateOf(savedStateHandle?.get<String>("nombre") ?: "") }
//    var apellidos by rememberSaveable {
//        mutableStateOf(
//            savedStateHandle?.get<String>("apellidos") ?: ""
//        )
//    }
//    var fechaNacimiento by rememberSaveable {
//        mutableStateOf(
//            savedStateHandle?.get<String>("fechaNacimiento") ?: ""
//        )
//    }
//    var edad by rememberSaveable { mutableStateOf(savedStateHandle?.get<String>("edad") ?: "") }
//    var celular by rememberSaveable {
//        mutableStateOf(
//            savedStateHandle?.get<String>("celular") ?: ""
//        )
//    }
//    var contraseña by rememberSaveable {
//        mutableStateOf(
//            savedStateHandle?.get<String>("contraseña") ?: ""
//        )
//    }
//    var correo by rememberSaveable { mutableStateOf(savedStateHandle?.get<String>("correo") ?: "") }
//    var horario by rememberSaveable {
//        mutableStateOf(
//            savedStateHandle?.get<String>("horario") ?: ""
//        )
//    }
//    var equipo by rememberSaveable { mutableStateOf(savedStateHandle?.get<String>("equipo") ?: "") }
//
//    // Otros estados
//    var passwordVisible by remember { mutableStateOf(false) }
//    var selectedDate by remember { mutableStateOf(TextFieldValue(fechaNacimiento)) }
//    var expanded by remember { mutableStateOf(false) }
//    var expandedEquipo by remember { mutableStateOf(false) }
//    var datosGuardados by rememberSaveable { mutableStateOf(false) } // Nuevo estado para controlar el botón de registro facial
//    var fotoCapturada by rememberSaveable { mutableStateOf<Bitmap?>(null) }
//    var isLoading by remember { mutableStateOf(false) }
//    var faceEmbedding by rememberSaveable { mutableStateOf(savedStateHandle?.get<String>("faceEmbedding")) }
//
//    // Constantes y listas
//    val horarios = listOf("Mañana", "Tarde")
//    val equipos = listOf("Diseño Gráfico", "Marketing", "Ciberseguridad")
//    val coroutineScope = rememberCoroutineScope()
//
//    // Calendario para DatePicker
//    val calendar = Calendar.getInstance()
//    val year = calendar.get(Calendar.YEAR)
//    val month = calendar.get(Calendar.MONTH)
//    val day = calendar.get(Calendar.DAY_OF_MONTH)
//
//    val datePickerDialog = remember {
//        DatePickerDialog(
//            context,
//            { _, selectedYear, selectedMonth, selectedDay ->
//                fechaNacimiento = "${selectedDay.toString().padStart(2, '0')}/" +
//                        "${(selectedMonth + 1).toString().padStart(2, '0')}/$selectedYear"
//                selectedDate = TextFieldValue(fechaNacimiento)
//            },
//            year, month, day
//        ).apply {
//            // Configuraciones adicionales del DatePicker si las necesitas
//            datePicker.minDate = Calendar.getInstance()
//                .apply { add(Calendar.YEAR, -100) }.timeInMillis // Límite de 100 años atrás
//            datePicker.maxDate = Calendar.getInstance().timeInMillis // Máximo fecha actual
//        }
//    }
//
//    // Colores para los TextFields
//    val textFieldColors = OutlinedTextFieldDefaults.colors(
//        focusedBorderColor = Color.Gray,
//        unfocusedBorderColor = Color.Gray,
//        focusedLabelColor = Color.Gray,
//        unfocusedLabelColor = Color.Gray
//    )
//
//    Column(
//        modifier = Modifier
//            .fillMaxSize()
//            .padding(16.dp)
//            .verticalScroll(rememberScrollState()), // Mantiene el scroll
//        horizontalAlignment = Alignment.CenterHorizontally
//    ) {
//        Text(
//            text = "Registrar nuevo usuario",
//            style = MaterialTheme.typography.headlineMedium,
//            textAlign = TextAlign.Center,
//            color = Color(0xFF0078D7),
//            modifier = Modifier.padding(bottom = 10.dp)
//        )
//
//        // Campos de texto
//        OutlinedTextField(
//            value = nombre,
//            onValueChange = { nombre = it },
//            label = { Text("Nombre") },
//            modifier = Modifier.fillMaxWidth(),
//            colors = textFieldColors
//        )
//        OutlinedTextField(
//            value = apellidos,
//            onValueChange = { apellidos = it },
//            label = { Text("Apellidos") },
//            modifier = Modifier.fillMaxWidth(),
//            colors = textFieldColors
//        )
//
//        Column(modifier = Modifier.fillMaxWidth()) {
//            Text(
//                text = "Fecha de Nacimiento",
//                style = MaterialTheme.typography.labelMedium,
//                color = Color.Gray
//            )
//            Spacer(modifier = Modifier.height(4.dp))
//            BasicTextField(
//                value = selectedDate,
//                onValueChange = { },
//                modifier = Modifier
//                    .fillMaxWidth()
//                    .clickable { datePickerDialog.show() }
//                    .padding(vertical = 12.dp),
//                decorationBox = { innerTextField ->
//                    Box(
//                        modifier = Modifier
//                            .fillMaxWidth()
//                            .border(
//                                width = 1.dp,
//                                color = Color.Gray,
//                                shape = MaterialTheme.shapes.small
//                            )
//                            .padding(horizontal = 16.dp, vertical = 12.dp)
//                    ) {
//                        Row(
//                            verticalAlignment = Alignment.CenterVertically,
//                            modifier = Modifier.fillMaxWidth()
//                        ) {
//                            Box(modifier = Modifier.weight(1f)) {
//
//                                innerTextField()
//                            }
//                            IconButton(
//                                onClick = { datePickerDialog.show() },
//                                modifier = Modifier.size(24.dp)
//                            ) {
//                                Icon(
//                                    imageVector = Icons.Filled.CalendarToday,
//                                    contentDescription = "Seleccionar fecha",
//                                    tint = Color.Gray
//                                )
//                            }
//                        }
//                    }
//                }
//            )
//        }
//        OutlinedTextField(
//            value = edad,
//            onValueChange = { edad = it },
//            label = { Text("Edad") },
//            modifier = Modifier.fillMaxWidth(),
//            colors = textFieldColors
//        )
//        OutlinedTextField(
//            value = celular,
//            onValueChange = { celular = it },
//            label = { Text("Celular") },
//            modifier = Modifier.fillMaxWidth(),
//            colors = textFieldColors
//        )
//
//        OutlinedTextField(
//            value = contraseña,
//            onValueChange = { contraseña = it },
//            label = { Text("Contraseña") },
//            visualTransformation = if (passwordVisible) {
//                VisualTransformation.None
//            } else {
//                PasswordVisualTransformation()
//            },
//            modifier = Modifier.fillMaxWidth(),
//            colors = textFieldColors,
//            trailingIcon = {
//                IconButton(
//                    onClick = { passwordVisible = !passwordVisible }
//                ) {
//                    Icon(
//                        imageVector = if (passwordVisible) {
//                            Icons.Filled.Visibility
//                        } else {
//                            Icons.Filled.VisibilityOff
//                        },
//                        contentDescription = if (passwordVisible) {
//                            "Ocultar contraseña"
//                        } else {
//                            "Mostrar contraseña"
//                        }
//                    )
//                }
//            }
//        )
//        OutlinedTextField(
//            value = correo,
//            onValueChange = { correo = it },
//            label = { Text("Correo") },
//            modifier = Modifier.fillMaxWidth(),
//            colors = textFieldColors
//        )
//        Box(
//            modifier = Modifier
//                .fillMaxWidth()
//                .padding(vertical = 8.dp)
//        ) {
//            OutlinedTextField(
//                value = horario,
//                onValueChange = { },
//                label = { Text("Horario") },
//                readOnly = true,
//                modifier = Modifier
//                    .fillMaxWidth()
//                    .clickable { expanded = true },
//                trailingIcon = {
//                    IconButton(onClick = { expanded = !expanded }) {
//                        Icon(Icons.Filled.ArrowDropDown, contentDescription = "Elegir horario")
//                    }
//                },
//                colors = textFieldColors
//            )
//            DropdownMenu(
//                expanded = expanded,
//                onDismissRequest = { expanded = false },
//                modifier = Modifier.fillMaxWidth()
//            ) {
//                horarios.forEach { item ->
//                    DropdownMenuItem(
//                        text = { Text(item) },
//                        onClick = {
//                            horario = item
//                            expanded = false
//                        }
//                    )
//                }
//            }
//        }
//        Box(
//            modifier = Modifier
//                .fillMaxWidth()
//                .padding(vertical = 8.dp)
//        ) {
//            OutlinedTextField(
//                value = equipo,
//                onValueChange = { },
//                label = { Text("Equipo") },
//                readOnly = true,
//                modifier = Modifier
//                    .fillMaxWidth()
//                    .clickable { expandedEquipo = true },
//                trailingIcon = {
//                    IconButton(onClick = { expandedEquipo = !expandedEquipo }) {
//                        Icon(Icons.Filled.ArrowDropDown, contentDescription = "Expandir menú")
//                    }
//                },
//                colors = textFieldColors
//            )
//            DropdownMenu(
//                expanded = expandedEquipo,
//                onDismissRequest = { expandedEquipo = false },
//                modifier = Modifier.fillMaxWidth()
//            ) {
//                equipos.forEach { item ->
//                    DropdownMenuItem(
//                        text = { Text(item) },
//                        onClick = {
//                            equipo = item
//                            expandedEquipo = false
//                        }
//                    )
//                }
//            }
//        }
//        Spacer(modifier = Modifier.height(16.dp))
//
//        Column(
//            modifier = Modifier.fillMaxWidth(),
//            horizontalAlignment = Alignment.CenterHorizontally
//        ) {
//            // Fila con los botones Guardar y Cancelar
//            Row(
//                modifier = Modifier.fillMaxWidth(),
//                horizontalArrangement = Arrangement.SpaceEvenly
//            ) {
//                Button(
//                    onClick = {
//                        coroutineScope.launch {
//                            try {
//                                isLoading = true
//
//                                val fechaMySQL =
//                                    formatDateToMySQL(fechaNacimiento).takeIf { it.isNotEmpty() }
//                                        ?: run {
//                                            Toast.makeText(
//                                                context,
//                                                "Formato de fecha inválido",
//                                                Toast.LENGTH_SHORT
//                                            ).show()
//                                            return@launch
//                                        }
//
//
//                                val usuario = Usuario(
//                                    id = 0, // o el id que tengas
//                                    foto = "",
//                                    nombre = nombre,
//                                    apellidos = apellidos,
//                                    edad = edad,
//                                    celular = celular,
//                                    horario = horario,
//                                    correo = correo,
//                                    contraseña = contraseña,
//                                    fechaNacimiento = fechaMySQL,
//                                    equipo = equipo,
//                                    registro_facial = faceEmbedding ?: ""
//                                )
//
//                                val response = RetrofitInstance.api.registrarUsuario(usuario)
//
//                                if (response.isSuccessful) {
//                                    val idUsuario = response.body()?.toString() ?: run {
//                                        Toast.makeText(context, "Error: Respuesta vacía", Toast.LENGTH_SHORT).show()
//                                        return@launch
//                                    }
//
//                                    // Cambio clave: Guarda en el backstack entry ACTUAL en lugar del previous
//                                    navController.currentBackStackEntry?.savedStateHandle?.apply {
//                                        set("id", idUsuario)
//                                        set("nombre", nombre)
//                                        set("apellidos", apellidos)
//                                        set("correo", correo)
//                                    }
//
//                                    // Navegación después de guardar los datos
//                                    //navController.navigate("faceRegister")
//                                    datosGuardados = true
//                                    Toast.makeText(context, "Registro exitoso", Toast.LENGTH_SHORT).show()
//                                }
//                            } catch (e: Exception) {
//                                Log.e("Registro", "Error", e)
//                                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT)
//                                    .show()
//                            } finally {
//                                isLoading = false
//                            }
//                        }
//                    },
//                    colors = ButtonDefaults.buttonColors(
//                        containerColor = Color(0xFF0078D7),
//                        contentColor = Color.White
//                    )
//                ) {
//                    if (isLoading) {
//                        CircularProgressIndicator(
//                            modifier = Modifier.size(20.dp),
//                            color = Color.White,
//                            strokeWidth = 2.dp
//                        )
//                    } else {
//                        Text("Guardar")
//                    }
//                }
//
//                Button(
//                    onClick = { navController.popBackStack() },
//                    colors = ButtonDefaults.buttonColors(
//                        containerColor = Color(0xFF0078D7),
//                        contentColor = Color.White
//                    )
//                ) {
//                    Text("Cancelar")
//                }
//            }
//
//            // Espacio entre las filas de botones
//            Spacer(modifier = Modifier.height(16.dp))
//
//            // Botón para registro facial (en su propia fila)
//            Button(
//                modifier = Modifier.fillMaxWidth(0.8f), // Opcional: para que no ocupe todo el ancho
//                onClick = {
//                    navController.navigate("faceRegister")
//                },
//                enabled = datosGuardados,
//                colors = ButtonDefaults.buttonColors(
//                    containerColor = Color(0xFF7E18A9),
//                    contentColor = Color.White
//                )
//            ) {
//                if (isLoading) {
//                    CircularProgressIndicator(
//                        modifier = Modifier.size(20.dp),
//                        color = Color.White,
//                        strokeWidth = 2.dp
//                    )
//                } else {
//                    Text("Continuar con Registro Facial")
//                }
//            }
//        }
//    }
//}

