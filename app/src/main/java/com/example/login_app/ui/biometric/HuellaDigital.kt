package com.example.login_app.ui.biometric

import android.content.Context
import android.content.ContextWrapper
import androidx.fragment.app.FragmentActivity
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat


// Busca una FragmentActivity en la cadena de Context (necesario para BiometricPrompt)
fun Context.findFragmentActivity(): FragmentActivity {
    var ctx: Context = this
    while (ctx is ContextWrapper) {
        if (ctx is FragmentActivity) return ctx
        ctx = ctx.baseContext
    }
    throw IllegalStateException("No FragmentActivity found in context chain")
}

@Composable
fun FingerprintScreen(
    onSuccess: () -> Unit,
    onCancel: () -> Unit
) {
    val context = LocalContext.current
    val executor = ContextCompat.getMainExecutor(context)

    var status by remember { mutableStateOf("Coloca tu huella en el sensor") }
    var tint by remember { mutableStateOf(Color.Gray) }

    // Configurar el BiometricPrompt usando una FragmentActivity válida
    val biometricPrompt = remember {
        BiometricPrompt(
            context.findFragmentActivity(),
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    status = "Error: $errString"
                    tint = Color.Red
                }

                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    status = "✅ Huella reconocida"
                    tint = Color.Green
                    onSuccess()
                }

                override fun onAuthenticationFailed() {
                    status = "❌ Huella no válida"
                    tint = Color.Yellow
                }
            }
        )
    }

    val promptInfo = remember {
        BiometricPrompt.PromptInfo.Builder()
            .setTitle("Autenticación con Huella")
            .setSubtitle("Coloca tu dedo en el sensor")
            .setNegativeButtonText("Cancelar")
            .build()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            painter = painterResource(id = android.R.drawable.ic_lock_idle_lock),
            contentDescription = "Huella",
            tint = tint,
            modifier = Modifier.size(100.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(status, color = Color.Black)
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = { biometricPrompt.authenticate(promptInfo) }) {
            Text("Validar Huella")
        }
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedButton(onClick = { onCancel() }) {
            Text("Cancelar")
        }
    }
}