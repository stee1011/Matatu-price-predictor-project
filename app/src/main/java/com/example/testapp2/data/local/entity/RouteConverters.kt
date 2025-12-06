package com.example.testapp2.data.local.entity

import androidx.room.TypeConverter
import com.example.testapp2.domain.model.Location
import com.example.testapp2.domain.model.RouteType
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

/**
 * Type converters for Room database to handle complex types
 */
class RouteConverters {

    private val gson = Gson()

    // Location List Converters
    @TypeConverter
    fun fromLocationList(locations: List<Location>?): String? {
        return locations?.let { gson.toJson(it) }
    }

    @TypeConverter
    fun toLocationList(locationsString: String?): List<Location>? {
        return locationsString?.let {
            val type = object : TypeToken<List<Location>>() {}.type
            gson.fromJson(it, type)
        }
    }

    // RouteType Converters
    @TypeConverter
    fun fromRouteType(routeType: RouteType): String {
        return routeType.name
    }

    @TypeConverter
    fun toRouteType(routeTypeString: String): RouteType {
        return try {
            RouteType.valueOf(routeTypeString)
        } catch (e: IllegalArgumentException) {
            RouteType.STANDARD // Default fallback
        }
    }

    // String List Converters (for future use)
    @TypeConverter
    fun fromStringList(strings: List<String>?): String? {
        return strings?.let { gson.toJson(it) }
    }

    @TypeConverter
    fun toStringList(stringsString: String?): List<String>? {
        return stringsString?.let {
            val type = object : TypeToken<List<String>>() {}.type
            gson.fromJson(it, type)
        }
    }
}
