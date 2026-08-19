package com.exiels.tessera.ui.skincare

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.exiels.tessera.data.database.AppDatabase
import com.exiels.tessera.data.repository.SkincareRepository

class SkincareViewModelFactory(private val application: Application) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SkincareViewModel::class.java)) {
            val database = AppDatabase.getInstance(application)
            val repository = SkincareRepository(database.skincareDao())
            @Suppress("UNCHECKED_CAST")
            return SkincareViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
