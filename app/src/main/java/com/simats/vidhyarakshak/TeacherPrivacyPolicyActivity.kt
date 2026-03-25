package com.simats.vidhyarakshak

import android.os.Bundle
import android.widget.ImageView
import androidx.activity.ComponentActivity

class TeacherPrivacyPolicyActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_teacher_privacy_policy)

        findViewById<ImageView>(R.id.iv_back).setOnClickListener {
            finish()
        }
    }
}
