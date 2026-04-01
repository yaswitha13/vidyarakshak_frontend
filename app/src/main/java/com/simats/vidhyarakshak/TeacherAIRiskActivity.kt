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
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.button.MaterialButton

class TeacherAIRiskActivity : AppCompatActivity() {

    private lateinit var tvOverviewTotal: TextView
    private lateinit var tvOverviewHigh: TextView
    private lateinit var tvOverviewMedium: TextView
    private lateinit var tvOverviewLow: TextView

    private lateinit var tvHighSubtitle: TextView
    private lateinit var tvMediumSubtitle: TextView
    private lateinit var tvLowSubtitle: TextView

    private lateinit var llHighRisk: LinearLayout
    private lateinit var llMediumRisk: LinearLayout
    private lateinit var llLowRisk: LinearLayout


    private lateinit var tvRiskSubtitle: TextView

    private var currentFilter: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_teacher_ai_risk)

        tvOverviewTotal  = findViewById(R.id.tv_overview_total)
        tvOverviewHigh   = findViewById(R.id.tv_overview_high)
        tvOverviewMedium = findViewById(R.id.tv_overview_medium)
        tvOverviewLow    = findViewById(R.id.tv_overview_low)

        tvHighSubtitle   = findViewById(R.id.tv_high_risk_subtitle)
        tvMediumSubtitle = findViewById(R.id.tv_medium_risk_subtitle)
        tvLowSubtitle    = findViewById(R.id.tv_low_risk_subtitle)

        llHighRisk   = findViewById(R.id.ll_high_risk_students)
        llMediumRisk = findViewById(R.id.ll_medium_risk_students)
        llLowRisk    = findViewById(R.id.ll_low_risk_students)


        tvRiskSubtitle = findViewById(R.id.tv_risk_subtitle)

        // Initial filter from intent
        currentFilter = intent.getStringExtra("FILTER_RISK")

        // Interactivity for Summary Stats
        findViewById<android.view.View>(R.id.ll_overview_total_container).setOnClickListener {
            currentFilter = null
            refreshRiskData()
        }
        findViewById<android.view.View>(R.id.ll_overview_high_container).setOnClickListener {
            currentFilter = "HIGH"
            refreshRiskData()
        }
        findViewById<android.view.View>(R.id.ll_overview_medium_container).setOnClickListener {
            currentFilter = "MEDIUM"
            refreshRiskData()
        }
        findViewById<android.view.View>(R.id.ll_overview_low_container).setOnClickListener {
            currentFilter = "LOW"
            refreshRiskData()
        }

        // Logout
        findViewById<ImageView>(R.id.iv_logout).setOnClickListener {
            LogoutHelper.showLogoutConfirmation(this)
        }

        // View All Students Button
        findViewById<MaterialButton>(R.id.btn_view_all).setOnClickListener {
            val intent = Intent(this, TeacherAllStudentsActivity::class.java)
            startActivity(intent)
        }

        // Bottom Navigation
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_navigation)
        bottomNav.selectedItemId = R.id.nav_ai_risk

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
                    // Reset filter if clicked again
                    currentFilter = null
                    refreshRiskData()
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
        refreshRiskData()
    }

    @Suppress("DEPRECATION")
    private fun refreshRiskData() {
        val filter = currentFilter

        // Use session-filtered students (only the teacher's assigned class)
        val students = TeacherSession.classStudents()
        val highRisk   = students.filter { it.riskLevel == RiskLevel.HIGH }
        val mediumRisk = students.filter { it.riskLevel == RiskLevel.MEDIUM }
        val lowRisk    = students.filter { it.riskLevel == RiskLevel.LOW }

        // Update subtitle with class name + risk filter if any
        val cls = TeacherSession.assignedClass
        val riskSubtitleText = when(filter) {
            "HIGH" -> " — Danger (High Risk)"
            "MEDIUM" -> " — Moderate (Medium Risk)"
            "LOW" -> " — Safe (Low Risk)"
            else -> " — Dropout Risk Analysis"
        }
        tvRiskSubtitle.text = "Class $cls$riskSubtitleText"

        // Handle filtering UI
        findViewById<android.view.View>(R.id.cv_high_risk).visibility = if (filter == null || filter == "HIGH") android.view.View.VISIBLE else android.view.View.GONE
        findViewById<android.view.View>(R.id.cv_medium_risk).visibility = if (filter == null || filter == "MEDIUM") android.view.View.VISIBLE else android.view.View.GONE
        findViewById<android.view.View>(R.id.cv_low_risk).visibility = if (filter == null || filter == "LOW") android.view.View.VISIBLE else android.view.View.GONE

        // ── Update overview counts ───────────────────────────────────────
        tvOverviewTotal.text  = students.size.toString()
        tvOverviewHigh.text   = highRisk.size.toString()
        tvOverviewMedium.text = mediumRisk.size.toString()
        tvOverviewLow.text    = lowRisk.size.toString()

        // ── Update section subtitles ─────────────────────────────────────
        tvHighSubtitle.text   = "${highRisk.size} student${if (highRisk.size != 1) "s" else ""}"
        tvMediumSubtitle.text = "${mediumRisk.size} student${if (mediumRisk.size != 1) "s" else ""}"
        tvLowSubtitle.text    = "${lowRisk.size} student${if (lowRisk.size != 1) "s" else ""}"

        // ── Build student cards ──────────────────────────────────────────
        llHighRisk.removeAllViews()
        llMediumRisk.removeAllViews()
        llLowRisk.removeAllViews()

        for (r in highRisk)   if (filter == null || filter == "HIGH") llHighRisk.addView(createRiskStudentCard(r))
        for (r in mediumRisk) if (filter == null || filter == "MEDIUM") llMediumRisk.addView(createRiskStudentCard(r))
        for (r in lowRisk)    if (filter == null || filter == "LOW") llLowRisk.addView(createRiskStudentCard(r))

        // Add "no students" message if a section is empty
        if (highRisk.isEmpty())   llHighRisk.addView(createEmptyMessage())
        if (mediumRisk.isEmpty()) llMediumRisk.addView(createEmptyMessage())
        if (lowRisk.isEmpty())    llLowRisk.addView(createEmptyMessage())


    }

    @Suppress("DEPRECATION")
    private fun createRiskStudentCard(r: StudentRecord): CardView {
        val dp = { value: Int -> (value * resources.displayMetrics.density).toInt() }

        val card = CardView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).also { it.topMargin = dp(16) }
            radius = dp(12).toFloat()
            cardElevation = 2f
            setCardBackgroundColor(Color.WHITE)
            isClickable = true
            isFocusable = true
        }

        val container = LinearLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(16), dp(16), dp(16), dp(16))
        }

        // Left Column: Name and Roll Number
        val infoCol = LinearLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            orientation = LinearLayout.VERTICAL
        }

        infoCol.addView(TextView(this).apply {
            text = r.name
            setTextColor(Color.parseColor("#1E293B"))
            textSize = 17f
            setTypeface(null, Typeface.BOLD)
        })

        infoCol.addView(TextView(this).apply {
            text = "Roll No: ${r.rollNo}"
            setTextColor(Color.parseColor("#64748B"))
            textSize = 14f
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).also { it.topMargin = dp(2) }
        })

        container.addView(infoCol)

        // Right Column: Attendance % and Risk Pill
        val rightCol = LinearLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.END
        }

        rightCol.addView(TextView(this).apply {
            text = String.format("%.1f%% Attendance", r.attendance)
            setTextColor(if (r.attendance < 75.0) Color.parseColor("#EF4444") else Color.parseColor("#1E293B"))
            textSize = 14f
            setTypeface(null, Typeface.BOLD)
        })

        container.addView(rightCol)
        card.addView(container)

        // Click → Open Detailed Student Info Screen
        card.setOnClickListener {
            val intent = Intent(this, TeacherStudentInfoActivity::class.java)
            intent.putExtra("STUDENT_ID", r.id)
            startActivity(intent)
        }

        return card
    }

    private fun createDetailItem(label: String, value: String, weight: Float, valueColor: String = "#1E293B"): LinearLayout {
        val dp = { value: Int -> (value * resources.displayMetrics.density).toInt() }
        val layout = LinearLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, weight)
            orientation = LinearLayout.VERTICAL
        }
        layout.addView(TextView(this).apply {
            text = label
            setTextColor(Color.parseColor("#64748B"))
            textSize = 11f
        })
        layout.addView(TextView(this).apply {
            text = value
            setTextColor(Color.parseColor(valueColor))
            textSize = 13f
            setTypeface(null, Typeface.BOLD)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).also { it.topMargin = dp(2) }
        })
        return layout
    }

    private fun createEmptyMessage(): TextView {
        val dp = { value: Int -> (value * resources.displayMetrics.density).toInt() }
        return TextView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).also {
                it.topMargin = dp(24)
                it.bottomMargin = dp(8)
                it.gravity = Gravity.CENTER_HORIZONTAL
            }
            text = "No students in this category"
            setTextColor(Color.parseColor("#94A3B8"))
            textSize = 13f
        }
    }
}
