package com.example.login_app.ui.preloaded

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.Color
import com.example.login_app.R

@Composable
fun PreloadedScreen(

) {

    // Box para contener todos los elementos de la UI
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.primary)
    ) {
        // Imagen de fondo


        // Aquí puedes colocar el contenido que desees encima de la imagen de fondo
        // Ejemplo de contenido encima de la imagen de fondo
        Box(
            modifier = Modifier
                .fillMaxSize()
        ) {
            // Tu contenido aquí
        }
    }
}