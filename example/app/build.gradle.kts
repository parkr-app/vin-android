plugins {
  id("com.android.application")
  id("org.jetbrains.kotlin.android")
}

android {
  namespace = "app.parkr.vin.example"
  compileSdk = 36

  defaultConfig {
    applicationId = "app.parkr.vin.example"
    minSdk = 24
    targetSdk = 36
    versionCode = 1
    versionName = "1.0"
  }

  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
  }
}

kotlin {
  jvmToolchain(17)
}

dependencies {
  implementation("app.parkr:vin:0.1.0")
  implementation("app.parkr:vin-db:0.1.0")
  implementation("androidx.activity:activity-ktx:1.10.1")
}
