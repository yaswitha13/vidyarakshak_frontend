package com.simats.vidhyarakshak

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import com.android.volley.Request
import com.android.volley.toolbox.JsonArrayRequest
import com.android.volley.toolbox.Volley
import com.google.android.material.bottomnavigation.BottomNavigationView

class TeacherStudentInfoActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_teacher_student_info)

        loadStudentData()

        // Back Button
        findViewById<ImageView>(R.id.iv_back).setOnClickListener {
            finish()
        }

        // Logout

        // Bottom Navigation
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_navigation)
        bottomNav.selectedItemId = R.id.nav_students
        
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    val intent = Intent(this, TeacherDashboardActivity::class.java)
                    startActivity(intent)
                    finish()
                    true
                }
                R.id.nav_students -> {
                    val intent = Intent(this, TeacherAllStudentsActivity::class.java)
                    startActivity(intent)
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

    private fun loadStudentData() {
        val studentId = intent.getStringExtra("STUDENT_ID") ?: return
        val student = StudentRepository.students.find { it.id == studentId } ?: return

        // Populate Basic Info
        findViewById<TextView>(R.id.tv_student_initial).text = student.name.first().toString()
        findViewById<TextView>(R.id.tv_student_name).text = student.name
        findViewById<TextView>(R.id.tv_student_id_label).text = "Roll No: ${student.rollNo}"
        
        // Populate Personal Details
        findViewById<TextView>(R.id.tv_dob).text = student.dob
        findViewById<TextView>(R.id.tv_gender).text = student.gender
        findViewById<TextView>(R.id.tv_class_section).text = student.className
        findViewById<TextView>(R.id.tv_address).text = student.address
        
        // Update Risk Tag
        val riskTag = findViewById<TextView>(R.id.tv_risk_tag)
        riskTag.text = when(student.riskLevel) {
            RiskLevel.HIGH -> "HIGH RISK"
            RiskLevel.MEDIUM -> "MODERATE"
            RiskLevel.LOW -> "SAFE"
        }

        // Update Risk Tag Background
        val riskBg = when(student.riskLevel) {
            RiskLevel.HIGH -> R.drawable.bg_stat_red_light
            RiskLevel.MEDIUM -> R.drawable.bg_stat_amber
            RiskLevel.LOW -> R.drawable.bg_stat_green_light
        }
        findViewById<android.view.View>(R.id.tv_risk_tag).parent.let {
            if (it is android.view.View) it.setBackgroundResource(riskBg)
        }

        // Update Risk Tag Text Color
        val riskColor = when(student.riskLevel) {
            RiskLevel.HIGH -> "#EF4444"
            RiskLevel.MEDIUM -> "#D97706"
            RiskLevel.LOW -> "#16A34A"
        }
        findViewById<TextView>(R.id.tv_risk_tag).setTextColor(android.graphics.Color.parseColor(riskColor))

        // Populate Guardian Info
        findViewById<TextView>(R.id.tv_guardian_name).text = student.parentName
        findViewById<TextView>(R.id.tv_guardian_relation).text = student.guardianRelation
        findViewById<TextView>(R.id.tv_contact_number).text = student.mobileNumber

        // Populate Counseling & Attendance
        findViewById<TextView>(R.id.tv_student_attendance).text = "${student.attendance}%"
        findViewById<TextView>(R.id.tv_last_counseling).text = student.lastCounselingDate ?: "None"
        findViewById<TextView>(R.id.tv_follow_up).text = student.followUpStatus ?: "Pending"

        fetchRiskHistory(studentId)
    }

    private fun fetchRiskHistory(studentId: String) {
        val url = "${ApiConfig.BASE_URL}/api/student/$studentId/risk-history"
        val requestQueue = Volley.newRequestQueue(this)
        
        val llContainer = findViewById<LinearLayout>(R.id.ll_risk_history_container)

        val jsonArrayRequest = JsonArrayRequest(
            Request.Method.GET, url, null,
            { response ->
                llContainer.removeAllViews()
                
                if (response.length() == 0) {
                    val tvEmpty = TextView(this)
                    tvEmpty.text = "No risk history recorded."
                    tvEmpty.setTextColor(android.graphics.Color.parseColor("#64748B"))
                    tvEmpty.setPadding(32, 16, 32, 16)
                    llContainer.addView(tvEmpty)
                    return@JsonArrayRequest
                }

                for (i in 0 until response.length()) {
                    try {
                        val obj = response.getJSONObject(i)
                        val level = obj.getString("risk_level")
                        val date = obj.getString("date")

                        val historyRow = LinearLayout(this)
                        historyRow.orientation = LinearLayout.HORIZONTAL
                        historyRow.layoutParams = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        ).apply { setMargins(0, 8, 0, 8) }
                        historyRow.gravity = android.view.Gravity.CENTER_VERTICAL

                        val tvDate = TextView(this)
                        tvDate.text = date
                        tvDate.setTextColor(android.graphics.Color.parseColor("#64748B"))
                        tvDate.layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                        tvDate.textSize = 14f

                        val tvLevel = TextView(this)
                        tvLevel.text = level
                        tvLevel.textSize = 12f
                        tvLevel.setTypeface(null, android.graphics.Typeface.BOLD)
                        tvLevel.setPadding(24, 8, 24, 8)
                        
                        when (level.uppercase()) {
                            "HIGH" -> {
                                tvLevel.setTextColor(android.graphics.Color.parseColor("#EF4444"))
                                tvLevel.setBackgroundResource(R.drawable.bg_stat_red_light)
                            }
                            "MEDIUM" -> {
                                tvLevel.setTextColor(android.graphics.Color.parseColor("#D97706"))
                                tvLevel.setBackgroundResource(R.drawable.bg_stat_amber)
                            }
                            else -> {
                                tvLevel.setTextColor(android.graphics.Color.parseColor("#16A34A"))
                                tvLevel.setBackgroundResource(R.drawable.bg_stat_green_light)
                            }
                        }

                        historyRow.addView(tvDate)
                        historyRow.addView(tvLevel)

                        llContainer.addView(historyRow)
                        
                        // Add divider if not last
                        if (i < response.length() - 1) {
                            val divider = android.view.View(this)
                            divider.layoutParams = LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT, 2
                            ).apply { setMargins(0, 16, 0, 16) }
                            divider.setBackgroundColor(android.graphics.Color.parseColor("#F1F5F9"))
                            llContainer.addView(divider)
                        }

                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            },
            { error ->
                error.printStackTrace()
                val tvLoading = findViewById<TextView>(R.id.tv_risk_history_loading)
                if (tvLoading != null) {
                    tvLoading.text = "Failed to load history"
                    tvLoading.setTextColor(android.graphics.Color.parseColor("#EF4444"))
                }
            }
        )
        requestQueue.add(jsonArrayRequest)
    }
}
