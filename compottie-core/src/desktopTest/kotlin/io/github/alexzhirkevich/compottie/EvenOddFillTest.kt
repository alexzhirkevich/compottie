package io.github.alexzhirkevich.compottie

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import kotlinx.coroutines.runBlocking
import kotlin.coroutines.EmptyCoroutineContext
import kotlin.test.Test
import kotlin.test.assertEquals

/** Two nested squares with the same direction: a hole with the even-odd fill rule, solid with nonzero. */
class EvenOddFillTest {

    init {
        setupCompose()
    }
    @Test fun solidFillKeepsTheHole() = check(SOLID(2), Color.Transparent)
    @Test fun gradientFillKeepsTheHole() = check(GRADIENT(2), Color.Transparent)
    @Test fun nonZeroFillStaysSolid() = check(SOLID(1), Color.Red)

    private fun check(fill: String, center: Color) {
        val composition = runBlocking { LottieCompositionSpec.JsonString(animation(fill)).load() }
        val painter = LottiePainterImpl(
            composition = composition, progress = { 0f }, assets = composition.animation.assets,
            fonts = emptyMap(), theme = null, dynamicProperties = null,
            textMeasurer = TextMeasurer(mockFontFamilyResolver(), Density(1f), LayoutDirection.Ltr),
            applyOpacityToLayers = false, clipTextToBoundingBoxes = false,
            clipToCompositionBounds = true, enableMergePaths = false, enableExpressions = false,
            coroutineContext = EmptyCoroutineContext,
            expressionEngineFactory = { _, _ -> error("no expressions in this test") },
        )
        val bitmap = ImageBitmap(100, 100)
        CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, Canvas(bitmap), Size(100f, 100f)) {
            with(painter) { draw(size) }
        }
        val pixels = bitmap.toPixelMap()
        assertEquals(Color.Red, pixels[15, 50], "ring")
        assertEquals(center, pixels[50, 50], "center")
    }

    private companion object {
        fun still(v: String) = """{"a":0,"k":$v}"""
        fun square(a: Int, b: Int) = """{"ty":"sh","ks":${still("""{"c":true,"v":[[$a,$a],[$b,$a],[$b,$b],[$a,$b]],"i":[[0,0],[0,0],[0,0],[0,0]],"o":[[0,0],[0,0],[0,0],[0,0]]}""")}}"""
        val SOLID = { rule: Int -> """{"ty":"fl","c":${still("[1,0,0,1]")},"o":${still("100")},"r":$rule}""" }
        val GRADIENT = { rule: Int -> """{"ty":"gf","o":${still("100")},"r":$rule,"s":${still("[0,0]")},"e":${still("[100,0]")},"t":1,"g":{"p":2,"k":${still("[0,1,0,0,1,1,0,0]")}}}""" }
        fun animation(fill: String) = """{"v":"5.7.0","fr":60,"ip":0,"op":60,"w":100,"h":100,"layers":[{"ty":4,"ind":1,"ip":0,"op":60,"st":0,"sr":1,
            "ks":{"a":${still("[0,0]")},"p":${still("[0,0]")},"s":${still("[100,100]")},"r":${still("0")},"o":${still("100")}},
            "shapes":[{"ty":"gr","it":[${square(10, 90)},${square(30, 70)},$fill,{"ty":"tr","a":${still("[0,0]")},"p":${still("[0,0]")},"s":${still("[100,100]")},"r":${still("0")},"o":${still("100")}}]}]}]}"""
    }
}
