package com.simats.vidhyarakshak

import android.content.Intent
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity

class AdminProfileActivity : ComponentActivity() {

    // Hold references so onResume can update them without a re-inflate
    private lateinit var tvProfileName: TextView
    private lateinit var tvProfileRole: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_profile)

        tvProfileName = findViewById(R.id.tv_profile_name)
        tvProfileRole = findViewById(R.id.tv_profile_role)

        // ── Bottom Navigation ────────────────────────────────────────────────
        val navDashboard: LinearLayout = findViewById(R.id.nav_dashboard)
        val navStudents: LinearLayout  = findViewById(R.id.nav_students)
        val navTeachers: LinearLayout  = findViewById(R.id.nav_teachers)
        val navAlerts: LinearLayout    = findViewById(R.id.nav_alerts)

        navDashboard.setOnClickListener {
            val intent = Intent(this, AdminDashboardActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
            startActivity(intent)
            overridePendingTransition(0, 0)
        }
        navStudents.setOnClickListener {
            val intent = Intent(this, AdminStudentsActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
            startActivity(intent)
            overridePendingTransition(0, 0)
        }
        navTeachers.setOnClickListener {
            val intent = Intent(this, AdminTeachersActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
            startActivity(intent)
            overridePendingTransition(0, 0)
        }
        navAlerts.setOnClickListener {
            val intent = Intent(this, AdminAlertsActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
            startActivity(intent)
            overridePendingTransition(0, 0)
        }

        // ── Account Section ──────────────────────────────────────────────────
        findViewById<LinearLayout>(R.id.btn_edit_profile).setOnClickListener {
            startActivity(Intent(this, AdminEditProfileActivity::class.java))
        }
        findViewById<LinearLayout>(R.id.btn_change_password).setOnClickListener {
            startActivity(Intent(this, AdminChangePasswordActivity::class.java))
        }

        // ── School / Management Section ───────────────────────────────────────
        findViewById<LinearLayout>(R.id.btn_manage_teachers).setOnClickListener {
            val intent = Intent(this, AdminTeachersActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
            startActivity(intent)
            overridePendingTransition(0, 0)
        }
        findViewById<LinearLayout>(R.id.btn_manage_students).setOnClickListener {
            val intent = Intent(this, AdminStudentsActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
            startActivity(intent)
            overridePendingTransition(0, 0)
        }



        // ── Info Section ─────────────────────────────────────────────────────
        findViewById<LinearLayout>(R.id.btn_privacy_policy).setOnClickListener {
            startActivity(Intent(this, AdminPrivacyPolicyActivity::class.java))
        }
        findViewById<LinearLayout>(R.id.btn_about_app).setOnClickListener {
            startActivity(Intent(this, AdminAboutAppActivity::class.java))
        }

        // ── Account Actions ──────────────────────────────────────────────────
        findViewById<LinearLayout>(R.id.btn_action_logout).setOnClickListener {
            showLogoutConfirmationDialog()
        }

    }

    /**
     * Called every time this screen becomes visible — including when returning
     * from AdminEditProfileActivity after a save.  Reading from the repository
     * here ensures the profile card always shows the latest data.
     */
    override fun onResume() {
        super.onResume()
        // Refresh profile data from backend
        AdminProfileRepository.fetchProfile(this, AdminProfileRepository.loggedInEmail) { success ->
            if (success) {
                updateUI()
            }
        }
    }

    private fun updateUI() {
        tvProfileName.text = AdminProfileRepository.name
        tvProfileRole.text = AdminProfileRepository.role
        val ivAvatar = findViewById<android.widget.ImageView>(R.id.iv_profile_avatar)
        
        // Dynamic Avatar loading
        if (AdminProfileRepository.gender == "Female") {
            ivAvatar.setImageResource(R.drawable.avatar_female)
        } else {
            ivAvatar.setImageResource(R.drawable.avatar_male)
        }
    }

    // ── Dialogs ──────────────────────────────────────────────────────────────



    private fun showLogoutConfirmationDialog() {
        LogoutHelper.showLogoutConfirmation(this)
    }
}
