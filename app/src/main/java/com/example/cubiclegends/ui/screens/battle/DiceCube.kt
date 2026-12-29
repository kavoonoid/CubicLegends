package com.example.cubiclegends.ui.screens.battle

import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.LightingColorFilter
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.content.res.ResourcesCompat
import com.example.cubiclegends.R
import com.example.cubiclegends.domain.model.Dice
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/** Cube orientation in degrees. */
data class CubeRotation(val pitch: Float, val yaw: Float, val roll: Float = 0f)

/** Resting pose: front face towards the player, top and one side visible. */
val RestingRotation = CubeRotation(pitch = -16f, yaw = -18f)

private const val TEXTURE = 192
private const val CAMERA = 5f // distance from the cube center, in half-edges

private data class Vec(val x: Float, val y: Float, val z: Float) {
    operator fun plus(o: Vec) = Vec(x + o.x, y + o.y, z + o.z)
    operator fun times(k: Float) = Vec(x * k, y * k, z * k)
    fun dot(o: Vec) = x * o.x + y * o.y + z * o.z

    /** Rotation around Z, then Y, then X. */
    fun rotate(r: CubeRotation): Vec {
        val a = Math.toRadians(r.roll.toDouble()).toFloat()
        val b = Math.toRadians(r.yaw.toDouble()).toFloat()
        val c = Math.toRadians(r.pitch.toDouble()).toFloat()
        val x1 = x * cos(a) - y * sin(a)
        val y1 = x * sin(a) + y * cos(a)
        val x2 = x1 * cos(b) + z * sin(b)
        val z2 = -x1 * sin(b) + z * cos(b)
        return Vec(x2, y1 * cos(c) - z2 * sin(c), y1 * sin(c) + z2 * cos(c))
    }
}

private class Face(val normal: Vec, val right: Vec, val down: Vec)

// The first face is the front one: it shows the die's number
private val faces = listOf(
    Face(Vec(0f, 0f, 1f), Vec(1f, 0f, 0f), Vec(0f, 1f, 0f)),
    Face(Vec(0f, -1f, 0f), Vec(1f, 0f, 0f), Vec(0f, 0f, 1f)),
    Face(Vec(1f, 0f, 0f), Vec(0f, 0f, -1f), Vec(0f, 1f, 0f)),
    Face(Vec(-1f, 0f, 0f), Vec(0f, 0f, 1f), Vec(0f, 1f, 0f)),
    Face(Vec(0f, 1f, 0f), Vec(1f, 0f, 0f), Vec(0f, 0f, -1f)),
    Face(Vec(0f, 0f, -1f), Vec(-1f, 0f, 0f), Vec(0f, 1f, 0f))
)

private val light = Vec(-0.3f, -0.5f, 0.81f)

private fun loadIcon(resources: Resources, id: Int): Bitmap {
    // Read only the size first, so that large PNGs do not waste memory
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true; inScaled = false }
    BitmapFactory.decodeResource(resources, id, bounds)
    var sample = 1
    while (maxOf(bounds.outWidth, bounds.outHeight) / (sample * 2) >= TEXTURE / 2) sample *= 2
    val options = BitmapFactory.Options().apply { inSampleSize = sample; inScaled = false }
    return BitmapFactory.decodeResource(resources, id, options)
}

/** One face picture: number on the left, type icon on the right. */
private fun faceTexture(number: Int, color: Int, icon: Bitmap, font: Typeface?): Bitmap {
    val bitmap = Bitmap.createBitmap(TEXTURE, TEXTURE, Bitmap.Config.ARGB_8888)
    val canvas = android.graphics.Canvas(bitmap)
    val t = TEXTURE.toFloat()
    canvas.drawColor(android.graphics.Color.WHITE)

    val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    paint.color = color
    paint.textSize = t * 0.42f
    paint.textAlign = Paint.Align.CENTER
    paint.typeface = font ?: Typeface.DEFAULT_BOLD
    paint.setShadowLayer(2f, 2f, 2f, 0x99000000.toInt())
    val baseline = t / 2 - (paint.ascent() + paint.descent()) / 2
    canvas.drawText(number.toString(), t * 0.31f, baseline, paint)
    paint.clearShadowLayer()

    val box = t * 0.36f
    val scale = min(box / icon.width, box / icon.height)
    val w = icon.width * scale
    val h = icon.height * scale
    val cx = t * 0.71f
    canvas.drawBitmap(icon, null, RectF(cx - w / 2, (t - h) / 2, cx + w / 2, (t + h) / 2), paint)
    return bitmap
}

/** A 3D die with perspective and lighting. [rotation] is read while drawing. */
@Composable
fun Die3D(
    die: Dice,
    number: Int,
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
    rotation: () -> CubeRotation = { RestingRotation }
) {
    val context = LocalContext.current
    val font = ResourcesCompat.getFont(context, R.font.oswald)
    val resources = LocalContext.current.resources
    val style = dieStyle(die)
    val textures = remember(style, number, die.maxValue) {
        val icon = loadIcon(resources, style.icon)
        List(faces.size) { i ->
            val faceNumber = (number - 1 + i) % die.maxValue + 1
            faceTexture(faceNumber, style.color.toArgb(), icon, font)
        }
    }

    Canvas(
        modifier
            .size(size)
            .semantics { contentDescription = "${die.type} $number" }
    ) {
        val turn = rotation()
        val half = this.size.minDimension * 0.38f
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        val matrix = Matrix()
        val t = TEXTURE.toFloat()
        val source = floatArrayOf(0f, 0f, t, 0f, t, t, 0f, t)

        drawIntoCanvas { canvas ->
            faces.forEachIndexed { index, face ->
                val normal = face.normal.rotate(turn)
                if (normal.z <= 1f / CAMERA) return@forEachIndexed // turned away

                val target = FloatArray(8)
                listOf(-1f to -1f, 1f to -1f, 1f to 1f, -1f to 1f)
                    .forEachIndexed { corner, (sx, sy) ->
                        val p = (face.normal + face.right * sx + face.down * sy).rotate(turn)
                        val perspective = CAMERA / (CAMERA - p.z)
                        target[corner * 2] = center.x + p.x * half * perspective
                        target[corner * 2 + 1] = center.y + p.y * half * perspective
                    }

                val shade = (0.6f + 0.45f * maxOf(0f, normal.dot(light))).coerceAtMost(1f)
                val grey = (shade * 255).toInt()
                paint.colorFilter = LightingColorFilter(android.graphics.Color.rgb(grey, grey, grey), 0)
                matrix.setPolyToPoly(source, 0, target, 0, 4)
                canvas.nativeCanvas.drawBitmap(textures[index], matrix, paint)
            }
        }
    }
}
