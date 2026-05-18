package com.straplakis.loginmanagementapp.data.repository

import android.util.Log
import com.straplakis.loginmanagementapp.data.model.CalendarLesson
import com.straplakis.loginmanagementapp.data.network.ApiClient
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class CalendarRepository {

    fun loadCalendar(
        token: String,
        onSuccess: (List<CalendarLesson>) -> Unit,
        onError: (String) -> Unit
    ) {
        Thread {
            try {
                val url = URL(ApiClient.CALENDAR_URL)
                val connection = url.openConnection() as HttpURLConnection

                connection.requestMethod = "GET"
                connection.setRequestProperty("Authorization", "Bearer $token")

                val responseCode = connection.responseCode
                val responseStream =
                    if (responseCode in 200..299) connection.inputStream else connection.errorStream

                val response = responseStream.bufferedReader().use { it.readText() }

                Log.d("CALENDAR_API", "HTTP $responseCode")
                Log.d("CALENDAR_API", "RAW RESPONSE: $response")

                val json = JSONObject(response)

                if (!json.getBoolean("success")) {
                    onError("Failed to load calendar.")
                    return@Thread
                }

                val lessonsJson = json.getJSONObject("data").getJSONArray("lessons")
                val lessons = mutableListOf<CalendarLesson>()

                for (i in 0 until lessonsJson.length()) {
                    val item = lessonsJson.getJSONObject(i)

                    lessons.add(
                        CalendarLesson(
                            productId = item.getInt("product_id"),
                            title = item.getString("title"),
                            schedule = item.optString("schedule", ""),
                            startDate = item.optString("start_date", ""),
                            endDate = item.optString("end_date", ""),
                            startTime = item.optString("start_time", ""),
                            endTime = item.optString("end_time", ""),
                            orderId = item.getInt("order_id"),
                            status = item.getString("status")
                        )
                    )
                }

                onSuccess(lessons)

            } catch (e: Exception) {
                e.printStackTrace()
                onError("Calendar request failed.")
            }
        }.start()
    }
}