package com.simats.vidhyarakshak

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.animation.AlphaAnimation
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.cardview.widget.CardView

class PremiumSubscriptionActivity : ComponentActivity() {

    private var userRole: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_premium_subscription)

        userRole = intent.getStringExtra("USER_ROLE")

        // Animations
        val fadeIn = AlphaAnimation(0.0f, 1.0f)
        fadeIn.duration = 800
        findViewById<View>(android.R.id.content).startAnimation(fadeIn)

        setupRoleBasedContent()

        findViewById<Button>(R.id.btn_subscribe).setOnClickListener {
            // Save premium status
            PremiumSession.setPremium(this, true)
            Toast.makeText(this, "Premium Subscribed Successfully!", Toast.LENGTH_SHORT).show()
            navigateToDashboard()
        }

        findViewById<TextView>(R.id.tv_skip).setOnClickListener {
            navigateToDashboard()
        }
    }

    private fun setupRoleBasedContent() {
        val tvFeature1Title = findViewById<TextView>(R.id.tv_feature_1_title)
        val tvFeature1Desc = findViewById<TextView>(R.id.tv_feature_1_desc)
        val tvFeature2Title = findViewById<TextView>(R.id.tv_feature_2_title)
        val tvFeature2Desc = findViewById<TextView>(R.id.tv_feature_2_desc)
        
        val ivFeature1Icon = findViewById<ImageView>(R.id.iv_feature_1_icon)
        val ivFeature2Icon = findViewById<ImageView>(R.id.iv_feature_2_icon)

        when (userRole) {
            "Admin" -> {
                tvFeature1Title.text = "School-wide Reports"
                tvFeature1Desc.text = "Get detailed analytics of all classes"
                tvFeature2Title.text = "Advanced Dashboards"
                tvFeature2Desc.text = "Custom insights for school management"
                ivFeature1Icon.setImageResource(R.drawable.ic_nav_students)
                ivFeature2Icon.setImageResource(R.drawable.ic_nav_dashboard)
            }
            "Teacher" -> {
                tvFeature1Title.text = "Advanced Attendance"
                tvFeature1Desc.text = "Deep dive into student attendance patterns"
                tvFeature2Title.text = "Marks Insights"
                tvFeature2Desc.text = "Performance trends for your assigned class"
                ivFeature1Icon.setImageResource(R.drawable.ic_calendar_check)
                ivFeature2Icon.setImageResource(R.drawable.ic_trending_up)
            }
            "Parent", "Student" -> {
                tvFeature1Title.text = "Performance Trends"
                tvFeature1Desc.text = "Visualize progress over the academic year"
                tvFeature2Title.text = "Priority Notifications"
                tvFeature2Desc.text = "Instant alerts for important updates"
                ivFeature1Icon.setImageResource(R.drawable.ic_trending_up)
                ivFeature2Icon.setImageResource(R.drawable.ic_nav_alerts)
            }
        }
    }

    private fun navigateToDashboard() {
        val intent = when (userRole) {
            "Admin" -> Intent(this, AdminDashboardActivity::class.java)
            "Teacher" -> Intent(this, TeacherDashboardActivity::class.java)
            "Parent", "Student" -> Intent(this, ParentDashboardActivity::class.java)
            else -> Intent(this, RoleSelectionActivity::class.java) // Fallback
        }
        startActivity(intent)
        finish()
    }
}
