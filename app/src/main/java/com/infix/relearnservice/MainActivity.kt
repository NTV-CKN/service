package com.infix.relearnservice

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModelProvider
import androidx.work.Constraints
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.bumptech.glide.Glide
import com.infix.relearnservice.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private lateinit var workManager: WorkManager
    private lateinit var binding: ActivityMainBinding
    private lateinit var viewmodel: CompressPhotoViewmodel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        workManager = WorkManager.getInstance(this)
        viewmodel = ViewModelProvider(
            this,
            ViewmodelFactory(workManager)
        )[CompressPhotoViewmodel::class.java]
        //img uncompress
        viewmodel.uncompressUri.observe(this) { uri ->
            Glide.with(this)
                .load(uri)
                .into(binding.imgUncompress)
        }
        //img compress
        viewmodel.compressPath.observe(this) { path ->
            Glide.with(this)
                .load(path)
                .into(binding.imgCompressed)
        }
        //id
        viewmodel.workStatus.observe(this) {
            it?.let { workInfo ->
                if (workInfo.state.isFinished)
                    viewmodel.setCompressPath(workInfo.outputData.getString(CompressPhotoWorker.PATH_DEST_IMAGE_COMPRESSED))
            }
        }
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        setIntent(intent)
        val uriSrc = intent?.getParcelableExtra<Uri>(Intent.EXTRA_STREAM) ?: return
        val workRequest = OneTimeWorkRequestBuilder<CompressPhotoWorker>()
            .setConstraints(
                Constraints(requiresStorageNotLow = true)
            ).setInputData(
                workDataOf(
                    CompressPhotoWorker.SIZE_COMPRESS_THRESHOLD to 20 * 1024,
                    CompressPhotoWorker.URI_SOURCE_IMAGE to uriSrc.toString()
                )
            ).build()
        viewmodel.setUncompressUri(uriSrc)
        viewmodel.setWorkInfoId(workRequest.id)
        workManager.enqueue(workRequest)
    }
}