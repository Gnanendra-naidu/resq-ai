package com.resqai

import com.resqai.core.util.GeoMath
import org.junit.Assert.*
import org.junit.Test

class GeoMathTest {
    @Test
    fun `bearing and cardinal direction from Vijayawada toward north are accurate`() {
        val bearingNorth = GeoMath.bearingDegrees(16.50, 80.64, 17.50, 80.64)
        assertTrue(bearingNorth < 2f || bearingNorth > 358f)
        assertEquals("N", GeoMath.cardinalDirection(bearingNorth))

        val bearingEast = GeoMath.bearingDegrees(16.50, 80.64, 16.50, 81.64)
        assertEquals("E", GeoMath.cardinalDirection(bearingEast))
    }

    @Test
    fun `haversine distance computes realistic meters`() {
        val dist = GeoMath.distanceMeters(16.5062, 80.6480, 16.5170, 80.6305)
        assertTrue(dist in 2000.0..2500.0)
    }
}
