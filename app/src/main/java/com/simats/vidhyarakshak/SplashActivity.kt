package com.simats.vidhyarakshak

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity

class SplashActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Full screen is now handled via the manifest theme: @style/Theme.VidhyaRakshak.FullScreen
        setContentView(R.layout.activity_splash)

        // Delay for 3 seconds before navigating unconditionally to RoleSelectionActivity
        Handler(Looper.getMainLooper()).postDelayed({
            val intent = Intent(this@SplashActivity, RoleSelectionActivity::class.java)
            startActivity(intent)
            finish()
        }, 3000)
    }
}

