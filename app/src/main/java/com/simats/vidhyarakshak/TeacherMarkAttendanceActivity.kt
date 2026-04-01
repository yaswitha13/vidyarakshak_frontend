package com.simats.vidhyarakshak

import android.app.DatePickerDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.android.volley.Request
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar

class TeacherMarkAttendanceActivity : AppCompatActivity() {

    private var presentCount = 0
    private var absentCount = 0

    private lateinit var tvStatTotal: TextView
    private lateinit var tvStatPresent: TextView
    private lateinit var tvStatAbsent: TextView
    private lateinit var tvClassSubtitle: TextView
    private lateinit var llStudentList: LinearLayout

    private lateinit var spinnerSession: android.widget.Spinner
    private val SESSION_OPTIONS = listOf("DEFAULT", "MORNING", "AFTERNOON", "PERIOD_1", "PERIOD_2", "PERIOD_3", "PERIOD_4", "PERIOD_5", "PERIOD_6", "PERIOD_7", "PERIOD_8")

    // Track attendance status per student: 0 = none, 1 = present, 2 = absent
    private val attendanceStatus = mutableMapOf<String, Int>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_teacher_mark_attendance)

        tvStatTotal   = findViewById(R.id.tv_stat_total)
        tvStatPresent = findViewById(R.id.tv_stat_present)
        tvStatAbsent  = findViewById(R.id.tv_stat_absent)
        tvClassSubtitle = findViewById(R.id.tv_class_subtitle)
        llStudentList = findViewById(R.id.ll_student_attendance_list)

        setupDatePicker()
        setupSessionSpinner()

        // Logout

        // Save Button
        findViewById<View>(R.id.btn_save_attendance).setOnClickListener {
            val url = "${ApiConfig.BASE_URL}/save-attendance"
            val jsonBody = JSONObject()
            jsonBody.put("school_code", TeacherSession.currentSchoolCode)
            jsonBody.put("class_name", TeacherSession.assignedClass)
            jsonBody.put("date", findViewById<TextView>(R.id.tv_selected_date).text.toString())
            jsonBody.put("session_id", spinnerSession.selectedItem.toString())
            
            val recordsArray = JSONArray()
            TeacherSession.classStudents().forEach { student ->
                val status = attendanceStatus[student.rollNo] ?: 1 // Default to PRESENT (1)
                val record = JSONObject()
                record.put("roll_no", student.rollNo)
                record.put("class_name", student.className)
                record.put("status", if (status == 1) "PRESENT" else "ABSENT")
                
                record.put("reason", "")
                
                recordsArray.put(record)
            }
            jsonBody.put("records", recordsArray)

            val requestQueue = Volley.newRequestQueue(this)
            val request = JsonObjectRequest(Request.Method.POST, url, jsonBody,
                { _ ->
                    // Immediately fetch updated percentages from backend to refresh UI globally
                    val encodedSchoolCode = java.net.URLEncoder.encode(TeacherSession.currentSchoolCode, "UTF-8")
                    val encodedClassName = java.net.URLEncoder.encode(TeacherSession.assignedClass, "UTF-8")
                    val syncUrl = "${ApiConfig.BASE_URL}/get-students?school_code=$encodedSchoolCode&class_name=$encodedClassName&t=${System.currentTimeMillis()}"
                    val syncReq = com.android.volley.toolbox.JsonArrayRequest(Request.Method.GET, syncUrl, null,
                        { response ->
                            val backendList = mutableListOf<StudentRecord>()
                            for (i in 0 until response.length()) {
                                val s = response.getJSONObject(i)
                                backendList.add(StudentRecord(
                                    id = s.optString("id", "db_${s.getString("roll_no")}"),
                                    name = s.getString("name"),
                                    className = s.getString("class_name"),
                                    rollNo = s.getString("roll_no"),
                                    gender = s.optString("gender", "Not Specified"),
                                    dob = s.optString("dob", "Not Specified"),
                                    attendance = s.optDouble("attendance_percentage", 100.0),
                                    riskLevel = when(s.optString("risk_level", "LOW")) {
                                        "HIGH" -> RiskLevel.HIGH
                                        "MEDIUM" -> RiskLevel.MEDIUM
                                        else -> RiskLevel.LOW
                                    },
                                    mathScore = s.optInt("math_score", 0),
                                    sciScore = s.optInt("sci_score", 0),
                                    engScore = s.optInt("eng_score", 0),
                                    socScore = s.optInt("soc_score", 0),
                                    familyIncome = s.optString("family_income", ""),
                                    parentsEdu = s.optString("parents_edu", ""),
                                    distance = s.optString("distance", ""),
                                    parentName = s.optString("parent_name", ""),
                                    mobileNumber = s.optString("mobile_number", ""),
                                    address = s.optString("address", "Not Specified"),
                                    lastCounselingDate = s.optString("last_counseling_date", "None"),
                                    followUpStatus = s.optString("follow_up_status", "Pending"),
                                    totalClasses = s.optInt("total_classes", 0),
                                    presentDays = s.optInt("present_days", 0),
                                    absentDays = s.optInt("absent_days", 0)
                                ))
                            }
                            StudentRepository.syncStudents(backendList)
                            Toast.makeText(this, "Attendance saved successfully", Toast.LENGTH_SHORT).show()
                            finish()
                        },
                        {
                            Toast.makeText(this, "Attendance saved, but UI sync failed.", Toast.LENGTH_SHORT).show()
                            finish()
                        }
                    )
                    requestQueue.cache.clear()
                    requestQueue.add(syncReq)
                },
                { error ->
                    val body = error.networkResponse?.data?.let { String(it) } ?: ""
                    val message = if (body.isNotBlank()) {
                        try {
                            JSONObject(body).optString("message", error.message ?: "Unknown Error")
                        } catch (e: Exception) {
                            error.message ?: "Unknown Error"
                        }
                    } else {
                        error.message ?: "Network or Server Error"
                    }
                    Toast.makeText(this, "Save Failed: $message", Toast.LENGTH_LONG).show()
                }
            )
            requestQueue.add(request)
        }

        // Bottom Navigation
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_navigation)
        bottomNav.selectedItemId = R.id.nav_home

        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    val intent = Intent(this, TeacherDashboardActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                    startActivity(intent)
                    finish()
                    true
                }
                R.id.nav_students -> {
                    startActivity(Intent(this, TeacherAllStudentsActivity::class.java))
                    finish()
                    true
                }
                R.id.nav_ai_risk -> {
                    startActivity(Intent(this, TeacherAIRiskActivity::class.java))
                    finish()
                    true
                }
                R.id.nav_profile -> {
                    startActivity(Intent(this, TeacherProfileActivity::class.java))
                    finish()
                    true
                }
                else -> false
            }
        }
    }

    override fun onResume() {
        super.onResume()
        buildStudentCards() // Build initial list with defaults
        loadExistingAttendance() // Overlay with saved data from server
    }

    private fun loadExistingAttendance() {
        val date = findViewById<TextView>(R.id.tv_selected_date).text.toString()
        val sessionId = spinnerSession.selectedItem.toString()
        val schoolCode = java.net.URLEncoder.encode(TeacherSession.currentSchoolCode, "UTF-8")
        val className = java.net.URLEncoder.encode(TeacherSession.assignedClass, "UTF-8")
        val url = "${ApiConfig.BASE_URL}/save-attendance?school_code=$schoolCode&class_name=$className&date=$date&session_id=$sessionId&t=${System.currentTimeMillis()}"

        val requestQueue = Volley.newRequestQueue(this)
        val request = com.android.volley.toolbox.JsonArrayRequest(Request.Method.GET, url, null,
            { response ->
                for (i in 0 until response.length()) {
                    val log = response.getJSONObject(i)
                    val roll = log.getString("roll_no")
                    val status = log.getString("status") // PRESENT or ABSENT
                    
                    attendanceStatus[roll] = if (status == "PRESENT") 1 else 2
                }
                buildStudentCards() // Rebuild UI with correct selections
            },
            { /* Ignore errors on load, fallback to defaults already shown */ }
        )
        requestQueue.cache.clear()
        requestQueue.add(request)
    }

    // ── Build student attendance cards from TeacherSession ──────────────────

    @Suppress("DEPRECATION")
    private fun buildStudentCards() {
        llStudentList.removeAllViews()
        presentCount = 0
        absentCount = 0

        val students = TeacherSession.classStudents()
        val cls = TeacherSession.assignedClass
        tvClassSubtitle.text = if (cls.isNotBlank()) "Class $cls" else "All Classes"
        tvStatTotal.text = students.size.toString()

        for (student in students) {
            llStudentList.addView(createAttendanceCard(student))
        }

        updateStats()
    }

    @Suppress("DEPRECATION")
    private fun createAttendanceCard(student: StudentRecord): View {
        val dp = { value: Int -> (value * resources.displayMetrics.density).toInt() }

        val card = CardView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).also { it.bottomMargin = dp(16) }
            radius = dp(16).toFloat()
            cardElevation = 0f
        }

        val wrapper = LinearLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(16), dp(16), dp(16))
        }

        // ── Top row: Name/Roll + Present/Absent buttons ──────────────────
        val topRow = LinearLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        // Name + Roll column
        val infoCol = LinearLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            orientation = LinearLayout.VERTICAL
        }
        infoCol.addView(TextView(this).apply {
            text = student.name
            setTextColor(Color.parseColor("#1E293B"))
            textSize = 18f
            setTypeface(null, Typeface.BOLD)
        })
        infoCol.addView(TextView(this).apply {
            text = "Roll No: ${student.rollNo}"
            setTextColor(Color.parseColor("#64748B"))
            textSize = 14f
        })

        topRow.addView(infoCol)

        // Initialize student default to PRESENT if not already in map
        val currentStat = attendanceStatus[student.rollNo] ?: 1
        attendanceStatus[student.rollNo] = currentStat
        if (currentStat == 1) presentCount++ else absentCount++

        val btnRow = LinearLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            orientation = LinearLayout.HORIZONTAL
        }

        val btnPresent = TextView(this).apply {
            text = "✓ Present"
            if (currentStat == 1) {
                setTextColor(Color.parseColor("#16A34A")) // Active Green
                setBackgroundResource(R.drawable.bg_pill_green)
            } else {
                setTextColor(Color.parseColor("#1E293B"))
                setBackgroundResource(R.drawable.bg_btn_outline_gray)
            }
            textSize = 14f
            gravity = Gravity.CENTER
            setPadding(dp(12), dp(8), dp(12), dp(8))
        }

        val btnAbsent = TextView(this).apply {
            text = "✕ Absent"
            if (currentStat == 2) {
                setTextColor(Color.parseColor("#EF4444")) // Active Red
                setBackgroundResource(R.drawable.bg_pill_red)
            } else {
                setTextColor(Color.parseColor("#1E293B"))
                setBackgroundResource(R.drawable.bg_btn_outline_gray)
            }
            textSize = 14f
            gravity = Gravity.CENTER
            setPadding(dp(12), dp(8), dp(12), dp(8))
            val lp = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            lp.marginStart = dp(8)
            layoutParams = lp
        }

        btnRow.addView(btnPresent)
        btnRow.addView(btnAbsent)
        topRow.addView(btnRow)
        wrapper.addView(topRow)

        val rollNo = student.rollNo

        btnPresent.setOnClickListener {
            val prev = attendanceStatus[rollNo] ?: 0
            if (prev != 1) {
                if (prev == 2) absentCount--
                attendanceStatus[rollNo] = 1
                presentCount++
                // Update UI
                btnPresent.setBackgroundResource(R.drawable.bg_pill_green)
                btnPresent.setTextColor(Color.parseColor("#16A34A"))
                btnAbsent.setBackgroundResource(R.drawable.bg_btn_outline_gray)
                btnAbsent.setTextColor(Color.parseColor("#1E293B"))
                updateStats()
            }
        }

        btnAbsent.setOnClickListener {
            val prev = attendanceStatus[rollNo] ?: 0
            if (prev != 2) {
                if (prev == 1) presentCount--
                attendanceStatus[rollNo] = 2
                absentCount++
                // Update UI
                btnAbsent.setBackgroundResource(R.drawable.bg_pill_red)
                btnAbsent.setTextColor(Color.parseColor("#EF4444"))
                btnPresent.setBackgroundResource(R.drawable.bg_btn_outline_gray)
                btnPresent.setTextColor(Color.parseColor("#1E293B"))
                updateStats()
            }
        }

        card.addView(wrapper)
        return card
    }

    // ── Helpers ───────────────────────────────────────────────────────────

    private fun setupDatePicker() {
        val calendar = Calendar.getInstance()
        val tvDate = findViewById<TextView>(R.id.tv_selected_date)
        
        // Default to today
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH) + 1
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        tvDate.text = "$day/$month/$year"

        findViewById<View>(R.id.ll_date_picker).setOnClickListener {
            DatePickerDialog(this, { _, y, m, d ->
                tvDate.text = "$d/${m + 1}/$y"
                loadExistingAttendance() // Fetch for new date
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show()
        }
    }

    private fun setupSessionSpinner() {
        spinnerSession = findViewById(R.id.spinner_session)
        val adapter = android.widget.ArrayAdapter(this, android.R.layout.simple_spinner_item, SESSION_OPTIONS)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerSession.adapter = adapter
        
        spinnerSession.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: View?, position: Int, id: Long) {
                // When session changes, reload data for that specific session
                attendanceStatus.clear() // Reset local state before overlaying
                buildStudentCards() // Re-render with defaults first
                loadExistingAttendance()
            }
            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
        }
    }

    private fun updateStats() {
        tvStatPresent.text = presentCount.toString()
        tvStatAbsent.text = absentCount.toString()
    }
}
