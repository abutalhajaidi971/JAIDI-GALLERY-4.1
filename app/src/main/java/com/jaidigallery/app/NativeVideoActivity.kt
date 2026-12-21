package com.jaidigallery.app

import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.WindowManager
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowInsetsControllerCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import java.io.File

/**
 * 100% Offline Media3 ExoPlayer video activity supporting all 7 declared video containers:
 * mp4, mkv, webm, mov, 3gp, m4v, ts.
 */
class NativeVideoActivity : AppCompatActivity() {

    private var player: ExoPlayer? = null
    private lateinit var playerView: PlayerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        window.statusBarColor = Color.BLACK
        window.navigationBarColor = Color.BLACK
        WindowInsetsControllerCompat(window, window.decorView).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = false
        }

        setContentView(R.layout.activity_native_video)
        playerView = findViewById(R.id.playerView)
        findViewById<ImageButton>(R.id.btnCloseVideo).setOnClickListener { finish() }

        val filePath = intent.getStringExtra(EXTRA_FILE_PATH)
        if (filePath.isNullOrBlank()) {
            Toast.makeText(this, "Video path missing", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        val file = File(filePath)
        if (!file.exists() || !file.canRead()) {
            Toast.makeText(this, "Cannot read video file", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        initPlayer(Uri.fromFile(file))
    }

    private fun initPlayer(uri: Uri) {
        try {
            val exo = ExoPlayer.Builder(this).build()
            exo.addListener(object : Player.Listener {
                override fun onPlayerError(error: PlaybackException) {
                    Toast.makeText(
                        this@NativeVideoActivity,
                        "Unsupported video codec on this device",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
            playerView.player = exo
            exo.setMediaItem(MediaItem.fromUri(uri))
            exo.prepare()
            exo.playWhenReady = true
            player = exo
        } catch (_: Throwable) {
            Toast.makeText(this, "Unable to initialize video player", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    override fun onPause() {
        super.onPause()
        player?.pause()
    }

    override fun onDestroy() {
        try {
            playerView.player = null
            player?.release()
        } catch (_: Throwable) {
        }
        player = null
        super.onDestroy()
    }

    companion object {
        const val EXTRA_FILE_PATH = "extra_file_path"
    }
}
