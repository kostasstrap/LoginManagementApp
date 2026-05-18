package com.straplakis.loginmanagementapp.data.repository

import android.util.Log
import com.straplakis.loginmanagementapp.data.model.SubscriptionItem
import com.straplakis.loginmanagementapp.data.network.ApiClient
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class SubscriptionsRepository {

    fun loadSubscriptions(
        token: String,
        onSuccess: (List<SubscriptionItem>) -> Unit,
        onError: (String) -> Unit
    ) {
        Thread {
            try {
                val url = URL(ApiClient.ORDERS_URL)
                val connection = url.openConnection() as HttpURLConnection

                connection.requestMethod = "GET"
                connection.setRequestProperty("Authorization", "Bearer $token")

                val responseCode = connection.responseCode
                val responseStream =
                    if (responseCode in 200..299) connection.inputStream
                    else connection.errorStream

                val response = responseStream.bufferedReader().use { it.readText() }

                Log.d("LESSONS_API", "HTTP $responseCode")
                Log.d("LESSONS_API", "RAW RESPONSE: $response")

                val json = JSONObject(response)

                if (!json.getBoolean("success")) {
                    onError("Failed to load subscriptions.")
                    return@Thread
                }

                val ordersArray =
                    json.getJSONObject("data").getJSONArray("orders")

                val allowedStatuses = listOf("completed", "on-hold")

                val subscriptions = mutableListOf<SubscriptionItem>()

                for (i in 0 until ordersArray.length()) {

                    val orderObj = ordersArray.getJSONObject(i)
                    val status = orderObj.getString("status").lowercase()

                    if (status in allowedStatuses) {

                        val lessonObj = orderObj.getJSONObject("lesson")

                        subscriptions.add(
                            SubscriptionItem(
                                orderId = orderObj.getInt("order_id"),
                                productId = lessonObj.getInt("product_id"),
                                title = lessonObj.optString("title", ""),
                                teacherName = lessonObj.optString("teacher_name", ""),
                                schedule = lessonObj.optString("schedule", ""),
                                status = status,
                                purchaseDate = orderObj.optString("date", ""),
                                price = lessonObj.optString("price", ""),
                                currency = orderObj.optString("currency", ""),
                                image = lessonObj.optString("image", ""),
                                startDate = lessonObj.optString("start_date", ""),
                                endDate = lessonObj.optString("end_date", ""),
                                startTime = lessonObj.optString("start_time", ""),
                                endTime = lessonObj.optString("end_time", "")
                            )
                        )
                    }
                }

                onSuccess(subscriptions)

            } catch (e: Exception) {
                e.printStackTrace()
                Log.e("LESSONS_API", "ERROR", e)
                onError("Failed to load subscriptions.")
            }
        }.start()
    }
}