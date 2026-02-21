package com.example.greenpay

import android.graphics.*
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.example.greenpay.data.repository.FirebaseRepository
import com.example.greenpay.databinding.ActivityMainBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val repository = FirebaseRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController

        binding.bottomNavigation.setupWithNavController(navController)

        navController.addOnDestinationChangedListener { _, destination, _ ->
            when (destination.id) {
                R.id.homeFragment, R.id.depositFragment, R.id.historyFragment, R.id.profileFragment -> {
                    binding.bottomNavigation.visibility = View.VISIBLE
                    updateBottomNavProfileIcon() // Update icon when visible
                }
                else -> {
                    binding.bottomNavigation.visibility = View.GONE
                }
            }
        }
    }

    private fun updateBottomNavProfileIcon() {
        val user = repository.getCurrentUser() ?: return
        CoroutineScope(Dispatchers.IO).launch {
            val userData = repository.getUserData(user.uid)
            val name = userData?.name ?: "User"
            val initial = if (name.isNotEmpty()) name.substring(0, 1).uppercase() else "U"
            
            val icon = createLetterDrawable(initial)
            withContext(Dispatchers.Main) {
                binding.bottomNavigation.menu.findItem(R.id.profileFragment).icon = icon
            }
        }
    }

    private fun createLetterDrawable(letter: String): Drawable {
        val size = 96 // Pixel size for the icon
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Draw Circle Background
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        paint.color = Color.parseColor("#2E7D32") // Brand Green
        canvas.drawCircle(size / 2f, size / 2f, size / 2f, paint)

        // Draw Letter Text
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        textPaint.color = Color.WHITE
        textPaint.textSize = 48f
        textPaint.typeface = Typeface.DEFAULT_BOLD
        textPaint.textAlign = Paint.Align.CENTER

        val xPos = canvas.width / 2f
        val yPos = (canvas.height / 2f - (textPaint.descent() + textPaint.ascent()) / 2f)
        canvas.drawText(letter, xPos, yPos, textPaint)

        return BitmapDrawable(resources, bitmap)
    }
}