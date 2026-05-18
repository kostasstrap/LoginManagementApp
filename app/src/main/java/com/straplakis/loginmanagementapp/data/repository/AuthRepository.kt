package com.straplakis.loginmanagementapp.data.repository

import android.util.Log
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import com.straplakis.loginmanagementapp.data.network.ApiClient

class AuthRepository {

    fun login(
        username: String,
        password: String,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        Thread {
            try {
                val url = URL(ApiClient.LOGIN_URL)
                val connection = url.openConnection() as HttpURLConnection

                connection.requestMethod = "POST"
                connection.doOutput = true
                connection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded")

                val postData =
                    "username=${URLEncoder.encode(username, "UTF-8")}&password=${URLEncoder.encode(password, "UTF-8")}"

                connection.outputStream.use { it.write(postData.toByteArray()) }

                val responseCode = connection.responseCode
                val responseStream =
                    if (responseCode in 200..299) connection.inputStream else connection.errorStream

                val response = responseStream.bufferedReader().use { it.readText() }

                Log.d("LOGIN", "HTTP $responseCode")
                Log.d("LOGIN", "Response: $response")

                val json = JSONObject(response)
                val success = json.getBoolean("success")

                if (success) {
                    val data = json.getJSONObject("data")
                    val token = data.getString("token")
                    onSuccess(token)
                } else {
                    val message = json.getString("message")
                    onError(message)
                }

            } catch (e: Exception) {
                e.printStackTrace()
                onError("Server error")
            }
        }.start()
    }

    fun fetchProfile(
        token: String,
        onSuccess: (
            username: String,
            email: String,
            firstname: String,
            lastname: String,
            role: String,
            profilePicture: String
        ) -> Unit,
        onError: (String) -> Unit
    ) {
        Thread {
            try {
                val url = URL(ApiClient.PROFILE_URL)
                val connection = url.openConnection() as HttpURLConnection

                connection.requestMethod = "GET"
                connection.setRequestProperty("Authorization", "Bearer $token")

                val responseCode = connection.responseCode
                val responseStream =
                    if (responseCode in 200..299) connection.inputStream else connection.errorStream

                val response = responseStream.bufferedReader().use { it.readText() }

                Log.d("PROFILE", "HTTP $responseCode")
                Log.d("PROFILE", "Response: $response")

                val json = JSONObject(response)
                val success = json.getBoolean("success")

                if (success) {
                    val user = json.getJSONObject("data").getJSONObject("user")

                    onSuccess(
                        user.getString("username"),
                        user.getString("email"),
                        user.getString("firstname"),
                        user.getString("lastname"),
                        user.getString("role"),
                        user.getString("profile_picture")
                    )
                } else {
                    onError("Unauthorized. Please login again.")
                }

            } catch (e: Exception) {
                e.printStackTrace()
                onError("Profile request failed")
            }
        }.start()
    }

    fun logout(
        token: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        Thread {
            try {
                val url = URL(ApiClient.LOGOUT_URL)
                val connection = url.openConnection() as HttpURLConnection

                connection.requestMethod = "POST"
                connection.doOutput = false
                connection.setRequestProperty("Authorization", "Bearer $token")

                val responseCode = connection.responseCode
                val responseStream =
                    if (responseCode in 200..299) connection.inputStream else connection.errorStream

                val response = responseStream.bufferedReader().use { it.readText() }

                Log.d("LOGOUT", "HTTP $responseCode")
                Log.d("LOGOUT", "Response: $response")

                val json = JSONObject(response)
                val success = json.getBoolean("success")

                if (success) {
                    onSuccess()
                } else {
                    val message = json.getString("message")
                    onError(message)
                }

            } catch (e: Exception) {
                e.printStackTrace()
                onError("Logout request failed")
            }
        }.start()
    }

    fun forgotPassword(
        userInput: String,
        onSuccess: (message: String, resetUrl: String) -> Unit,
        onError: (String) -> Unit
    ) {
        Thread {
            try {
                val url = URL(ApiClient.FORGOT_PASSWORD_URL)
                val connection = url.openConnection() as HttpURLConnection

                connection.requestMethod = "POST"
                connection.doOutput = true
                connection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded")

                val postData =
                    "user_input=${URLEncoder.encode(userInput, "UTF-8")}"

                connection.outputStream.use { it.write(postData.toByteArray()) }

                val responseCode = connection.responseCode
                val responseStream =
                    if (responseCode in 200..299) connection.inputStream else connection.errorStream

                val response = responseStream.bufferedReader().use { it.readText() }

                Log.d("FORGOT_PASSWORD", "HTTP $responseCode")
                Log.d("FORGOT_PASSWORD", "Response: $response")

                val json = JSONObject(response)
                val success = json.getBoolean("success")
                val message = json.getString("message")

                if (success) {
                    val data = json.getJSONObject("data")
                    val resetUrl = data.getString("reset_url")
                    onSuccess(message, resetUrl)
                } else {
                    onError(message)
                }

            } catch (e: Exception) {
                e.printStackTrace()
                onError("Request failed")
            }
        }.start()
    }
}