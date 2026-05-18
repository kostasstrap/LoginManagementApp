package com.straplakis.loginmanagementapp.data.repository

import android.util.Log
import com.straplakis.loginmanagementapp.data.model.LessonDetails
import com.straplakis.loginmanagementapp.data.model.LessonTeacherDetails
import com.straplakis.loginmanagementapp.data.network.ApiClient
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class LessonRepository {

    fun loadLessonDetails(
        token: String,
        productId: Int,
        onSuccess: (LessonDetails) -> Unit,
        onError: (String) -> Unit
    ) {
        Thread {
            try {

                val url = URL(ApiClient.lessonDetailsUrl(productId))

                val connection = url.openConnection() as HttpURLConnection

                connection.requestMethod = "GET"
                connection.setRequestProperty("Authorization", "Bearer $token")

                val responseCode = connection.responseCode

                val responseStream =
                    if (responseCode in 200..299)
                        connection.inputStream
                    else
                        connection.errorStream

                val response = responseStream
                    .bufferedReader()
                    .use { it.readText() }

                Log.d("LESSON_API", "HTTP $responseCode")
                Log.d("LESSON_API", "RAW RESPONSE: $response")

                val json = JSONObject(response)

                if (!json.getBoolean("success")) {
                    onError("Failed to load lesson.")
                    return@Thread
                }

                val data = json.getJSONObject("data")

                val teacherDetailsJson =
                    data.optJSONObject("teacher_details")

                val teacherName =
                    data.optString("teacher", "")

                val lesson = LessonDetails(
                    productId = data.getInt("product_id"),

                    title = data.getString("title"),

                    image = data.optString("image", ""),

                    price = data.optString("price", ""),

                    description = data.optString("description", ""),

                    teacher = teacherName,

                    teacherDetails = LessonTeacherDetails(
                        name = teacherDetailsJson
                            ?.optString("name", teacherName)
                            ?.ifBlank { teacherName }
                            ?: teacherName,

                        specialty =
                            teacherDetailsJson?.optString(
                                "specialty",
                                ""
                            ) ?: "",

                        shortBio =
                            teacherDetailsJson?.optString(
                                "short_bio",
                                ""
                            ) ?: "",

                        bio =
                            teacherDetailsJson?.optString(
                                "bio",
                                ""
                            ) ?: "",

                        icon =
                            teacherDetailsJson?.optString(
                                "icon",
                                ""
                            ) ?: ""
                    ),

                    prerequisites =
                        data.optString("prerequisites", "")
                )

                onSuccess(lesson)

            } catch (e: Exception) {

                e.printStackTrace()

                Log.e("LESSON_API", "ERROR", e)

                onError("Lesson request failed.")
            }
        }.start()
    }
}