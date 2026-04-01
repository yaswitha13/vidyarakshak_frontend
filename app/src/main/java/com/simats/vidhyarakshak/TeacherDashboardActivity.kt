package com.simats.vidhyarakshak

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.cardview.widget.CardView
import com.android.volley.Request
import com.android.volley.toolbox.JsonArrayRequest
import com.android.volley.toolbox.Volley
import com.google.android.material.bottomnavigation.BottomNavigationView

class TeacherDashboardActivity : ComponentActivity() {

    private lateinit var tvTotalStudents: TextView
    private lateinit var tvAtRiskCount: TextView
    private lateinit var tvAiLowCount: TextView
    private lateinit var tvAiMediumCount: TextView
    private lateinit var tvAiHighCount: TextView
    private lateinit var tvSubtitle: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_teacher_dashboard)

        tvTotalStudents = findViewById(R.id.tv_total_students_count)
        tvAtRiskCount   = findViewById(R.id.tv_at_risk_count)
        tvAiLowCount    = findViewById(R.id.tv_ai_low_count)
        tvAiMediumCount = findViewById(R.id.tv_ai_medium_count)
        tvAiHighCount   = findViewById(R.id.tv_ai_high_count)
        tvSubtitle      = findViewById(R.id.tv_dashboard_subtitle)

        // Logout

        // Dashboard Clicks
        findViewById<android.view.View>(R.id.ll_total_students).setOnClickListener {
            val intent = Intent(this, TeacherAllStudentsActivity::class.java)
            startActivity(intent)
        }

        findViewById<android.view.View>(R.id.ll_at_risk_preview).setOnClickListener {
            // Filter only high risk
            val intent = Intent(this, TeacherAIRiskActivity::class.java)
            intent.putExtra("FILTER_RISK", "HIGH")
            startActivity(intent)
        }

        findViewById<android.view.View>(R.id.cv_ai_risk_prediction).setOnClickListener {
            val intent = Intent(this, TeacherAIRiskActivity::class.java)
            startActivity(intent)
        }

        // New Detailed Pill Clicks
        findViewById<android.view.View>(R.id.pilled_high_risk).setOnClickListener {
            val intent = Intent(this, TeacherAIRiskActivity::class.java)
            intent.putExtra("FILTER_RISK", "HIGH")
            startActivity(intent)
        }
        findViewById<android.view.View>(R.id.pilled_medium_risk).setOnClickListener {
            val intent = Intent(this, TeacherAIRiskActivity::class.java)
            intent.putExtra("FILTER_RISK", "MEDIUM")
            startActivity(intent)
        }
        findViewById<android.view.View>(R.id.pilled_low_risk).setOnClickListener {
            val intent = Intent(this, TeacherAIRiskActivity::class.java)
            intent.putExtra("FILTER_RISK", "LOW")
            startActivity(intent)
        }

        findViewById<android.view.View>(R.id.card_counseling_records).setOnClickListener {
            val intent = Intent(this, TeacherCounsellingActivity::class.java)
            startActivity(intent)
        }

        findViewById<android.view.View>(R.id.card_contact_parents).setOnClickListener {
            val intent = Intent(this, TeacherAlertsActivity::class.java)
            startActivity(intent)
        }

        findViewById<android.view.View>(R.id.card_mark_attendance).setOnClickListener {
            val intent = Intent(this, TeacherMarkAttendanceActivity::class.java)
            startActivity(intent)
        }


        // Bottom Navigation
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_navigation)
        bottomNav.selectedItemId = R.id.nav_home
        
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    // Already here
                    true
                }
                R.id.nav_students -> {
                    val intent = Intent(this, TeacherAllStudentsActivity::class.java)
                    startActivity(intent)
                    true
                }
                R.id.nav_ai_risk -> {
                    startActivity(Intent(this, TeacherAIRiskActivity::class.java))
                    true
                }
                R.id.nav_profile -> {
                    startActivity(Intent(this, TeacherProfileActivity::class.java))
                    true
                }
                else -> false
            }
        }
    }

    override fun onResume() {
        super.onResume()
        fetchStudentsFromBackend()
    }

    private fun fetchStudentsFromBackend() {
        val schoolCode = java.net.URLEncoder.encode(TeacherSession.currentSchoolCode, "UTF-8")
        val className = java.net.URLEncoder.encode(TeacherSession.assignedClass, "UTF-8")
        val url = "${ApiConfig.BASE_URL}/get-students?school_code=$schoolCode&class_name=$className&t=${System.currentTimeMillis()}"
        val requestQueue = Volley.newRequestQueue(this)
        requestQueue.cache.clear()

        val jsonArrayRequest = JsonArrayRequest(
            Request.Method.GET, url, null,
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
                
                // Sync the local repository
                StudentRepository.syncStudents(backendList)
                
                updateUI()
            },
            { error ->
                error.printStackTrace()
                // Update UI (will show zero counts if fetch failed)
                updateUI()
                Toast.makeText(this, "Dashboard Sync Failed: Server Unreachable", Toast.LENGTH_SHORT).show()
            }
        )
        requestQueue.add(jsonArrayRequest)
    }

    private fun updateUI() {
        // Use single source of truth for all counts
        val students = TeacherSession.classStudents()
        val total = students.size
        
        // Show assigned class and count in subtitle
        val cls = TeacherSession.assignedClass
        tvSubtitle.text = if (cls.isNotBlank()) "Class $cls ($total Students) — Today's Overview" else "Today's Overview"

        // Refresh counts from session-filtered students
        tvTotalStudents.text = total.toString()

        val highCount   = students.count { it.riskLevel == RiskLevel.HIGH }
        val mediumCount = students.count { it.riskLevel == RiskLevel.MEDIUM }
        val lowCount    = students.count { it.riskLevel == RiskLevel.LOW }

        // At-Risk previews usually focus on HIGH risk students
        tvAtRiskCount.text = highCount.toString()
        
        // AI Summary Pills
        tvAiHighCount.text = highCount.toString()
        tvAiMediumCount.text = mediumCount.toString()
        tvAiLowCount.text = lowCount.toString()
    }
}
