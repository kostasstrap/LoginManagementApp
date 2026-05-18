package com.straplakis.loginmanagementapp.data.repository

import android.util.Log
import com.straplakis.loginmanagementapp.data.model.QRHistoryItem
import com.straplakis.loginmanagementapp.data.network.ApiClient
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class QRRepository {

    fun fetchQRData(
        token: String,
        onSuccess: (String) -> Unit,
        onError: () -> Unit
    ) {
        Thread {
            try {
                val url = URL(ApiClient.QR_ACCESS_URL)
                val connection = url.openConnection() as HttpURLConnection

                connection.requestMethod = "GET"
                connection.setRequestProperty("X-Auth-Token", token)

                val responseCode = connection.responseCode
                val responseStream =
                    if (responseCode in 200..299) connection.inputStream else connection.errorStream

                val response = responseStream.bufferedReader().use { it.readText() }

                Log.d("QR_ACCESS", "HTTP $responseCode")
                Log.d("QR_ACCESS", "Response: $response")

                val json = JSONObject(response)

                if (json.getBoolean("success")) {
                    val data = json.getJSONObject("data")
                    onSuccess(data.toString())
                } else {
                    onError()
                }

            } catch (e: Exception) {
                e.printStackTrace()
                onError()
            }
        }.start()
    }

    fun fetchQRHistory(
        token: String,
        onSuccess: (List<QRHistoryItem>) -> Unit,
        onError: () -> Unit
    ) {
        Thread {
            try {
                val url = URL(ApiClient.QR_HISTORY_URL)
                val connection = url.openConnection() as HttpURLConnection

                connection.requestMethod = "GET"
                connection.setRequestProperty("X-Auth-Token", token)

                val responseCode = connection.responseCode
                val responseStream =
                    if (responseCode in 200..299) connection.inputStream else connection.errorStream

                val response = responseStream.bufferedReader().use { it.readText() }

                Log.d("QR_HISTORY_FETCH", "HTTP $responseCode")
                Log.d("QR_HISTORY_FETCH", "Response: $response")

                val json = JSONObject(response)
                val history = mutableListOf<QRHistoryItem>()

                if (json.getBoolean("success")) {
                    val array = json.getJSONObject("data").getJSONArray("history")

                    for (i in 0 until array.length()) {
                        val item = array.getJSONObject(i)

                        history.add(
                            QRHistoryItem(
                                id = item.getInt("id"),
                                scanType = item.optString("scan_type", ""),
                                deviceInfo = item.optString("device_info", ""),
                                scannedAt = item.optString("scanned_at", "")
                            )
                        )
                    }
                }

                onSuccess(history)

            } catch (e: Exception) {
                Log.e("QR_HISTORY_FETCH", "Failed to fetch QR history", e)
                onError()
            }
        }.start()
    }

    fun saveQRHistory(
        token: String,
        qrPayload: String,
        onComplete: () -> Unit
    ) {
        Thread {
            try {
                val url = URL(ApiClient.SAVE_QR_HISTORY_URL)
                val connection = url.openConnection() as HttpURLConnection

                connection.requestMethod = "POST"
                connection.doOutput = true
                connection.setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                connection.setRequestProperty("X-Auth-Token", token)

                val body = JSONObject().apply {
                    put("qr_code", qrPayload)
                    put("scan_type", "profile_qr_shared")
                    put("device_info", "Android")
                }

                connection.outputStream.use { output ->
                    output.write(body.toString().toByteArray(Charsets.UTF_8))
                }

                val responseCode = connection.responseCode
                val responseStream =
                    if (responseCode in 200..299) connection.inputStream else connection.errorStream

                val response = responseStream.bufferedReader().use { it.readText() }

                Log.d("QR_HISTORY", "HTTP $responseCode")
                Log.d("QR_HISTORY", "Response: $response")

            } catch (e: Exception) {
                Log.e("QR_HISTORY", "Failed to save QR history", e)
            } finally {
                onComplete()
            }
        }.start()
    }
}