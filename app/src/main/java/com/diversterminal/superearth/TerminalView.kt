package com.diversterminal.superearth

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.VelocityTracker
import android.widget.OverScroller
import com.diversterminal.superearth.data.StratagemRepository
import com.diversterminal.superearth.model.Category
import com.diversterminal.superearth.model.Direction
import com.diversterminal.superearth.model.Stratagem
import com.diversterminal.superearth.model.StratagemMatcher
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

class TerminalView(
    context: Context,
    private val onAnimationRequested: (Stratagem, RectF, () -> Unit) -> Unit = { _, _, onFinished ->
        onFinished()
    }
) : View(context) {
    private val settings = TerminalSettings(context)
    private val feedback = AudioFeedback(context, settings)
    private val items = StratagemRepository.items

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(1.4f)
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = android.graphics.Typeface.create("sans", android.graphics.Typeface.NORMAL)
    }
    private val monoPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = android.graphics.Typeface.create("monospace", android.graphics.Typeface.BOLD)
        letterSpacing = 0.04f
    }
    private val iconCache = mutableMapOf<String, Bitmap?>()

    private var selectedIndex: Int? = null
    private val input = mutableListOf<Direction>()
    private var menuVisible = false
    private var scrollOffset = 0f
    private var errorUntil = 0L
    private val successHold = SuccessHoldState()
    private var successItem: Stratagem? = null
    private var successGeneration = 0
    private var bootStart = System.currentTimeMillis()
    private val bootDuration = 1850L

    private var downX = 0f
    private var downY = 0f
    private var lastY = 0f
    private var moved = false
    private val listScroller = OverScroller(context)
    private var listVelocityTracker: VelocityTracker? = null
    private var listTouchTarget = ListTouchTarget.NONE
    private val listTouchSlop = ViewConfiguration.get(context).scaledTouchSlop.toFloat()
    private val minListFlingVelocity = ViewConfiguration.get(context).scaledMinimumFlingVelocity

    private val bg = Color.rgb(7, 10, 11)
    private val panel = Color.rgb(14, 18, 19)
    private val panelLight = Color.rgb(23, 29, 30)
    private val yellow = Color.rgb(255, 212, 56)
    private val pale = Color.rgb(232, 234, 224)
    private val muted = Color.rgb(130, 139, 132)
    private val red = Color.rgb(222, 90, 75)
    private val green = Color.rgb(113, 198, 145)

    private enum class ListTouchTarget { NONE, CONTENT, THUMB }

    private data class ListScrollGeometry(
        val listTop: Float,
        val rowHeight: Float,
        val maxScroll: Float,
        val track: RectF,
        val thumb: RectF
    )

    init {
        isFocusable = true
        feedback.boot()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        drawBackground(canvas)
        val elapsed = System.currentTimeMillis() - bootStart
        if (elapsed < bootDuration) {
            drawBootSequence(canvas, elapsed)
            postInvalidateDelayed(16)
            return
        }

        finishSuccessIfReady(System.currentTimeMillis())
        drawTerminal(canvas)
        if (menuVisible) drawMenu(canvas)
        drawScanlines(canvas)

        if (System.currentTimeMillis() < errorUntil || isSuccessActive()) {
            postInvalidateDelayed(16)
        }
    }

    private fun drawBackground(canvas: Canvas) {
        paint.style = Paint.Style.FILL
        paint.color = bg
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)

        paint.shader = LinearGradient(
            0f, 0f, width.toFloat(), height.toFloat(),
            intArrayOf(Color.argb(45, 255, 212, 56), Color.TRANSPARENT, Color.argb(28, 68, 132, 109)),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
        paint.shader = null
    }

    private fun drawBootSequence(canvas: Canvas, elapsed: Long) {
        val progress = (elapsed.toFloat() / bootDuration).coerceIn(0f, 1f)
        val cx = width / 2f
        val cy = height / 2f

        strokePaint.color = yellow
        strokePaint.strokeWidth = dp(2f)
        canvas.drawCircle(cx, cy - height * 0.08f, height * 0.14f, strokePaint)
        canvas.drawCircle(cx, cy - height * 0.08f, height * 0.105f, strokePaint)
        drawTerminalEmblem(canvas, cx, cy - height * 0.08f, height * 0.10f, yellow)

        drawCenteredText(
            canvas,
            if (settings.chineseUi) "超级地球战略指挥网络" else "SUPER EARTH STRATEGIC COMMAND",
            cx,
            cy + height * 0.14f,
            height * 0.037f,
            pale,
            monoPaint
        )
        drawCenteredText(
            canvas,
            if (settings.chineseUi) "正在验证民主授权…" else "VALIDATING DEMOCRATIC AUTHORIZATION…",
            cx,
            cy + height * 0.205f,
            height * 0.021f,
            muted,
            monoPaint
        )

        val bar = RectF(width * 0.32f, cy + height * 0.25f, width * 0.68f, cy + height * 0.27f)
        paint.color = Color.rgb(40, 44, 42)
        canvas.drawRect(bar, paint)
        paint.color = yellow
        canvas.drawRect(bar.left, bar.top, bar.left + bar.width() * progress, bar.bottom, paint)

        if (progress > 0.72f) {
            drawCenteredText(
                canvas,
                if (settings.chineseUi) "授权确认　终端就绪" else "AUTHORIZATION CONFIRMED · TERMINAL READY",
                cx,
                cy + height * 0.32f,
                height * 0.019f,
                yellow,
                monoPaint
            )
        }
    }

    private fun drawTerminal(canvas: Canvas) {
        val split = width * 0.255f
        val top = height * 0.105f

        drawTopBar(canvas, split)
        drawLeftList(canvas, split, top)
        drawRightPanel(canvas, split, top)

        strokePaint.color = Color.argb(180, 255, 212, 56)
        strokePaint.strokeWidth = dp(1f)
        canvas.drawLine(split, top, split, height.toFloat(), strokePaint)
    }

    private fun drawTopBar(canvas: Canvas, split: Float) {
        paint.color = Color.rgb(20, 23, 23)
        canvas.drawRect(0f, 0f, width.toFloat(), height * 0.105f, paint)
        paint.color = yellow
        canvas.drawRect(0f, height * 0.098f, width.toFloat(), height * 0.105f, paint)

        drawTerminalEmblem(canvas, height * 0.055f, height * 0.051f, height * 0.038f, yellow)
        drawText(
            canvas,
            "DIVERS-TERMINAL",
            height * 0.105f,
            height * 0.062f,
            height * 0.032f,
            pale,
            monoPaint
        )
        drawText(
            canvas,
            "SES // DT-01",
            split - dp(12f),
            height * 0.060f,
            height * 0.019f,
            muted,
            monoPaint,
            Paint.Align.RIGHT
        )

        val modeText = when {
            selectedIndex != null && settings.chineseUi -> "目标训练模式"
            selectedIndex != null -> "TARGET PRACTICE"
            settings.chineseUi -> "自由指令匹配"
            else -> "FREE CODE MATCH"
        }
        drawText(
            canvas,
            modeText,
            width - dp(24f),
            height * 0.061f,
            height * 0.021f,
            yellow,
            monoPaint,
            Paint.Align.RIGHT
        )
    }

    private fun drawLeftList(canvas: Canvas, split: Float, top: Float) {
        paint.color = Color.argb(235, 11, 14, 15)
        canvas.drawRect(0f, top, split, height.toFloat(), paint)

        val headerH = height * 0.064f
        paint.color = Color.rgb(26, 31, 31)
        canvas.drawRect(0f, top, split, top + headerH, paint)
        drawText(
            canvas,
            if (settings.chineseUi) "战略配备资料库　${items.size}" else "STRATAGEM ARCHIVE · ${items.size}",
            dp(12f),
            top + headerH * 0.66f,
            height * 0.019f,
            yellow,
            monoPaint
        )

        val geometry = listScrollGeometry()
        val listTop = geometry.listTop
        val rowH = geometry.rowHeight
        scrollOffset = scrollOffset.coerceIn(0f, geometry.maxScroll)

        canvas.save()
        canvas.clipRect(0f, listTop, split, height.toFloat())
        items.forEachIndexed { index, item ->
            val y = listTop + index * rowH - scrollOffset
            if (y + rowH < listTop || y > height) return@forEachIndexed
            drawListRow(canvas, item, index, 0f, y, split, rowH)
        }
        canvas.restore()

        if (geometry.maxScroll > 0f) {
            paint.color = Color.rgb(48, 54, 52)
            canvas.drawRoundRect(geometry.track, dp(3f), dp(3f), paint)
            paint.color = yellow
            canvas.drawRoundRect(geometry.thumb, dp(3f), dp(3f), paint)
        }
    }

    private fun listScrollGeometry(): ListScrollGeometry {
        val split = width * 0.255f
        val listTop = height * (0.105f + 0.064f)
        val rowHeight = height * 0.148f
        val viewportHeight = height - listTop
        val contentHeight = items.size * rowHeight
        val maxScroll = max(0f, contentHeight - viewportHeight)
        val trackTop = listTop + dp(6f)
        val trackHeight = max(0f, viewportHeight - dp(12f))
        val track = RectF(split - dp(9f), trackTop, split - dp(2f), trackTop + trackHeight)
        val thumbHeight = min(trackHeight, max(dp(34f), trackHeight * viewportHeight / contentHeight))
        val thumbTravel = max(0f, trackHeight - thumbHeight)
        val thumbTop = trackTop + if (maxScroll > 0f) thumbTravel * (scrollOffset / maxScroll) else 0f
        val thumb = RectF(track.left, thumbTop, track.right, thumbTop + thumbHeight)
        return ListScrollGeometry(listTop, rowHeight, maxScroll, track, thumb)
    }

    private fun updateScrollFromThumb(y: Float, geometry: ListScrollGeometry) {
        val thumbTravel = geometry.track.height() - geometry.thumb.height()
        scrollOffset = if (geometry.maxScroll <= 0f || thumbTravel <= 0f) {
            0f
        } else {
            ((y - geometry.track.top - geometry.thumb.height() / 2f) / thumbTravel)
                .coerceIn(0f, 1f) * geometry.maxScroll
        }
    }

    private fun listTrackHitRect(geometry: ListScrollGeometry): RectF = RectF(
        geometry.track.left - dp(8f),
        geometry.track.top,
        geometry.track.right + dp(5f),
        geometry.track.bottom
    )

    private fun drawListRow(
        canvas: Canvas,
        item: Stratagem,
        index: Int,
        left: Float,
        top: Float,
        right: Float,
        rowH: Float
    ) {
        val selected = selectedIndex == index
        paint.color = if (selected) Color.rgb(42, 42, 30) else if (index % 2 == 0) panel else bg
        canvas.drawRect(left, top, right, top + rowH, paint)

        if (selected) {
            paint.color = yellow
            canvas.drawRect(left, top, left + dp(5f), top + rowH, paint)
            strokePaint.color = Color.argb(180, 255, 212, 56)
            strokePaint.strokeWidth = dp(1f)
            canvas.drawRect(left + dp(1f), top + dp(1f), right - dp(4f), top + rowH - dp(1f), strokePaint)
        }

        val iconSize = rowH * 0.68f
        val iconX = left + dp(13f)
        val iconY = top + (rowH - iconSize) / 2f
        drawIcon(canvas, item, RectF(iconX, iconY, iconX + iconSize, iconY + iconSize))

        val textX = iconX + iconSize + dp(10f)
        val name = if (settings.chineseUi) item.nameZh else item.nameEn
        drawFittedText(
            canvas, name, textX, top + rowH * 0.43f,
            right - textX - dp(7f), rowH * 0.19f, pale, textPaint
        )
        drawText(
            canvas,
            item.sequence.joinToString(" ") { it.arrow },
            textX,
            top + rowH * 0.72f,
            rowH * 0.17f,
            if (selected) yellow else muted,
            monoPaint
        )
        drawText(
            canvas,
            if (settings.chineseUi) item.category.titleZh else item.category.titleEn,
            right - dp(9f),
            top + rowH * 0.91f,
            rowH * 0.095f,
            colorOf(item.category),
            monoPaint,
            Paint.Align.RIGHT
        )
    }

    private fun drawRightPanel(canvas: Canvas, split: Float, top: Float) {
        val now = System.currentTimeMillis()
        val successActive = isSuccessActive(now)
        val right = width.toFloat()
        val panelWidth = right - split
        val statusH = height * 0.064f

        paint.color = panel
        canvas.drawRect(split, top, right, height.toFloat(), paint)
        paint.color = panelLight
        canvas.drawRect(split, top, right, top + statusH, paint)

        val status = when {
            now < errorUntil && settings.chineseUi -> "指令错误 // 序列已清除"
            now < errorUntil -> "INVALID CODE // SEQUENCE CLEARED"
            successActive && settings.chineseUi -> "战略配备已批准"
            successActive -> "STRATAGEM AUTHORIZED"
            settings.chineseUi -> "等待指令输入"
            else -> "AWAITING STRATAGEM CODE"
        }
        val statusColor = when {
            now < errorUntil -> red
            successActive -> green
            else -> yellow
        }
        drawText(
            canvas,
            "●  $status",
            split + dp(16f),
            top + statusH * 0.68f,
            height * 0.020f,
            statusColor,
            monoPaint
        )
        drawText(
            canvas,
            inputModeStatusLabel(),
            right - dp(16f),
            top + statusH * 0.68f,
            height * 0.018f,
            muted,
            monoPaint,
            Paint.Align.RIGHT
        )

        when {
            successActive && successItem != null ->
                drawSuccessState(canvas, split, top + statusH, panelWidth, successItem!!)
            selectedIndex != null ->
                drawSelectedState(canvas, split, top + statusH, panelWidth, items[selectedIndex!!])
            else ->
                drawBlindState(canvas, split, top + statusH, panelWidth)
        }

        when (settings.inputMode) {
            InputMode.GESTURE -> drawGestureZone(canvas, split, top + statusH, panelWidth)
            InputMode.D_PAD -> drawDPad(canvas)
            InputMode.FULL_SCREEN_GESTURE -> Unit
        }
    }

    /** The standard controls reserve the right-side command area; full-screen gestures do not. */
    private fun displayRight(split: Float, panelWidth: Float): Float =
        if (settings.inputMode == InputMode.FULL_SCREEN_GESTURE) width - dp(20f)
        else split + panelWidth * 0.61f

    private fun inputModeStatusLabel(): String = when (settings.inputMode) {
        InputMode.GESTURE -> "INPUT: GESTURE"
        InputMode.FULL_SCREEN_GESTURE -> "INPUT: FULL SWIPE"
        InputMode.D_PAD -> "INPUT: D-PAD"
    }

    private fun inputModeMenuLabel(): String = when (settings.inputMode) {
        InputMode.GESTURE -> if (settings.chineseUi) "滑动手势" else "GESTURE"
        InputMode.FULL_SCREEN_GESTURE -> if (settings.chineseUi) "全屏滑动手势" else "FULL SCREEN SWIPE"
        InputMode.D_PAD -> if (settings.chineseUi) "屏幕方向键" else "D-PAD"
    }

    private fun drawSelectedState(
        canvas: Canvas,
        split: Float,
        contentTop: Float,
        panelWidth: Float,
        item: Stratagem
    ) {
        val displayRight = displayRight(split, panelWidth)
        val displayCenter = (split + displayRight) / 2f
        val iconSize = min(height * 0.31f, panelWidth * 0.25f)
        val iconRect = RectF(
            displayCenter - iconSize / 2f,
            contentTop + height * 0.08f,
            displayCenter + iconSize / 2f,
            contentTop + height * 0.08f + iconSize
        )
        drawIcon(canvas, item, iconRect)

        drawCenteredText(
            canvas,
            if (settings.chineseUi) item.nameZh else item.nameEn,
            displayCenter,
            iconRect.bottom + height * 0.055f,
            height * 0.033f,
            pale,
            textPaint
        )
        drawCenteredText(
            canvas,
            if (settings.chineseUi) item.nameEn else item.nameZh,
            displayCenter,
            iconRect.bottom + height * 0.092f,
            height * 0.018f,
            muted,
            monoPaint
        )
        drawSequence(
            canvas,
            item.sequence,
            input.size,
            split + dp(24f),
            displayRight - dp(24f),
            contentTop + height * 0.57f
        )
        drawCenteredText(
            canvas,
            if (settings.chineseUi) "输入完整指令以授权部署" else "ENTER COMPLETE CODE TO AUTHORIZE",
            displayCenter,
            contentTop + height * 0.67f,
            height * 0.017f,
            muted,
            monoPaint
        )
    }

    private fun drawBlindState(
        canvas: Canvas,
        split: Float,
        contentTop: Float,
        panelWidth: Float
    ) {
        val displayRight = displayRight(split, panelWidth)
        val displayCenter = (split + displayRight) / 2f
        val candidates = if (input.isEmpty()) emptyList() else StratagemMatcher.candidates(items, input)

        drawCenteredText(
            canvas,
            if (input.isEmpty()) {
                if (settings.chineseUi) "直接输入任意战略配备指令" else "ENTER ANY STRATAGEM CODE"
            } else {
                if (settings.chineseUi) "匹配中的战略配备 · ${candidates.size}" else "MATCHING STRATAGEMS · ${candidates.size}"
            },
            displayCenter,
            contentTop + height * 0.08f,
            height * 0.025f,
            if (input.isEmpty()) muted else yellow,
            monoPaint
        )

        if (input.isEmpty()) {
            drawTerminalEmblem(
                canvas,
                displayCenter,
                contentTop + height * 0.32f,
                height * 0.17f,
                Color.rgb(58, 66, 63)
            )
            drawCenteredText(
                canvas,
                if (settings.chineseUi) "未指定目标" else "NO TARGET SELECTED",
                displayCenter,
                contentTop + height * 0.55f,
                height * 0.021f,
                Color.rgb(78, 86, 82),
                monoPaint
            )
        } else {
            val shown = candidates.take(12)
            val cell = min(height * 0.105f, panelWidth * 0.075f)
            val gap = dp(9f)
            val columns = 6
            val totalW = columns * cell + (columns - 1) * gap
            val startX = displayCenter - totalW / 2f
            shown.forEachIndexed { i, item ->
                val col = i % columns
                val row = i / columns
                val x = startX + col * (cell + gap)
                val y = contentTop + height * 0.14f + row * (cell + height * 0.055f)
                drawIcon(canvas, item, RectF(x, y, x + cell, y + cell))
                drawFittedCenteredText(
                    canvas,
                    if (settings.chineseUi) item.nameZh else item.nameEn,
                    x + cell / 2f,
                    y + cell + height * 0.025f,
                    cell,
                    height * 0.013f,
                    pale
                )
            }
            if (candidates.size > shown.size) {
                drawCenteredText(
                    canvas,
                    if (settings.chineseUi) "另有 ${candidates.size - shown.size} 项候选" else "+${candidates.size - shown.size} MORE MATCHES",
                    displayCenter,
                    contentTop + height * 0.52f,
                    height * 0.015f,
                    muted,
                    monoPaint
                )
            }
        }

        drawSequence(
            canvas,
            input,
            input.size,
            split + dp(24f),
            displayRight - dp(24f),
            contentTop + height * 0.66f,
            showEmptySlots = false
        )
    }

    private fun drawSuccessState(
        canvas: Canvas,
        split: Float,
        contentTop: Float,
        panelWidth: Float,
        item: Stratagem
    ) {
        val displayRight = displayRight(split, panelWidth)
        val centerX = (split + displayRight) / 2f
        // The WebView animation is already the visual feedback. Keep the old pulse only
        // for items that fall back to a static icon.
        val pulse = StratagemAnimation.forStratagemId(item.id) == null &&
            ((System.currentTimeMillis() / 80L) % 2L == 0L)
        val iconSize = min(height * 0.36f, panelWidth * 0.29f)
        val rect = RectF(
            centerX - iconSize / 2,
            contentTop + height * 0.10f,
            centerX + iconSize / 2,
            contentTop + height * 0.10f + iconSize
        )
        if (pulse) {
            paint.color = Color.argb(48, 113, 198, 145)
            canvas.drawRect(rect.left - dp(12f), rect.top - dp(12f), rect.right + dp(12f), rect.bottom + dp(12f), paint)
        }
        drawIcon(canvas, item, rect)
        drawCenteredText(
            canvas,
            if (settings.chineseUi) "部署授权确认" else "DEPLOYMENT AUTHORIZED",
            centerX,
            rect.bottom + height * 0.075f,
            height * 0.032f,
            green,
            monoPaint
        )
        drawCenteredText(
            canvas,
            if (settings.chineseUi) item.nameZh else item.nameEn,
            centerX,
            rect.bottom + height * 0.13f,
            height * 0.026f,
            pale,
            textPaint
        )
    }

    private fun drawSequence(
        canvas: Canvas,
        sequence: List<Direction>,
        completed: Int,
        left: Float,
        right: Float,
        centerY: Float,
        showEmptySlots: Boolean = true
    ) {
        if (sequence.isEmpty() && !showEmptySlots) {
            drawCenteredText(canvas, "— — —", (left + right) / 2f, centerY, height * 0.035f, Color.rgb(65, 72, 69), monoPaint)
            return
        }
        val count = sequence.size
        if (count == 0) return
        val box = min(height * 0.074f, (right - left - dp(8f) * (count - 1)) / count)
        val gap = min(dp(9f), box * 0.18f)
        val total = count * box + (count - 1) * gap
        var x = (left + right - total) / 2f
        sequence.forEachIndexed { index, direction ->
            val active = index < completed
            val rect = RectF(x, centerY - box / 2f, x + box, centerY + box / 2f)
            paint.color = if (active) yellow else Color.rgb(27, 32, 32)
            canvas.drawRect(rect, paint)
            strokePaint.color = if (active) yellow else Color.rgb(84, 93, 89)
            strokePaint.strokeWidth = dp(1.2f)
            canvas.drawRect(rect, strokePaint)
            drawCenteredText(
                canvas,
                direction.arrow,
                rect.centerX(),
                rect.centerY() - (monoPaint.ascent() + monoPaint.descent()) * 0.02f + box * 0.23f,
                box * 0.56f,
                if (active) bg else pale,
                monoPaint
            )
            x += box + gap
        }
    }

    private fun drawDPad(canvas: Canvas) {
        val layout = dPadLayout()
        val cx = layout.centerX
        val cy = layout.centerY

        drawCenteredText(
            canvas,
            if (settings.chineseUi) "战略指令输入" else "STRATAGEM INPUT",
            cx,
            height * 0.22f,
            height * 0.023f,
            pale,
            monoPaint
        )
        drawCenteredText(
            canvas,
            if (settings.chineseUi) "方向键模式" else "DIRECTIONAL CONTROL",
            cx,
            height * 0.265f,
            height * 0.015f,
            muted,
            monoPaint
        )

        Direction.entries.forEach { drawDirectionButton(canvas, it, dPadButtonRect(it, layout)) }

        paint.color = Color.rgb(10, 14, 15)
        canvas.drawCircle(cx, cy, layout.buttonSize * 0.31f, paint)
        strokePaint.color = Color.rgb(72, 83, 78)
        strokePaint.strokeWidth = dp(1.2f)
        canvas.drawCircle(cx, cy, layout.buttonSize * 0.31f, strokePaint)
        drawCenteredText(canvas, "SE", cx, cy + height * 0.009f, height * 0.019f, yellow, monoPaint)

        drawCenteredText(
            canvas,
            if (settings.chineseUi) "按系统返回键打开终端菜单" else "SYSTEM BACK · TERMINAL MENU",
            cx,
            height * 0.94f,
            height * 0.014f,
            Color.rgb(79, 87, 83),
            monoPaint
        )
    }

    private fun drawDirectionButton(canvas: Canvas, direction: Direction, rect: RectF) {
        val chamfer = min(dp(15f), rect.width() * 0.15f)
        paint.color = Color.rgb(27, 35, 35)
        canvas.drawPath(chamferedPath(rect, chamfer), paint)
        strokePaint.color = Color.rgb(135, 150, 142)
        strokePaint.strokeWidth = dp(1.6f)
        canvas.drawPath(chamferedPath(rect, chamfer), strokePaint)
        val inner = RectF(rect.left + dp(8f), rect.top + dp(8f), rect.right - dp(8f), rect.bottom - dp(8f))
        strokePaint.color = Color.rgb(59, 71, 66)
        strokePaint.strokeWidth = dp(1f)
        canvas.drawPath(chamferedPath(inner, chamfer * 0.62f), strokePaint)
        strokePaint.color = Color.argb(185, 255, 212, 56)
        strokePaint.strokeWidth = dp(2f)
        canvas.drawLine(rect.left + chamfer, rect.top + dp(3f), rect.right - chamfer, rect.top + dp(3f), strokePaint)
        drawCenteredText(
            canvas,
            direction.arrow,
            rect.centerX(),
            rect.centerY() - (monoPaint.ascent() + monoPaint.descent()) * 0.08f + rect.height() * 0.20f,
            rect.height() * 0.48f,
            yellow,
            monoPaint
        )
    }

    private data class DPadLayout(
        val centerX: Float,
        val centerY: Float,
        val buttonSize: Float,
        val gap: Float
    )

    private fun dPadLayout(): DPadLayout {
        val split = width * 0.255f
        val panelWidth = width - split
        val zoneLeft = split + panelWidth * 0.625f
        val zoneRight = width.toFloat()
        return DPadLayout(
            centerX = (zoneLeft + zoneRight) / 2f,
            centerY = height * 0.61f,
            buttonSize = min(height * 0.145f, (zoneRight - zoneLeft) * 0.235f),
            gap = dp(22f)
        )
    }

    private fun dPadButtonRect(direction: Direction, layout: DPadLayout): RectF = when (direction) {
        Direction.UP -> RectF(
            layout.centerX - layout.buttonSize / 2f,
            layout.centerY - layout.buttonSize - layout.gap,
            layout.centerX + layout.buttonSize / 2f,
            layout.centerY - layout.gap
        )
        Direction.DOWN -> RectF(
            layout.centerX - layout.buttonSize / 2f,
            layout.centerY + layout.gap,
            layout.centerX + layout.buttonSize / 2f,
            layout.centerY + layout.buttonSize + layout.gap
        )
        Direction.LEFT -> RectF(
            layout.centerX - layout.buttonSize - layout.gap,
            layout.centerY - layout.buttonSize / 2f,
            layout.centerX - layout.gap,
            layout.centerY + layout.buttonSize / 2f
        )
        Direction.RIGHT -> RectF(
            layout.centerX + layout.gap,
            layout.centerY - layout.buttonSize / 2f,
            layout.centerX + layout.buttonSize + layout.gap,
            layout.centerY + layout.buttonSize / 2f
        )
    }

    private fun chamferedPath(rect: RectF, chamfer: Float): Path = Path().apply {
        moveTo(rect.left + chamfer, rect.top)
        lineTo(rect.right - chamfer, rect.top)
        lineTo(rect.right, rect.top + chamfer)
        lineTo(rect.right, rect.bottom - chamfer)
        lineTo(rect.right - chamfer, rect.bottom)
        lineTo(rect.left + chamfer, rect.bottom)
        lineTo(rect.left, rect.bottom - chamfer)
        lineTo(rect.left, rect.top + chamfer)
        close()
    }

    private fun drawGestureZone(canvas: Canvas, split: Float, contentTop: Float, panelWidth: Float) {
        val left = split + panelWidth * 0.625f + dp(18f)
        val right = width - dp(18f)
        val top = contentTop + height * 0.12f
        val bottom = height - dp(24f)
        val rect = RectF(left, top, right, bottom)

        paint.color = Color.argb(110, 18, 23, 23)
        canvas.drawRoundRect(rect, dp(8f), dp(8f), paint)
        strokePaint.color = Color.rgb(67, 76, 72)
        strokePaint.strokeWidth = dp(1.2f)
        canvas.drawRoundRect(rect, dp(8f), dp(8f), strokePaint)

        val cx = rect.centerX()
        val cy = rect.centerY()
        drawCenteredText(canvas, "↑", cx, rect.top + rect.height() * 0.22f, height * 0.055f, Color.rgb(103, 112, 107), monoPaint)
        drawCenteredText(canvas, "↓", cx, rect.bottom - rect.height() * 0.16f, height * 0.055f, Color.rgb(103, 112, 107), monoPaint)
        drawCenteredText(canvas, "←", rect.left + rect.width() * 0.20f, cy, height * 0.055f, Color.rgb(103, 112, 107), monoPaint)
        drawCenteredText(canvas, "→", rect.right - rect.width() * 0.20f, cy, height * 0.055f, Color.rgb(103, 112, 107), monoPaint)
        drawCenteredText(
            canvas,
            if (settings.chineseUi) "在此区域滑动" else "SWIPE TO INPUT",
            cx,
            cy + height * 0.01f,
            height * 0.021f,
            pale,
            monoPaint
        )
    }

    private fun drawMenu(canvas: Canvas) {
        paint.color = Color.argb(218, 0, 0, 0)
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)

        val rect = RectF(width * 0.25f, height * 0.08f, width * 0.75f, height * 0.93f)
        paint.color = Color.rgb(16, 20, 21)
        canvas.drawRoundRect(rect, dp(8f), dp(8f), paint)
        strokePaint.color = yellow
        strokePaint.strokeWidth = dp(2f)
        canvas.drawRoundRect(rect, dp(8f), dp(8f), strokePaint)

        paint.color = yellow
        canvas.drawRect(rect.left, rect.top, rect.right, rect.top + height * 0.075f, paint)
        drawCenteredText(
            canvas,
            if (settings.chineseUi) "终端系统菜单" else "TERMINAL SYSTEM MENU",
            rect.centerX(),
            rect.top + height * 0.049f,
            height * 0.026f,
            bg,
            monoPaint
        )

        val entries = menuEntries()
        val listTop = rect.top + height * 0.095f
        val rowH = height * 0.088f
        entries.forEachIndexed { index, entry ->
            val top = listTop + index * rowH
            val row = RectF(rect.left + dp(18f), top, rect.right - dp(18f), top + rowH - dp(7f))
            paint.color = if (index == entries.lastIndex) Color.rgb(47, 25, 24) else Color.rgb(27, 33, 33)
            canvas.drawRoundRect(row, dp(3f), dp(3f), paint)
            strokePaint.color = if (index == entries.lastIndex) red else Color.rgb(66, 75, 72)
            strokePaint.strokeWidth = dp(1f)
            canvas.drawRoundRect(row, dp(3f), dp(3f), strokePaint)
            drawText(canvas, entry.first, row.left + dp(16f), row.centerY() + height * 0.009f, height * 0.020f, pale, textPaint)
            drawText(
                canvas,
                entry.second,
                row.right - dp(16f),
                row.centerY() + height * 0.009f,
                height * 0.019f,
                if (index == entries.lastIndex) red else yellow,
                monoPaint,
                Paint.Align.RIGHT
            )
        }

        drawCenteredText(
            canvas,
            if (settings.chineseUi) "再次按返回键关闭菜单" else "PRESS BACK AGAIN TO CLOSE",
            rect.centerX(),
            rect.bottom - height * 0.025f,
            height * 0.014f,
            muted,
            monoPaint
        )
    }

    private fun menuEntries(): List<Pair<String, String>> = if (settings.chineseUi) {
        listOf(
            "输入方式" to inputModeMenuLabel(),
            "界面语言" to "简体中文",
            "呼叫语音" to if (settings.chineseVoice) "中文" else "English",
            "潜兵声线" to "${settings.helldiverVoice} / 4",
            "终端声音" to if (settings.audioEnabled) "开启" else "关闭",
            "震动反馈" to if (settings.vibrationEnabled) "开启" else "关闭",
            "重新播放启动程序" to "执行",
            "关闭战略终端" to "退出"
        )
    } else {
        listOf(
            "INPUT METHOD" to inputModeMenuLabel(),
            "INTERFACE LANGUAGE" to "ENGLISH",
            "CALLOUT VOICE" to if (settings.chineseVoice) "中文" else "ENGLISH",
            "HELLDIVER VOICE" to "${settings.helldiverVoice} / 4",
            "TERMINAL AUDIO" to if (settings.audioEnabled) "ON" else "OFF",
            "HAPTIC FEEDBACK" to if (settings.vibrationEnabled) "ON" else "OFF",
            "REPLAY BOOT SEQUENCE" to "EXECUTE",
            "CLOSE STRATAGEM TERMINAL" to "EXIT"
        )
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (System.currentTimeMillis() - bootStart < bootDuration) return true

        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                downX = event.x
                downY = event.y
                lastY = event.y
                moved = false
                listTouchTarget = ListTouchTarget.NONE
                if (!menuVisible && downX < width * 0.255f) {
                    listScroller.forceFinished(true)
                    val geometry = listScrollGeometry()
                    if (geometry.maxScroll > 0f && listTrackHitRect(geometry).contains(event.x, event.y)) {
                        // A tap on the track jumps the handle there; holding and dragging it
                        // gives the long archive an immediate, precise fast-scroll control.
                        listTouchTarget = ListTouchTarget.THUMB
                        updateScrollFromThumb(event.y, geometry)
                        moved = true
                    } else {
                        listTouchTarget = ListTouchTarget.CONTENT
                        listVelocityTracker = VelocityTracker.obtain().also { it.addMovement(event) }
                    }
                    invalidate()
                }
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                when (listTouchTarget) {
                    ListTouchTarget.CONTENT -> {
                        listVelocityTracker?.addMovement(event)
                        val geometry = listScrollGeometry()
                        val dy = event.y - lastY
                        if (abs(event.y - downY) > listTouchSlop) moved = true
                        scrollOffset = (scrollOffset - dy).coerceIn(0f, geometry.maxScroll)
                        lastY = event.y
                        invalidate()
                    }
                    ListTouchTarget.THUMB -> {
                        updateScrollFromThumb(event.y, listScrollGeometry())
                        lastY = event.y
                        invalidate()
                    }
                    ListTouchTarget.NONE -> Unit
                }
                return true
            }
            MotionEvent.ACTION_UP -> {
                performClick()
                if (menuVisible) {
                    handleMenuTap(event.x, event.y)
                    return true
                }
                when (listTouchTarget) {
                    ListTouchTarget.CONTENT -> {
                        listVelocityTracker?.apply {
                            addMovement(event)
                            computeCurrentVelocity(1_000)
                            if (moved && abs(yVelocity) >= minListFlingVelocity) {
                                val maxScroll = listScrollGeometry().maxScroll.toInt()
                                listScroller.fling(
                                    0,
                                    scrollOffset.toInt(),
                                    0,
                                    -yVelocity.toInt(),
                                    0,
                                    0,
                                    0,
                                    maxScroll
                                )
                                postInvalidateOnAnimation()
                            }
                        }
                        if (!moved) selectListItem(event.y)
                        releaseListTouch()
                        return true
                    }
                    ListTouchTarget.THUMB -> {
                        releaseListTouch()
                        return true
                    }
                    ListTouchTarget.NONE -> Unit
                }
                when (settings.inputMode) {
                    InputMode.D_PAD -> directionAt(event.x, event.y)?.let(::enterDirection)
                    InputMode.GESTURE, InputMode.FULL_SCREEN_GESTURE ->
                        handleSwipe(downX, downY, event.x, event.y)
                }
                return true
            }
            MotionEvent.ACTION_CANCEL -> {
                releaseListTouch()
                return true
            }
        }
        return super.onTouchEvent(event)
    }

    override fun computeScroll() {
        if (listScroller.computeScrollOffset()) {
            scrollOffset = listScroller.currY.toFloat().coerceIn(0f, listScrollGeometry().maxScroll)
            postInvalidateOnAnimation()
        }
    }

    private fun releaseListTouch() {
        listVelocityTracker?.recycle()
        listVelocityTracker = null
        listTouchTarget = ListTouchTarget.NONE
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }

    private fun selectListItem(y: Float) {
        val geometry = listScrollGeometry()
        if (y < geometry.listTop) return
        val index = ((y - geometry.listTop + scrollOffset) / geometry.rowHeight).toInt()
        if (index !in items.indices) return
        selectedIndex = if (selectedIndex == index) null else index
        input.clear()
        successGeneration += 1
        successHold.reset()
        successItem = null
        feedback.input(this)
        invalidate()
    }

    private fun directionAt(x: Float, y: Float): Direction? {
        val layout = dPadLayout()
        return Direction.entries.firstOrNull { dPadButtonRect(it, layout).contains(x, y) }
    }

    private fun handleSwipe(startX: Float, startY: Float, endX: Float, endY: Float) {
        val dx = endX - startX
        val dy = endY - startY
        val threshold = dp(34f)
        if (max(abs(dx), abs(dy)) < threshold) return
        val direction = if (abs(dx) > abs(dy)) {
            if (dx > 0) Direction.RIGHT else Direction.LEFT
        } else {
            if (dy > 0) Direction.DOWN else Direction.UP
        }
        enterDirection(direction)
    }

    private fun enterDirection(direction: Direction) {
        if (isSuccessActive()) return
        feedback.input(this)
        val selected = selectedIndex?.let { items[it] }
        if (selected != null) {
            val expected = selected.sequence.getOrNull(input.size)
            if (expected != direction) {
                failInput()
                return
            }
            input += direction
            if (input == selected.sequence) completeInput(selected)
        } else {
            input += direction
            val candidates = StratagemMatcher.candidates(items, input)
            if (candidates.isEmpty()) {
                failInput()
                return
            }
            StratagemMatcher.exact(candidates, input)?.let(::completeInput)
        }
        invalidate()
    }

    private fun failInput() {
        input.clear()
        errorUntil = System.currentTimeMillis() + 680L
        feedback.error()
        invalidate()
    }

    private fun completeInput(item: Stratagem) {
        val animation = StratagemAnimation.forStratagemId(item.id)
        val now = System.currentTimeMillis()
        val generation = ++successGeneration
        successItem = item
        successHold.begin(
            now = now,
            minimumVisibleMs = animation?.durationMs ?: 1_500L,
            awaitsAnimation = animation != null
        )
        feedback.success(item) {
            if (generation != successGeneration) return@success
            successHold.authorizationResponseFinished()
            finishSuccessIfReady(System.currentTimeMillis())
            invalidate()
        }
        if (animation != null) {
            onAnimationRequested(item, successIconRect()) {
                if (generation != successGeneration) return@onAnimationRequested
                successHold.animationFinished()
                finishSuccessIfReady(System.currentTimeMillis())
                invalidate()
            }
        }
        invalidate()
    }

    private fun isSuccessActive(now: Long = System.currentTimeMillis()): Boolean =
        successItem != null && successHold.isActive(now)

    private fun finishSuccessIfReady(now: Long) {
        if (successItem == null || successHold.isActive(now)) return
        // Clear input before exposing the free-match screen, so a completed code
        // cannot render one frame of "matching stratagems" during the transition.
        input.clear()
        successItem = null
        successHold.reset()
    }

    private fun successIconRect(): RectF {
        val split = width * 0.255f
        val panelWidth = width - split
        val iconSize = min(height * 0.36f, panelWidth * 0.29f)
        val centerX = (split + displayRight(split, panelWidth)) / 2f
        val contentTop = height * 0.105f + height * 0.064f
        return RectF(
            centerX - iconSize / 2f,
            contentTop + height * 0.10f,
            centerX + iconSize / 2f,
            contentTop + height * 0.10f + iconSize
        )
    }

    fun handleBack() {
        menuVisible = !menuVisible
        invalidate()
    }

    private fun handleMenuTap(x: Float, y: Float) {
        val rect = RectF(width * 0.25f, height * 0.08f, width * 0.75f, height * 0.93f)
        val listTop = rect.top + height * 0.095f
        val rowH = height * 0.088f
        val index = ((y - listTop) / rowH).toInt()
        if (x !in rect.left..rect.right || index !in 0..7) return
        when (index) {
            0 -> settings.inputMode = settings.inputMode.next()
            1 -> settings.chineseUi = !settings.chineseUi
            2 -> settings.chineseVoice = !settings.chineseVoice
            3 -> {
                settings.helldiverVoice = settings.helldiverVoice % 4 + 1
                feedback.previewHelldiverVoice()
            }
            4 -> {
                settings.audioEnabled = !settings.audioEnabled
                if (!settings.audioEnabled) {
                    feedback.stopAudio()
                    successHold.authorizationResponseFinished()
                    finishSuccessIfReady(System.currentTimeMillis())
                }
            }
            5 -> settings.vibrationEnabled = !settings.vibrationEnabled
            6 -> {
                menuVisible = false
                bootStart = System.currentTimeMillis()
                feedback.boot()
            }
            7 -> (context as? MainActivity)?.exitTerminal()
        }
        invalidate()
    }

    @SuppressLint("DiscouragedApi")
    private fun drawIcon(canvas: Canvas, item: Stratagem, destination: RectF) {
        val bitmap = iconCache.getOrPut(item.iconName) {
            val id = resources.getIdentifier(item.iconName, "drawable", context.packageName)
            if (id == 0) null else BitmapFactory.decodeResource(resources, id)
        }
        if (bitmap != null) {
            canvas.drawBitmap(bitmap, null, destination, paint)
        } else {
            paint.color = colorOf(item.category)
            canvas.drawRect(destination, paint)
            drawCenteredText(
                canvas,
                item.nameEn.take(2).uppercase(),
                destination.centerX(),
                destination.centerY() + destination.height() * 0.10f,
                destination.height() * 0.25f,
                Color.WHITE,
                monoPaint
            )
        }
    }

    private fun drawTerminalEmblem(canvas: Canvas, cx: Float, cy: Float, radius: Float, color: Int) {
        strokePaint.color = color
        strokePaint.strokeWidth = max(dp(1f), radius * 0.045f)
        canvas.drawCircle(cx, cy, radius, strokePaint)
        canvas.drawCircle(cx, cy, radius * 0.78f, strokePaint)
        val path = Path()
        path.moveTo(cx, cy - radius * 0.63f)
        path.lineTo(cx + radius * 0.30f, cy - radius * 0.12f)
        path.lineTo(cx + radius * 0.12f, cy - radius * 0.12f)
        path.lineTo(cx + radius * 0.12f, cy + radius * 0.44f)
        path.lineTo(cx - radius * 0.12f, cy + radius * 0.44f)
        path.lineTo(cx - radius * 0.12f, cy - radius * 0.12f)
        path.lineTo(cx - radius * 0.30f, cy - radius * 0.12f)
        path.close()
        paint.color = color
        canvas.drawPath(path, paint)
        canvas.drawLine(cx - radius * 0.55f, cy + radius * 0.62f, cx + radius * 0.55f, cy + radius * 0.62f, strokePaint)
    }

    private fun drawScanlines(canvas: Canvas) {
        paint.color = Color.argb(13, 255, 255, 255)
        var y = 0f
        while (y < height) {
            canvas.drawRect(0f, y, width.toFloat(), y + 1f, paint)
            y += dp(4f)
        }
        if (System.currentTimeMillis() < errorUntil) {
            paint.color = Color.argb(34, 255, 55, 45)
            canvas.drawRect(width * 0.255f, height * 0.105f, width.toFloat(), height.toFloat(), paint)
        }
    }

    private fun colorOf(category: Category): Int = category.color.toInt()

    private fun drawText(
        canvas: Canvas,
        text: String,
        x: Float,
        y: Float,
        size: Float,
        color: Int,
        source: Paint,
        align: Paint.Align = Paint.Align.LEFT
    ) {
        source.textSize = size
        source.color = color
        source.textAlign = align
        source.style = Paint.Style.FILL
        canvas.drawText(text, x, y, source)
    }

    private fun drawCenteredText(
        canvas: Canvas,
        text: String,
        x: Float,
        y: Float,
        size: Float,
        color: Int,
        source: Paint
    ) = drawText(canvas, text, x, y, size, color, source, Paint.Align.CENTER)

    private fun drawFittedText(
        canvas: Canvas,
        text: String,
        x: Float,
        y: Float,
        maxWidth: Float,
        preferredSize: Float,
        color: Int,
        source: Paint
    ) {
        var size = preferredSize
        source.textSize = size
        while (source.measureText(text) > maxWidth && size > preferredSize * 0.62f) {
            size -= 1f
            source.textSize = size
        }
        drawText(canvas, text, x, y, size, color, source)
    }

    private fun drawFittedCenteredText(
        canvas: Canvas,
        text: String,
        x: Float,
        y: Float,
        maxWidth: Float,
        preferredSize: Float,
        color: Int
    ) {
        var size = preferredSize
        textPaint.textSize = size
        while (textPaint.measureText(text) > maxWidth && size > preferredSize * 0.66f) {
            size -= 1f
            textPaint.textSize = size
        }
        drawText(canvas, text, x, y, size, color, textPaint, Paint.Align.CENTER)
    }

    private fun dp(value: Float): Float = value * resources.displayMetrics.density

    fun close() {
        listScroller.forceFinished(true)
        releaseListTouch()
        handler.removeCallbacksAndMessages(null)
        feedback.close()
        iconCache.values.filterNotNull().forEach { if (!it.isRecycled) it.recycle() }
        iconCache.clear()
    }
}
