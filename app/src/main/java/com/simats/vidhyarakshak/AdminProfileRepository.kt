package com.simats.vidhyarakshak

import android.content.Context
import com.android.volley.Request
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
import org.json.JSONObject

/**
 * Persisted store for the admin profile details, synced with the backend.
 */
object AdminProfileRepository {

    var loggedInEmail: String = "admin@vidyarakshak.edu"

    var name:   String = "Dr. Arvind Sharma"
    val email:  String get() = loggedInEmail
    var phone:  String = "+91 98765 43200"
    var school: String = "Government High School"
    var state:  String = "Maharashtra"
    var role:   String = "Administrator"
    var gender: String = "Male"

    var schoolCode:   String = "102"
    var academicYear: String = "2025"

    private const val BASE_URL = ApiConfig.BASE_URL

    fun fetchProfile(context: Context, emailToFetch: String, callback: (Boolean) -> Unit) {
        val url = "$BASE_URL/get-admin-profile?email=$emailToFetch"
        val queue = Volley.newRequestQueue(context)

        val request = JsonObjectRequest(Request.Method.GET, url, null,
            { response ->
                name = response.optString("name", name)
                loggedInEmail = response.optString("email", loggedInEmail)
                phone = response.optString("phone", phone)
                role = response.optString("role", role)
                gender = response.optString("gender", gender)
                school = response.optString("school", school)
                state = response.optString("state", state)
                callback(true)
            },
            { callback(false) }
        )
        queue.add(request)
    }

    fun updateProfile(context: Context, callback: (Boolean, String?) -> Unit) {
        val url = "$BASE_URL/update-admin-profile"
        val queue = Volley.newRequestQueue(context)

        val jsonBody = JSONObject()
        jsonBody.put("name", name)
        jsonBody.put("email", email)
        jsonBody.put("phone", phone)
        jsonBody.put("gender", gender)
        jsonBody.put("school", school)
        jsonBody.put("state", state)

        val request = JsonObjectRequest(Request.Method.POST, url, jsonBody,
            { response -> callback(true, response.optString("message")) },
            { error -> 
                var msg = "Network error"
                try {
                    val responseData = error.networkResponse?.data
                    if (responseData != null) {
                        val errorJson = JSONObject(String(responseData))
                        msg = errorJson.optString("message", msg)
                    }
                } catch (e: Exception) {}
                callback(false, msg) 
            }
        )
        queue.add(request)
    }
}
