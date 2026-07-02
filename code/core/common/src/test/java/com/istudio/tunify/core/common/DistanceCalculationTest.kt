package com.istudio.tunify.core.common

import org.junit.Assert.assertEquals
import org.junit.Test

class DistanceCalculationTest {

    @Test
    fun `same coordinates returns zero distance`() {
        val distance = DistanceCalculation.haversineDistance(12.9716, 77.5946, 12.9716, 77.5946)
        assertEquals(0.0, distance, 0.0001)
    }

    @Test
    fun `known distance between two cities is within expected tolerance`() {
        // London (51.5074, -0.1278) to Paris (48.8566, 2.3522) is ~344 km
        val distance = DistanceCalculation.haversineDistance(51.5074, -0.1278, 48.8566, 2.3522)
        assertEquals(344.0, distance, 5.0)
    }

    @Test
    fun `distance is symmetric regardless of argument order`() {
        val a = DistanceCalculation.haversineDistance(40.7128, -74.0060, 34.0522, -118.2437)
        val b = DistanceCalculation.haversineDistance(34.0522, -118.2437, 40.7128, -74.0060)
        assertEquals(a, b, 0.0001)
    }

    @Test
    fun `antipodal points return roughly half earth circumference`() {
        val distance = DistanceCalculation.haversineDistance(0.0, 0.0, 0.0, 180.0)
        assertEquals(Math.PI * 6371.0, distance, 1.0)
    }
}
