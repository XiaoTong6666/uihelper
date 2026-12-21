package io.github.xiaotong6666.uihelper.chrome

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.TileMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class GlasmioChromePerformanceTest {

    @Test
    fun largeTitleVisualSkipsBlurAtRestAndWhenFullyCollapsed() {
        val atRest = resolveGlasmioLargeTitleVisual(collapseFraction = 0f, maxBlurPx = 18f)
        assertEquals(1f, atRest.alpha, 0.0001f)
        assertEquals(1f, atRest.scale, 0.0001f)
        assertFalse(atRest.applyBlur)
        assertEquals(0f, atRest.quantizedBlurPx, 0.0001f)

        val fullyCollapsed = resolveGlasmioLargeTitleVisual(collapseFraction = 1f, maxBlurPx = 18f)
        assertEquals(0f, fullyCollapsed.alpha, 0.0001f)
        assertEquals(0.96f, fullyCollapsed.scale, 0.0001f)
        assertFalse(fullyCollapsed.applyBlur)
        assertEquals(0f, fullyCollapsed.quantizedBlurPx, 0.0001f)

        val nearlyInvisible = resolveGlasmioLargeTitleVisual(collapseFraction = 0.99f, maxBlurPx = 18f)
        assertFalse(nearlyInvisible.applyBlur)
    }

    @Test
    fun largeTitleVisualQuantizesBlurToHalfPixelStepsMidCollapse() {
        val mid = resolveGlasmioLargeTitleVisual(collapseFraction = 0.5f, maxBlurPx = 18f)
        assertEquals(0.5f, mid.alpha, 0.0001f)
        assertEquals(0.98f, mid.scale, 0.0001f)
        assertTrue(mid.applyBlur)
        assertEquals(9f, mid.quantizedBlurPx, 0.0001f)

        val fractional = resolveGlasmioLargeTitleVisual(collapseFraction = 0.28f, maxBlurPx = 5f)
        assertTrue(fractional.applyBlur)
        assertEquals(1.5f, fractional.quantizedBlurPx, 0.0001f)

        val exactThreshold = resolveGlasmioLargeTitleVisual(collapseFraction = 0.05f, maxBlurPx = 10f)
        assertTrue(exactThreshold.applyBlur)
        assertEquals(0.5f, exactThreshold.quantizedBlurPx, 0.0001f)

        val clampedNegative = resolveGlasmioLargeTitleVisual(collapseFraction = -0.5f, maxBlurPx = 10f)
        assertEquals(1f, clampedNegative.alpha, 0.0001f)
        assertEquals(1f, clampedNegative.scale, 0.0001f)
        assertFalse(clampedNegative.applyBlur)

        val clampedOverOne = resolveGlasmioLargeTitleVisual(collapseFraction = 1.5f, maxBlurPx = 10f)
        assertEquals(0f, clampedOverOne.alpha, 0.0001f)
        assertEquals(0.96f, clampedOverOne.scale, 0.0001f)
        assertFalse(clampedOverOne.applyBlur)

        val belowThreshold = resolveGlasmioLargeTitleVisual(collapseFraction = 0.01f, maxBlurPx = 10f)
        assertFalse(belowThreshold.applyBlur)
        assertEquals(0f, belowThreshold.quantizedBlurPx, 0.0001f)

        val negativeMax = resolveGlasmioLargeTitleVisual(collapseFraction = 0.5f, maxBlurPx = -10f)
        assertFalse(negativeMax.applyBlur)
        assertEquals(0f, negativeMax.quantizedBlurPx, 0.0001f)
    }

    @Test
    fun headerCollapsedHysteresisRespectsEnterAndExitBreakpoints() {
        assertFalse(resolveGlasmioHeaderCollapsed(false, scrollOffsetPx = 39, enterBreakpointPx = 40f, exitBreakpointPx = 20f))
        assertTrue(resolveGlasmioHeaderCollapsed(false, scrollOffsetPx = 40, enterBreakpointPx = 40f, exitBreakpointPx = 20f))
        assertTrue(resolveGlasmioHeaderCollapsed(true, scrollOffsetPx = 21, enterBreakpointPx = 40f, exitBreakpointPx = 20f))
        assertFalse(resolveGlasmioHeaderCollapsed(true, scrollOffsetPx = 20, enterBreakpointPx = 40f, exitBreakpointPx = 20f))
    }

    @Test
    fun blurEffectCacheReusesEffectForSameQuantizedRadiusAndSize() {
        val cache = GlasmioBlurEffectCache()
        var creations = 0
        val creator: (Float, Size) -> BlurEffect = { radius, _ ->
            creations += 1
            BlurEffect(null, radius, radius, TileMode.Clamp)
        }

        assertNull(cache.getOrCreate(0.4f, Size(100f, 40f), creator))
        assertNull(cache.getOrCreate(4f, Size(0f, 40f), creator))
        assertNull(cache.getOrCreate(4f, Size(100f, 0f), creator))
        assertEquals(0, creations)

        val first = cache.getOrCreate(4.5f, Size(100f, 40f), creator)
        val second = cache.getOrCreate(4.5f, Size(100f, 40f), creator)
        assertSame(first, second)
        assertEquals(1, creations)

        val radiusChanged = cache.getOrCreate(5.0f, Size(100f, 40f), creator)
        assertNotSame(first, radiusChanged)
        assertEquals(2, creations)

        val sizeChanged = cache.getOrCreate(5.0f, Size(120f, 40f), creator)
        assertNotSame(radiusChanged, sizeChanged)
        assertEquals(3, creations)
    }
}
