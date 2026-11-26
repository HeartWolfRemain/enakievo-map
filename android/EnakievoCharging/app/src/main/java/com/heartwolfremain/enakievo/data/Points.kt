package com.heartwolfremain.enakievo.data

import android.content.Context
import org.json.JSONObject

data class Point(
    val id: String,
    val name: String,
    val address: String,
    val settlement: String,
    val district: String,
    val lat: Double,
    val lon: Double,
    val photo: String?
) {
    val photoAsset: String? get() = photo?.let { "photos/$it" }

    val districtLabel: String
        get() = when (district) {
            "center" -> "Центр и юг"
            "vatutino" -> "Ватутино"
            "filtr" -> "Фильтровальная"
            "village" -> "Посёлки"
            "satellite" -> "Города-спутники"
            else -> "Енакиево"
        }
}

fun loadPoints(context: Context): List<Point> {
    val text = context.assets.open("points.geojson").bufferedReader(Charsets.UTF_8).use { it.readText() }
    val root = JSONObject(text)
    val features = root.getJSONArray("features")
    val result = ArrayList<Point>(features.length())
    for (i in 0 until features.length()) {
        val f = features.getJSONObject(i)
        val props = f.getJSONObject("properties")
        val coords = f.getJSONObject("geometry").getJSONArray("coordinates")
        val photo = props.optString("photo", "").takeIf { it.isNotBlank() }
        result += Point(
            id = props.getString("id"),
            name = props.getString("name"),
            address = props.getString("address"),
            settlement = props.getString("settlement"),
            district = props.getString("district"),
            lat = coords.getDouble(1),
            lon = coords.getDouble(0),
            photo = photo
        )
    }
    return result
}
