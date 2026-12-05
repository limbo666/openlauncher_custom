package org.nwdradio.launcher

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.TypedValue
import android.view.MotionEvent
import android.view.View
import java.util.Locale
import kotlin.math.roundToInt

class ManualTuneBar(
    context: Context,
    private val onTune: (frequency: Int) -> Unit,
) : View(context) {
    private enum class Scale(val minimum: Int, val maximum: Int, val step: Int, val minor: Int, val major: Int) {
        FM(8750, 10800, 5, 50, 100),
        AM(522, 1620, 9, 9, 90);

        fun label(value: Int): String = when (this) {
            FM -> String.format(Locale.ROOT, "%.2f", value / 100.0)
            AM -> "$value"
        }

        fun snap(position: Float): Int =
            minimum + ((position.coerceIn(minimum.toFloat(), maximum.toFloat()) - minimum) / step)
                .roundToInt() * step
    }

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val density = resources.displayMetrics.density
    // The ruler is the primary control on a head unit. On a 1280×720 unit at ~1.5× scale
    // the old 3 dp line / 10 sp labels read as hairlines, so the ink is deliberately heavy.
    // Positions are unchanged, so this bolder ink never moves the surrounding widgets.
    private val smallText: Float get() = sp(11.5f)
    private val frequencyText: Float get() = sp(23f)
    private var scale = Scale.FM
    private var band: Byte? = null
    private var confirmed: Int? = null
    private var needle = scale.minimum.toFloat()
    private var preview: Int? = null
    private var pending: Int? = null
    private val clearPending = Runnable {
        pending = null
        if (preview == null) animateToConfirmed()
    }
    private var pointerId = MotionEvent.INVALID_POINTER_ID
    private var animation: ValueAnimator? = null
    private var waiting = false
    private var scanAnimator: ValueAnimator? = null

    /** Vertical scale factor so the whole ruler can shrink into short widget tiles. */
    private var scaleFactor = 1f
    /** Ruler/label colour and value colour supplied by the host widget's theme. */
    private var lineColor = Color.LTGRAY
    private var valueColor = Color.rgb(110, 218, 237)

    /**
     * Lets the host widget fit the ruler into the available height and match the tile's
     * own text colours (the default light-grey ruler is invisible on light tiles).
     *
     * @param factor 1f = the full 112 dp ruler, 0.75f ≈ 84 dp, 0.6f ≈ 67 dp. It may also
     *               grow past 1f (up to 1.6f ≈ 179 dp) when the car UI has the room —
     *               the ruler is the primary control on a head unit.
     * @param line   tick/label colour (`android.graphics.Color`).
     * @param value  current-frequency colour (`android.graphics.Color`).
     */
    fun setMetrics(factor: Float, line: Int, value: Int) {
        val f = factor.coerceIn(0.5f, 1.6f)
        val changed = f != scaleFactor || line != lineColor || value != valueColor
        scaleFactor = f
        lineColor = line
        valueColor = value
        if (changed) {
            minimumHeight = dp(112f).roundToInt()
            requestLayout()
            postInvalidateOnAnimation()
        }
    }

    init {
        minimumHeight = dp(112f).roundToInt()
        isClickable = true
        isFocusable = true
    }

    fun showStation(state: RadioState) = showStation(state.band?.toByte(), state.frequency, state.canTuneFm)

    /** True while the tuner hasn't reported a real frequency yet — drives the scan. */
    fun setWaiting(w: Boolean) {
        if (waiting == w) return
        waiting = w
        if (w) startScan() else stopScan()
        postInvalidateOnAnimation()
    }

    private fun startScan() {
        stopScan()
        scanAnimator = ValueAnimator.ofFloat(scale.minimum.toFloat(), scale.maximum.toFloat()).apply {
            duration = 3200
            repeatMode = ValueAnimator.REVERSE
            repeatCount = ValueAnimator.INFINITE
            addUpdateListener {
                needle = it.animatedValue as Float
                postInvalidateOnAnimation()
            }
            start()
        }
    }

    private fun stopScan() {
        scanAnimator?.cancel()
        scanAnimator = null
    }

    private fun showStation(newBand: Byte?, frequency: Int?, tuningAllowed: Boolean) {
        val bandChanged = band != newBand
        val canceled = preview != null && (bandChanged || !tuningAllowed)
        if (bandChanged || !tuningAllowed) stopDrag()
        val nextScale = if ((newBand?.toInt() ?: -1) in 3..4) Scale.AM else Scale.FM
        val next = frequency?.takeIf { it in nextScale.minimum..nextScale.maximum }
        val changed = confirmed != next || bandChanged
        scale = nextScale
        band = newBand
        confirmed = next
        isEnabled = tuningAllowed && next != null
        if (next != null && waiting) {
            waiting = false
            stopScan()
        }
        val requestFinished = pending != null && (changed || !isEnabled)
        if (requestFinished) {
            removeCallbacks(clearPending)
            pending = null
        }
        if (preview == null && (changed || canceled || requestFinished)) {
            if (bandChanged || next == null) {
                animation?.cancel()
                needle = (next ?: scale.minimum).toFloat()
            } else {
                animateToConfirmed()
            }
        }
        contentDescription = next?.let { "Manual tune. ${scale.label(it)}" } ?: "Manual tune"
        postInvalidateOnAnimation()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val left = dp(24f)
        val right = width - left
        if (right <= left) return
        val baseline = dp(63f)
        fun x(value: Float) = left + (right - left) * (value - scale.minimum) / (scale.maximum - scale.minimum)
        paint.color = lineColor
        paint.strokeWidth = dp(5f)
        canvas.drawLine(left, baseline, right, baseline, paint)
        paint.strokeWidth = dp(1.8f)   // ticks stay thinner than the main line

        // Three tick weights: 0.5 MHz medium, 1 MHz major — sparse enough that the
        // ruler stays readable on a small tile (every 0.1 MHz step was too dense).
        val fine = scale.minor
        for (value in scale.minimum..scale.maximum step fine) {
            val major  = value % scale.major == 0 || value == scale.minimum
            val medium = !major && value % scale.minor == 0
            val at = x(value.toFloat())
            canvas.drawLine(
                at, baseline, at,
                baseline + dp(if (major) 16f else if (medium) 11f else 6.5f),
                paint
            )
        }
        canvas.drawLine(right, baseline, right, baseline + dp(16f), paint)

        // Frequency labels along the ruler. FM: every 4 MHz (92, 96, 100, 104 …),
        // skipping the first slot so it never collides with the 87.5 minimum label.
        paint.textSize = smallText
        paint.textAlign = Paint.Align.CENTER
        if (scale == Scale.FM) {
            val labelStep = 400
            var label = ((scale.minimum + labelStep - 1) / labelStep) * labelStep + labelStep
            while (label < scale.maximum) {
                canvas.drawText(
                    String.format(Locale.ROOT, "%.1f", label / 100.0),
                    x(label.toFloat()), dp(89f), paint
                )
                label += labelStep
            }
        }
        paint.textAlign = Paint.Align.LEFT
        canvas.drawText(scale.label(scale.minimum), left, dp(89f), paint)
        paint.textAlign = Paint.Align.RIGHT
        canvas.drawText(scale.label(scale.maximum), right, dp(89f), paint)
        val current = confirmed
        if (current == null && !waiting) return
        val at = x(needle)
        // Pin: vertical needle line in red, capped with a darker-red ball. The line is
        // lengthened so the pin reads as pointing through the tick labels down at the
        // frequency value printed below them. While waiting it scans left↔right.
        paint.strokeWidth = dp(3f)
        paint.color = Color.rgb(0xE5, 0x39, 0x35)
        canvas.drawLine(at, dp(37f), at, baseline + dp(38f), paint)
        paint.strokeWidth = dp(1.2f)
        paint.color = Color.rgb(0xB7, 0x1C, 0x1C)
        canvas.drawCircle(at, dp(35f), dp(9f), paint)
        // Frequency label sits below the tick frequencies, bold so it stands out under
        // the pin. Clamped so it never clips. "Wait" while the tuner is connecting.
        paint.textAlign = Paint.Align.CENTER
        paint.textSize = frequencyText
        paint.isFakeBoldText = true
        paint.color = if (isEnabled) valueColor else lineColor
        val label = if (waiting && current == null) "Wait" else scale.label(preview ?: pending ?: current!!)
        val half  = paint.measureText(label) / 2f
        canvas.drawText(label, at.coerceIn(left + half, right - half), baseline + dp(47f), paint)
        paint.isFakeBoldText = false
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (!isEnabled) return false
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                if (width <= dp(48f)) return false
                removeCallbacks(clearPending)
                pending = null
                pointerId = event.getPointerId(0)
                parent.requestDisallowInterceptTouchEvent(true)
                animation?.cancel()
                updateDrag(event.x)
            }
            MotionEvent.ACTION_MOVE -> {
                val index = event.findPointerIndex(pointerId)
                if (index >= 0) updateDrag(event.getX(index))
            }
            MotionEvent.ACTION_POINTER_UP -> {
                if (event.getPointerId(event.actionIndex) == pointerId) cancelDrag()
            }
            MotionEvent.ACTION_UP -> {
                if (pointerId == event.getPointerId(event.actionIndex)) {
                    updateDrag(event.getX(event.actionIndex))
                    val target = preview
                    val activeBand = band
                    stopDrag()
                    if (activeBand != null && target != null && target != confirmed) {
                        pending = target
                        needle = target.toFloat()
                        postDelayed(clearPending, 900)
                        postInvalidateOnAnimation()
                        onTune(target)
                    } else {
                        animateToConfirmed()
                    }
                    performClick()
                }
            }
            MotionEvent.ACTION_CANCEL -> cancelDrag()
        }
        return true
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }

    private fun updateDrag(x: Float) {
        val inset = dp(24f)
        val fraction = ((x - inset) / (width - 2 * inset)).coerceIn(0f, 1f)
        needle = scale.minimum + fraction * (scale.maximum - scale.minimum)
        preview = scale.snap(needle)
        postInvalidateOnAnimation()
    }

    private fun stopDrag() {
        if (pointerId != MotionEvent.INVALID_POINTER_ID) {
            parent?.requestDisallowInterceptTouchEvent(false)
        }
        pointerId = MotionEvent.INVALID_POINTER_ID
        preview = null
    }

    private fun cancelDrag() {
        stopDrag()
        animateToConfirmed()
    }

    private fun animateToConfirmed() {
        animation?.cancel()
        val target = (confirmed ?: scale.minimum).toFloat()
        animation = ValueAnimator.ofFloat(needle, target).apply {
            duration = 180
            addUpdateListener {
                needle = it.animatedValue as Float
                postInvalidateOnAnimation()
            }
            start()
        }
    }

    override fun onDetachedFromWindow() {
        removeCallbacks(clearPending)
        pending = null
        animation?.cancel()
        stopScan()
        stopDrag()
        super.onDetachedFromWindow()
    }

    private fun dp(value: Float) = value * density * scaleFactor
    private fun sp(value: Float) =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, value, resources.displayMetrics) * scaleFactor
}


