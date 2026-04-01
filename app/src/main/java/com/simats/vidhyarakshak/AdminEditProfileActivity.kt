package com.simats.vidhyarakshak

import android.os.Bundle
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.ComponentActivity

class AdminEditProfileActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_edit_profile)

        val etName   = findViewById<EditText>(R.id.et_name)
        val etEmail  = findViewById<EditText>(R.id.et_email)   // read-only
        val etPhone  = findViewById<EditText>(R.id.et_phone)
        val etSchool = findViewById<EditText>(R.id.et_school)
        val etState  = findViewById<EditText>(R.id.et_state)
        val etRole   = findViewById<EditText>(R.id.et_role)

        // ── Pre-fill from the shared repository ───────────────────────────────
        etName.setText(AdminProfileRepository.name)

        // Email is always the login email — shown read-only, never editable
        etEmail.setText(AdminProfileRepository.loggedInEmail)
        etEmail.isEnabled  = false
        etEmail.isFocusable = false

        etPhone.setText(AdminProfileRepository.phone)
        etSchool.setText(AdminProfileRepository.school)
        etState.setText(AdminProfileRepository.state)
        etRole.setText(AdminProfileRepository.role)
        val spinnerGender = findViewById<android.widget.Spinner>(R.id.spinner_gender)

        // Gender Spinner
        val genders = arrayOf("Male", "Female")
        val adapter = android.widget.ArrayAdapter(this, android.R.layout.simple_spinner_item, genders)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerGender.adapter = adapter
        spinnerGender.setSelection(if (AdminProfileRepository.gender == "Female") 1 else 0)

        // ── Back button ───────────────────────────────────────────────────────
        findViewById<ImageView>(R.id.iv_back).setOnClickListener {
            finish()
        }

        // ── Real-time validation ──────────────────────────────────────────────
        ValidationUtils.attachRealTimeValidation(etName, "name") { /* Optional UI update logic */ }
        ValidationUtils.attachRealTimeValidation(etPhone, "phone") { /* Optional UI update logic */ }
        
        // ── Save Changes: persist editable fields, ignore email ───────────────
        findViewById<LinearLayout>(R.id.btn_save).setOnClickListener {
            val nameText = etName.text.toString().trim()
            val phoneText = etPhone.text.toString().trim()

            if (nameText.isEmpty() || phoneText.isEmpty() || etSchool.text.isEmpty() || etState.text.isEmpty()) {
                Toast.makeText(this, "All fields are required", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (!ValidationUtils.isValidName(nameText)) {
                Toast.makeText(this, "Please enter a valid name", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            if (!ValidationUtils.isValidPhoneNumber(phoneText)) {
                Toast.makeText(this, "Please enter a valid 10-digit phone number", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            AdminProfileRepository.name   = nameText
            AdminProfileRepository.phone  = phoneText
            AdminProfileRepository.school = etSchool.text.toString().trim()
            AdminProfileRepository.state  = etState.text.toString().trim()
            AdminProfileRepository.gender = genders[spinnerGender.selectedItemPosition]

            AdminProfileRepository.updateProfile(this) { success, message ->
                if (success) {
                    Toast.makeText(this, "Profile updated successfully", Toast.LENGTH_SHORT).show()
                    finish()   // returns to AdminProfileActivity which refreshes in onResume
                } else {
                    Toast.makeText(this, "Failed: $message", Toast.LENGTH_LONG).show()
                }
            }
        }

        // ── Cancel ────────────────────────────────────────────────────────────
        findViewById<LinearLayout>(R.id.btn_cancel).setOnClickListener {
            finish()
        }
    }
}
