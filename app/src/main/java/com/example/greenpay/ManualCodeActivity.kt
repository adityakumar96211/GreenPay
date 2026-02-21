package com.example.greenpay

import android.content.Context
import android.os.Bundle
import android.os.CountDownTimer
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

class ManualCodeActivity : AppCompatActivity() {

    private val masterCodes = hashSetOf(
        "A9K4P2", "Q7M8L3", "Z2X9C5", "H4T6R8", "P3W9E2",
        "N7A4K8", "M2Z9Q6", "R8L5T3", "C9X4H7", "K6P2A9",
        "T8R4M7", "W3E9N2", "L5Q8Z4", "X7C2P9", "A6H8T4",
        "R9M3K7", "E2W8L5", "Q4Z9N6", "P7C3X8", "H5T9A2",
        "M8R4W7", "Z6Q2L9", "C3X8P5", "N9A4H7", "T2K6M8",
        "R5W9E3", "L8Q4Z2", "X7P6C9", "A3H5T8", "M9N4R7"
    )

    private lateinit var etCode: EditText
    private lateinit var tvStatus: TextView
    private lateinit var progressBar: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_manual_code)

        etCode = findViewById(R.id.etManualCode)
        tvStatus = findViewById(R.id.tvStatus)
        progressBar = findViewById(R.id.pbVerifying)
        val btnBack = findViewById<ImageButton>(R.id.btnBack)

        btnBack.setOnClickListener { finish() }

        etCode.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                val code = s.toString().trim().uppercase()
                if (code.length == 6) {
                    verifyCode(code)
                } else {
                    tvStatus.text = "WAITING FOR INPUT"
                    tvStatus.setTextColor(getColor(android.R.color.darker_gray))
                    progressBar.visibility = View.INVISIBLE
                }
            }
        })
    }

    private fun verifyCode(code: String) {
        // Hide keyboard
        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(etCode.windowToken, 0)

        progressBar.visibility = View.VISIBLE
        tvStatus.text = "VERIFYING CODE..."
        tvStatus.setTextColor(getColor(android.R.color.holo_blue_dark))

        // Fake delay for effect
        object : CountDownTimer(2000, 1000) {
            override fun onTick(millisUntilFinished: Long) {}
            override fun onFinish() {
                processValidation(code)
            }
        }.start()
    }

    private fun processValidation(code: String) {
        val mainPrefs = getSharedPreferences("GreenPayPrefs", Context.MODE_PRIVATE)
        val usedCodes = mainPrefs.getStringSet("USED_OFFLINE_CODES", mutableSetOf()) ?: mutableSetOf()

        if (!masterCodes.contains(code)) {
            progressBar.visibility = View.INVISIBLE
            tvStatus.text = "INVALID CODE"
            tvStatus.setTextColor(getColor(android.R.color.holo_red_dark))
            Toast.makeText(this, "Code not found in system.", Toast.LENGTH_SHORT).show()
            return
        }

        if (usedCodes.contains(code)) {
            progressBar.visibility = View.INVISIBLE
            tvStatus.text = "ALREADY REDEEMED"
            tvStatus.setTextColor(getColor(android.R.color.holo_orange_dark))
            Toast.makeText(this, "This code has already been used.", Toast.LENGTH_SHORT).show()
            return
        }

        // Mark as used
        val newUsedCodes = usedCodes.toMutableSet()
        newUsedCodes.add(code)
        mainPrefs.edit().putStringSet("USED_OFFLINE_CODES", newUsedCodes).apply()

        tvStatus.text = "CODE ACCEPTED!"
        tvStatus.setTextColor(getColor(android.R.color.holo_green_dark))
        progressBar.visibility = View.INVISIBLE

        applyRewardPoints()
    }

    private fun applyRewardPoints() {
        val mainPrefs = getSharedPreferences("GreenPayPrefs", Context.MODE_PRIVATE)
        val mobile = mainPrefs.getString("LOGGED_IN_USER_MOBILE", null) ?: return
        val userPrefs = getSharedPreferences("GreenPayUser_$mobile", Context.MODE_PRIVATE)

        val earnedPoints = Random.nextInt(5, 15)
        val currentPoints = userPrefs.getInt("TOTAL_POINTS", 0)
        val newTotal = currentPoints + earnedPoints

        val history = userPrefs.getString("HISTORY", "") ?: ""
        val sdf = SimpleDateFormat("dd MMM, yyyy HH:mm", Locale.getDefault())
        val newHistory = "${sdf.format(Date())},+${earnedPoints} Points,Manual Code;" + history

        with(userPrefs.edit()) {
            putInt("TOTAL_POINTS", newTotal)
            putString("HISTORY", newHistory)
            apply()
        }

        Toast.makeText(this, "Reward Granted! $earnedPoints Points Added.", Toast.LENGTH_LONG).show()
        
        // Return to main after success
        object : CountDownTimer(1500, 1500) {
            override fun onTick(millisUntilFinished: Long) {}
            override fun onFinish() { finish() }
        }.start()
    }
}