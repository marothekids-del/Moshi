package com.example

import com.example.data.MoshiJsonHelper
import com.example.engine.KeyframeInterpolator
import com.example.model.*
import org.junit.Assert.*
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun testCubicBezierLinear() {
        val linear = CubicBezier.Linear
        assertEquals(0f, linear.evaluate(0f), 0.001f)
        assertEquals(0.5f, linear.evaluate(0.5f), 0.001f)
        assertEquals(1f, linear.evaluate(1f), 0.001f)
    }

    @Test
    fun testCubicBezierEaseIn() {
        val easeIn = CubicBezier.EaseIn
        assertEquals(0f, easeIn.evaluate(0f), 0.01f)
        assertEquals(1f, easeIn.evaluate(1f), 0.01f)
        // In EaseIn, progress at 0.5 is slower (< 0.5)
        val mid = easeIn.evaluate(0.5f)
        assertTrue("Expected mid to be slower in EaseIn, got $mid", mid < 0.5f)
    }

    @Test
    fun testCubicBezierOvershoot() {
        val overshoot = CubicBezier.Overshoot
        // Overshoot peaks above 1.0 before settling
        val peak = overshoot.evaluate(0.8f)
        assertTrue("Expected peak > 0.9f, got $peak", peak > 0.9f)
    }

    @Test
    fun testKeyframeInterpolation() {
        val kfs = listOf(
            Keyframe(timeMs = 1000L, value = 0f, easingType = EasingType.LINEAR, bezier = CubicBezier.Linear),
            Keyframe(timeMs = 3000L, value = 100f, easingType = EasingType.LINEAR, bezier = CubicBezier.Linear)
        )

        // Before start
        assertEquals(0f, KeyframeInterpolator.interpolateProperty(kfs, 500L, 0f), 0.01f)
        // Midpoint
        assertEquals(50f, KeyframeInterpolator.interpolateProperty(kfs, 2000L, 0f), 0.1f)
        // After end
        assertEquals(100f, KeyframeInterpolator.interpolateProperty(kfs, 4000L, 0f), 0.01f)
    }

    @Test
    fun testCompositionSerialization() {
        val original = PresetTemplates.nileDeltaComposition
        val json = MoshiJsonHelper.toJson(original)
        assertNotNull(json)
        assertTrue(json.isNotBlank())

        val restored = MoshiJsonHelper.fromJson(json)
        assertNotNull(restored)
        assertEquals(original.id, restored?.id)
        assertEquals(original.name, restored?.name)
        assertEquals(original.tracks.size, restored?.tracks?.size)
    }

    @Test
    fun testCompositionLayerOperations() {
        val comp = PresetTemplates.nileDeltaComposition
        val titleLayer = comp.findLayerById("clip_title_delta")
        assertNotNull(titleLayer)

        val updated = comp.updateLayer(titleLayer!!.copy(name = "UPDATED TITLE"))
        assertEquals("UPDATED TITLE", updated.findLayerById("clip_title_delta")?.name)

        val deleted = updated.deleteLayer("clip_title_delta")
        assertNull(deleted.findLayerById("clip_title_delta"))
    }
}
