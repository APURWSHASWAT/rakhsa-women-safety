package com.example.util

import android.content.Context
import android.hardware.camera2.CameraManager
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.SoundPool
import android.media.ToneGenerator
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SirenHelper(private val context: Context) {
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private var toneGenerator: ToneGenerator? = null

    private val _isSirenActive = MutableStateFlow(false)
    val isSirenActive: StateFlow<Boolean> = _isSirenActive.asStateFlow()

    private var sirenJob: Job? = null
    private var flashJob: Job? = null

    fun startSiren() {
        if (_isSirenActive.value) return
        _isSirenActive.value = true

        // Set volume to max for alarm stream
        val maxVol = audioManager.getStreamMaxVolume(AudioManager.STREAM_ALARM)
        audioManager.setStreamVolume(AudioManager.STREAM_ALARM, maxVol, 0)

        toneGenerator = ToneGenerator(AudioManager.STREAM_ALARM, 100)

        sirenJob = CoroutineScope(Dispatchers.Default).launch {
            while (_isSirenActive.value) {
                try {
                    toneGenerator?.startTone(ToneGenerator.TONE_CDMA_EMERGENCY_RINGBACK, 1000)
                    delay(1100)
                } catch (e: Exception) {
                    Log.e("SirenHelper", "Tone error: ${e.message}")
                    break
                }
            }
        }

        startStrobeFlash()
    }

    fun stopSiren() {
        _isSirenActive.value = false
        sirenJob?.cancel()
        sirenJob = null
        try {
            toneGenerator?.stopTone()
            toneGenerator?.release()
            toneGenerator = null
        } catch (e: Exception) {
            Log.e("SirenHelper", "Error releasing tone generator: ${e.message}")
        }
        stopStrobeFlash()
    }

    private fun startStrobeFlash() {
        flashJob = CoroutineScope(Dispatchers.Default).launch {
            val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager
            val cameraId = try {
                cameraManager?.cameraIdList?.firstOrNull()
            } catch (e: Exception) {
                null
            }

            if (cameraManager != null && cameraId != null) {
                var flashOn = false
                while (_isSirenActive.value) {
                    try {
                        flashOn = !flashOn
                        cameraManager.setTorchMode(cameraId, flashOn)
                        delay(250)
                    } catch (e: Exception) {
                        break
                    }
                }
                try {
                    cameraManager.setTorchMode(cameraId, false)
                } catch (e: Exception) {
                    // ignore
                }
            }
        }
    }

    private fun stopStrobeFlash() {
        flashJob?.cancel()
        flashJob = null
        try {
            val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager
            val cameraId = cameraManager?.cameraIdList?.firstOrNull()
            if (cameraManager != null && cameraId != null) {
                cameraManager.setTorchMode(cameraId, false)
            }
        } catch (e: Exception) {
            // ignore
        }
    }
}
