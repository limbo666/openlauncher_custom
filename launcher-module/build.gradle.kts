// NWD radio service contract + launcher API (source-module form).
// Plugin versions are managed by the root build (AGP 9.1.1 with built-in Kotlin).
plugins { id("com.android.library") }

android {
    namespace = "org.nwdradio.launcher"
    compileSdk = 36
    // The library itself uses no SDK-33+ APIs — the app keeps minSdk 21 and
    // gates all NWD radio access at runtime (SDK_INT >= 33 + package present).
    defaultConfig { minSdk = 21 }
    buildFeatures { aidl = true }
}
