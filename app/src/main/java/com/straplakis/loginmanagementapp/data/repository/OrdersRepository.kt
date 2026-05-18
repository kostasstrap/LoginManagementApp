package com.straplakis.loginmanagementapp.data.repository

import android.util.Log
import com.straplakis.loginmanagementapp.data.model.OrderItem
import com.straplakis.loginmanagementapp.data.network.ApiClient
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class OrdersRepository {

    fun loadOrders(
        token: String,
        onSuccess: (List<OrderItem>) -> Unit,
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
                    if (responseCode in 200..299) connection.inputStream else connection.errorStream

                val response = responseStream.bufferedReader().use { it.readText() }

                Log.d("ORDERS_API", "HTTP $responseCode")
                Log.d("ORDERS_API", "RAW RESPONSE: $response")

                val json = JSONObject(response)

                if (!json.getBoolean("success")) {
                    onError("Failed to load orders.")
                    return@Thread
                }

                val ordersJson = json.getJSONObject("data").getJSONArray("orders")
                val orders = mutableListOf<OrderItem>()

                for (i in 0 until ordersJson.length()) {
                    val orderObj = ordersJson.getJSONObject(i)
                    val lessonObj = orderObj.getJSONObject("lesson")

                    orders.add(
                        OrderItem(
                            orderId = orderObj.getInt("order_id"),
                            date = orderObj.getString("date"),
                            status = orderObj.getString("status"),
                            total = orderObj.getString("total"),
                            currency = orderObj.getString("currency"),
                            productId = lessonObj.getInt("product_id"),
                            title = lessonObj.getString("title"),
                            image = lessonObj.optString("image", ""),
                            price = lessonObj.optString("price", "")
                        )
                    )
                }

                onSuccess(orders)

            } catch (e: Exception) {
                e.printStackTrace()
                onError("Request failed.")
            }
        }.start()
    }
}