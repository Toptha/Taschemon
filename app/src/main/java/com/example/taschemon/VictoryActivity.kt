package com.example.taschemon

import android.os.Build
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.widget.Button
import android.widget.ImageView
import android.widget.Toast

class VictoryActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_victory)

        // Find the UI elements from the XML
        val resultImageView: ImageView = findViewById(R.id.resultBackgroundImage)
        val returnButton: Button = findViewById(R.id.btnReturnToMap)

        // 1. CHECK THE BATTLE RESULT
        // Get the boolean extra we sent from BattleActivity.
        // If it can't find it, it defaults to 'false' (a loss).
        val didPlayerWin = intent.getBooleanExtra("BATTLE_WON", false)

        // 2. SET THE CORRECT BACKGROUND IMAGE
        if (didPlayerWin) {
            resultImageView.setImageResource(R.drawable.victory_banner)
        } else {
            // This 'else' case is a fallback, in case you ever want a defeat screen.
            // According to our logic, we will never actually see this.
            resultImageView.setImageResource(R.drawable.defeat_banner)
        }

        // 3. MAKE THE BUTTON WORK
        returnButton.setOnClickListener {
            // Closes this screen and returns to the Map
            finish()
            // ADD THIS LINE FOR THE FADE ANIMATION:
            overridePendingTransition(R.anim.enter_fade_in_delayed, R.anim.exit_fade_out)
        }
    }
    private fun hideSystemUI() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.insetsController?.let {
                it.hide(WindowInsets.Type.statusBars() or WindowInsets.Type.navigationBars())
                it.systemBarsBehavior = WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            }
        } else {
            @Suppress("DEPRECATION")
            window.decorView.systemUiVisibility = (
                    View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                            // Set the content to appear under the system bars so that the
                            // content doesn't resize when the system bars hide and show.
                            or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                            or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                            or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                            // Hide the nav bar and status bar
                            or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                            or View.SYSTEM_UI_FLAG_FULLSCREEN)
        }
    }

    // It's a good practice to show system bars again when the activity is paused or destroyed
    // if the user might navigate away and expect them in other apps.
    // For a game that's always fullscreen, this might be less critical.
    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            hideSystemUI()
        }
    }
}