package com.novaapp.mddgfjaef

import android.Manifest
import android.content.Context
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.graphics.SurfaceTexture
import android.hardware.camera2.CameraCaptureSession
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraDevice
import android.hardware.camera2.CameraManager
import android.hardware.camera2.CaptureRequest
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.TypedValue
import android.view.Gravity
import android.view.Surface
import android.view.TextureView
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    private lateinit var textureView: TextureView
    private lateinit var filterOverlayView: ImageView
    private lateinit var lastPhotoPreview: ImageView
    private lateinit var countText: TextView
    private lateinit var flashBtn: Button
    private lateinit var filterBtn: Button
    private lateinit var prefs: SharedPreferences

    private var cameraDevice: CameraDevice? = null
    private var captureSession: CameraCaptureSession? = null
    private var isFlashOn = false
    private var currentFilterIndex = 0
    private var photoCount = 0

    private val filters = arrayOf("স্বাভাবিক", "সাদাকালো", "সেপিয়া")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = getSharedPreferences("camera_prefs", Context.MODE_PRIVATE)
        photoCount = prefs.getInt("photo_count", 0)

        val rootLayout = FrameLayout(this).apply {
            setBackgroundColor(Color.BLACK)
        }

        textureView = TextureView(this).apply {
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        }
        rootLayout.addView(textureView)

        filterOverlayView = ImageView(this).apply {
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
            visibility = View.GONE
        }
        rootLayout.addView(filterOverlayView)

        // Top Control Bar
        val topBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(Color.parseColor("#99000000"))
            setPadding(32, 48, 32, 24)
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.TOP
            )
        }

        flashBtn = Button(this).apply {
            text = getString(R.string.flash_off)
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor("#444444"))
            setOnClickListener { toggleFlash() }
        }
        topBar.addView(flashBtn)

        countText = TextView(this).apply {
            text = getString(R.string.captured_count, photoCount)
            setTextColor(Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        topBar.addView(countText)

        filterBtn = Button(this).apply {
            text = filters[currentFilterIndex]
            setTextColor(Color.BLACK)
            setBackgroundColor(Color.parseColor("#00E676"))
            setOnClickListener { switchFilter() }
        }
        topBar.addView(filterBtn)
        rootLayout.addView(topBar)

        // Bottom Control Bar
        val bottomBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(Color.parseColor("#CC121212"))
            setPadding(32, 32, 32, 48)
            gravity = Gravity.CENTER
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM
            )
        }

        lastPhotoPreview = ImageView(this).apply {
            layoutParams = LinearLayout.LayoutParams(140, 140).apply {
                marginEnd = 40
            }
            setBackgroundResource(R.drawable.ic_thumb_bg)
            scaleType = ImageView.ScaleType.CENTER_CROP
        }
        bottomBar.addView(lastPhotoPreview)

        val captureButton = ImageButton(this).apply {
            layoutParams = LinearLayout.LayoutParams(160, 160)
            setBackgroundResource(R.drawable.ic_shutter)
            setOnClickListener { takePhoto() }
        }
        bottomBar.addView(captureButton)

        val spaceHolder = View(this).apply {
            layoutParams = LinearLayout.LayoutParams(140, 140).apply {
                marginStart = 40
            }
        }
        bottomBar.addView(spaceHolder)

        rootLayout.addView(bottomBar)
        setContentView(rootLayout)

        textureView.surfaceTextureListener = object : TextureView.SurfaceTextureListener {
            override fun onSurfaceTextureAvailable(surface: SurfaceTexture, width: Int, height: Int) {
                checkPermissionAndOpen()
            }
            override fun onSurfaceTextureSizeChanged(surface: SurfaceTexture, width: Int, height: Int) {}
            override fun onSurfaceTextureDestroyed(surface: SurfaceTexture): Boolean = true
            override fun onSurfaceTextureUpdated(surface: SurfaceTexture) {}
        }
    }

    private fun checkPermissionAndOpen() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.CAMERA), 101)
        } else {
            openCamera()
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 101 && grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            openCamera()
        } else {
            Toast.makeText(this, getString(R.string.camera_permission_required), Toast.LENGTH_LONG).show()
        }
    }

    private fun openCamera() {
        val manager = getSystemService(Context.CAMERA_SERVICE) as CameraManager
        try {
            val cameraId = manager.cameraIdList.firstOrNull { id ->
                val chars = manager.getCameraCharacteristics(id)
                chars.get(CameraCharacteristics.LENS_FACING) == CameraCharacteristics.LENS_FACING_BACK
            } ?: manager.cameraIdList[0]

            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                manager.openCamera(cameraId, object : CameraDevice.StateCallback() {
                    override fun onOpened(camera: CameraDevice) {
                        cameraDevice = camera
                        startPreview()
                    }
                    override fun onDisconnected(camera: CameraDevice) {
                        camera.close()
                        cameraDevice = null
                    }
                    override fun onError(camera: CameraDevice, error: Int) {
                        camera.close()
                        cameraDevice = null
                    }
                }, Handler(Looper.getMainLooper()))
            }
        } catch (_: Exception) {}
    }

    private fun startPreview() {
        val device = cameraDevice ?: return
        val texture = textureView.surfaceTexture ?: return
        texture.setDefaultBufferSize(1080, 1920)
        val surface = Surface(texture)

        try {
            val builder = device.createCaptureRequest(CameraDevice.TEMPLATE_PREVIEW).apply {
                addTarget(surface)
                if (isFlashOn) {
                    set(CaptureRequest.FLASH_MODE, CaptureRequest.FLASH_MODE_TORCH)
                } else {
                    set(CaptureRequest.FLASH_MODE, CaptureRequest.FLASH_MODE_OFF)
                }
            }
            device.createCaptureSession(listOf(surface), object : CameraCaptureSession.StateCallback() {
                override fun onConfigured(session: CameraCaptureSession) {
                    captureSession = session
                    session.setRepeatingRequest(builder.build(), null, Handler(Looper.getMainLooper()))
                }
                override fun onConfigureFailed(session: CameraCaptureSession) {}
            }, Handler(Looper.getMainLooper()))
        } catch (_: Exception) {}
    }

    private fun toggleFlash() {
        isFlashOn = !isFlashOn
        flashBtn.text = if (isFlashOn) getString(R.string.flash_on) else getString(R.string.flash_off)
        startPreview()
    }

    private fun switchFilter() {
        currentFilterIndex = (currentFilterIndex + 1) % filters.size
        filterBtn.text = filters[currentFilterIndex]
        applyFilterToView()
    }

    private fun applyFilterToView() {
        val paint = Paint()
        when (currentFilterIndex) {
            0 -> {
                textureView.setLayerType(View.LAYER_TYPE_NONE, null)
            }
            1 -> {
                val matrix = ColorMatrix().apply { setSaturation(0f) }
                paint.colorFilter = ColorMatrixColorFilter(matrix)
                textureView.setLayerType(View.LAYER_TYPE_HARDWARE, paint)
            }
            2 -> {
                val matrix = ColorMatrix().apply {
                    set(floatArrayOf(
                        0.393f, 0.769f, 0.189f, 0f, 0f,
                        0.349f, 0.686f, 0.168f, 0f, 0f,
                        0.272f, 0.534f, 0.131f, 0f, 0f,
                        0f, 0f, 0f, 1f, 0f
                    ))
                }
                paint.colorFilter = ColorMatrixColorFilter(matrix)
                textureView.setLayerType(View.LAYER_TYPE_HARDWARE, paint)
            }
        }
    }

    private fun takePhoto() {
        val bitmap = textureView.bitmap ?: return
        val filteredBitmap = applyEffect(bitmap, currentFilterIndex)
        lastPhotoPreview.setImageBitmap(filteredBitmap)

        photoCount++
        prefs.edit().putInt("photo_count", photoCount).apply()
        countText.text = getString(R.string.captured_count, photoCount)
        Toast.makeText(this, getString(R.string.photo_saved), Toast.LENGTH_SHORT).show()
    }

    private fun applyEffect(src: Bitmap, filterType: Int): Bitmap {
        if (filterType == 0) return src
        val config = src.config ?: Bitmap.Config.ARGB_8888
        val result = Bitmap.createBitmap(src.width, src.height, config)
        val canvas = Canvas(result)
        val paint = Paint()
        val matrix = ColorMatrix()
        if (filterType == 1) {
            matrix.setSaturation(0f)
        } else if (filterType == 2) {
            matrix.set(floatArrayOf(
                0.393f, 0.769f, 0.189f, 0f, 0f,
                0.349f, 0.686f, 0.168f, 0f, 0f,
                0.272f, 0.534f, 0.131f, 0f, 0f,
                0f, 0f, 0f, 1f, 0f
            ))
        }
        paint.colorFilter = ColorMatrixColorFilter(matrix)
        canvas.drawBitmap(src, 0f, 0f, paint)
        return result
    }

    override fun onDestroy() {
        super.onDestroy()
        captureSession?.close()
        cameraDevice?.close()
    }
}