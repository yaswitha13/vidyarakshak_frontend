package com.simats.vidhyarakshak

import android.os.Bundle
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.ComponentActivity

class TeacherEditProfileActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_teacher_edit_profile)

        val etName   = findViewById<EditText>(R.id.et_name)
        val etEmail  = findViewById<EditText>(R.id.et_email)
        val etPhone  = findViewById<EditText>(R.id.et_phone)
        val etTeacherId = findViewById<EditText>(R.id.et_teacher_id)
        val etSchool = findViewById<EditText>(R.id.et_school)
        val etClass  = findViewById<EditText>(R.id.et_assigned_class)

        val spinnerGender = findViewById<android.widget.Spinner>(R.id.spinner_gender)

        // Gender Spinner
        val genders = arrayOf("Male", "Female")
        val adapter = android.widget.ArrayAdapter(this, android.R.layout.simple_spinner_item, genders)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerGender.adapter = adapter
        spinnerGender.setSelection(if (TeacherSession.gender == "Female") 1 else 0)

        // Pre-fill from session
        etName.setText(TeacherSession.teacherName)
        etEmail.setText(TeacherSession.teacherEmail)
        etPhone.setText(TeacherSession.teacherPhone)
        etTeacherId.setText(TeacherSession.teacherId)
        etSchool.setText(TeacherSession.teacherSchool)
        etClass.setText(TeacherSession.assignedClass)

        val oldEmail = TeacherSession.teacherEmail

        // Back button
        findViewById<ImageView>(R.id.iv_back).setOnClickListener {
            finish()
        }

        // Save Button
        findViewById<LinearLayout>(R.id.btn_save).setOnClickListener {
            val nameText = etName.text.toString().trim()
            if (!nameText.matches(Regex("^[a-zA-Z\\s]{3,}$"))) {
                Toast.makeText(this, "Username (Name) must contain only letters, spaces, and be at least 3 characters long", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            val phoneText = etPhone.text.toString().trim()
            if (!phoneText.matches(Regex("^[6-9]\\d{9}$"))) {
                Toast.makeText(this, "The phone number should consist of 10 digits and start from 6 to 9.", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }
            
            TeacherSession.teacherName = nameText
            TeacherSession.teacherPhone = phoneText
            TeacherSession.gender = genders[spinnerGender.selectedItemPosition]

            TeacherSession.updateProfile(this, oldEmail) { success, message ->
                if (success) {
                    Toast.makeText(this, "Profile updated successfully", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this, "Failed: $message", Toast.LENGTH_LONG).show()
                }
            }
        }

        // Cancel
        findViewById<LinearLayout>(R.id.btn_cancel).setOnClickListener {
            finish()
        }
    }
}
