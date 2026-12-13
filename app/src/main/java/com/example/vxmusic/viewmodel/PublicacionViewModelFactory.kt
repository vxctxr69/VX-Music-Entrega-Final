package com.example.vxmusic.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.vxmusic.repositorio.PublicacionRepository

class PublicacionViewModelFactory(
    private val repository: PublicacionRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PublicacionViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return PublicacionViewModel(repository) as T
        }

        throw IllegalArgumentException("ViewModel desconocido")
    }
}

