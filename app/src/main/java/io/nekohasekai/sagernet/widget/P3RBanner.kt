package io.nekohasekai.sagernet.widget

import android.content.Context
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Shader
import android.graphics.Typeface
import android.text.TextUtils
import android.util.AttributeSet
import android.view.ViewGroup
import android.view.animation.DecelerateInterpolator
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.bg.BaseService
import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.database.ProfileManager
import io.nekohasekai.sagernet.ktx.onMainDispatcher
import io.nekohasekai.sagernet.ktx.runOnDefaultDispatcher
import io.nekohasekai.sagernet.utils.P3RFlags

/**
 * NekoBoxP3R: banner above the server list — dark blue gradient with a slanted cyan stripe,
 * the big skewed connect button and a status line (state + selected server).
 */
class P3RBanner @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null,
) : FrameLayout(context, attrs) {

    private val density = resources.displayMetrics.density
    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val stripePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x2E2EE6FF }
    private val stripePaintThin = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x552EE6FF }
    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF2EE6FF.toInt() }
    private val stripe = Path()
    private val stripeThin = Path()

    val button: P3RSkewButton
    private val status: TextView

    private var introPlayed = false

    init {
        setWillNotDraw(false)
        val pad = (12 * density).toInt()
        setPadding(pad, pad, pad, (pad * 0.9f).toInt())

        val column = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }

        button = P3RSkewButton(context)
        column.addView(
            button,
            LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, (68 * density).toInt())
        )

        status = TextView(context).apply {
            setTextColor(0xFFEAF6FF.toInt())
            textSize = 13f
            setTypeface(Typeface.DEFAULT, Typeface.BOLD_ITALIC)
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
        }
        column.addView(
            status,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = (8 * density).toInt()
                leftMargin = (10 * density).toInt()
            }
        )

        addView(
            column,
            LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        )
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        bgPaint.shader = LinearGradient(
            0f, 0f, w.toFloat(), h.toFloat(),
            intArrayOf(0xFF0E2D5E.toInt(), 0xFF0A1A33.toInt(), 0xFF050C1A.toInt()),
            floatArrayOf(0f, 0.55f, 1f),
            Shader.TileMode.CLAMP
        )
        val fw = w.toFloat()
        val fh = h.toFloat()
        stripe.reset()
        stripe.moveTo(fw * 0.64f, 0f)
        stripe.lineTo(fw * 0.80f, 0f)
        stripe.lineTo(fw * 0.62f, fh)
        stripe.lineTo(fw * 0.46f, fh)
        stripe.close()
        stripeThin.reset()
        stripeThin.moveTo(fw * 0.84f, 0f)
        stripeThin.lineTo(fw * 0.87f, 0f)
        stripeThin.lineTo(fw * 0.69f, fh)
        stripeThin.lineTo(fw * 0.66f, fh)
        stripeThin.close()
    }

    override fun onDraw(canvas: Canvas) {
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)
        canvas.drawPath(stripe, stripePaint)
        canvas.drawPath(stripeThin, stripePaintThin)
        val line = 3f * density
        canvas.drawRect(0f, height - line, width.toFloat(), height.toFloat(), linePaint)
        super.onDraw(canvas)
    }

    fun setState(state: BaseService.State, animate: Boolean) {
        button.setState(state, animate)
    }

    fun setStatus(text: CharSequence) {
        status.text = text
    }

    /** "Connected · <server>" — the profile name is read from the database off the main thread. */
    fun refreshStatus(state: BaseService.State) {
        val stateText = context.getString(
            when (state) {
                BaseService.State.Connected -> R.string.p3r_status_connected
                BaseService.State.Connecting -> R.string.p3r_status_connecting
                BaseService.State.Stopping -> R.string.p3r_status_stopping
                else -> R.string.p3r_status_idle
            }
        )
        val noServer = context.getString(R.string.p3r_no_server)
        runOnDefaultDispatcher {
            val name = try {
                ProfileManager.getProfile(DataStore.selectedProxy)?.displayName()?.let { P3RFlags.withFlag(it) }
            } catch (e: Exception) {
                null
            }
            onMainDispatcher {
                setStatus(stateText + "  ·  " + (name?.takeIf { it.isNotBlank() } ?: noServer))
            }
        }
    }

    /** Slide-in from the left, like the P3R menu banners. */
    fun playIntro() {
        if (introPlayed) return
        introPlayed = true
        val distance = resources.displayMetrics.widthPixels.toFloat()
        translationX = -distance
        alpha = 0.4f
        animate().translationX(0f).alpha(1f)
            .setDuration(450L)
            .setInterpolator(DecelerateInterpolator(2f))
            .withEndAction { button.playFlash() }
            .start()
    }
}
