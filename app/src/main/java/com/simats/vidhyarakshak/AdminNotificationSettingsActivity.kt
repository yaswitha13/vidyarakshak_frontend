package com.simats.vidhyarakshak

import android.content.Context
import android.os.Bundle
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Switch
import android.widget.Toast
import androidx.activity.ComponentActivity

class AdminNotificationSettingsActivity : ComponentActivity() {

    private lateinit var switchPush: Switch
    private lateinit var switchEmail: Switch

    companion object {
        private const val PREFS_NAME = "admin_notification_prefs"
        private const val KEY_PUSH = "push_notifications"
        private const val KEY_EMAIL = "email_alerts"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_notification_settings)

        switchPush = findViewById(R.id.switch_push)
        switchEmail = findViewById(R.id.switch_email)

        // Restore saved preferences
        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        switchPush.isChecked = prefs.getBoolean(KEY_PUSH, true)
        switchEmail.isChecked = prefs.getBoolean(KEY_EMAIL, true)

        findViewById<ImageView>(R.id.iv_back).setOnClickListener {
            finish()
        }

        findViewById<LinearLayout>(R.id.btn_save_prefs).setOnClickListener {
            // Persist switch states to SharedPreferences
            prefs.edit()
                .putBoolean(KEY_PUSH, switchPush.isChecked)
                .putBoolean(KEY_EMAIL, switchEmail.isChecked)
                .apply()

            Toast.makeText(this, "Preferences Saved", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}
