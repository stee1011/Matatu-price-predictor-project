package com.example.testapp2.domain.model

/**
 * Domain model representing a geographic location
 */
data class Location(
    val id: String,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val address: String? = null,
    val city: String = "Nairobi" // Default to Nairobi for Matatu routes
) {
    /**
     * Calculate distance to another location using Haversine formula
     */
    fun distanceTo(other: Location): Double {
        val earthRadius = 6371.0 // Earth's radius in kilometers

        val lat1Rad = Math.toRadians(latitude)
        val lon1Rad = Math.toRadians(longitude)
        val lat2Rad = Math.toRadians(other.latitude)
        val lon2Rad = Math.toRadians(other.longitude)

        val deltaLat = lat2Rad - lat1Rad
        val deltaLon = lon2Rad - lon1Rad

        val a = Math.sin(deltaLat / 2).pow(2) +
                Math.cos(lat1Rad) * Math.cos(lat2Rad) * Math.sin(deltaLon / 2).pow(2)
        val c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))

        return earthRadius * c
    }

    companion object {
        // Common Nairobi locations for Matatu routes
        val CBD = Location("cbd", "Central Business District", -1.2864, 36.8172, "Nairobi CBD")
        val WESTLANDS = Location("westlands", "Westlands", -1.2630, 36.8065, "Westlands Shopping Centre")
        val KILIMANI = Location("kilimani", "Kilimani", -1.3098, 36.7879, "Kilimani")
        val KOINANGE_STREET = Location("koinange", "Koinange Street", -1.2833, 36.8167, "Koinange Street")
        val RIVER_ROAD = Location("river_road", "River Road", -1.2848, 36.8219, "River Road")
        val MOI_AVENUE = Location("moi_avenue", "Moi Avenue", -1.2858, 36.8247, "Moi Avenue")
        val LUTHULI_AVENUE = Location("luthuli", "Luthuli Avenue", -1.2872, 36.8158, "Luthuli Avenue")
    }
}

private fun Double.pow(exponent: Int): Double = Math.pow(this, exponent.toDouble())
