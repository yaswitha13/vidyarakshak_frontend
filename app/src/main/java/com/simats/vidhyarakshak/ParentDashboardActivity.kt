package com.simats.vidhyarakshak

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import com.android.volley.Request
import com.android.volley.toolbox.JsonArrayRequest
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
import com.google.android.material.bottomnavigation.BottomNavigationView

class ParentDashboardActivity : ComponentActivity() {

    private lateinit var llAlertContainer: LinearLayout
    private lateinit var tvAlertType: TextView
    private lateinit var tvAlertMessage: TextView
    private lateinit var tvAlertTeacher: TextView
    private lateinit var tvAlertDate: TextView
    private lateinit var tvNoAlerts: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_parent_dashboard)

        // Logout
        findViewById<ImageView>(R.id.iv_logout).setOnClickListener {
            LogoutHelper.showLogoutConfirmation(this)
        }

        llAlertContainer = findViewById(R.id.ll_alert_container)
        tvAlertType = findViewById(R.id.tv_alert_type)
        tvAlertMessage = findViewById(R.id.tv_alert_message)
        tvAlertTeacher = findViewById(R.id.tv_alert_teacher)
        tvAlertDate = findViewById(R.id.tv_alert_date)
        tvNoAlerts = findViewById(R.id.tv_no_alerts)

        // Load Student Data
        loadStudentData()
        
        // Fetch latest alert directly to display on dashboard
        fetchRecentAlert()
        
        // Fetch Next Counseling Date
        fetchCounselingDate()

        // View Alerts clicks
        val viewAlertsBtn: View = findViewById(R.id.btn_view_alerts)
        viewAlertsBtn.setOnClickListener {
            startActivity(Intent(this, ParentAlertsActivity::class.java))
        }

        // Setup Bottom Navigation
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_navigation)
        bottomNav.selectedItemId = R.id.nav_home

        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> true
                R.id.nav_alerts -> {
                    val intent = Intent(this, ParentAlertsActivity::class.java)
                    startActivity(intent)
                    overridePendingTransition(0, 0)
                    finish()
                    true
                }
                R.id.nav_counseling -> {
                    val intent = Intent(this, ParentCounselingActivity::class.java)
                    startActivity(intent)
                    overridePendingTransition(0, 0)
                    finish()
                    true
                }
                R.id.nav_profile -> {
                    val intent = Intent(this, ParentProfileActivity::class.java)
                    startActivity(intent)
                    overridePendingTransition(0, 0)
                    finish()
                    true
                }
                else -> false
            }
        }
    }

    override fun onResume() {
        super.onResume()
        loadStudentData()
        fetchRecentAlert()
        fetchCounselingDate()
    }

    private fun loadStudentData() {
        val studentId = ParentSession.studentId
        if (studentId.isEmpty()) {
            Toast.makeText(this, "Session error: Student ID not found", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        
        val schoolCode = ParentSession.currentSchoolCode
        val url = "${ApiConfig.BASE_URL}/api/student/id/$studentId?school_code=$schoolCode&t=${System.currentTimeMillis()}"
        val requestQueue = Volley.newRequestQueue(this)
        requestQueue.cache.clear()

        val jsonObjectRequest = JsonObjectRequest(
            Request.Method.GET, url, null,
            { response ->
                // Header Student Summary Card
                val name = response.optString("name", "Unknown")
                val className = response.optString("class_name", "Unknown")
                val rollNo = response.optString("roll_no", "Unknown")
                
                findViewById<TextView>(R.id.tv_student_name).text = name
                findViewById<TextView>(R.id.tv_student_class_roll).text = "Class: $className | Roll No: $rollNo"

                // Attendance
                val attendancePercent = response.optDouble("attendance_percentage", 100.0).toInt()
                findViewById<TextView>(R.id.tv_attendance_val).text = "$attendancePercent%"
                
                val tvStatus = findViewById<TextView>(R.id.tv_attendance_status)
                val llStatusBg = findViewById<LinearLayout>(R.id.ll_attendance_status_bg)
                
                when {
                    attendancePercent >= 75 -> {
                        tvStatus.text = "Good"
                        tvStatus.setTextColor(Color.parseColor("#065F46"))
                        llStatusBg.backgroundTintList = android.content.res.ColorStateList.valueOf(Color.parseColor("#D1FAE5"))
                    }
                    attendancePercent >= 60 -> {
                        tvStatus.text = "Warning"
                        tvStatus.setTextColor(Color.parseColor("#B45309"))
                        llStatusBg.backgroundTintList = android.content.res.ColorStateList.valueOf(Color.parseColor("#FEF3C7"))
                    }
                    else -> {
                        tvStatus.text = "Critical"
                        tvStatus.setTextColor(Color.parseColor("#B91C1C"))
                        llStatusBg.backgroundTintList = android.content.res.ColorStateList.valueOf(Color.parseColor("#FEE2E2"))
                    }
                }
                
                // Update Circular Progress
                findViewById<com.google.android.material.progressindicator.CircularProgressIndicator>(R.id.progress_attendance).progress = attendancePercent
                
                // Attendance Details
                findViewById<TextView>(R.id.tv_total_classes).text = response.optInt("total_classes", 0).toString()
                findViewById<TextView>(R.id.tv_present_days).text = response.optInt("present_days", 0).toString()
                findViewById<TextView>(R.id.tv_absent_days).text = response.optInt("absent_days", 0).toString()


            },
            { error ->
                Toast.makeText(this, "Student data not found", Toast.LENGTH_SHORT).show()
            }
        )
        requestQueue.add(jsonObjectRequest)
    }

    private fun fetchRecentAlert() {
        val studentId = ParentSession.studentId
        if (studentId.isEmpty()) return
        
        val schoolCode = ParentSession.currentSchoolCode
        val url = "${ApiConfig.BASE_URL}/api/alerts/student/id/$studentId?school_code=$schoolCode"

        val request = JsonArrayRequest(
            Request.Method.GET, url, null,
            { response ->
                if (response.length() > 0) {
                    val obj = response.getJSONObject(0) // The first/most recent alert
                    
                    llAlertContainer.visibility = View.VISIBLE
                    tvNoAlerts.visibility = View.GONE
                    
                    val alertType = obj.getString("alert_type")
                    val priority = obj.optString("priority", "Low")
                    
                    tvAlertType.text = alertType
                    tvAlertMessage.text = obj.getString("message")
                    tvAlertTeacher.text = "Sent by: ${obj.optString("sent_by", "Teacher")}"
                    tvAlertDate.text = obj.getString("date")
                    
                    val tvAlertRoll = findViewById<TextView>(R.id.tv_alert_roll)
                    tvAlertRoll.text = "Roll No: ${obj.optString("roll_number", ParentSession.currentRollNo)}"
                    
                    // High Risk styling
                    val isHighRisk = priority.equals("High", ignoreCase = true) || 
                                     alertType.contains("Attendance", ignoreCase = true) || 
                                     alertType.contains("Critical", ignoreCase = true)
                    
                    if (isHighRisk) {
                        tvAlertType.setTextColor(Color.parseColor("#DC2626")) // Red
                    } else {
                        tvAlertType.setTextColor(Color.parseColor("#2563EB")) // Blue
                    }
                    
                } else {
                    llAlertContainer.visibility = View.GONE
                    tvNoAlerts.visibility = View.VISIBLE
                }
            },
            { error ->
                llAlertContainer.visibility = View.GONE
                tvNoAlerts.visibility = View.VISIBLE
                tvNoAlerts.text = "Failed to load alerts"
            }
        )
        Volley.newRequestQueue(this).add(request)
    }

    private fun fetchCounselingDate() {
        val studentId = ParentSession.studentId
        if (studentId.isEmpty()) return
        
        val schoolCode = ParentSession.currentSchoolCode
        val url = "${ApiConfig.BASE_URL}/get-counseling?student_id=$studentId&school_code=$schoolCode"
        
        val request = JsonArrayRequest(
            Request.Method.GET, url, null,
            { response ->
                val cvCounseling = findViewById<androidx.cardview.widget.CardView>(R.id.cv_counseling_date)
                val tvNextCounseling = findViewById<TextView>(R.id.tv_next_counseling)
                
                var latestFollowup = ""
                for (i in 0 until response.length()) {
                    val obj = response.getJSONObject(i)
                    val followup = obj.optString("followup_date", "")
                    if (followup.isNotEmpty() && followup != "null") {
                        latestFollowup = followup
                        break // Assuming the first valid followup is the most relevant (desc order)
                    }
                }
                
                if (latestFollowup.isNotEmpty()) {
                    cvCounseling.visibility = View.VISIBLE
                    tvNextCounseling.text = latestFollowup
                } else {
                    cvCounseling.visibility = View.GONE
                }
            },
            {
                findViewById<androidx.cardview.widget.CardView>(R.id.cv_counseling_date).visibility = View.GONE
            }
        )
        Volley.newRequestQueue(this).add(request)
    }
}
