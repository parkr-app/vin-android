pluginManagement {
  repositories {
    google()
    mavenCentral()
    gradlePluginPortal()
  }
}

dependencyResolutionManagement {
  repositories {
    google()
    mavenCentral()
    providers.gradleProperty("vinMavenRepo").orNull?.let { maven { url = uri(it) } }
  }
}

rootProject.name = "vin-android-example"
include(":app")
