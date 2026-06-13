package com.astrasos.police.data.remote

import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.PolyUtil
import io.ktor.client.HttpClient
import io.ktor.client.engine.android.Android
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonPrimitive

data class RouteInfo(
    val distanceText: String,
    val durationText: String,
    val viaStreet: String,
    val points: List<LatLng>
)

object DirectionsApiService {
    private val client = HttpClient(Android)

    suspend fun getDirections(origin: LatLng, destination: LatLng, apiKey: String): RouteInfo? {
        try {
            val url = "https://maps.googleapis.com/maps/api/directions/json" +
                    "?origin=${origin.latitude},${origin.longitude}" +
                    "&destination=${destination.latitude},${destination.longitude}" +
                    "&mode=driving&key=$apiKey"

            val responseText = client.get(url).bodyAsText()
            val root = Json { ignoreUnknownKeys = true }.parseToJsonElement(responseText).jsonObject
            val routes = root["routes"]?.jsonArray
            
            if (!routes.isNullOrEmpty()) {
                val route = routes[0].jsonObject
                val summary = route["summary"]?.jsonPrimitive?.content ?: ""
                
                val leg = route["legs"]?.jsonArray?.get(0)?.jsonObject
                val distance = leg?.get("distance")?.jsonObject?.get("text")?.jsonPrimitive?.content ?: ""
                val duration = leg?.get("duration")?.jsonObject?.get("text")?.jsonPrimitive?.content ?: ""
                
                val overviewPolyline = route["overview_polyline"]?.jsonObject
                val pointsStr = overviewPolyline?.get("points")?.jsonPrimitive?.content ?: ""
                
                val points = if (pointsStr.isNotEmpty()) PolyUtil.decode(pointsStr) else emptyList()

                return RouteInfo(distance, duration, summary, points)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return null
    }
}
