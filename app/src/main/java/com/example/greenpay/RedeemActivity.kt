package com.example.greenpay

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.lifecycle.lifecycleScope
import com.example.greenpay.data.model.Transaction
import com.example.greenpay.data.repository.FirebaseRepository
import com.google.android.material.card.MaterialCardView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.razorpay.Checkout
import com.razorpay.PaymentResultListener
import kotlinx.coroutines.launch
import org.json.JSONObject

class RedeemActivity : AppCompatActivity(), PaymentResultListener {

    private lateinit var tvAvailablePoints: TextView
    private lateinit var redeemLoader: ConstraintLayout
    private lateinit var tvRedeemLoader: TextView
    private val repository = FirebaseRepository()
    
    // Variables to store redemption data during payment
    private var pendingCost: Int = 0
    private var pendingReward: String = ""
    private var pendingInfo: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_redeem)

        // Preload Razorpay for a faster experience
        Checkout.preload(applicationContext)

        tvAvailablePoints = findViewById(R.id.tvAvailablePoints)
        val cardUPI = findViewById<MaterialCardView>(R.id.cardUPI)
        val cardPlayStore = findViewById<MaterialCardView>(R.id.cardPlayStore)
        val cardGrocery = findViewById<MaterialCardView>(R.id.cardGrocery)
        val cardRecharge = findViewById<MaterialCardView>(R.id.cardRecharge)
        val btnBack = findViewById<ImageButton>(R.id.btnBack)
        redeemLoader = findViewById(R.id.redeemLoader)
        tvRedeemLoader = findViewById(R.id.tvRedeemLoader)

        updatePointsDisplay()

        cardUPI.setOnClickListener {
            showRedeemDialog("UPI Cash Out", 500, "Enter UPI ID (e.g. name@upi)")
        }

        cardPlayStore.setOnClickListener {
            showRedeemDialog("Play Store Code", 1000, "Enter Email")
        }

        cardGrocery.setOnClickListener {
            showRedeemDialog("Grocery Coupon", 300, "Enter Mobile Number")
        }

        cardRecharge.setOnClickListener {
            showRedeemDialog("Recharge Discount", 100, "Enter Mobile Number")
        }

        btnBack.setOnClickListener {
            finish()
        }
    }

    private fun updatePointsDisplay() {
        val user = repository.getCurrentUser() ?: return
        lifecycleScope.launch {
            val userData = repository.getUserData(user.uid)
            if (userData != null) {
                tvAvailablePoints.text = userData.points.toString()
            }
        }
    }

    private fun showRedeemDialog(title: String, cost: Int, hint: String) {
        val user = repository.getCurrentUser() ?: return
        
        lifecycleScope.launch {
            val userData = repository.getUserData(user.uid)
            if (userData == null || userData.points < cost) {
                Toast.makeText(this@RedeemActivity, "Insufficient points. You need $cost points.", Toast.LENGTH_LONG).show()
                return@launch
            }

            val inputView = LayoutInflater.from(this@RedeemActivity).inflate(R.layout.dialog_redeem_input, null)
            val input = inputView.findViewById<EditText>(R.id.etDialogInput)
            val label = inputView.findViewById<TextView>(R.id.tvDialogLabel)
            
            label.text = title
            input.hint = hint

            MaterialAlertDialogBuilder(this@RedeemActivity)
                .setTitle("Confirm Claim")
                .setMessage("To receive your $title, a small verification fee of ₹1.00 is required.")
                .setView(inputView)
                .setPositiveButton("Verify & Claim") { _, _ ->
                    val info = input.text.toString().trim()
                    if (info.isNotEmpty()) {
                        pendingCost = cost
                        pendingReward = title
                        pendingInfo = info
                        startRazorpayPayment()
                    } else {
                        Toast.makeText(this@RedeemActivity, "Please enter required details", Toast.LENGTH_SHORT).show()
                    }
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }

    private fun startRazorpayPayment() {
        val checkout = Checkout()
        // IMPORTANT: Replace the key below with your ACTUAL Test Key ID from Razorpay Dashboard
        checkout.setKeyID("rzp_test_YOUR_KEY_HERE")

        try {
            val options = JSONObject()
            options.put("name", "Green Pay Rewards")
            options.put("description", "Reward Verification for $pendingReward")
            options.put("image", "https://s3.amazonaws.com/rzp-mobile/images/rzp.png")
            options.put("theme.color", "#2E7D32")
            options.put("currency", "INR")
            options.put("amount", "100") // Amount in paise (100 = ₹1.00)
            
            val prefill = JSONObject()
            prefill.put("email", repository.getCurrentUser()?.email)
            options.put("prefill", prefill)

            checkout.open(this, options)
        } catch (e: Exception) {
            Toast.makeText(this, "Payment Initiation Error: " + e.message, Toast.LENGTH_LONG).show()
        }
    }

    override fun onPaymentSuccess(razorpayPaymentId: String?) {
        Toast.makeText(this, "Payment Successful: $razorpayPaymentId", Toast.LENGTH_SHORT).show()
        completeRedemption()
    }

    override fun onPaymentError(code: Int, response: String?) {
        Toast.makeText(this, "Payment Cancelled or Failed", Toast.LENGTH_LONG).show()
    }

    private fun completeRedemption() {
        val user = repository.getCurrentUser() ?: return
        redeemLoader.visibility = View.VISIBLE
        tvRedeemLoader.text = "Recording your reward..."

        lifecycleScope.launch {
            try {
                repository.addPoints(user.uid, -pendingCost)
                val transaction = Transaction(
                    userId = user.uid,
                    code = "VERIFIED_REDEEM",
                    points = -pendingCost,
                    date = System.currentTimeMillis(),
                    wasteType = "$pendingReward: $pendingInfo"
                )
                repository.saveTransaction(transaction)

                Handler(Looper.getMainLooper()).postDelayed({
                    redeemLoader.visibility = View.GONE
                    updatePointsDisplay()
                    showSuccessDialog()
                }, 2000)
            } catch (e: Exception) {
                redeemLoader.visibility = View.GONE
                Toast.makeText(this@RedeemActivity, "Database Error: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun showSuccessDialog() {
        MaterialAlertDialogBuilder(this)
            .setTitle("Transaction Successful!")
            .setMessage("Your request for $pendingReward has been submitted successfully. The reward will be processed within 24-48 hours.")
            .setPositiveButton("Done", null)
            .show()
    }
}