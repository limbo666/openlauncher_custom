package com.openlauncher.app.util

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.SystemClock
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

data class LocationData(
    val latitude: Double,
    val longitude: Double,
    val altitude: Double,
    val accuracy: Float,
    val speedMps: Float = 0f,
    val elapsedRealtimeMs: Long = 0L,
    val travelBearing: Float? = null
)

fun normalizeLongitude(lon: Double): Double {
    if (!lon.isFinite()) return 0.0
    var n = ((lon + 180.0) % 360.0 + 360.0) % 360.0 - 180.0
    if (n == -180.0 && lon > 0) n = 180.0
    return n
}

/** Fixes older than this are replays (cache / stale HAL buffer), never live updates. */
private const val MAX_FIX_AGE_MS = 15_000L
/** Above this the jump guard stops believing the distance/time ratio (325 km/h). */
private const val MAX_PLAUSIBLE_SPEED_MPS = 90f
/** Consecutive rejected fixes before we accept reality and resync. */
private const val MAX_REJECTED_RUN = 5

class LocationCompassManager(private val context: Context) {

    private val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    private val sensorManager   = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val prefs           = context.getSharedPreferences("openlauncher_location_cache", Context.MODE_PRIVATE)

    private val _location  = MutableStateFlow<LocationData?>(null)
    private val _bearing   = MutableStateFlow(0f)
    val location: StateFlow<LocationData?> = _location
    val bearing: StateFlow<Float> = _bearing

    private val gravity      = FloatArray(3)
    private val geomagnetic  = FloatArray(3)
    // Circular low-pass filter for smooth bearing (avoids 0°/360° wrap artifacts)
    private var bearingSin   = 0f
    private var bearingCos   = 1f   // initial: pointing north
    private var lastLocationForBearing: Location? = null
    private var lastEmittedBearing = 0f
    /** Consecutive fixes dropped by the jump guard — resyncs after MAX_REJECTED_RUN. */
    private var rejectedFixRun = 0

    init {
        // Restore cached location immediately on boot so widgets aren't blank
        val lat = prefs.getString("last_lat", null)?.toDoubleOrNull()
        val lon = prefs.getString("last_lon", null)?.toDoubleOrNull()
        val alt = prefs.getString("last_alt", null)?.toDoubleOrNull()
        val cachedBearing = prefs.getFloat("last_bearing", 0f)
        if (cachedBearing != 0f) {
            _bearing.value = cachedBearing
            lastEmittedBearing = cachedBearing
        }
        if (lat != null && lon != null) {
            val normLat = lat.coerceIn(-90.0, 90.0)
            val normLon = normalizeLongitude(lon)
            _location.value = LocationData(
                latitude  = normLat,
                longitude = normLon,
                altitude  = alt ?: 0.0,
                accuracy  = 0f,
                speedMps  = 0f
            )
        }
    }

    private fun remapMatrixForDisplay(inR: FloatArray, outR: FloatArray) {
        val wm = context.getSystemService(Context.WINDOW_SERVICE) as? android.view.WindowManager
        val rotation = wm?.defaultDisplay?.rotation ?: android.view.Surface.ROTATION_0
        when (rotation) {
            android.view.Surface.ROTATION_90 -> {
                SensorManager.remapCoordinateSystem(inR, SensorManager.AXIS_Y, SensorManager.AXIS_MINUS_X, outR)
            }
            android.view.Surface.ROTATION_180 -> {
                SensorManager.remapCoordinateSystem(inR, SensorManager.AXIS_MINUS_X, SensorManager.AXIS_MINUS_Y, outR)
            }
            android.view.Surface.ROTATION_270 -> {
                SensorManager.remapCoordinateSystem(inR, SensorManager.AXIS_MINUS_Y, SensorManager.AXIS_X, outR)
            }
            else -> {
                System.arraycopy(inR, 0, outR, 0, 9)
            }
        }
    }

    private fun emitBearingIfChanged(newBearing: Float) {
        val diff = abs(newBearing - lastEmittedBearing)
        val angleDiff = minOf(diff, 360f - diff)
        if (angleDiff >= 1.0f) {
            lastEmittedBearing = newBearing
            _bearing.value = newBearing
        }
    }

