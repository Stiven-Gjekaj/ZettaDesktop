package io.github.stivengjekaj.zettastream.player

import org.jetbrains.skia.Canvas
import org.jetbrains.skia.ColorFilter
import org.jetbrains.skia.FilterTileMode
import org.jetbrains.skia.Image
import org.jetbrains.skia.Paint
import org.jetbrains.skia.Rect
import org.jetbrains.skia.RuntimeEffect
import org.jetbrains.skia.RuntimeShaderBuilder
import org.jetbrains.skia.SamplingMode

/**
 * One frame of the video as VLC decodes it: I420, a plane of brightness ([luma]) and two planes
 * of colour at half the size ([blue] and [red]). The graphics chip changes it to RGB while it
 * draws. VLC then does no colour work on the processor, and each frame is less than half the
 * size of RGB.
 */
class VideoFrame(val luma: Image, val blue: Image, val red: Image, val width: Int, val height: Int) {
    /** HD video uses the colours of BT.709, and SD video the colours of BT.601. */
    val hd: Boolean get() = height >= HD_HEIGHT

    /** Draws the frame into [dst] of [canvas], with [filter] on the colours. */
    fun draw(canvas: Canvas, dst: Rect, filter: ColorFilter?) {
        val planes = listOf(luma, blue, red).map { it.makeShader(FilterTileMode.CLAMP, FilterTileMode.CLAMP, SamplingMode.LINEAR) }
        val builder = RuntimeShaderBuilder(effect)
        builder.child("luma", planes[0])
        builder.child("blue", planes[1])
        builder.child("red", planes[2])
        builder.uniform("hd", if (hd) 1f else 0f)
        val shader = builder.makeShader()
        val paint = Paint().apply {
            this.shader = shader
            colorFilter = filter
        }
        // The shader reads the planes in pixels of the frame. The canvas scales them to the place on the screen.
        canvas.save()
        canvas.translate(dst.left, dst.top)
        canvas.scale(dst.width / width, dst.height / height)
        canvas.drawRect(Rect.makeWH(width.toFloat(), height.toFloat()), paint)
        canvas.restore()
        // Each draw makes new native objects. Close them at once, not when the garbage collector runs.
        paint.close()
        shader.close()
        builder.close()
        planes.forEach { it.close() }
    }

    fun close() {
        luma.close()
        blue.close()
        red.close()
    }

    companion object {
        const val HD_HEIGHT = 720

        /** Changes limited range YUV to RGB, with BT.709 for HD video and BT.601 for SD video. */
        private const val SHADER = """
            uniform shader luma;
            uniform shader blue;
            uniform shader red;
            uniform float hd;

            half4 main(float2 p) {
                float y = (luma.eval(p).r - 0.0627451) * 1.1643836;
                float u = (blue.eval(p * 0.5).r - 0.5) * 1.1383929;
                float v = (red.eval(p * 0.5).r - 0.5) * 1.1383929;
                float3 rgb = hd > 0.5
                    ? float3(y + 1.5748 * v, y - 0.1873 * u - 0.4681 * v, y + 1.8556 * u)
                    : float3(y + 1.402 * v, y - 0.344136 * u - 0.714136 * v, y + 1.772 * u);
                return half4(half3(saturate(rgb)), 1.0);
            }
        """

        private val effect: RuntimeEffect by lazy { RuntimeEffect.makeForShader(SHADER) }

        /**
         * The same change of one pixel on the processor, as ARGB, for the tiny copy of the ambient
         * fill. [y], [u], and [v] go from 0 to 255.
         */
        fun argb(y: Int, u: Int, v: Int, hd: Boolean): Int {
            val l = (y - 16) * 1.1643836f
            val cb = (u - 128) * 1.1383929f
            val cr = (v - 128) * 1.1383929f
            val r = if (hd) l + 1.5748f * cr else l + 1.402f * cr
            val g = if (hd) l - 0.1873f * cb - 0.4681f * cr else l - 0.344136f * cb - 0.714136f * cr
            val b = if (hd) l + 1.8556f * cb else l + 1.772f * cb
            fun part(x: Float) = x.toInt().coerceIn(0, 255)
            return (0xFF shl 24) or (part(r) shl 16) or (part(g) shl 8) or part(b)
        }
    }
}
