package com.infix.relearnservice

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.work.WorkManager

class ViewmodelFactory(
    private val workManager: WorkManager
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CompressPhotoViewmodel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return CompressPhotoViewmodel(workManager) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}