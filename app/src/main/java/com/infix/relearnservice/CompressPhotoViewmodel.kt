package com.infix.relearnservice

import android.net.Uri
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.switchMap
import androidx.work.WorkInfo
import androidx.work.WorkManager
import java.util.UUID

class CompressPhotoViewmodel(private val workManager: WorkManager) : ViewModel() {
    private val _workInfoId: MutableLiveData<UUID?> = MutableLiveData(null)
    //remove old livedata and connect callback observe to new livedata
    val workStatus: LiveData<WorkInfo?> = _workInfoId.switchMap { id ->
        if (id == null) {
            MutableLiveData(null)
        } else {
            workManager.getWorkInfoByIdLiveData(id)
        }
    }
    private val _uncompressUri: MutableLiveData<Uri?> = MutableLiveData(null)
    val uncompressUri: LiveData<Uri?> = _uncompressUri

    private val _compressPath: MutableLiveData<String?> = MutableLiveData(null)
    val compressPath: LiveData<String?> = _compressPath

    fun setWorkInfoId(id: UUID) {
        _workInfoId.value = id
    }

    fun setUncompressUri(uri: Uri) {
        _uncompressUri.value = uri
    }

    fun setCompressPath(path: String?) {
        _compressPath.value = path
    }
}