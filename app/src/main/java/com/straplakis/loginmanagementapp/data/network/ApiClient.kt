package com.straplakis.loginmanagementapp.data.network

object ApiClient {

    private const val BASE_URL = "http://195.251.123.142/s2c/s2c_local_api"

    const val LOGIN_URL = "$BASE_URL/login.php"
    const val PROFILE_URL = "$BASE_URL/profile.php"
    const val LOGOUT_URL = "$BASE_URL/logout.php"
    const val ORDERS_URL = "$BASE_URL/orders.php"
    const val CALENDAR_URL = "$BASE_URL/my_calendar.php"
    const val QR_ACCESS_URL = "$BASE_URL/qr_access.php"
    const val QR_HISTORY_URL = "$BASE_URL/get_qr_history.php"
    const val SAVE_QR_HISTORY_URL = "$BASE_URL/save_qr_history.php"
    const val FORGOT_PASSWORD_URL = "$BASE_URL/forgot_password.php"

    fun lessonDetailsUrl(productId: Int): String {
        return "$BASE_URL/lesson_details.php?product_id=$productId"
    }
}