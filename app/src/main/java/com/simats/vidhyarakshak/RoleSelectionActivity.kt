package com.simats.vidhyarakshak

import android.content.Intent
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.ComponentActivity

class RoleSelectionActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_role_selection)

        val cardAdmin: LinearLayout = findViewById(R.id.card_admin)
        val cardTeacher: LinearLayout = findViewById(R.id.card_teacher)
        val cardParent: LinearLayout = findViewById(R.id.card_parent)
        val llBack: LinearLayout = findViewById(R.id.ll_back)

        llBack.setOnClickListener {
            // Navigate back to Splash if that's the intended behavior, or just finish
            finish()
        }

        cardAdmin.setOnClickListener {
            // Navigate to Admin Login
            val intent = Intent(this, AdminLoginActivity::class.java)
            startActivity(intent)
        }

        cardTeacher.setOnClickListener {
            val intent = Intent(this, TeacherLoginActivity::class.java)
            startActivity(intent)
        }

        cardParent.setOnClickListener {
            val intent = Intent(this, ParentLoginActivity::class.java)
            startActivity(intent)
        }
    }
}
