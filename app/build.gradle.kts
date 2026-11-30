plugins { id("com.android.application") }

android {
    namespace = "com.gk.audit"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.gk.audit"
        minSdk = 23
        targetSdk = 35
        versionCode = 2
        versionName = "2.0"
    }
}

dependencies {
    implementation("androidx.core:core:1.13.1")
}