    private val sensorListener = object : SensorEventListener {
        override fun onSensorChanged(event: SensorEvent) {
            if (event.sensor.type == Sensor.TYPE_ROTATION_VECTOR) {
                val r = FloatArray(9)
                SensorManager.getRotationMatrixFromVector(r, event.values)
                val outR = FloatArray(9)
                remapMatrixForDisplay(r, outR)
                val orientation = FloatArray(3)
                SensorManager.getOrientation(outR, orientation)
                val azimuthRad = orientation[0].toDouble()
                val alpha = 0.12f
                bearingSin = alpha * sin(azimuthRad).toFloat() + (1f - alpha) * bearingSin
                bearingCos = alpha * cos(azimuthRad).toFloat() + (1f - alpha) * bearingCos
                val computed = ((Math.toDegrees(atan2(bearingSin.toDouble(), bearingCos.toDouble())) + 360) % 360).toFloat()
                emitBearingIfChanged(computed)
                return
            }

            when (event.sensor.type) {
                Sensor.TYPE_ACCELEROMETER -> {
                    System.arraycopy(event.values, 0, gravity, 0, 3)
                }
                Sensor.TYPE_MAGNETIC_FIELD -> {
                    System.arraycopy(event.values, 0, geomagnetic, 0, 3)
                }
            }
            val r = FloatArray(9)
            val i = FloatArray(9)
            if (SensorManager.getRotationMatrix(r, i, gravity, geomagnetic)) {
                val outR = FloatArray(9)
                remapMatrixForDisplay(r, outR)
                val orientation = FloatArray(3)
                SensorManager.getOrientation(outR, orientation)
                val azimuthRad = orientation[0].toDouble()
                // Circular low-pass filter — correctly handles 0°/360° wrap-around
                val alpha = 0.10f
                bearingSin = alpha * sin(azimuthRad).toFloat() + (1f - alpha) * bearingSin
                bearingCos = alpha * cos(azimuthRad).toFloat() + (1f - alpha) * bearingCos
                val computed = ((Math.toDegrees(atan2(bearingSin.toDouble(), bearingCos.toDouble())) + 360) % 360).toFloat()
                emitBearingIfChanged(computed)
            }
        }
        override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
    }

    private fun usableGps(fix: Location): Boolean =
        fix.provider == LocationManager.GPS_PROVIDER &&
        fix.hasAccuracy() && fix.accuracy.isFinite() && fix.accuracy in 0f..50f

    private fun inferredTravelSpeed(previous: Location?, current: Location): Float? {
        if (previous == null || !usableGps(previous) || !usableGps(current)) return null
        val age = (current.elapsedRealtimeNanos - previous.elapsedRealtimeNanos) / 1_000_000
        if (age !in 1..15_000) return null
        val distance = previous.distanceTo(current)
        if (distance < maxOf(8f, previous.accuracy + current.accuracy)) return null
        val speed = distance / (age / 1000f)
        // Cap at a believable top speed: an out-of-order or replayed fix used to
        // produce 4-figure km/h spikes, which is what made the speed widget's animal
        // jump to the fastest tier (and back) for a frame.
        return speed.takeIf { it >= 2f && it <= MAX_PLAUSIBLE_SPEED_MPS }
    }

    private fun travelHeading(previous: Location?, current: Location): Float? {
        if (!usableGps(current)) return null
        if (current.hasBearing() && current.bearing.isFinite()) {
            return (current.bearing % 360f + 360f) % 360f
        }
        if (inferredTravelSpeed(previous, current) == null) return null
        return (previous!!.bearingTo(current) % 360f + 360f) % 360f
    }

    private fun acceptLocationFix(previous: LocationData?, timestamp: Long, ageMs: Long): Boolean {
        if (timestamp < 0) return false
        // Replayed fixes (getLastKnownLocation, a stale HAL buffer) are what made the
        // map flash back to a previous spot for a fraction of a second before the next
        // live fix corrected it. Anything older than this is not a live update.
        if (previous != null && previous.elapsedRealtimeMs != 0L && ageMs > MAX_FIX_AGE_MS) return false
        if (previous == null || previous.elapsedRealtimeMs == 0L) return true
        if (timestamp < previous.elapsedRealtimeMs) return false
        return true
    }

    /**
     * True when the distance from the last accepted fix is impossible for the elapsed
     * time (well above any road speed). Cheap, accuracy-independent guard against the
     * GPS "teleport" that used to drag every widget back to a previous position.
     */
    private fun isImplausibleJump(previous: LocationData?, lat: Double, lon: Double, ageMs: Long): Boolean {
        if (previous == null || previous.elapsedRealtimeMs == 0L) return false
        val metres = FloatArray(1)
        Location.distanceBetween(previous.latitude, previous.longitude, lat, lon, metres)
        val distance = metres[0]
        // Start-up still needs to settle: allow a generous fixed floor.
        val allowed = MAX_PLAUSIBLE_SPEED_MPS * (ageMs.coerceAtLeast(1_000L) / 1000f) + 200f
        return distance > allowed
    }

