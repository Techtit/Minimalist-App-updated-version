package com.example.minimalistapp.tracking

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.PixelFormat
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.Image
import android.media.ImageReader
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.IBinder
import android.util.Base64
import android.util.Log
import androidx.core.app.NotificationCompat
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.*
import java.io.ByteArrayOutputStream

class ScreenshotService : Service() {

    companion object {
        const val ACTION_START = "ACTION_START"
        const val ACTION_CAPTURE = "ACTION_CAPTURE"
        const val ACTION_STOP = "ACTION_STOP"
        const val EXTRA_RESULT_CODE = "EXTRA_RESULT_CODE"
        const val EXTRA_RESULT_DATA = "EXTRA_RESULT_DATA"

        private const val TAG = "ScreenshotService"
        private const val PIXEL_DIFF_THRESHOLD = 0.15f   // 15% change required
        private const val MIN_OCR_TEXT_LENGTH = 20
        private const val CAPTURE_INTERVAL_MS = 5000L    // capture every 5 seconds

        private var mediaProjection: MediaProjection? = null
        var isRunning = false
            private set
    }

    private var virtualDisplay: VirtualDisplay? = null
    private var imageReader: ImageReader? = null
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private var previousFrameHash: Long = 0L

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> {
                if (!isRunning) {
                    startForegroundService()
                    val resultCode = intent.getIntExtra(EXTRA_RESULT_CODE, 0)
                    val resultData = intent.getParcelableExtra<Intent>(EXTRA_RESULT_DATA)
                    if (resultCode != 0 && resultData != null) {
                        initMediaProjection(resultCode, resultData)
                    }
                }
            }
            ACTION_CAPTURE -> {
                captureScreenshot()
            }
            ACTION_STOP -> {
                stopSelf()
            }
        }
        return START_NOT_STICKY
    }

    private fun startForegroundService() {
        isRunning = true
        val channelId = "ScreenshotServiceChannel"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId, "Social Monitoring Service",
                NotificationManager.IMPORTANCE_LOW
            )
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
        val notification = NotificationCompat.Builder(this, channelId)
            .setContentTitle("Digital Diet active")
            .setContentText("Monitoring social media feed metrics")
            .setSmallIcon(android.R.drawable.ic_menu_camera)
            .build()

        startForeground(2001, notification)
    }

    private fun initMediaProjection(resultCode: Int, resultData: Intent) {
        val mpm = getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
        mediaProjection = mpm.getMediaProjection(resultCode, resultData)

        // Mandatory callback registration for Android 14+ 
        mediaProjection?.registerCallback(object : MediaProjection.Callback() {
            override fun onStop() {
                virtualDisplay?.release()
                imageReader?.close()
                mediaProjection = null
            }
        }, null)

        val displayMetrics = resources.displayMetrics
        val width = displayMetrics.widthPixels
        val height = displayMetrics.heightPixels
        val density = displayMetrics.densityDpi

        imageReader = ImageReader.newInstance(width, height, PixelFormat.RGBA_8888, 2)

        virtualDisplay = mediaProjection?.createVirtualDisplay(
            "ScreenCapture",
            width, height, density,
            DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
            imageReader?.surface, null, null
        )

        // Start periodic capture so screenshots happen automatically
        startPeriodicCapture()
    }

    private var periodicCaptureJob: kotlinx.coroutines.Job? = null

    private fun startPeriodicCapture() {
        periodicCaptureJob?.cancel()
        periodicCaptureJob = scope.launch {
            // Small initial delay to let the virtual display initialize
            kotlinx.coroutines.delay(2000)
            while (isRunning && mediaProjection != null) {
                captureScreenshot()
                kotlinx.coroutines.delay(CAPTURE_INTERVAL_MS)
            }
        }
    }

    private fun captureScreenshot() {
        val image: Image? = imageReader?.acquireLatestImage()
        if (image != null) {
            val width = image.width
            val height = image.height
            val planes = image.planes
            val buffer = planes[0].buffer
            val pixelStride = planes[0].pixelStride
            val rowStride = planes[0].rowStride
            val rowPadding = rowStride - pixelStride * width

            val bitmap = Bitmap.createBitmap(
                width + rowPadding / pixelStride,
                height, Bitmap.Config.ARGB_8888
            )
            bitmap.copyPixelsFromBuffer(buffer)
            image.close()

            scope.launch {
                processImage(bitmap, width, height)
            }
        } else {
            Log.w(TAG, "No image available")
        }
    }

    private suspend fun processImage(bitmap: Bitmap, originalWidth: Int, originalHeight: Int) = withContext(Dispatchers.Default) {
        // 1. Crop to actual width (removes row padding)
        val croppedBitmap = Bitmap.createBitmap(bitmap, 0, 0, originalWidth, originalHeight)

        // 2. Pixel differencer — compute a fast hash and compare
        val currentHash = computeFrameHash(croppedBitmap)
        val diff = if (previousFrameHash == 0L) 1.0f else {
            val xor = currentHash xor previousFrameHash
            java.lang.Long.bitCount(xor) / 64f
        }
        previousFrameHash = currentHash

        if (diff < PIXEL_DIFF_THRESHOLD) {
            Log.d(TAG, "Pixel diff ${(diff * 100).toInt()}% < 15%. Dropping duplicate frame.")
            croppedBitmap.recycle()
            bitmap.recycle()
            return@withContext
        }

        // 3. Resize to 720p max
        val targetHeight = 1280
        val aspectRatio = croppedBitmap.width.toFloat() / croppedBitmap.height.toFloat()
        val targetWidth = (targetHeight * aspectRatio).toInt()
        val resizedBitmap = Bitmap.createScaledBitmap(croppedBitmap, targetWidth, targetHeight, true)

        // 4. Run ML Kit OCR on the resized bitmap
        try {
            val ocrText = runOcr(resizedBitmap)
            if (ocrText.length >= MIN_OCR_TEXT_LENGTH) {
                Log.d(TAG, "OCR extracted ${ocrText.length} chars. Sending text instead of image.")
                val now = System.currentTimeMillis()
                val dwell = (now - SessionManager.lastCaptureTimeMs) / 1000f
                SessionManager.lastCaptureTimeMs = now
                SessionManager.addOcrPost(ocrText, dwell)
                resizedBitmap.recycle()
                croppedBitmap.recycle()
                bitmap.recycle()
                return@withContext
            }
        } catch (e: Exception) {
            Log.w(TAG, "OCR failed, falling back to screenshot", e)
        }

        // 5. Fallback: compress to JPEG 50% and Base64 encode
        val outputStream = ByteArrayOutputStream()
        resizedBitmap.compress(Bitmap.CompressFormat.JPEG, 50, outputStream)
        val byteArray = outputStream.toByteArray()
        val base64 = Base64.encodeToString(byteArray, Base64.NO_WRAP)

        Log.d(TAG, "Screenshot fallback: ${base64.length} chars")
        SessionManager.addScreenshot(base64)

        resizedBitmap.recycle()
        croppedBitmap.recycle()
        bitmap.recycle()
    }

    /**
     * Compute a fast perceptual hash of a bitmap by sampling pixels.
     */
    private fun computeFrameHash(bitmap: Bitmap): Long {
        val sampleSize = 8
        val scaled = Bitmap.createScaledBitmap(bitmap, sampleSize, sampleSize, true)
        var totalGray = 0L
        val grayValues = IntArray(sampleSize * sampleSize)

        for (y in 0 until sampleSize) {
            for (x in 0 until sampleSize) {
                val pixel = scaled.getPixel(x, y)
                val gray = (0.299 * ((pixel shr 16) and 0xFF) +
                            0.587 * ((pixel shr 8) and 0xFF) +
                            0.114 * (pixel and 0xFF)).toInt()
                grayValues[y * sampleSize + x] = gray
                totalGray += gray
            }
        }
        scaled.recycle()

        val avgGray = totalGray / (sampleSize * sampleSize)
        var hash = 0L
        for (i in grayValues.indices) {
            if (grayValues[i] >= avgGray) {
                hash = hash or (1L shl i)
            }
        }
        return hash
    }

    /**
     * Run ML Kit text recognition on a bitmap synchronously via suspendCancellableCoroutine.
     */
    private suspend fun runOcr(bitmap: Bitmap): String = suspendCancellableCoroutine { cont ->
        val recognizer = TextRecognition.getClient(TextRecognizerOptions.Builder().build())
        val inputImage = InputImage.fromBitmap(bitmap, 0)

        recognizer.process(inputImage)
            .addOnSuccessListener { visionText ->
                cont.resume(visionText.text) {}
            }
            .addOnFailureListener { e ->
                cont.resume("") {}
            }
    }

    override fun onDestroy() {
        super.onDestroy()
        isRunning = false
        periodicCaptureJob?.cancel()
        virtualDisplay?.release()
        imageReader?.close()
        mediaProjection?.stop()
        mediaProjection = null
        scope.cancel()
    }
}
