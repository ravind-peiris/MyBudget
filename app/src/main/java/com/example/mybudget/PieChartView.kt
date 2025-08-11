package com.example.mybudget

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import kotlin.math.min

class PieChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.BLACK
        textSize = 40f
        textAlign = Paint.Align.CENTER
    }
    private val rect = RectF()
    
    // Data for the pie chart
    private var data: List<PieSlice> = emptyList()
    private var centerText: String = ""
    
    // Colors for the pie chart
    private val colors = listOf(
        Color.parseColor("#4CAF50"),  // Green
        Color.parseColor("#2196F3"),  // Blue
        Color.parseColor("#FFC107"),  // Yellow
        Color.parseColor("#9C27B0"),  // Purple
        Color.parseColor("#FF5722"),  // Deep Orange
        Color.parseColor("#607D8B"),  // Blue Grey
        Color.parseColor("#009688"),  // Teal
        Color.parseColor("#E91E63"),  // Pink
        Color.parseColor("#3F51B5"),  // Indigo
        Color.parseColor("#CDDC39")   // Lime
    )
    
    fun setData(newData: List<PieSlice>, centerText: String = "") {
        data = newData
        this.centerText = centerText
        invalidate()
    }
    
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        
        if (data.isEmpty()) return
        
        val width = width.toFloat()
        val height = height.toFloat()
        val radius = min(width, height) / 2 * 0.8f
        val centerX = width / 2
        val centerY = height / 2
        
        rect.set(centerX - radius, centerY - radius, centerX + radius, centerY + radius)
        
        var startAngle = 0f
        val total = data.sumOf { it.value }
        
        // Draw pie slices
        data.forEachIndexed { index, slice ->
            val sweepAngle = (slice.value / total * 360).toFloat()
            paint.color = colors[index % colors.size]
            canvas.drawArc(rect, startAngle, sweepAngle, true, paint)
            
            // Calculate position for label
            val midAngle = startAngle + sweepAngle / 2
            val labelRadius = radius * 0.7f
            val labelX = centerX + (labelRadius * kotlin.math.cos(Math.toRadians(midAngle.toDouble()))).toFloat()
            val labelY = centerY + (labelRadius * kotlin.math.sin(Math.toRadians(midAngle.toDouble()))).toFloat()
            
            // Draw label if slice is big enough
            if (sweepAngle > 15) {
                textPaint.textSize = 30f
                canvas.drawText(slice.label, labelX, labelY, textPaint)
                
                textPaint.textSize = 25f
                canvas.drawText("${(slice.value / total * 100).toInt()}%", 
                    labelX, 
                    labelY + 35f, 
                    textPaint)
            }
            
            startAngle += sweepAngle
        }
        
        // Draw center circle (white)
        paint.color = Color.WHITE
        canvas.drawCircle(centerX, centerY, radius * 0.4f, paint)
        
        // Draw center text
        textPaint.textSize = 40f
        canvas.drawText(centerText, centerX, centerY, textPaint)
    }
    
    data class PieSlice(val label: String, val value: Double)
}
