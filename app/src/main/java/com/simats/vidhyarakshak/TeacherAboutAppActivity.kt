package com.simats.vidhyarakshak

import android.os.Bundle
import android.widget.ImageView
import androidx.activity.ComponentActivity

class TeacherAboutAppActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_teacher_about_app)

        findViewById<ImageView>(R.id.iv_back).setOnClickListener {
            finish()
        }
    }
}
