package com.straplakis.loginmanagementapp.data.repository

import android.util.Log
import com.straplakis.loginmanagementapp.data.model.TeacherDetails
import com.straplakis.loginmanagementapp.data.model.TeacherItem
import com.straplakis.loginmanagementapp.data.model.TeacherLessonItem
import com.straplakis.loginmanagementapp.data.network.ApiClient
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class TeachersRepository {

    fun loadTeachers(
        token: String,
        onSuccess: (List<TeacherItem>) -> Unit,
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

                Log.d("TEACHERS_API", "HTTP $responseCode")
                Log.d("TEACHERS_API", "RAW RESPONSE: $response")

                val json = JSONObject(response)

                if (!json.getBoolean("success")) {
                    onError("Failed to load teachers.")
                    return@Thread
                }

                val ordersArray = json.getJSONObject("data").getJSONArray("orders")
                val allowedStatuses = listOf("completed", "on-hold")

                val teacherLessonsMap = mutableMapOf<String, MutableList<TeacherLessonItem>>()
                val teacherDetailsMap = mutableMapOf<String, TeacherDetails>()

                for (i in 0 until ordersArray.length()) {
                    val orderObj = ordersArray.getJSONObject(i)
                    val status = orderObj.getString("status").lowercase()

                    if (status in allowedStatuses) {
                        val lessonObj = orderObj.getJSONObject("lesson")

                        val productId = lessonObj.optInt("product_id", 0)
                        val teacherName = lessonObj.optString("teacher_name", "").trim()
                        val lessonTitle = lessonObj.optString("title", "").trim()
                        val schedule = lessonObj.optString("schedule", "").trim()

                        val detailsObj = lessonObj.optJSONObject("teacher_details")

                        if (teacherName.isNotBlank()) {
                            teacherDetailsMap[teacherName] = TeacherDetails(
                                name = detailsObj?.optString("name", teacherName)
                                    ?.ifBlank { teacherName } ?: teacherName,
                                specialty = detailsObj?.optString("specialty", "") ?: "",
                                shortBio = detailsObj?.optString("short_bio", "") ?: "",
                                bio = detailsObj?.optString("bio", "") ?: "",
                                icon = detailsObj?.optString("icon", "") ?: ""
                            )
                        }

                        if (teacherName.isNotBlank() && productId > 0 && lessonTitle.isNotBlank()) {
                            val teacherLessons =
                                teacherLessonsMap.getOrPut(teacherName) { mutableListOf() }

                            val alreadyExists = teacherLessons.any { it.productId == productId }

                            if (!alreadyExists) {
                                teacherLessons.add(
                                    TeacherLessonItem(
                                        productId = productId,
                                        title = lessonTitle,
                                        schedule = schedule
                                    )
                                )
                            }
                        }
                    }
                }

                val teachers = teacherLessonsMap
                    .toSortedMap()
                    .map { entry ->
                        val teacherName = entry.key

                        TeacherItem(
                            name = teacherName,
                            details = teacherDetailsMap[teacherName] ?: TeacherDetails(
                                name = teacherName,
                                specialty = "",
                                shortBio = "",
                                bio = "",
                                icon = ""
                            ),
                            lessons = entry.value.sortedBy { it.title.lowercase() }
                        )
                    }

                onSuccess(teachers)

            } catch (e: Exception) {
                e.printStackTrace()
                Log.e("TEACHERS_API", "ERROR", e)
                onError("Failed to load teachers.")
            }
        }.start()
    }
}