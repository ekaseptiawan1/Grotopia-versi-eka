package com.eka.grotopia

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.view.MotionEvent
import android.view.SurfaceHolder
import android.view.SurfaceView
import kotlin.math.max
import kotlin.math.min

class EkaGameView(context: Context) : SurfaceView(context), SurfaceHolder.Callback, Runnable {
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private var worker: Thread? = null
    @Volatile private var running = false
    private val tile = 48f
    private val world = Array(34) { IntArray(70) }
    private var x = 7f
    private var y = 18f
    private var vy = 0f
    private var cameraX = 0f
    private var cameraY = 0f
    private var direction = 1
    private var movement = 0
    private var jumpPressed = false
    private var minePressed = false
    private var placePressed = false
    private var coins = 0
    private var last = System.nanoTime()

    init {
        holder.addCallback(this)
        isFocusable = true
        for (col in 0 until 70) {
            val surface = 20 + (col * 7 % 3)
            for (row in surface until 34) world[row][col] = if (row == surface) 1 else if (row < surface + 4) 2 else 3
        }
        for (col in 4..10) world[20][col] = 1
    }

    override fun surfaceCreated(holder: SurfaceHolder) {
        running = true
        worker = Thread(this, "EkaGrotopiaLoop").also { it.start() }
    }
    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) = Unit
    override fun surfaceDestroyed(holder: SurfaceHolder) {
        running = false
        try { worker?.join(500) } catch (_: InterruptedException) { Thread.currentThread().interrupt() }
    }

    override fun run() {
        last = System.nanoTime()
        while (running) {
            val now = System.nanoTime()
            val dt = min(0.033f, (now - last) / 1_000_000_000f)
            last = now
            update(dt)
            val canvas = holder.lockCanvas()
            if (canvas != null) {
                try { render(canvas) } finally { holder.unlockCanvasAndPost(canvas) }
            }
        }
    }

    private fun update(dt: Float) {
        x = (x + movement * 5.2f * dt).coerceIn(1f, 68f)
        if (movement != 0) direction = movement
        if (jumpPressed && vy == 0f) vy = -9.5f
        jumpPressed = false
        vy += 22f * dt
        y += vy * dt
        val foot = (y + 0.85f).toInt()
        val col = x.toInt()
        if (foot in 0..33 && world[foot][col] != 0 && vy >= 0f) {
            y = foot - 0.86f
            vy = 0f
        }
        if (y > 34f) { x = 7f; y = 18f; vy = 0f }
        val tx = (x.toInt() + direction).coerceIn(0, 69)
        val ty = (y.toInt() + 1).coerceIn(0, 33)
        if (minePressed && world[ty][tx] != 0) { world[ty][tx] = 0; coins++; minePressed = false }
        if (placePressed && world[ty][tx] == 0) { world[ty][tx] = 1; placePressed = false }
        cameraX = (x * tile - width / 2f).coerceIn(0f, max(0f, 70 * tile - width))
        cameraY = (y * tile - height / 2f).coerceIn(0f, max(0f, 34 * tile - height))
    }

    private fun render(c: Canvas) {
        c.drawColor(0xFF75C9E8.toInt())
        val left = (cameraX / tile).toInt().coerceAtLeast(0)
        val right = min(69, ((cameraX + width) / tile).toInt() + 1)
        val top = (cameraY / tile).toInt().coerceAtLeast(0)
        val bottom = min(33, ((cameraY + height) / tile).toInt() + 1)
        for (row in top..bottom) for (col in left..right) {
            val id = world[row][col]
            if (id != 0) {
                val sx = col * tile - cameraX
                val sy = row * tile - cameraY
                p.color = when (id) { 1 -> 0xFF55B84A.toInt(); 2 -> 0xFF9B6A43.toInt(); else -> 0xFF777D88.toInt() }
                c.drawRect(sx, sy, sx + tile, sy + tile, p)
                p.color = 0x33555555
                c.drawRect(sx, sy, sx + tile, sy + 4f, p)
            }
        }
        val sx = x * tile - cameraX
        val sy = y * tile - cameraY
        p.color = 0xFF24324A.toInt()
        c.drawRoundRect(RectF(sx + 7, sy + 8, sx + 41, sy + 47), 8f, 8f, p)
        p.color = 0xFFFFD3A1.toInt()
        c.drawCircle(sx + 24, sy + 12, 12f, p)
        p.color = 0xFF202020.toInt()
        c.drawCircle(sx + 24 + direction * 5, sy + 10, 2f, p)
        p.color = 0xCC172238.toInt()
        c.drawRoundRect(RectF(16f, 14f, 300f, 74f), 12f, 12f, p)
        p.color = -1
        p.textSize = 22f
        c.drawText("EKA GROTOPIA", 28f, 40f, p)
        p.textSize = 16f
        c.drawText("Koin: " + coins + "   Dunia: Eka Land", 28f, 62f, p)
        button(c, 20f, height - 96f, 86f, 72f, "◀")
        button(c, 116f, height - 96f, 86f, 72f, "▶")
        button(c, width - 290f, height - 96f, 82f, 72f, "LOMPAT")
        button(c, width - 196f, height - 96f, 82f, 72f, "TAMBANG")
        button(c, width - 102f, height - 96f, 82f, 72f, "PASANG")
    }

    private fun button(c: Canvas, bx: Float, by: Float, bw: Float, bh: Float, label: String) {
        p.color = 0xCC172238.toInt()
        c.drawRoundRect(RectF(bx, by, bx + bw, by + bh), 13f, 13f, p)
        p.color = -1
        p.textSize = if (label.length > 5) 13f else 29f
        c.drawText(label, bx + (bw - p.measureText(label)) / 2f, by + bh / 2f + 7f, p)
    }

    override fun onTouchEvent(e: MotionEvent): Boolean {
        val up = e.action == MotionEvent.ACTION_UP || e.action == MotionEvent.ACTION_CANCEL
        if (up) { movement = 0; minePressed = false; placePressed = false; return true }
        val tx = e.x
        val ty = e.y
        movement = when {
            tx < 110f && ty > height - 120f -> -1
            tx < 210f && ty > height - 120f -> 1
            else -> 0
        }
        if (e.action == MotionEvent.ACTION_DOWN) {
            when {
                tx > width - 290f && tx < width - 200f && ty > height - 120f -> jumpPressed = true
                tx > width - 200f && tx < width - 108f && ty > height - 120f -> minePressed = true
                tx > width - 108f && ty > height - 120f -> placePressed = true
            }
        }
        return true
    }
}
