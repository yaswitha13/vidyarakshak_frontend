package com.simats.vidhyarakshak

import android.content.Intent
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView

class TeacherProfileActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_teacher_profile)

        setupMenuItems()
        setupBottomNavigation()
    }

    private fun setupMenuItems() {
        // Account Section
        findViewById<LinearLayout>(R.id.btn_edit_profile).setOnClickListener {
            startActivity(Intent(this, TeacherEditProfileActivity::class.java))
        }

        findViewById<LinearLayout>(R.id.btn_change_password).setOnClickListener {
            startActivity(Intent(this, TeacherChangePasswordActivity::class.java))
        }

        // Classroom Section
        findViewById<LinearLayout>(R.id.btn_mark_attendance).setOnClickListener {
            startActivity(Intent(this, TeacherMarkAttendanceActivity::class.java))
        }

        findViewById<LinearLayout>(R.id.btn_manage_students).setOnClickListener {
            startActivity(Intent(this, TeacherAllStudentsActivity::class.java))
        }

        // Information Section
        findViewById<LinearLayout>(R.id.btn_privacy_policy).setOnClickListener {
            startActivity(Intent(this, TeacherPrivacyPolicyActivity::class.java))
        }

        findViewById<LinearLayout>(R.id.btn_about_app).setOnClickListener {
            startActivity(Intent(this, TeacherAboutAppActivity::class.java))
        }

        findViewById<LinearLayout>(R.id.btn_action_logout).setOnClickListener {
            LogoutHelper.showLogoutConfirmation(this)
        }

        }

    private fun setupBottomNavigation() {
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_navigation)
        bottomNav.selectedItemId = R.id.nav_profile

        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    startActivity(Intent(this, TeacherDashboardActivity::class.java))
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
                    // Already here
                    true
                }
                else -> false
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // Refresh with real persistent data
        TeacherSession.fetchProfile(this, TeacherSession.teacherEmail) { success ->
            if (success) {
                updateUI()
            }
        }
    }

    private fun updateUI() {
        val tvName = findViewById<android.widget.TextView>(R.id.tv_teacher_name)
        val tvTeacherId = findViewById<android.widget.TextView>(R.id.tv_teacher_id)
        val tvAssignedClass = findViewById<android.widget.TextView>(R.id.tv_assigned_class)
        val tvSchoolName = findViewById<android.widget.TextView>(R.id.tv_school_name)
        val ivAvatar = findViewById<android.widget.ImageView>(R.id.iv_profile_avatar)

        tvName.text = TeacherSession.teacherName
        tvTeacherId.text = TeacherSession.teacherId.ifBlank { "Not Assigned" }
        tvAssignedClass.text = TeacherSession.assignedClass.ifBlank { "Not Assigned" }
        tvSchoolName.text = TeacherSession.teacherSchool.ifBlank { TeacherSession.currentSchoolCode }

        // Dynamic Avatar loading
        if (TeacherSession.gender == "Female") {
            ivAvatar.setImageResource(R.drawable.avatar_female)
        } else {
            ivAvatar.setImageResource(R.drawable.avatar_male)
        }
    }
}
