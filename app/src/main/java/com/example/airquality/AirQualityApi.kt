package com.example.airquality

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

object AirQualityApi {

    suspend fun fetchUsAqi(latitude: Double, longitude: Double): Int =
        withContext(Dispatchers.IO) {
            val url = URL(
                "https://air-quality-api.open-meteo.com/v1/air-quality" +
                        "?latitude=$latitude&longitude=$longitude" +
                        "&current=us_aqi&timezone=auto"
            )
            val connection = url.openConnection() as HttpURLConnection
            try {
                connection.connectTimeout = 10_000
                connection.readTimeout = 10_000

                val code = connection.responseCode
                if (code != HttpURLConnection.HTTP_OK) {
                    throw IOException("Server returned HTTP $code")
                }

                val body = connection.inputStream.bufferedReader().use { it.readText() }
                val current = JSONObject(body).optJSONObject("current")
                    ?: throw NoDataException()
                if (current.isNull("us_aqi")) throw NoDataException()

                current.getInt("us_aqi")
            } finally {
                connection.disconnect()
            }
        }
}