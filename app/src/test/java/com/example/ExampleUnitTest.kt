package com.example

import com.example.model.BoxDimensions
import com.example.model.LengthUnit
import com.example.model.PresetCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun fridgeDimensions_matchExactMetersAndVolume() {
        val fridge = BoxDimensions(lengthCm = 60f, widthCm = 60f, heightCm = 180f)
        assertEquals(0.6f, fridge.lengthM, 0.0001f)
        assertEquals(0.6f, fridge.widthM, 0.0001f)
        assertEquals(1.8f, fridge.heightM, 0.0001f)
        assertEquals(0.36f, fridge.footprintAreaM2, 0.0001f)
        assertEquals(0.648f, fridge.volumeM3, 0.0001f)
        assertEquals("0.36 ㎡", fridge.formatFootprintArea())
        assertEquals("648 L", fridge.formatVolume())
        assertEquals("60 × 60 × 180 cm", fridge.formatCm())
        assertEquals("0.60 × 0.60 × 1.80 m", fridge.formatMeters())
        assertTrue(fridge.isValid)
        assertFalse(fridge.isOversizedWarning)
    }

    @Test
    fun unitConversion_cmToMeterAndBack_isAccurate() {
        val cmValue = 180f
        val meters = LengthUnit.M.convertFrom(cmValue, LengthUnit.CM)
        assertEquals(1.8f, meters, 0.0001f)
        assertEquals("1.8", LengthUnit.M.formatValue(meters))

        val backToCm = LengthUnit.CM.convertFrom(meters, LengthUnit.M)
        assertEquals(180f, backToCm, 0.01f)
        assertEquals("180", LengthUnit.CM.formatValue(backToCm))
    }

    @Test
    fun validation_boundsAndOversizedWarning() {
        val tinyInvalid = BoxDimensions(0f, 50f, 50f)
        assertFalse(tinyInvalid.isValid)
        assertEquals(BoxDimensions.MIN_SIDE_METERS, tinyInvalid.lengthM, 0.0001f)

        val hugeValidWithWarning = BoxDimensions(600f, 200f, 220f)
        assertTrue(hugeValidWithWarning.isValid)
        assertTrue(hugeValidWithWarning.isOversizedWarning)
    }

    @Test
    fun presets_areAllValidAndPositive() {
        assertTrue(PresetCatalog.items.isNotEmpty())
        PresetCatalog.items.forEach { preset ->
            assertTrue("Preset ${preset.id} must be valid", preset.dimensions.isValid)
        }
    }
}