    private val locationListener = object : LocationListener {
        override fun onLocationChanged(loc: Location) {
            if (!loc.latitude.isFinite() || !loc.longitude.isFinite()) return
            val normLat = loc.latitude.coerceIn(-90.0, 90.0)
            val normLon = normalizeLongitude(loc.longitude)
            // Age of the fix, measured on the elapsedRealtime clock. Every provider is
            // put on ONE clock here: Location.getLastKnownLocation() and some HALs hand
            // back fixes with elapsedRealtimeNanos == 0, and mixing that with
            // System.currentTimeMillis() previously poisoned the ordering check so all
            // later live fixes looked "older" and got dropped.
            val nowElapsed = SystemClock.elapsedRealtime()
            val ageMs = if (loc.elapsedRealtimeNanos > 0L) {
                nowElapsed - loc.elapsedRealtimeNanos / 1_000_000L
            } else {
                System.currentTimeMillis() - loc.time
            }.coerceAtLeast(0L)
            val fixTime = nowElapsed - ageMs
            if (!acceptLocationFix(_location.value, fixTime, ageMs)) return
            // A fix that implies an impossible jump is a GPS glitch (or a replayed
            // cache entry): ignore it entirely so the map never swings away and back.
            // A few rejections in a row means reality really did move (tunnel exit,
            // long pause, tow truck) — resync instead of freezing the position.
            if (isImplausibleJump(_location.value, normLat, normLon, ageMs)) {
                if (++rejectedFixRun <= MAX_REJECTED_RUN) return
            }
            rejectedFixRun = 0

            val course = travelHeading(lastLocationForBearing, loc)
            val inferredSpeed = inferredTravelSpeed(lastLocationForBearing, loc)
            val speed = if (loc.hasSpeed()) loc.speed else inferredSpeed ?: 0f
            val altitude = if (loc.hasAltitude()) loc.altitude else (_location.value?.altitude ?: loc.altitude)

            _location.value = LocationData(
                latitude  = normLat,
                longitude = normLon,
                altitude  = altitude,
                accuracy  = loc.accuracy,
                speedMps  = speed,
                elapsedRealtimeMs = fixTime,
                travelBearing = course ?: if (loc.hasBearing()) loc.bearing else null
            )

            // Cache for instant restore on next boot
            prefs.edit()
                .putString("last_lat", normLat.toString())
                .putString("last_lon", normLon.toString())
                .putString("last_alt", altitude.toString())
                .apply()

            if (course != null) {
                emitBearingIfChanged(course)
                prefs.edit().putFloat("last_bearing", course).apply()
            } else if (loc.hasBearing() && loc.bearing.isFinite()) {
                emitBearingIfChanged(loc.bearing)
                prefs.edit().putFloat("last_bearing", loc.bearing).apply()
            }

            val anchor = lastLocationForBearing
            if (loc.provider == LocationManager.GPS_PROVIDER && (anchor == null || !anchor.hasAccuracy() || anchor.accuracy !in 0f..50f || inferredSpeed != null ||
                    fixTime - (anchor.elapsedRealtimeNanos / 1_000_000L) > 15_000L)) {
                lastLocationForBearing = Location(loc)
            }
        }
        @Deprecated("Deprecated in Java")
        override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}

        override fun onProviderEnabled(provider: String) {}
        override fun onProviderDisabled(provider: String) {}
    }

    fun start() {
        stop()

        // Sensors: prefer Rotation Vector; only fallback to Accelerometer + Magnetometer if Rotation Vector is unavailable
        val rotVectorSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        if (rotVectorSensor != null) {
            sensorManager.registerListener(sensorListener, rotVectorSensor, SensorManager.SENSOR_DELAY_UI)
        } else {
            sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)?.let {
                sensorManager.registerListener(sensorListener, it, SensorManager.SENSOR_DELAY_UI)
            }
            sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)?.let {
                sensorManager.registerListener(sensorListener, it, SensorManager.SENSOR_DELAY_UI)
            }
        }

        // Location — Robust offline-first registration
        val providers = listOf(
            LocationManager.GPS_PROVIDER,
            LocationManager.NETWORK_PROVIDER,
            LocationManager.PASSIVE_PROVIDER
        )
        for (provider in providers) {
            try {
                if (locationManager.allProviders.contains(provider)) {
                    locationManager.requestLocationUpdates(
                        provider, 1000L, 0f, locationListener
                    )
                    locationManager.getLastKnownLocation(provider)?.let {
                        locationListener.onLocationChanged(it)
                    }
                }
            } catch (_: SecurityException) {
            } catch (_: Exception) {}
        }
    }

    fun stop() {
        sensorManager.unregisterListener(sensorListener)
        locationManager.removeUpdates(locationListener)
        lastLocationForBearing = null
    }

    fun refreshLocation() {
        val providers = listOf(
            LocationManager.GPS_PROVIDER,
            LocationManager.NETWORK_PROVIDER,
            LocationManager.PASSIVE_PROVIDER
        )
        for (provider in providers) {
            try {
                if (locationManager.allProviders.contains(provider)) {
                    val last = locationManager.getLastKnownLocation(provider)
                    if (last != null) {
                        locationListener.onLocationChanged(last)
                        break
                    }
                }
            } catch (_: SecurityException) {
            } catch (_: Exception) {}
        }
    }
}
