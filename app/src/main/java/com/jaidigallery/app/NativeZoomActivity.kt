package com.jaidigallery.app

import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowInsetsControllerCompat
import com.davemorrissey.labs.subscaleview.ImageSource
import com.davemorrissey.labs.subscaleview.SubsamplingScaleImageView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale

/**
 * Full-resolution tile-based deep zoom viewer powered by SubsamplingScaleImageView 3.10.0.
 * Safely handles RAW (ExifInterface), TIFF (Android-TiffBitmapFactory), and OOM/corrupt files
 * on Dispatchers.IO with a clean fallback icon.
 */
class NativeZoomActivity : AppCompatActivity() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private lateinit var zoomView: SubsamplingScaleImageView
    private lateinit var fallbackView: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = Color.BLACK
        window.navigationBarColor = Color.BLACK
        WindowInsetsControllerCompat(window, window.decorView).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = false
        }

        setContentView(R.layout.activity_native_zoom)
        zoomView = findViewById(R.id.zoomImageView)
        fallbackView = findViewById(R.id.fallbackImageView)
        findViewById<ImageButton>(R.id.btnCloseZoom).setOnClickListener { finish() }

        zoomView.setMaxScale(8.0f)
        zoomView.setDoubleTapZoomScale(2.5f)
        zoomView.setDoubleTapZoomStyle(SubsamplingScaleImageView.ZOOM_FOCUS_CENTER)
        zoomView.setPanLimit(SubsamplingScaleImageView.PAN_LIMIT_INSIDE)
        zoomView.setMinimumScaleType(SubsamplingScaleImageView.SCALE_TYPE_CENTER_INSIDE)
        zoomView.setOrientation(SubsamplingScaleImageView.ORIENTATION_USE_EXIF)
        zoomView.setOnImageEventListener(object : SubsamplingScaleImageView.DefaultOnImageEventListener() {
            override fun onImageLoadError(e: Exception?) {
                showFallback()
            }
        })

        val filePath = intent.getStringExtra(EXTRA_FILE_PATH)
        if (filePath.isNullOrBlank()) {
            showFallback()
            return
        }

        loadMediaSafely(filePath)
    }

    private fun loadMediaSafely(path: String) {
        scope.launch {
            try {
                val file = File(path)
                if (!file.exists() || !file.canRead()) {
                    showFallback()
                    return@launch
                }
                val ext = file.extension.lowercase(Locale.ROOT)
                if (SafeMediaDecoder.needsNativePreviewBridge(ext) || SafeMediaDecoder.isSvgExtension(ext)) {
                    val bmp = withContext(Dispatchers.IO) {
                        SafeMediaDecoder.decodeBitmapForFullView(path, 2560)
                    }
                    if (bmp != null) {
                        zoomView.setImage(ImageSource.bitmap(bmp))
                    } else {
                        showFallback()
                    }
                } else {
                    zoomView.setImage(ImageSource.uri(Uri.fromFile(file)))
                }
            } catch (_: Throwable) {
                showFallback()
            }
        }
    }

    private fun showFallback() {
        try {
            zoomView.visibility = View.GONE
            fallbackView.visibility = View.VISIBLE
            fallbackView.setImageResource(R.drawable.ic_media_fallback)
        } catch (_: Throwable) {
        }
    }

    override fun onDestroy() {
        scope.cancel()
        try {
            zoomView.recycle()
        } catch (_: Throwable) {
        }
        super.onDestroy()
    }

    companion object {
        const val EXTRA_FILE_PATH = "extra_file_path"
    }
}
