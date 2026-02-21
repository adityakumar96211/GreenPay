package com.example.greenpay

import android.content.Context
import android.graphics.Color
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class ProfileActivity : AppCompatActivity() {

    private lateinit var tvProfilePicLetter: TextView
    private lateinit var tvProfileName: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        val btnBack = findViewById<ImageButton>(R.id.btnBack)
        tvProfileName = findViewById(R.id.tvProfileName)
        tvProfilePicLetter = findViewById(R.id.tvProfilePicLetter)
        val tvBadge = findViewById<TextView>(R.id.tvBadge)
        val etProfileName = findViewById<EditText>(R.id.etProfileName)
        val etProfileMobile = findViewById<EditText>(R.id.etProfileMobile)
        val btnUpdateProfile = findViewById<Button>(R.id.btnUpdateProfile)

        val ivBadgeStarter = findViewById<ImageView>(R.id.ivBadgeStarter)
        val ivBadgeWarrior = findViewById<ImageView>(R.id.ivBadgeWarrior)
        val ivBadgeHero = findViewById<ImageView>(R.id.ivBadgeHero)

        val mainPrefs = getSharedPreferences("GreenPayPrefs", Context.MODE_PRIVATE)
        val mobile = mainPrefs.getString("LOGGED_IN_USER_MOBILE", null) ?: return

        val userPrefs = getSharedPreferences("GreenPayUser_$mobile", Context.MODE_PRIVATE)
        val name = userPrefs.getString("USER_NAME", "User") ?: "User"
        val points = userPrefs.getInt("TOTAL_POINTS", 0)

        // Set Initial Data
        updateProfileUI(name)
        etProfileName.setText(name)
        etProfileMobile.setText(mobile)

        // Handle Milestones/Badges
        updateMilestones(points, tvBadge, ivBadgeStarter, ivBadgeWarrior, ivBadgeHero)

        btnBack.setOnClickListener { finish() }

        btnUpdateProfile.setOnClickListener {
            val newName = etProfileName.text.toString().trim()
            if (newName.isNotEmpty()) {
                userPrefs.edit().putString("USER_NAME", newName).apply()
                updateProfileUI(newName)
                Toast.makeText(this, "Profile Updated!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun updateProfileUI(name: String) {
        tvProfileName.text = name
        if (name.isNotEmpty()) {
            tvProfilePicLetter.text = name.substring(0, 1).uppercase()
        }
    }

    private fun updateMilestones(points: Int, tvBadge: TextView, ivStarter: ImageView, ivWarrior: ImageView, ivHero: ImageView) {
        when {
            points >= 500 -> {
                tvBadge.text = "Nature Hero"
                ivStarter.setColorFilter(Color.parseColor("#4CAF50"))
                ivWarrior.setColorFilter(Color.parseColor("#4CAF50"))
                ivHero.setColorFilter(Color.parseColor("#4CAF50"))
            }
            points >= 100 -> {
                tvBadge.text = "Green Warrior"
                ivStarter.setColorFilter(Color.parseColor("#4CAF50"))
                ivWarrior.setColorFilter(Color.parseColor("#4CAF50"))
            }
            else -> {
                tvBadge.text = "Eco Starter"
                ivStarter.setColorFilter(Color.parseColor("#4CAF50"))
            }
        }
    }
}