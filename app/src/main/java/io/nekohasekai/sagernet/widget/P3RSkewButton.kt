package io.nekohasekai.sagernet.widget

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Typeface
import android.util.AttributeSet
import android.view.View
import android.view.animation.DecelerateInterpolator
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.bg.BaseService

/**
 * NekoBoxP3R: big skewed CONNECT / DISCONNECT button in the Persona 3 style
 * (same look as the desktop NekoBoxP3R button above the server list).
 */
class P3RSkewButton @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null,
) : View(context, attrs) {

    private val density = resources.displayMetrics.density
    private val shadowDx = 6f * density
    private val shadowDy = 5f * density

    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val flashPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFFFFFF.toInt() }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD_ITALIC)
        textAlign = Paint.Align.CENTER
        letterSpacing = 0.06f
    }

    private val shape = Path()
    private val shadowShape = Path()

    private var state = BaseService.State.Idle
    private var label: String = context.getString(R.string.p3r_connect)
    private var flash = 0f
    private var flashAnimator: ValueAnimator? = null

    init {
        isClickable = true
        isFocusable = true
        contentDescription = label
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        val right = w - shadowDx
        val bottom = h - shadowDy
        val skew = bottom * 0.38f
        shape.reset()
        shape.moveTo(skew, 0f)
        shape.lineTo(right, 0f)
        shape.lineTo(right - skew, bottom)
        shape.lineTo(0f, bottom)
        shape.close()
        shape.offset(0f, 0f, shadowShape)
        shadowShape.offset(shadowDx, shadowDy)
    }

    fun setState(newState: BaseService.State, animate: Boolean = true) {
        val changed = newState != state
        state = newState
        label = context.getString(
            when (newState) {
                BaseService.State.Connected -> R.string.p3r_disconnect
                BaseService.State.Connecting -> R.string.p3r_connecting
                BaseService.State.Stopping -> R.string.p3r_disconnecting
                else -> R.string.p3r_connect
            }
        )
        contentDescription = label
        isEnabled = newState.canStop || newState == BaseService.State.Stopped || newState == BaseService.State.Idle
        if (changed && animate) playFlash()
        invalidate()
    }

    fun playFlash() {
        flashAnimator?.cancel()
        flashAnimator = ValueAnimator.ofFloat(0.85f, 0f).apply {
            duration = 420L
            interpolator = DecelerateInterpolator()
            addUpdateListener {
                flash = it.animatedValue as Float
                invalidate()
            }
            start()
        }
    }

    override fun drawableStateChanged() {
        super.drawableStateChanged()
        invalidate()
    }

    override fun onDetachedFromWindow() {
        flashAnimator?.cancel()
        super.onDetachedFromWindow()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (width == 0 || height == 0) return

        val fillColor: Int
        val textColor: Int
        val shadowColor: Int
        when (state) {
            BaseService.State.Connected -> {
                fillColor = 0xFFEAF6FF.toInt()
                textColor = 0xFF0A1A33.toInt()
                shadowColor = 0xFFFF2B3B.toInt()
            }

            BaseService.State.Connecting, BaseService.State.Stopping -> {
                fillColor = 0xFF1B4A86.toInt()
                textColor = 0xFFEAF6FF.toInt()
                shadowColor = 0xFF2EE6FF.toInt()
            }

            else -> {
                fillColor = 0xFF2EE6FF.toInt()
                textColor = 0xFF061026.toInt()
                shadowColor = 0xFFEAF6FF.toInt()
            }
        }

        val save = canvas.save()
        if (isPressed) {
            canvas.scale(0.97f, 0.97f, width / 2f, height / 2f)
            canvas.translate(shadowDx / 2f, shadowDy / 2f)
        }

        shadowPaint.color = shadowColor
        if (!isPressed) canvas.drawPath(shadowShape, shadowPaint)

        fillPaint.color = fillColor
        canvas.drawPath(shape, fillPaint)

        if (flash > 0f) {
            flashPaint.alpha = (flash * 255).toInt().coerceIn(0, 255)
            canvas.drawPath(shape, flashPaint)
        }

        val areaW = width - shadowDx
        val areaH = height - shadowDy
        textPaint.color = textColor
        textPaint.textSize = areaH * 0.42f
        val maxTextWidth = areaW - areaH * 0.9f
        val measured = textPaint.measureText(label)
        if (measured > maxTextWidth && measured > 0f) {
            textPaint.textSize = textPaint.textSize * maxTextWidth / measured
        }
        val baseline = areaH / 2f - (textPaint.ascent() + textPaint.descent()) / 2f
        canvas.drawText(label, areaW / 2f, baseline, textPaint)

        canvas.restoreToCount(save)
    }
}
