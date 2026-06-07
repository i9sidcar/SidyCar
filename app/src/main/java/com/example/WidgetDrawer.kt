package com.example

import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.*
import android.os.BatteryManager
import java.text.SimpleDateFormat
import java.util.*

object WidgetDrawer {

    fun drawClockToBitmap(
        context: Context,
        width: Int,
        height: Int,
        calendar: Calendar,
        config: WidgetConfig
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawClock(context, canvas, width, height, calendar, config)
        return bitmap
    }

    fun drawClock(
        context: Context,
        canvas: Canvas,
        width: Int,
        height: Int,
        calendar: Calendar,
        config: WidgetConfig
    ) {
        val w = width.toFloat()
        val h = height.toFloat()

        // 1. Parse colors securely
        val bgColor = safeParseColor(config.backgroundColor, Color.parseColor("#33000000"))
        val borderColor = safeParseColor(config.borderColor, Color.parseColor("#8800FFFF"))
        val textColor = safeParseColor(config.textColor, Color.WHITE)
        val glowColor = safeParseColor(config.glowColor, Color.parseColor("#00FFFF"))
        val dateColor = safeParseColor(config.dateColor, Color.parseColor("#CCFFFFFF"))

        // 2. Draw Background Card
        val margin = 8f
        val rect = RectF(margin, margin, w - margin, h - margin)
        
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = bgColor
            style = Paint.Style.FILL
        }

        // Drop shadow for the widget background card if glass/neon
        if (config.theme == "neon") {
            bgPaint.setShadowLayer(10f, 0f, 4f, Color.argb(120, Color.red(glowColor), Color.green(glowColor), Color.blue(glowColor)))
        } else if (config.theme == "glass") {
            bgPaint.setShadowLayer(8f, 0f, 4f, Color.parseColor("#44000000"))
        }

        canvas.drawRoundRect(rect, config.cornerRadius, config.cornerRadius, bgPaint)

