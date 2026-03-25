package com.simats.vidhyarakshak

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import android.graphics.Color
import androidx.activity.ComponentActivity
import com.android.volley.Request
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
import com.google.android.material.bottomnavigation.BottomNavigationView

class ParentProfileActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_parent_profile)

        // Logout from Top bar
        findViewById<ImageView>(R.id.iv_top_logout).setOnClickListener {
            LogoutHelper.showLogoutConfirmation(this)
        }

        // Main Logout Button
        findViewById<Button>(R.id.btn_logout).setOnClickListener {
            LogoutHelper.showLogoutConfirmation(this)
        }

        // Edit Profile
        findViewById<ImageView>(R.id.iv_edit_profile).setOnClickListener {
            val intent = Intent(this, ParentEditProfileActivity::class.java)
            startActivity(intent)
        }

        // Change Password
        findViewById<LinearLayout>(R.id.btn_change_password).setOnClickListener {
            val intent = Intent(this, ParentChangePasswordActivity::class.java)
            startActivity(intent)
        }

        // Load Data
        loadParentData()

        // Bottom Navigation
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_navigation)
        bottomNav.selectedItemId = R.id.nav_profile

        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    val intent = Intent(this, ParentDashboardActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
                    startActivity(intent)
                    overridePendingTransition(0, 0)
                    finish()
                    true
                }
                R.id.nav_alerts -> {
                    val intent = Intent(this, ParentAlertsActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
                    startActivity(intent)
                    overridePendingTransition(0, 0)
                    finish()
                    true
                }
                R.id.nav_counseling -> {
                    val intent = Intent(this, ParentCounselingActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
                    startActivity(intent)
                    overridePendingTransition(0, 0)
                    finish()
                    true
                }
                R.id.nav_profile -> true
                else -> false
            }
        }
    }

    override fun onResume() {
        super.onResume()
        loadParentData()
    }

    private fun loadParentData() {
        val rollNo = ParentSession.currentRollNo
        val schoolCode = ParentSession.currentSchoolCode
        
        val url = "${ApiConfig.BASE_URL}/api/student/$schoolCode/$rollNo"
        val requestQueue = Volley.newRequestQueue(this)

        val jsonObjectRequest = JsonObjectRequest(
            Request.Method.GET, url, null,
            { response ->
                val parentName = response.optString("parent_name", "Unknown Parent")
                val mobileNumber = response.optString("mobile_number", "Unknown Phone")
                val studentName = response.optString("name", "Unknown")
                val className = response.optString("class_name", "Unknown")
                
                findViewById<TextView>(R.id.tv_parent_name).text = parentName
                findViewById<TextView>(R.id.tv_parent_phone).text = mobileNumber
                findViewById<TextView>(R.id.tv_parent_email).text = "${parentName.lowercase().replace(" ", "")}@vidhyarakshak.edu"
                
                // Child Info
                findViewById<TextView>(R.id.tv_info_child_name).text = studentName
                findViewById<TextView>(R.id.tv_info_child_class).text = className
                findViewById<TextView>(R.id.tv_info_child_roll).text = rollNo
                
                val attendancePercent = response.optDouble("attendance_percentage", 100.0).toInt()
                val tvAttendance = findViewById<TextView>(R.id.tv_info_child_attendance)
                val llAttendanceBadge = findViewById<LinearLayout>(R.id.ll_attendance_badge)
                tvAttendance.text = "$attendancePercent%"
                
                when {
                    attendancePercent >= 75 -> {
                        llAttendanceBadge.backgroundTintList = android.content.res.ColorStateList.valueOf(Color.parseColor("#D1FAE5"))
                        tvAttendance.setTextColor(Color.parseColor("#065F46"))
                    }
                    attendancePercent >= 60 -> {
                        llAttendanceBadge.backgroundTintList = android.content.res.ColorStateList.valueOf(Color.parseColor("#FEF3C7"))
                        tvAttendance.setTextColor(Color.parseColor("#B45309"))
                    }
                    else -> {
                        llAttendanceBadge.backgroundTintList = android.content.res.ColorStateList.valueOf(Color.parseColor("#FEE2E2"))
                        tvAttendance.setTextColor(Color.parseColor("#B91C1C"))
                    }
                }
                
                val llRiskBadge = findViewById<LinearLayout>(R.id.ll_risk_badge)
                val tvRisk = findViewById<TextView>(R.id.tv_info_child_risk)
                
                val riskLevel = response.optString("risk_level", "LOW")
                tvRisk.text = riskLevel
                
                when(riskLevel) {
                    "HIGH" -> {
                        llRiskBadge.backgroundTintList = android.content.res.ColorStateList.valueOf(Color.parseColor("#FEE2E2"))
                        tvRisk.setTextColor(Color.parseColor("#B91C1C"))
                    }
                    "MEDIUM" -> {
                        llRiskBadge.backgroundTintList = android.content.res.ColorStateList.valueOf(Color.parseColor("#FEF3C7"))
                        tvRisk.setTextColor(Color.parseColor("#B45309"))
                    }
                    else -> {
                        llRiskBadge.backgroundTintList = android.content.res.ColorStateList.valueOf(Color.parseColor("#D1FAE5"))
                        tvRisk.setTextColor(Color.parseColor("#065F46"))
                    }
                }
            },
            { error ->
                Toast.makeText(this, "Failed to load parent data", Toast.LENGTH_SHORT).show()
            }
        )
        requestQueue.add(jsonObjectRequest)
    }
}
