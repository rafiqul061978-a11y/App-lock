package com.example.applock

import android.app.AppOpsManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val pinInput = findViewById<EditText>(R.id.pinInput)
        val savePinBtn = findViewById<Button>(R.id.savePinBtn)
        val permissionBtn = findViewById<Button>(R.id.permissionBtn)
        val startServiceBtn = findViewById<Button>(R.id.startServiceBtn)

        val prefs = getSharedPreferences("applock_prefs", Context.MODE_PRIVATE)
        pinInput.setText(prefs.getString("pin", ""))

        savePinBtn.setOnClickListener {
            val pin = pinInput.text.toString().trim()
            if (pin.length < 4) {
                Toast.makeText(this, "অন্তত ৪ সংখ্যার PIN দিন", Toast.LENGTH_SHORT).show()
            } else {
                prefs.edit().putString("pin", pin).apply()
                Toast.makeText(this, "PIN সেভ হয়েছে", Toast.LENGTH_SHORT).show()
            }
        }

        permissionBtn.setOnClickListener {
            if (!hasUsageStatsPermission()) {
                startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
            } else {
                Toast.makeText(this, "Usage Access অনুমতি আগে থেকেই আছে", Toast.LENGTH_SHORT).show()
            }
        }

        startServiceBtn.setOnClickListener {
            if (!hasUsageStatsPermission()) {
                Toast.makeText(this, "আগে Usage Access অনুমতি দিন", Toast.LENGTH_SHORT).show()
                startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
                return@setOnClickListener
            }
            startService(Intent(this, AppLockService::class.java))
            Toast.makeText(this, "App Lock সার্ভিস চালু হয়েছে", Toast.LENGTH_SHORT).show()
        }
    }

    private fun hasUsageStatsPermission(): Boolean {
        val appOps = getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = appOps.unsafeCheckOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            android.os.Process.myUid(),
            packageName
        )
        return mode == AppOpsManager.MODE_ALLOWED
    }
}
