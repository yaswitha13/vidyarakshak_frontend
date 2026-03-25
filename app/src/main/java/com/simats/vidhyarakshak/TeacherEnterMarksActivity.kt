package com.simats.vidhyarakshak

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.button.MaterialButton

class TeacherEnterMarksActivity : AppCompatActivity() {

    private lateinit var rvStudents: RecyclerView
    private lateinit var tvClassSubtitle: TextView
    private lateinit var adapter: EnterMarksAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_teacher_enter_marks)

        tvClassSubtitle = findViewById(R.id.tv_class_subtitle)
        rvStudents = findViewById(R.id.rv_students_marks)
        val etSubject = findViewById<android.widget.EditText>(R.id.et_subject)

        // Show class name and student count in subtitle
        val cls = TeacherSession.assignedClass
        val students = TeacherSession.classStudents()
        tvClassSubtitle.text = if (cls.isNotBlank()) "Class $cls (${students.size} Students)" else "All Students (${students.size})"

        // Set up RecyclerView with teacher's class students
        rvStudents.layoutManager = LinearLayoutManager(this)
        adapter = EnterMarksAdapter(students)
        rvStudents.adapter = adapter

        // Logout

        // Save Button
        findViewById<MaterialButton>(R.id.btn_save_marks).setOnClickListener {
            val subject = etSubject.text.toString().trim()
            if (subject.isEmpty()) {
                Toast.makeText(this, "Please enter a subject", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val enteredMarks = adapter.getEnteredMarks()
            for ((rollNo, score) in enteredMarks) {
                StudentRepository.updateMarks(rollNo, subject, score)
            }

            Toast.makeText(this, "Marks saved successfully for $subject!", Toast.LENGTH_SHORT).show()
        }

        // Bottom Navigation
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_navigation)
        bottomNav.selectedItemId = R.id.nav_home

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
        // Refresh the student list in case new students were added
        val cls = TeacherSession.assignedClass
        val students = TeacherSession.classStudents()
        tvClassSubtitle.text = if (cls.isNotBlank()) "Class $cls (${students.size} Students)" else "All Students (${students.size})"
        adapter = EnterMarksAdapter(students)
        rvStudents.adapter = adapter
    }
}
