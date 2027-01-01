package dev.sebesta.dastlauncher.feature.glance.weather

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.longOrNull
import kotlin.math.floor

internal class WeatherJson private constructor(private val fields: JsonObject) {
    fun string(name: String): String? {
        val primitive = fields[name] as? JsonPrimitive ?: return null
        return if (primitive.isString) primitive.contentOrNull else null
    }

    fun double(name: String): Double? {
        val primitive = number(name) ?: return null
        return primitive.doubleOrNull
    }

    fun long(name: String): Long? {
        val primitive = number(name) ?: return null
        primitive.longOrNull?.let { return it }
        val value = primitive.doubleOrNull ?: return null
        return if (value.isFinite() && value == floor(value)) value.toLong() else null
    }

    fun int(name: String): Int? {
        val primitive = number(name) ?: return null
        primitive.intOrNull?.let { return it }
        val value = long(name) ?: return null
        return value.takeIf { it in Int.MIN_VALUE..Int.MAX_VALUE }?.toInt()
    }

    private fun number(name: String): JsonPrimitive? {
        val primitive = fields[name] as? JsonPrimitive ?: return null
        return primitive.takeUnless { it.isString }
    }

    companion object {
        fun parse(json: String): WeatherJson? = runCatching {
            Json.parseToJsonElement(json) as? JsonObject
        }.getOrNull()?.let(::WeatherJson)

        fun of(fields: JsonObject): WeatherJson = WeatherJson(fields)
    }
}
