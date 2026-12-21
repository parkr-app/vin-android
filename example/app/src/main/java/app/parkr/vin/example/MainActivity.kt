package app.parkr.vin.example

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Bundle
import android.util.TypedValue
import android.view.Gravity
import android.widget.FrameLayout
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import app.parkr.vin.VinCameraView
import app.parkr.vin.VinResult

class MainActivity : ComponentActivity() {
  private lateinit var camera: VinCameraView
  private lateinit var readout: TextView

  private val requestCamera = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
    if (granted) camera.isActive = true else readout.text = "Camera permission is needed to scan VINs."
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    readout = TextView(this).apply {
      setTextColor(Color.WHITE)
      setBackgroundColor(Color.argb(200, 28, 28, 30))
      setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f)
      setPadding(32, 24, 32, 48)
      text = "Point the camera at a VIN label or barcode"
    }

    camera = VinCameraView(this).apply {
      onVin = { readout.text = describe(it) }
      onError = { readout.text = it.message }
    }

    setContentView(FrameLayout(this).apply {
      addView(camera, FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT)
      addView(readout, FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM))
    })

    if (checkSelfPermission(Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) camera.isActive = true
    else requestCamera.launch(Manifest.permission.CAMERA)
  }

  private fun describe(result: VinResult): String {
    val info = result.info
    return listOfNotNull(
      result.vin,
      listOfNotNull(info.make, info.country).joinToString(", ").ifEmpty { null },
      info.details?.let { listOfNotNull(it.modelYear, it.model, it.trim).joinToString(" ") }
        ?: info.modelYears.takeIf { it.isNotEmpty() }?.joinToString(" or ", prefix = "Model year "),
      if (info.checksumValid) "Check digit valid" else null,
    ).joinToString("\n")
  }
}
