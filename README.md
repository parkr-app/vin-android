# VinKit for Android

On-device VIN scanner and decoder for Android apps written in Kotlin. Reads VINs from printed text and barcodes, checks them and decodes them offline. VinKit is the native SDK behind [react-native-vin](https://github.com/parkr-app/react-native-vin); one license key works for both.

<p align="center">
  <img src="https://vin.parkr.app/screenshots/android-barcode-honda.webp" width="200" alt="Android: a live scan reads the VIN barcode on a Honda label">
  <img src="https://vin.parkr.app/screenshots/android-decode-volkswagen.webp" width="200" alt="Android: a typed Volkswagen VIN decoded to make, factory and model year">
</p>
<p align="center"><sub>The Honda label is a sample.</sub></p>

- Fully offline, runs on the device: bundled ML Kit models for text, plus barcodes (Code 39, Code 128, Data Matrix, QR, PDF417)
- Validates the check digit and repairs common misreads (`8`/`B`, `5`/`S`, `0`/`D`…) where the check digit allows it
- Combines reads from several frames before reporting a VIN, so blurry frames don't produce wrong VINs
- Offline decoding: region, country, manufacturer, make, vehicle type, model year, plant and serial number
- Live boxes over the camera preview, zoom, torch and a scan area
- VINs in photos

**The basic scanner is free, also in production.** PRO features need a license key in release builds and work without one in debuggable builds. A release build needs a key on an emulator too. Get a key at [vin.parkr.app](https://vin.parkr.app/?utm_source=readme-android).

## Installation

```kotlin
repositories {
  mavenCentral()
}

dependencies {
  implementation("app.parkr:vin:0.1.1")
}
```

Requires Android 7.0 (API 24). The ML Kit models are bundled, so Google Play services is not needed. Add your key to `AndroidManifest.xml`:

```xml
<meta-data android:name="app.parkr.vin.LICENSE_KEY" android:value="eyJ2Ijox..." />
```

## Example app

[`example/`](example) is a minimal Kotlin app: a full-screen camera view that shows the VIN it reads and what it decodes. Open it in Android Studio, or run `./gradlew :app:installDebug` in `example/` with a phone connected.

## Live camera

```kotlin
val camera = VinCameraView(context).apply {
  onVin = { result -> Log.i("vin", "${result.vin} ${result.info.make} ${result.info.modelYears}") }
  onError = { error -> Log.w("vin", "${error.code.value}: ${error.message}") }
}
container.addView(camera)
camera.isActive = true
```

The view follows the activity lifecycle by itself. Request the `CAMERA` permission before setting `isActive`.

`onVin` fires once per VIN when several reads agree; the same VIN is reported again only after it has been out of view for 3 seconds. Each `VinResult` has `vin`, `source` (`TEXT` or `BARCODE`), `checksumValid`, the decoded `info`, and for camera results `box` (fractions of the upright frame), `frameWidth` and `frameHeight`.

`VinCameraView` properties: `isActive`, `scansText`, `scansBarcodes`, `showFps`, `mockImage` (an image to scan instead of the camera, for the emulator), and the PRO properties `zoom`, `torch`, `throttle` (minimum milliseconds between `onVin` calls, 100 by default; scanning and boxes are not slowed), `region` and `overlayStyle`. Turning off `showOverlay` or `showRegion` is PRO.

```kotlin
camera.zoom = 2.0
camera.region = RectF(0.05f, 0.12f, 0.95f, 0.37f)
camera.overlayStyle = VinOverlayStyle(boxColor = Color.YELLOW, labelFontSize = 15f)
```

## Decoding

```kotlin
val info = Vin.decode("WVWZZZ1KZ8W123456")
Vin.isValid("1HGCM82633A004352")
Vin.findInText("VIN: WVW ZZZ 1K Z8W 123456")
```

Model year: position 10 repeats every 30 years. VinKit picks the cycle from position 7 for North American VINs and for VINs with a valid check digit; otherwise `modelYears` lists every possible year, newest first.

## Offline vehicle database (PRO)

Without it, decoding gives the make, country, model year and plant code. The optional database, about 1.9 MB, adds a `details` object with the model, series, trim, body, engine, fuel, transmission, drive and factory. It is read by the native SDK and never goes online. It covers vehicles sold in the US, of every type; for other vehicles `details` is missing. PRO feature: it needs a license key in release builds.

Add one dependency. VinKit finds it by itself:

```kotlin
implementation("app.parkr:vin-db:0.1.1")
```

```kotlin
val details = Vin.decode("1HGCM82633A004352")?.details
println("${details?.model} ${details?.trim}")
```

## Photos (PRO)

```kotlin
val results = Vin.scanImage(context, uri.toString())
```

Run it off the main thread.

## Telemetry

```kotlin
Vin.setTelemetryEnabled(false)
```

Runtime telemetry sends at most one anonymous report per day per device: app id and version, OS and SDK versions, build type, license state and disabled PRO features. It never includes device or user identifiers, images or VINs. It is on by default without a license and off with one; set the `app.parkr.vin.TELEMETRY_ENABLED` meta-data to change the default.

VinKit is licensed under the [Parkr VIN SDK License Agreement](LICENSE.md). Third-party data: [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).

## Platforms

One license key covers your app on every platform.

| Platform | Package | Repository |
| --- | --- | --- |
| Expo and React Native | react-native-vin | [parkr-app/react-native-vin](https://github.com/parkr-app/react-native-vin) |
| iOS (Swift) | VinKit | [parkr-app/vin-ios](https://github.com/parkr-app/vin-ios) |
| Android (Kotlin) | app.parkr:vin | [parkr-app/vin-android](https://github.com/parkr-app/vin-android) |
| Flutter | flutter_vin | [parkr-app/flutter_vin](https://github.com/parkr-app/flutter_vin) |
| Capacitor | capacitor-vin | [parkr-app/capacitor-vin](https://github.com/parkr-app/capacitor-vin) |
