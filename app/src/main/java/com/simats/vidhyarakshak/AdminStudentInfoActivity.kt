package com.simats.vidhyarakshak

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.ComponentActivity

import com.android.volley.Request
import com.android.volley.toolbox.JsonArrayRequest
import com.android.volley.toolbox.Volley

class AdminStudentInfoActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_student_info)

        val logoutIcon: ImageView = findViewById(R.id.iv_logout)
        val navDashboard: LinearLayout = findViewById(R.id.nav_dashboard)
        val navStudents: LinearLayout = findViewById(R.id.nav_students)
        val llBack: LinearLayout = findViewById(R.id.ll_back)
        val navTeachers: LinearLayout = findViewById(R.id.nav_teachers)
        val navAlerts: LinearLayout = findViewById(R.id.nav_alerts)
        val navProfile: LinearLayout = findViewById(R.id.nav_profile)

        logoutIcon.setOnClickListener {
            showLogoutConfirmationDialog()
        }

        navDashboard.setOnClickListener {
            val intent = Intent(this, AdminDashboardActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
            startActivity(intent)
            overridePendingTransition(0, 0)
        }

        navStudents.setOnClickListener {
            finish()
            overridePendingTransition(0, 0)
        }

        llBack.setOnClickListener {
            finish()
        }

        navTeachers.setOnClickListener {
            val intent = Intent(this, AdminTeachersActivity::class.java)
            startActivity(intent)
            overridePendingTransition(0, 0)
        }

        navAlerts.setOnClickListener {
            val intent = Intent(this, AdminAlertsActivity::class.java)
            startActivity(intent)
            overridePendingTransition(0, 0)
        }

        navProfile.setOnClickListener {
            val intent = Intent(this, AdminProfileActivity::class.java)
            startActivity(intent)
            overridePendingTransition(0, 0)
        }

        // Retrieve roll number and fetch full record
        val roll = intent.getStringExtra("STUDENT_ROLL") ?: ""
        val student = StudentRepository.getStudentByRollNo(roll)
        
        if (student != null) {
            findViewById<android.widget.TextView>(R.id.tv_student_name).text = student.name
            findViewById<android.widget.TextView>(R.id.tv_student_class).text = "${student.className} • Roll No: ${student.rollNo}"
            
            // Risk Level Card
            val tvRisk = findViewById<android.widget.TextView>(R.id.tv_risk_level)
            val cardRisk = findViewById<android.widget.LinearLayout>(R.id.card_risk_level)
            
            tvRisk.text = when(student.riskLevel) {
                RiskLevel.HIGH -> {
                    cardRisk.setBackgroundResource(R.drawable.bg_card_red)
                    "HIGH RISK"
                }
                RiskLevel.MEDIUM -> {
                    cardRisk.setBackgroundResource(R.drawable.bg_card_yellow)
                    "MODERATE"
                }
                RiskLevel.LOW -> {
                    cardRisk.setBackgroundResource(R.drawable.bg_card_green)
                    "SAFE"
                }
            }

            // Bind New Fields
            findViewById<android.widget.TextView>(R.id.tv_admission_no).text = student.rollNo
            findViewById<android.widget.TextView>(R.id.tv_dob).text = student.dob
            findViewById<android.widget.TextView>(R.id.tv_gender).text = student.gender
            findViewById<android.widget.TextView>(R.id.tv_address).text = student.address
            
            findViewById<android.widget.TextView>(R.id.tv_guardian_name).text = student.parentName
            findViewById<android.widget.TextView>(R.id.tv_guardian_relation).text = student.guardianRelation
            findViewById<android.widget.TextView>(R.id.tv_contact_number).text = student.mobileNumber
            
            findViewById<android.widget.TextView>(R.id.tv_attendance_percent).text = String.format("%.1f%%", student.attendance)
            findViewById<android.widget.TextView>(R.id.tv_last_counseling).text = student.lastCounselingDate ?: "None"
            findViewById<android.widget.TextView>(R.id.tv_follow_up_status).text = student.followUpStatus ?: "Pending"
            
            fetchRiskHistory(student.id)
        }
    }

    private fun showLogoutConfirmationDialog() {
        LogoutHelper.showLogoutConfirmation(this)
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
                    val tvEmpty = android.widget.TextView(this)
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

                        val tvDate = android.widget.TextView(this)
                        tvDate.text = date
                        tvDate.setTextColor(android.graphics.Color.parseColor("#64748B"))
                        tvDate.layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                        tvDate.textSize = 14f

                        val tvLevel = android.widget.TextView(this)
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
                val tvLoading = findViewById<android.widget.TextView>(R.id.tv_risk_history_loading)
                if (tvLoading != null) {
                    tvLoading.text = "Failed to load history"
                    tvLoading.setTextColor(android.graphics.Color.parseColor("#EF4444"))
                }
            }
        )
        requestQueue.add(jsonArrayRequest)
    }
}
