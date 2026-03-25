package com.simats.vidhyarakshak

/**
 * Holds the currently logged-in teacher's session data.
 * When a teacher logs in with a specific class (e.g. "8th"),
 * only students whose className matches that class are shown
 * across all teacher screens.
 */
object TeacherSession {

    /** The class assigned to the current teacher, e.g. "8th", "9th", "10th". */
    /** The class assigned to the current teacher, e.g. "8th", "9th", "10th". */
    var assignedClass: String = "8th"

    /** The name of the currently logged-in teacher. */
    var teacherName: String = "Senthil Kumar" // Default name
    var teacherEmail: String = "senthil.teacher@vidyarakshak.edu"
    var teacherPhone: String = "+91 98765 43210"
    var teacherSchool: String = "Government High School"
    var currentSchoolCode: String = ""
    var teacherId: String = "T1001"
    
    // NEW Fields
    var gender:  String = "Male"

    private const val BASE_URL = ApiConfig.BASE_URL

    /** Clears the session on logout. */
    fun clear() {
        assignedClass = ""
        teacherName = ""
        teacherEmail = ""
        teacherPhone = ""
        teacherSchool = ""
        teacherId = ""
        gender = ""
    }

    fun fetchProfile(context: android.content.Context, emailToFetch: String, callback: (Boolean) -> Unit) {
        val url = "$BASE_URL/get-teacher-profile?email=$emailToFetch"
        val queue = com.android.volley.toolbox.Volley.newRequestQueue(context)

        val request = com.android.volley.toolbox.JsonObjectRequest(com.android.volley.Request.Method.GET, url, null,
            { response ->
                teacherName = response.optString("name", teacherName)
                teacherId = response.optString("teacher_id", teacherId)
                teacherEmail = response.optString("email", teacherEmail)
                teacherPhone = response.optString("phone", teacherPhone)
                gender = response.optString("gender", gender)
                teacherSchool = response.optString("school", teacherSchool)
                assignedClass = response.optString("class_assigned", assignedClass)
                callback(true)
            },
            { callback(false) }
        )
        queue.add(request)
    }

    fun updateProfile(context: android.content.Context, oldEmail: String, callback: (Boolean, String?) -> Unit) {
        val url = "$BASE_URL/update-teacher-profile"
        val queue = com.android.volley.toolbox.Volley.newRequestQueue(context)

        val jsonBody = org.json.JSONObject()
        jsonBody.put("old_email", oldEmail)
        jsonBody.put("name", teacherName)
        jsonBody.put("email", teacherEmail)
        jsonBody.put("phone", teacherPhone)
        jsonBody.put("gender", gender)

        val request = com.android.volley.toolbox.JsonObjectRequest(com.android.volley.Request.Method.POST, url, jsonBody,
            { response -> callback(true, response.optString("message")) },
            { error -> 
                var msg = "Network error"
                try {
                    val responseData = error.networkResponse?.data
                    if (responseData != null) {
                        val errorJson = org.json.JSONObject(String(responseData))
                        msg = errorJson.optString("message", msg)
                    }
                } catch (e: Exception) {}
                callback(false, msg) 
            }
        )
        queue.add(request)
    }

    /**
     * Normalizes a raw class input so that "8", "8th", "Class 8", "class 8th"
     * all become "8th".  This keeps filtering consistent.
     */
    fun normalizeClass(raw: String): String {
        // Strip "class" prefix, trim, lowercase for comparison
        var cleaned = raw.trim()
            .replace(Regex("(?i)^class\\s*"), "")  // remove leading "class "
            .trim()

        // If only digits, add ordinal suffix
        if (cleaned.matches(Regex("^\\d+$"))) {
            val num = cleaned.toInt()
            val suffix = when {
                num % 100 in 11..13 -> "th"
                num % 10 == 1       -> "st"
                num % 10 == 2       -> "nd"
                num % 10 == 3       -> "rd"
                else                -> "th"
            }
            cleaned = "$num$suffix"
        }
        return cleaned
    }

    /** Returns only the students from StudentRepository that belong to this teacher's class. */
    fun classStudents(): List<StudentRecord> {
        if (assignedClass.isBlank()) return StudentRepository.students
        val normalized = normalizeClass(assignedClass)
        return StudentRepository.students.filter {
            normalizeClass(it.className).equals(normalized, ignoreCase = true)
        }
    }

    fun totalCount(): Int = classStudents().size

    fun countByRisk(level: RiskLevel): Int =
        classStudents().count { it.riskLevel == level }
}