        // Draw Border
        if (config.borderWidth > 0) {
            val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = borderColor
                strokeWidth = config.borderWidth
                style = Paint.Style.STROKE
            }
            if (config.theme == "neon") {
                borderPaint.setShadowLayer(config.glowRadius / 2f, 0f, 0f, glowColor)
            }
            canvas.drawRoundRect(rect, config.cornerRadius, config.cornerRadius, borderPaint)
        }

        // Apply visual themes with custom typography and alignments
        if (config.theme == "analog") {
            drawAnalogClock(context, canvas, rect, calendar, config, textColor, glowColor, dateColor)
        } else {
            drawDigitalClock(context, canvas, rect, calendar, config, textColor, glowColor, dateColor)
        }
    }

    private fun drawDigitalClock(
        context: Context,
        canvas: Canvas,
        rect: RectF,
        calendar: Calendar,
        config: WidgetConfig,
        textColor: Int,
        glowColor: Int,
        dateColor: Int
    ) {
        val cX = rect.centerX()
        val cY = rect.centerY()
        val h = rect.height()
        val w = rect.width()

        // Setup Time String
        val is24 = config.use24Hour
        val hourFormat = if (is24) "HH" else "hh"
        val minFormat = "mm"
        
        val hourStr = SimpleDateFormat(hourFormat, Locale.getDefault()).format(calendar.time)
        val minStr = SimpleDateFormat(minFormat, Locale.getDefault()).format(calendar.time)
        val timeStr = "$hourStr:$minStr"
        val amPmStr = if (!is24) {
            SimpleDateFormat("a", Locale.getDefault()).format(calendar.time)
        } else {
            ""
        }

        // Configure Fonts and Typefaces
        val timePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textColor
            textAlign = Paint.Align.CENTER
        }

        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = dateColor
            textSize = h * 0.10f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }

        val extraPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = dateColor
            textSize = h * 0.10f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }

        // Customize Fonts based on Theme
        when (config.theme) {
            "neon" -> {
                timePaint.typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                timePaint.textSize = h * 0.45f
                if (config.glowRadius > 0) {
                    timePaint.setShadowLayer(config.glowRadius, 0f, 0f, glowColor)
                    labelPaint.setShadowLayer(config.glowRadius / 2f, 0f, 0f, glowColor)
                }
            }
            "led" -> {
                timePaint.typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                timePaint.textSize = h * 0.45f
                // Render faint background segment placeholders for realism
                val ledBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.argb(30, Color.red(textColor), Color.green(textColor), Color.blue(textColor))
                    typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                    textSize = h * 0.45f
                    textAlign = Paint.Align.CENTER
                }
                canvas.drawText("88:88", cX, cY + (timePaint.textSize * 0.35f), ledBgPaint)
                
                if (config.glowRadius > 0) {
                    timePaint.setShadowLayer(config.glowRadius, 0f, 0f, glowColor)
                }
            }
            "glass" -> {
                timePaint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                timePaint.textSize = h * 0.42f
                if (config.glowRadius > 0) {
                    timePaint.setShadowLayer(config.glowRadius, 0f, 0f, glowColor)
                }
            }
            "minimal" -> {
                timePaint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                timePaint.textSize = h * 0.48f
            }
            else -> { // Default / simple
                timePaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                timePaint.textSize = h * 0.42f
            }
        }

        // Draw Time Text
        val timeOffsetY = cY + (timePaint.textSize * 0.32f) - (if (config.showDate || config.customLabel.isNotEmpty() || config.showBattery || config.showAlarm) h * 0.12f else 0f)
        canvas.drawText(timeStr, cX, timeOffsetY, timePaint)

        // Draw AM/PM
        if (amPmStr.isNotEmpty()) {
            val amPmPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = textColor
                textSize = h * 0.14f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                textAlign = Paint.Align.LEFT
            }
            if (config.theme == "neon" && config.glowRadius > 0) {
                amPmPaint.setShadowLayer(config.glowRadius, 0f, 0f, glowColor)
            }
            val timeWidth = timePaint.measureText(timeStr)
            canvas.drawText(amPmStr, cX + (timeWidth / 2f) + 8f, timeOffsetY, amPmPaint)
        }

        // Draw Date Layout
        var dateOffsetY = timeOffsetY + h * 0.18f
        if (config.showDate) {
            val dateStr = try {
                val locale = Locale.getDefault()
                val sdf = SimpleDateFormat(config.dateFormat, locale)
                sdf.format(calendar.time).uppercase()
            } catch (e: Exception) {
                SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(calendar.time).uppercase()
            }

            val datePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = dateColor
                textSize = h * 0.11f
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            if (config.theme == "neon" && config.glowRadius > 0) {
                datePaint.setShadowLayer(config.glowRadius / 2f, 0f, 0f, glowColor)
            }
            canvas.drawText(dateStr, cX, dateOffsetY, datePaint)
            dateOffsetY += h * 0.15f
        }

        // Draw Custom Label or Metadata Row
        if (config.customLabel.isNotEmpty()) {
            val labelText = if (config.customLabel.length > 24) config.customLabel.take(24) + "..." else config.customLabel
            canvas.drawText(labelText.uppercase(), cX, dateOffsetY, labelPaint)
            dateOffsetY += h * 0.14f
        }

        // Draw Bottom Complications (Battery & Alarm)
        val complications = mutableListOf<String>()
        
        // Battery status
        if (config.showBattery) {
            val batteryLevel = getBatteryPercentage(context)
            complications.add("🔋 $batteryLevel%")
        }

        // Next Alarm
        if (config.showAlarm) {
            val nextAlarm = getNextAlarmTime(context)
            if (nextAlarm.isNotEmpty()) {
                complications.add("⏰ $nextAlarm")
            }
        }

        if (complications.isNotEmpty()) {
            val compPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb(180, Color.red(dateColor), Color.green(dateColor), Color.blue(dateColor))
                textSize = h * 0.085f
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
            }
            val textToDraw = complications.joinToString("   ")
            canvas.drawText(textToDraw, cX, rect.bottom - h * 0.08f, compPaint)
        }
    }

    private fun drawAnalogClock(
        context: Context,
        canvas: Canvas,
        rect: RectF,
        calendar: Calendar,
        config: WidgetConfig,
        textColor: Int,
        glowColor: Int,
        dateColor: Int
    ) {
        val h = rect.height()
        val w = rect.width()

        // For analog clocks, we can place a beautiful Round Clock dial on the left side,
        // and the Date/Info detail panel on the right side! This looks exceptionally gorgeous on a 4x2 wide screen widget!
        // Let's divide the space: Left side (Analog Dial), Right side (Calendar Info & complications).
        val dialSize = h * 0.82f
        val dialCenterX = rect.left + dialSize / 2f + h * 0.12f
        val dialCenterY = rect.centerY()

        // 1. Draw Dial Face Circle
        val dialRadius = dialSize / 2f
        val facePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(40, Color.red(textColor), Color.green(textColor), Color.blue(textColor))
            style = Paint.Style.FILL
        }
        canvas.drawCircle(dialCenterX, dialCenterY, dialRadius, facePaint)

        // Glow outline for Neon theme
        val outlinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textColor
            strokeWidth = 2.5f
            style = Paint.Style.STROKE
        }
        if (config.theme == "neon" && config.glowRadius > 0) {
            outlinePaint.setShadowLayer(config.glowRadius, 0f, 0f, glowColor)
        }
        canvas.drawCircle(dialCenterX, dialCenterY, dialRadius, outlinePaint)

        // 2. Draw Watch Dial Markers (Hours 12, 1, 2... 11)
        val markerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textColor
            style = Paint.Style.FILL
            strokeWidth = 2f
        }
        
        for (i in 0 until 12) {
            val angleRad = Math.toRadians(i * 30.0)
            val outerRadius = dialRadius - 3f
            val innerRadius = dialRadius - (if (i % 3 == 0) h * 0.08f else h * 0.04f)
            
            val startX = (dialCenterX + outerRadius * Math.sin(angleRad)).toFloat()
            val startY = (dialCenterY - outerRadius * Math.cos(angleRad)).toFloat()
            
            val endX = (dialCenterX + innerRadius * Math.sin(angleRad)).toFloat()
            val endY = (dialCenterY - innerRadius * Math.cos(angleRad)).toFloat()
            
            canvas.drawLine(startX, startY, endX, endY, markerPaint)
        }

        // Draw clock hands: Hour, Minute
        val hour = calendar.get(Calendar.HOUR)
        val minute = calendar.get(Calendar.MINUTE)
        val second = calendar.get(Calendar.SECOND)

        // Rotation angles
        val hourAngle = (hour * 30.0 + minute * 0.5)
        val minAngle = (minute * 6.0)
        val secAngle = (second * 6.0)

        // Draw Hour Hand
        val hourHandLength = dialRadius * 0.55f
        val hourRad = Math.toRadians(hourAngle)
        val hourEndX = (dialCenterX + hourHandLength * Math.sin(hourRad)).toFloat()
        val hourEndY = (dialCenterY - hourHandLength * Math.cos(hourRad)).toFloat()
        val hourPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textColor
            strokeWidth = 5.5f
            strokeCap = Paint.Cap.ROUND
        }
        if (config.theme == "neon" && config.glowRadius > 0) {
            hourPaint.setShadowLayer(config.glowRadius, 0f, 0f, glowColor)
        }
        canvas.drawLine(dialCenterX, dialCenterY, hourEndX, hourEndY, hourPaint)

        // Draw Minute Hand
        val minHandLength = dialRadius * 0.80f
        val minRad = Math.toRadians(minAngle)
        val minEndX = (dialCenterX + minHandLength * Math.sin(minRad)).toFloat()
        val minEndY = (dialCenterY - minHandLength * Math.cos(minRad)).toFloat()
        val minPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textColor
            strokeWidth = 3.5f
            strokeCap = Paint.Cap.ROUND
        }
        if (config.theme == "neon" && config.glowRadius > 0) {
            minPaint.setShadowLayer(config.glowRadius, 0f, 0f, glowColor)
        }
        canvas.drawLine(dialCenterX, dialCenterY, minEndX, minEndY, minPaint)

        // Draw Pivot Center Hub
        val hubPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = glowColor
            style = Paint.Style.FILL
        }
        canvas.drawCircle(dialCenterX, dialCenterY, 6f, hubPaint)

        // 3. Right Side: Date & Complications
        val rightSideCenterX = dialCenterX + dialRadius + (w - (dialCenterX + dialRadius)) / 2f
        var textY = rect.top + h * 0.28f

        // Draw Digital mini-time reference (optional but beautiful!)
        val timeSdf = if (config.use24Hour) "HH:mm" else "hh:mm a"
        val digitalTime = SimpleDateFormat(timeSdf, Locale.getDefault()).format(calendar.time)
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textColor
            textSize = h * 0.14f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        if (config.theme == "neon" && config.glowRadius > 0) {
            textPaint.setShadowLayer(config.glowRadius / 2f, 0f, 0f, glowColor)
        }
        canvas.drawText(digitalTime, rightSideCenterX, textY, textPaint)
        textY += h * 0.18f

        // Draw Date
        if (config.showDate) {
            val dateStr = try {
                SimpleDateFormat(config.dateFormat, Locale.getDefault()).format(calendar.time)
            } catch (e: Exception) {
                SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(calendar.time)
            }
            val datePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = dateColor
                textSize = h * 0.10f
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            }
            canvas.drawText(dateStr, rightSideCenterX, textY, datePaint)
            textY += h * 0.15f
        }

        // Custom Label
        if (config.customLabel.isNotEmpty()) {
            val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = dateColor
                textSize = h * 0.09f
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.ITALIC)
            }
            canvas.drawText(config.customLabel.uppercase(), rightSideCenterX, textY, labelPaint)
            textY += h * 0.14f
        }

        // Draw Alarm / Battery status
        val complications = mutableListOf<String>()
        if (config.showBattery) {
            val bat = getBatteryPercentage(context)
            complications.add("🔋 $bat%")
        }
        if (config.showAlarm) {
            val alarm = getNextAlarmTime(context)
            if (alarm.isNotEmpty()) {
                complications.add("⏰ $alarm")
            }
        }
        if (complications.isNotEmpty()) {
            val metadataPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb(170, Color.red(dateColor), Color.green(dateColor), Color.blue(dateColor))
                textSize = h * 0.08f
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
            }
            canvas.drawText(complications.joinToString(" | "), rightSideCenterX, rect.bottom - h * 0.10f, metadataPaint)
        }
    }

    private fun safeParseColor(hex: String, fallback: Int): Int {
        return try {
            Color.parseColor(hex)
        } catch (e: Exception) {
            fallback
        }
    }

    private fun getBatteryPercentage(context: Context): Int {
        return try {
            val batteryStatus: Intent? = context.registerReceiver(
                null,
                IntentFilter(Intent.ACTION_BATTERY_CHANGED)
            )
            val level = batteryStatus?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
            val scale = batteryStatus?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
            if (level != -1 && scale != -1) {
                ((level.toFloat() / scale.toFloat()) * 100).toInt()
            } else {
                50
            }
        } catch (e: Exception) {
            75
        }
    }

    private fun getNextAlarmTime(context: Context): String {
        return try {
            val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val nextAlarm = am.nextAlarmClock
            if (nextAlarm != null) {
                val timeInMillis = nextAlarm.triggerTime
                val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
                sdf.format(Date(timeInMillis))
            } else {
                ""
            }
        } catch (e: Exception) {
            ""
        }
    }
}
