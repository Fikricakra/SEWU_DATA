package com.example.sewu_data.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke

/** Ilustrasi pasar vektor sederhana agar tidak membutuhkan aset gambar eksternal. */
@Composable
fun MarketIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        drawRect(Color(0xFFF0DFC3))
        drawCircle(Color(0xFFE8B965), radius = h * 0.105f, center = Offset(w * 0.82f, h * 0.23f))

        val farHill = Path().apply {
            moveTo(0f, h * 0.66f)
            lineTo(w * 0.20f, h * 0.32f)
            lineTo(w * 0.35f, h * 0.55f)
            lineTo(w * 0.54f, h * 0.25f)
            lineTo(w * 0.77f, h * 0.60f)
            lineTo(w, h * 0.38f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(farHill, Color(0xFFB7B88B))

        val nearHill = Path().apply {
            moveTo(0f, h * 0.76f)
            lineTo(w * 0.22f, h * 0.56f)
            lineTo(w * 0.43f, h * 0.69f)
            lineTo(w * 0.66f, h * 0.48f)
            lineTo(w, h * 0.72f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(nearHill, Color(0xFF7D8B59))

        // Tanah pasar
        drawRect(Color(0xFFD5B58A), topLeft = Offset(0f, h * 0.72f), size = Size(w, h * 0.28f))

        // Kios kiri
        drawRect(Color(0xFFFAF2E4), topLeft = Offset(w * 0.08f, h * 0.48f), size = Size(w * 0.30f, h * 0.30f))
        val roofLeft = Path().apply {
            moveTo(w * 0.045f, h * 0.49f)
            lineTo(w * 0.23f, h * 0.30f)
            lineTo(w * 0.42f, h * 0.49f)
            close()
        }
        drawPath(roofLeft, Color(0xFF9B4D2C))
        drawPath(roofLeft, Color(0xFF71351F), style = Stroke(width = 3f))
        drawRect(Color(0xFFB86A3D), topLeft = Offset(w * 0.08f, h * 0.56f), size = Size(w * 0.30f, h * 0.055f))
        drawRect(Color(0xFFE7C18D), topLeft = Offset(w * 0.11f, h * 0.65f), size = Size(w * 0.24f, h * 0.09f))

        // Kios kanan
        drawRect(Color(0xFFFFF7E9), topLeft = Offset(w * 0.58f, h * 0.43f), size = Size(w * 0.29f, h * 0.34f))
        val roofRight = Path().apply {
            moveTo(w * 0.54f, h * 0.44f)
            lineTo(w * 0.725f, h * 0.24f)
            lineTo(w * 0.91f, h * 0.44f)
            close()
        }
        drawPath(roofRight, Color(0xFFB65E35))
        drawPath(roofRight, Color(0xFF71351F), style = Stroke(width = 3f))
        drawRect(Color(0xFFD98B55), topLeft = Offset(w * 0.58f, h * 0.51f), size = Size(w * 0.29f, h * 0.06f))
        drawRect(Color(0xFFDFC08F), topLeft = Offset(w * 0.62f, h * 0.65f), size = Size(w * 0.21f, h * 0.085f))

        // Tenda dan garis kayu
        drawLine(Color(0xFF6A4129), Offset(w * 0.13f, h * 0.50f), Offset(w * 0.13f, h * 0.77f), strokeWidth = 4f)
        drawLine(Color(0xFF6A4129), Offset(w * 0.34f, h * 0.50f), Offset(w * 0.34f, h * 0.77f), strokeWidth = 4f)
        drawLine(Color(0xFF6A4129), Offset(w * 0.63f, h * 0.45f), Offset(w * 0.63f, h * 0.78f), strokeWidth = 4f)
        drawLine(Color(0xFF6A4129), Offset(w * 0.83f, h * 0.45f), Offset(w * 0.83f, h * 0.78f), strokeWidth = 4f)

        // Pedagang dan pengunjung, dibuat sebagai siluet sederhana
        drawCircle(Color(0xFF9B5B3C), radius = h * 0.055f, center = Offset(w * 0.49f, h * 0.58f))
        drawRoundRect(Color(0xFF4E6E45), topLeft = Offset(w * 0.445f, h * 0.63f), size = Size(w * 0.09f, h * 0.19f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(10f, 10f))
        drawCircle(Color(0xFF8D5137), radius = h * 0.045f, center = Offset(w * 0.56f, h * 0.63f))
        drawRoundRect(Color(0xFFB85028), topLeft = Offset(w * 0.525f, h * 0.675f), size = Size(w * 0.07f, h * 0.14f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(10f, 10f))

        // Keranjang hasil bumi
        drawCircle(Color(0xFFB88E56), radius = h * 0.07f, center = Offset(w * 0.29f, h * 0.78f))
        drawCircle(Color(0xFF78904E), radius = h * 0.035f, center = Offset(w * 0.26f, h * 0.72f))
        drawCircle(Color(0xFF9AAB60), radius = h * 0.035f, center = Offset(w * 0.32f, h * 0.72f))
        drawCircle(Color(0xFFD29D54), radius = h * 0.045f, center = Offset(w * 0.73f, h * 0.77f))
        drawCircle(Color(0xFF8D9D59), radius = h * 0.03f, center = Offset(w * 0.71f, h * 0.72f))

        // Daun bambu di sudut
        drawLine(Color(0xFF4E6E45), Offset(w * 0.03f, h * 0.20f), Offset(w * 0.14f, h * 0.04f), strokeWidth = 3f)
        drawLine(Color(0xFF4E6E45), Offset(w * 0.09f, h * 0.13f), Offset(w * 0.03f, h * 0.06f), strokeWidth = 5f)
        drawLine(Color(0xFF4E6E45), Offset(w * 0.11f, h * 0.10f), Offset(w * 0.19f, h * 0.08f), strokeWidth = 5f)
    }
}
