package com.example.login_app.ui.face

import android.graphics.Bitmap

// Clase sellada que representa el estado de la captura facial
sealed class FaceCaptureState {

    // Estado inicial de la captura facial
    // Representa el estado cuando no se ha comenzado la captura
    object Initial : FaceCaptureState()


    // Estado exitoso de la captura facial
    // Contiene la imagen capturada, el nombre del archivo, el usuario actual y la fecha y hora de la captura
    data class Success(
        val image: Bitmap?,             // Imagen capturada de la cámara
        val fileName: String,           // Nombre del archivo de la imagen capturada
        val currentUser: String = "",   // Usuario actual que realizó la captura (opcional)
        val currentDateTime: String = "" // Fecha y hora actuales de la captura (opcional)
    ) : FaceCaptureState()

    // Estado de error durante la captura facial
    // Contiene un mensaje de error que describe el problema
    data class Error(val message: String) : FaceCaptureState()
}
