# NWD radio launcher integration

This Android library packages the G5 radio service contract, FM controls, Europe region validation and manual tuning view. The diagnostic app was hardware-tested on the G5. This library packages that behavior with a launcher API and callback-first confirmation for DX/LOC and Return to FM.

## Add the source module

Copy this directory to `<launcher>/launcher-module`. In the launcher's root `settings.gradle.kts` add:

```kotlin
include(":launcher-module")
```

In the launcher's application module `build.gradle.kts` add:

```kotlin
dependencies {
    implementation(project(":launcher-module"))
}
```

The standalone build uses Gradle 9.4.1, Android Gradle Plugin 9.1.1 with built-in Kotlin, compile SDK 36 and minimum SDK 33. If the launcher already manages the Android plugin version in its root build, use the same version for both modules and remove the explicit plugin version from the library's build file. With a pre-9 AGP setup, also apply the launcher's Kotlin Android plugin to the library. Keep AIDL enabled in the library. Use the source module or the AAR as your dependency to avoid duplicate Binder classes.

For the local AAR route, run `gradlew.bat assembleRelease` from this directory, copy `build/outputs/aar/nwd-radio-launcher-release.aar` into the launcher's `app/libs`, and declare:

```kotlin
dependencies {
    implementation(files("libs/nwd-radio-launcher-release.aar"))
}
```

A file-based AAR consumer needs Kotlin stdlib on its runtime classpath, as supplied by a Kotlin Android launcher. The AAR and source dependency both merge these package-visibility declarations into the app manifest:

```xml
<queries>
    <package android:name="com.nwd.radio.service" />
    <package android:name="com.nwd.kernel" />
</queries>
```

The library declares no app permissions. Region validation reads the live radio bounds and reads firmware region ID 0 when the setting is available. It uses the existing firmware region without writing to it.

## Connect the controls

Create and use the controller on the Android main thread. Its state callback runs on the main thread. Bind when the radio UI starts, unbind when that UI stops, and call `close()` when the owner is destroyed. A controller can bind again after unbind. Close ends its lifetime and releases an audio source requested through that instance. Scope it to a longer-lived launcher owner if the radio should keep playing after its screen closes.

```kotlin
import android.app.Activity
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import org.nwdradio.launcher.ManualTuneBar
import org.nwdradio.launcher.NwdRadioController

class RadioActivity : Activity() {
    private lateinit var radio: NwdRadioController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val layout = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val returnToFm = Button(this).apply { text = "Return to FM" }
        val tuneBar = ManualTuneBar(this) { frequency -> radio.tune(frequency) }

        radio = NwdRadioController(this, onState = { state ->
            tuneBar.showStation(state)
            returnToFm.isEnabled = state.connected && state.isAm && !state.returningToFm
        })
        returnToFm.setOnClickListener { radio.returnToFm() }
        returnToFm.isEnabled = false
        layout.addView(tuneBar, LinearLayout.LayoutParams(-1, -2))
        layout.addView(returnToFm)
        setContentView(layout)
    }

    override fun onStart() {
        super.onStart()
        radio.bind()
    }

    override fun onStop() {
        radio.unbind()
        super.onStop()
    }

    override fun onDestroy() {
        radio.close()
        super.onDestroy()
    }
}
```

Use `radio.state` to initialize launcher UI from the current snapshot. `RadioState` includes connection status, band, frequency, RDS PS/PTY, region ID, Europe bounds match, MCU source, and DX/LOC. Band indices 0–2 are FM and 3–4 are AM. The frequency uses the firmware integer units: FM 95.20 MHz is 9520 and AM 522 kHz is 522.

- Set audio routing explicitly with `setAudioSource(true)` after connecting. Call `setAudioSource(false)` to switch back to Android source after requesting radio audio.
- Wire `seekUp()`, `seekDown()`, `stepUp()`, `stepDown()`, `nextPreset()` and `prevPreset()` to FM controls. The preset methods follow stock Radio's Binder calls. Preset navigation still needs an in-car check with the launcher.
- `tune(frequency)` accepts FM 8750 through 10800 in increments of 5. `ManualTuneBar` sends a single request on release and follows station callbacks.
- Switch between DX and LOC with `setLocalSeek(false)` and `setLocalSeek(true)`. The reported setting updates on firmware confirmation.
- Show **Return to FM** when the tuner reports AM. It waits for a firmware callback, with delayed readback as a fallback. AM seek, presets and manual tuning are outside this launcher API.

