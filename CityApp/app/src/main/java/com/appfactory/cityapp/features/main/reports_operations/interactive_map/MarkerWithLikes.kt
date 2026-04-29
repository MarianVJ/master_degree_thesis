package com.appfactory.cityapp.features.main.reports_operations.interactive_map

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.Color
import androidx.compose.runtime.Composable

object MarkerIconFactory {

    fun createLikesMarker(likes: Long, baseHue: Float): Bitmap {
        val size = 100
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val intensity = calculateIntensity(likes+3) // new



        val brightness = when {
            likes > 50 -> 1f
            likes > 25 -> 0.9f
            likes > 10 -> 0.8f
            likes > 5  -> 0.7f
            likes > 0  -> 0.6f
            else       -> 0.5f
        }

        val hsvColor = floatArrayOf(
            baseHue,
            1f,   // ← decoloring effect
            brightness
        )


        val paint = Paint().apply {
            color = Color.HSVToColor(hsvColor)
            isAntiAlias = true
        }

        canvas.drawCircle(size / 2f, size / 2f, size / 2.3f, paint)

        val textPaint = Paint().apply {
            color = Color.WHITE
            isAntiAlias = true
            textSize = 32f
            typeface = Typeface.DEFAULT_BOLD
            textAlign = Paint.Align.CENTER
        }

        canvas.drawText(
            likes.toString(),
            size / 2f,
            size * 0.70f,
            textPaint
        )

        return bitmap
    }
}



//It its over 50 to be colored at a scale (highest)
//It its over 25 to be colored at a scale
//It its over 10 to be colored at a scale
//It its over 5 to be colored at a scale
//It its over 0 to be colored at a scale (lowest)
fun calculateIntensity(likes: Long): Float {
    return when {
        likes > 50 -> 1.0f   // strongest
        likes > 25 -> 0.85f
        likes > 10 -> 0.70f
        likes > 5  -> 0.55f
        likes > 0  -> 0.40f
        else       -> 0.30f
    }
}