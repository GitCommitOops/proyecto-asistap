package com.example.login_app.camera

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier  // Import correcto de Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.viewinterop.AndroidView
import androidx.camera.view.PreviewView
import androidx.compose.runtime.DisposableEffect
import androidx.lifecycle.LifecycleOwner

@Composable
fun CameraPreview(
    cameraProvider: CameraProvider,
    modifier: Modifier = Modifier  // Usando el Modifier de Compose
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val previewView = remember { PreviewView(context) }

    DisposableEffect(Unit) {
        cameraProvider.startCamera(lifecycleOwner, previewView)

        onDispose {
            // No cerramos completamente la cámara aquí para mejor performance
            // si se va a reutilizar pronto
        }
    }

    AndroidView(
        factory = { previewView },
        modifier = modifier
    )
}