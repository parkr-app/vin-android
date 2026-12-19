# VinKit for Android

On-device VIN scanner and decoder for Android. Reads VINs from printed text and from barcodes (Code 39, Code 128, Data Matrix, QR, PDF417) with bundled ML Kit models, checks them, and decodes the manufacturer, country and model year offline.

> Private preview. The release pipeline will publish `app.parkr:vin` to Maven Central.

```kotlin
implementation("app.parkr:vin:0.1.0")
```

```kotlin
val camera = VinCameraView(context)
camera.onVin = { result -> Log.d("VIN", "${result.vin} ${result.info.make} ${result.info.modelYears}") }
layout.addView(camera)

Vin.decode("WVWZZZ1KZ8W123456")
Vin.isValid("1HGCM82633A004352")
Vin.scanImage(context, photoUri)
```

Request the `CAMERA` permission before showing the view. Android 7.0 (API 24) or later.
