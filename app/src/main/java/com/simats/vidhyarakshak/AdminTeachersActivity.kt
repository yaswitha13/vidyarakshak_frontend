package com.simats.vidhyarakshak

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.Window
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import com.android.volley.Request
import com.android.volley.toolbox.JsonArrayRequest
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
import org.json.JSONObject
import org.json.JSONArray

class AdminTeachersActivity : ComponentActivity() {

    private lateinit var llPendingContainer: LinearLayout
    private lateinit var llApprovedContainer: LinearLayout
    private lateinit var llRejectedContainer: LinearLayout

    private lateinit var llPendingWrapper: LinearLayout
    private lateinit var llApprovedWrapper: LinearLayout
    private lateinit var llRejectedWrapper: LinearLayout

    private lateinit var tvPendingCount: TextView
    private lateinit var tvApprovedTitle: TextView
    private lateinit var tvRejectedTitle: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_teachers)

        val logoutIcon: ImageView = findViewById(R.id.iv_logout)
        val navDashboard: LinearLayout = findViewById(R.id.nav_dashboard)
        val navStudents: LinearLayout  = findViewById(R.id.nav_students)
        val btnAddTeacher: LinearLayout = findViewById(R.id.btn_add_teacher)

        btnAddTeacher.setOnClickListener { showAddTeacherDialog() }
        logoutIcon.setOnClickListener    { showLogoutConfirmationDialog() }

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

        val navAlerts: LinearLayout = findViewById(R.id.nav_alerts)
        navAlerts.setOnClickListener {
            val intent = Intent(this, AdminAlertsActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
            startActivity(intent)
            overridePendingTransition(0, 0)
        }

        val navProfile: LinearLayout = findViewById(R.id.nav_profile)
        navProfile.setOnClickListener {
            val intent = Intent(this, AdminProfileActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
            startActivity(intent)
            overridePendingTransition(0, 0)
        }

        llPendingContainer  = findViewById(R.id.ll_pending_container)
        llApprovedContainer = findViewById(R.id.ll_approved_container)
        llRejectedContainer = findViewById(R.id.ll_rejected_container)

        llPendingWrapper  = findViewById(R.id.ll_pending_wrapper)
        llApprovedWrapper = findViewById(R.id.ll_approved_wrapper)
        llRejectedWrapper = findViewById(R.id.ll_rejected_wrapper)

        tvPendingCount  = findViewById(R.id.tv_pending_count)
        tvApprovedTitle = findViewById(R.id.tv_approved_title)
        tvRejectedTitle = findViewById(R.id.tv_rejected_title)

        updateUi()
    }

    // ── UI builder ────────────────────────────────────────────────────────────

    private fun updateUi() {
        llPendingContainer.removeAllViews()
        llApprovedContainer.removeAllViews()
        llRejectedContainer.removeAllViews()

        val schoolCode = AdminProfileRepository.schoolCode
        val url = "${ApiConfig.BASE_URL}/get-teachers?school_code=$schoolCode"
        val requestQueue = Volley.newRequestQueue(this)
        
        val request = JsonArrayRequest(Request.Method.GET, url, null,
            { response ->
                try {
                    val teachers = mutableListOf<JSONObject>()
                    for (i in 0 until response.length()) {
                        teachers.add(response.getJSONObject(i))
                    }

                    val pending  = teachers.filter { it.getString("status") == "PENDING" }
                    val approved = teachers.filter { it.getString("status") == "APPROVED" }
                    val rejected = teachers.filter { it.getString("status") == "REJECTED" }

                    // Pending (Hidden explicitly as per user requirement)
                    llPendingWrapper.visibility = View.GONE

                    // Approved
                    if (approved.isEmpty()) {
                        llApprovedWrapper.visibility = View.GONE
                    } else {
                        llApprovedWrapper.visibility = View.VISIBLE
                        tvApprovedTitle.text = "Approved Teachers (${approved.size})"
                        approved.forEach { t ->
                            val view = LayoutInflater.from(this).inflate(R.layout.item_teacher_status, llApprovedContainer, false)
                            view.findViewById<TextView>(R.id.tv_teacher_name).text = t.getString("name")
                            val cls = t.getString("class_assigned")
                            val subj = t.getString("subject")
                            view.findViewById<TextView>(R.id.tv_teacher_subject).text = if (cls.isNotBlank()) "Class $cls • $subj" else subj
                            view.findViewById<TextView>(R.id.tv_teacher_email).text = t.getString("email")
                            view.findViewById<TextView>(R.id.tv_teacher_phone).text = t.getString("phone")

                            val tvBadge = view.findViewById<TextView>(R.id.tv_badge)
                            tvBadge.text = "Active"
                            tvBadge.setBackgroundResource(R.drawable.bg_badge_approved)
                            tvBadge.setTextColor(Color.parseColor("#16A34A"))

                            val ivEdit = view.findViewById<ImageView>(R.id.iv_edit_teacher)
                            ivEdit.visibility = View.VISIBLE
                            ivEdit.setOnClickListener { showEditTeacherDialog(t) }

                            llApprovedContainer.addView(view)
                        }
                    }

                    // Rejected
                    if (rejected.isEmpty()) {
                        llRejectedWrapper.visibility = View.GONE
                    } else {
                        llRejectedWrapper.visibility = View.VISIBLE
                        tvRejectedTitle.text = "Rejected Teachers (${rejected.size})"
                        rejected.forEach { t ->
                            val view = LayoutInflater.from(this).inflate(R.layout.item_teacher_status, llRejectedContainer, false)
                            view.findViewById<TextView>(R.id.tv_teacher_name).text = t.getString("name")
                            val cls = t.getString("class_assigned")
                            val subj = t.getString("subject")
                            view.findViewById<TextView>(R.id.tv_teacher_subject).text = if (cls.isNotBlank()) "Class $cls • $subj" else subj
                            view.findViewById<TextView>(R.id.tv_teacher_email).text = t.getString("email")
                            view.findViewById<TextView>(R.id.tv_teacher_phone).text = t.getString("phone")

                            val tvBadge = view.findViewById<TextView>(R.id.tv_badge)
                            tvBadge.text = "Rejected"
                            tvBadge.setBackgroundResource(R.drawable.bg_badge_rejected)
                            tvBadge.setTextColor(Color.parseColor("#EF4444"))
                            llRejectedContainer.addView(view)
                        }
                    }

                } catch (e: Exception) { e.printStackTrace() }
            },
            { error -> 
                Toast.makeText(this, "Error fetching teachers: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        )
        requestQueue.add(request)
    }

    private fun updateTeacherStatus(id: Int, status: String, email: String? = null, password: String? = null) {
        val url = "${ApiConfig.BASE_URL}/update-teacher-status"
        val jsonBody = JSONObject().apply {
            put("id", id)
            put("status", status)
            if (email != null) put("email", email)
            if (password != null) put("password", password)
        }
        val requestQueue = Volley.newRequestQueue(this)
        val request = JsonObjectRequest(Request.Method.POST, url, jsonBody,
            { _ ->
                Toast.makeText(this, "Action successful", Toast.LENGTH_SHORT).show()
                updateUi()
            },
            { error ->
                Toast.makeText(this, "Update failed: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        )
        requestQueue.add(request)
    }
    // ── Add Teacher dialog ────────────────────────────────────────────────────

    private fun showEditTeacherDialog(teacherObj: JSONObject) {
        val dialog = Dialog(this)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(R.layout.dialog_edit_teacher)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.window?.setLayout(
            (resources.displayMetrics.widthPixels * 0.90).toInt(),
            android.view.ViewGroup.LayoutParams.WRAP_CONTENT
        )

        val etName    = dialog.findViewById<EditText>(R.id.et_teacher_name)
        val etSubject = dialog.findViewById<EditText>(R.id.et_teacher_subject)
        val etClass   = dialog.findViewById<EditText>(R.id.et_teacher_class)
        val etEmail   = dialog.findViewById<EditText>(R.id.et_teacher_email)
        val etPhone   = dialog.findViewById<EditText>(R.id.et_teacher_phone)

        val oldEmail = teacherObj.optString("email")
        etName.setText(teacherObj.optString("name"))
        etSubject.setText(teacherObj.optString("subject"))
        etClass.setText(teacherObj.optString("class_assigned"))
        etEmail.setText(oldEmail)
        etPhone.setText(teacherObj.optString("phone"))

        dialog.findViewById<ImageView>(R.id.iv_close_dialog).setOnClickListener {
            dialog.dismiss()
        }

        dialog.findViewById<LinearLayout>(R.id.btn_update_teacher).setOnClickListener {
            val name    = etName.text.toString().trim()
            val subject = etSubject.text.toString().trim()
            val cls     = etClass.text.toString().trim()
            val email   = etEmail.text.toString().trim()
            val phone   = etPhone.text.toString().trim()

            if (name.isNotEmpty() && subject.isNotEmpty() && cls.isNotEmpty() && email.isNotEmpty() && phone.isNotEmpty()) {
                val url = "${ApiConfig.BASE_URL}/update-teacher-profile"
                val jsonBody = JSONObject().apply {
                    put("old_email", oldEmail)
                    put("name", name)
                    put("subject", subject)
                    put("class_assigned", cls)
                    put("email", email)
                    put("phone", phone)
                }

                val requestQueue = Volley.newRequestQueue(this)
                val request = JsonObjectRequest(Request.Method.POST, url, jsonBody,
                    { _ ->
                        dialog.dismiss()
                        Toast.makeText(this, "Teacher updated successfully", Toast.LENGTH_SHORT).show()
                        updateUi()
                    },
                    { error ->
                        Toast.makeText(this, "Update failed: ${error.message}", Toast.LENGTH_SHORT).show()
                    }
                )
                requestQueue.add(request)
            } else {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            }
        }
        dialog.show()
    }

    private fun showAddTeacherDialog() {
        val dialog = Dialog(this)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(R.layout.dialog_add_teacher)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.window?.setLayout(
            (resources.displayMetrics.widthPixels * 0.90).toInt(),
            android.view.ViewGroup.LayoutParams.WRAP_CONTENT
        )

        val etName    = dialog.findViewById<EditText>(R.id.et_teacher_name)
        val etSubject = dialog.findViewById<EditText>(R.id.et_teacher_subject)
        val etClass   = dialog.findViewById<EditText>(R.id.et_teacher_class)
        val etEmail   = dialog.findViewById<EditText>(R.id.et_teacher_email)
        val etPhone   = dialog.findViewById<EditText>(R.id.et_teacher_phone)
        val etTeacherId = dialog.findViewById<EditText>(R.id.et_teacher_id)
        val etPassword = dialog.findViewById<EditText>(R.id.et_teacher_password)
        val etSchoolCode = dialog.findViewById<EditText>(R.id.et_teacher_school_code)
        
        etSchoolCode.setText(AdminProfileRepository.schoolCode)

        val ivTogglePassword = dialog.findViewById<ImageView>(R.id.iv_toggle_password)

        var isPasswordVisible = false
        ivTogglePassword.setOnClickListener {
            isPasswordVisible = !isPasswordVisible
            if (isPasswordVisible) {
                etPassword.inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                ivTogglePassword.setImageResource(R.drawable.ic_eye_open)
            } else {
                etPassword.inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
                ivTogglePassword.setImageResource(R.drawable.ic_eye_closed)
            }
            etPassword.setSelection(etPassword.text.length)
        }

        val tvErrorId = dialog.findViewById<TextView>(R.id.tv_error_teacher_id)
        val tvErrorName = dialog.findViewById<TextView>(R.id.tv_error_teacher_name)
        val tvErrorSubject = dialog.findViewById<TextView>(R.id.tv_error_teacher_subject)
        val tvErrorClass = dialog.findViewById<TextView>(R.id.tv_error_teacher_class)
        val tvErrorEmail = dialog.findViewById<TextView>(R.id.tv_error_teacher_email)
        val tvErrorPhone = dialog.findViewById<TextView>(R.id.tv_error_teacher_phone)

        // Real-time validation
        ValidationUtils.attachRealTimeValidation(etTeacherId, "teacher_id") { isValid ->
            tvErrorId.visibility = if (isValid) View.GONE else View.VISIBLE
        }
        ValidationUtils.attachRealTimeValidation(etName, "name") { isValid ->
            tvErrorName.visibility = if (isValid) View.GONE else View.VISIBLE
        }
        ValidationUtils.attachRealTimeValidation(etSubject, "subject") { isValid ->
            tvErrorSubject.visibility = if (isValid) View.GONE else View.VISIBLE
        }
        ValidationUtils.attachRealTimeValidation(etClass, "required") { isValid ->
            tvErrorClass.visibility = if (isValid) View.GONE else View.VISIBLE
        }
        ValidationUtils.attachRealTimeValidation(etEmail, "email") { isValid ->
            tvErrorEmail.visibility = if (isValid) View.GONE else View.VISIBLE
        }
        ValidationUtils.attachRealTimeValidation(etPhone, "phone") { isValid ->
            tvErrorPhone.visibility = if (isValid) View.GONE else View.VISIBLE
        }

        dialog.findViewById<ImageView>(R.id.iv_close_dialog).setOnClickListener {
            dialog.dismiss()
        }

        dialog.findViewById<LinearLayout>(R.id.btn_register_teacher).setOnClickListener {
            val name    = etName.text.toString().trim()
            val subject = etSubject.text.toString().trim()
            val cls     = etClass.text.toString().trim()
            val phone   = etPhone.text.toString().trim()
            val teacherId = etTeacherId.text.toString().trim()
            val email   = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()
            
            // Reset visibilities for button click check
            tvErrorId.visibility = if (ValidationUtils.isValidTeacherId(teacherId)) View.GONE else View.VISIBLE
            tvErrorName.visibility = if (ValidationUtils.isValidName(name)) View.GONE else View.VISIBLE
            tvErrorSubject.visibility = if (ValidationUtils.isValidSubject(subject)) View.GONE else View.VISIBLE
            tvErrorClass.visibility = if (cls.isNotEmpty()) View.GONE else View.VISIBLE
            tvErrorEmail.visibility = if (ValidationUtils.isValidEmail(email)) View.GONE else View.VISIBLE
            tvErrorPhone.visibility = if (ValidationUtils.isValidPhoneNumber(phone)) View.GONE else View.VISIBLE

            if (tvErrorId.visibility == View.VISIBLE || tvErrorName.visibility == View.VISIBLE || 
                tvErrorSubject.visibility == View.VISIBLE || tvErrorClass.visibility == View.VISIBLE ||
                tvErrorEmail.visibility == View.VISIBLE || tvErrorPhone.visibility == View.VISIBLE) {
                return@setOnClickListener
            }

            if (password.isEmpty()) {
                Toast.makeText(this, "Password is required", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val passwordPattern = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!_]).{8,}$"
            if (!password.matches(Regex(passwordPattern))) {
                Toast.makeText(this, "Password must be at least 8 characters long, include an uppercase letter, a lowercase letter, a number, and a special character.", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            val url = "${ApiConfig.BASE_URL}/add-teacher"
            val jsonBody = JSONObject().apply {
                put("teacher_id", teacherId)
                put("name", name)
                put("email", email)
                put("subject", subject)
                put("phone", phone)
                put("class_assigned", cls)
                put("password", password)
                put("school_code", AdminProfileRepository.schoolCode)
            }
            val requestQueue = Volley.newRequestQueue(this)
            val request = JsonObjectRequest(Request.Method.POST, url, jsonBody,
                { _ ->
                    updateUi()
                    dialog.dismiss()
                    Toast.makeText(this, "Teacher successfully created!", Toast.LENGTH_SHORT).show()
                },
                { error ->
                    val code = error.networkResponse?.statusCode ?: "Network Error"
                    val data = error.networkResponse?.data?.let { String(it) } ?: error.message
                    if (code == 400 && data != null && data.contains("already exist", ignoreCase = true)) {
                        Toast.makeText(this, "Email already exist", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(this, "Failed ($code): $data", Toast.LENGTH_LONG).show()
                    }
                }
            )
            requestQueue.add(request)
        }

        dialog.show()
    }


    // ── Dialogs ───────────────────────────────────────────────────────────────

    private fun showLogoutConfirmationDialog() {
        LogoutHelper.showLogoutConfirmation(this)
    }
}
