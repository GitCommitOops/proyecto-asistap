package com.example.login_app.ui.face

import android.app.Application
import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
class FaceCaptureViewModelFactory(private val application: Application) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(FaceCaptureViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return FaceCaptureViewModel(application) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
//class FaceCaptureViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
//    override fun <T : ViewModel> create(modelClass: Class<T>): T {
//        if (modelClass.isAssignableFrom(FaceCaptureViewModel::class.java)) {
//            @Suppress("UNCHECKED_CAST")
//            return FaceCaptureViewModel(context) as T
//        }
//        throw IllegalArgumentException("Unknown ViewModel class")
//    }
//}
