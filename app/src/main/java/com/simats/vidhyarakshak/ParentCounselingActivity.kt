package com.simats.vidhyarakshak

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.toolbox.JsonArrayRequest
import com.android.volley.toolbox.Volley
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.button.MaterialButton
import org.json.JSONObject

class ParentCounselingActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_parent_counseling)

        findViewById<ImageView>(R.id.iv_back).setOnClickListener {
            finish()
        }

        findViewById<ImageView>(R.id.iv_logout).setOnClickListener {
            LogoutHelper.showLogoutConfirmation(this)
        }

        setupBottomNavigation()
        fetchCounselingHistory()
    }

    private fun setupBottomNavigation() {
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_navigation)
        bottomNav.selectedItemId = R.id.nav_counseling

        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    startActivity(Intent(this, ParentDashboardActivity::class.java))
                    overridePendingTransition(0, 0)
                    finish()
                    true
                }
                R.id.nav_alerts -> {
                    startActivity(Intent(this, ParentAlertsActivity::class.java))
                    overridePendingTransition(0, 0)
                    finish()
                    true
                }
                R.id.nav_counseling -> true
                R.id.nav_profile -> {
                    startActivity(Intent(this, ParentProfileActivity::class.java))
                    overridePendingTransition(0, 0)
                    finish()
                    true
                }
                else -> false
            }
        }
    }

    private fun fetchCounselingHistory() {
        val container = findViewById<LinearLayout>(R.id.ll_counseling_records_container)
        container.removeAllViews()

        val schoolCode = ParentSession.currentSchoolCode
        val rollNo = ParentSession.currentRollNo

        if (schoolCode.isBlank() || rollNo.isBlank()) {
            container.addView(createEmptyStateTextView("Student information not found."))
            return
        }

        val url = "${ApiConfig.BASE_URL}/get-counseling?roll_no=$rollNo&school_code=$schoolCode"
        val requestQueue = Volley.newRequestQueue(this)

        val request = JsonArrayRequest(
            Request.Method.GET, url, null,
            { response ->
                
                var latestFollowup = ""
                
                if (response.length() > 0) {
                    for (i in 0 until response.length()) {
                        val record = response.getJSONObject(i)
                        
                        // Check for latest follow up
                        val followup = record.optString("followup_date", "")
                        if (latestFollowup.isEmpty() && followup.isNotEmpty() && followup != "null") {
                            latestFollowup = followup
                        }
                        
                        container.addView(createHistoryCard(record))
                    }
                } else {
                    container.addView(createEmptyStateTextView("No counseling records found."))
                }
                
                // Show banner if follow up exists
                val cvBanner = findViewById<androidx.cardview.widget.CardView>(R.id.cv_counseling_date_banner)
                val tvBannerDate = findViewById<TextView>(R.id.tv_counseling_next_date_banner)
                
                if (latestFollowup.isNotEmpty()) {
                    cvBanner.visibility = View.VISIBLE
                    tvBannerDate.text = latestFollowup
                } else {
                    cvBanner.visibility = View.GONE
                }
            },
            { _ ->
                container.addView(createEmptyStateTextView("Failed to load records. Check connection."))
            }
        )
        requestQueue.add(request)
    }

    private fun createEmptyStateTextView(message: String): TextView {
        return TextView(this).apply {
            text = message
            setTextColor(android.graphics.Color.parseColor("#94A3B8"))
            textSize = 14f
            gravity = android.view.Gravity.CENTER
            setPadding(0, (24 * resources.displayMetrics.density).toInt(), 0, (24 * resources.displayMetrics.density).toInt())
        }
    }

    private fun createHistoryCard(r: JSONObject): View {
        val cardView = layoutInflater.inflate(R.layout.item_counseling_history, null)
        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        params.setMargins(0, 0, 0, (12 * resources.displayMetrics.density).toInt())
        cardView.layoutParams = params

        val sessionDate = r.optString("session_date", "Unknown Date")
        val counselorName = r.optString("counselor_name", "Unknown Counselor")
        val counselingType = r.optString("counseling_type", "General")
        val notes = r.optString("notes", "")
        val actionPlan = r.optString("action_plan", "No action specified")
        val progressStatus = r.optString("progress_status", "Stable")
        val followUp = r.optString("followup_date", "None")

        val color = when (progressStatus.lowercase()) {
            "critical", "declining" -> "#EF4444" // Red
            "stable" -> "#F59E0B" // Orange
            else -> "#22C55E" // Green
        }

        cardView.findViewById<TextView>(R.id.tv_history_date).text = sessionDate
        cardView.findViewById<TextView>(R.id.tv_history_counselor).text = "By: $counselorName"
        
        val tvType = cardView.findViewById<TextView>(R.id.tv_history_type)
        tvType.text = counselingType
        tvType.setTextColor(android.graphics.Color.parseColor(color))
        
        cardView.findViewById<TextView>(R.id.tv_history_notes).text = notes
        cardView.findViewById<TextView>(R.id.tv_history_action).text = "Action: $actionPlan"

        cardView.setOnClickListener {
            showHistoryDetailsDialog(
                sessionDate, counselorName, counselingType, notes, actionPlan, followUp, progressStatus
            )
        }
        return cardView
    }

    private fun showHistoryDetailsDialog(
        date: String, counselor: String, type: String, notes: String,
        actionPlan: String, followUp: String, status: String
    ) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_counselling_details, null)
        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .create()

        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        dialogView.findViewById<TextView>(R.id.tv_dialog_date).text = "🗓️ $date"
        dialogView.findViewById<TextView>(R.id.tv_dialog_counselor).text = "By: $counselor"
        // Hide student info since parent already knows their child
        dialogView.findViewById<TextView>(R.id.tv_dialog_student_info).visibility = View.GONE
        dialogView.findViewById<TextView>(R.id.tv_dialog_type).text = type
        dialogView.findViewById<TextView>(R.id.tv_dialog_notes).text = notes
        dialogView.findViewById<TextView>(R.id.tv_dialog_action_plan).text = actionPlan
        dialogView.findViewById<TextView>(R.id.tv_dialog_followup).text = followUp
        dialogView.findViewById<TextView>(R.id.tv_dialog_status).text = status

        val color = when (status.lowercase()) {
            "critical", "declining" -> "#EF4444"
            "stable" -> "#F59E0B"
            else -> "#22C55E"
        }
        dialogView.findViewById<TextView>(R.id.tv_dialog_status).setTextColor(android.graphics.Color.parseColor(color))
        dialogView.findViewById<TextView>(R.id.tv_dialog_type).setTextColor(android.graphics.Color.parseColor(color))

        dialogView.findViewById<ImageView>(R.id.iv_close_dialog).setOnClickListener { dialog.dismiss() }
        dialogView.findViewById<MaterialButton>(R.id.btn_dialog_close).setOnClickListener { dialog.dismiss() }

        dialog.show()
    }
}
