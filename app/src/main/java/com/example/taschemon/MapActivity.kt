package com.example.taschemon // Your package name

import android.content.Intent
import android.os.Build
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.widget.Button

class MapActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_map) // This links to your activity_map.xml

        // 1. Find all 4 invisible buttons from the XML layout
        val trainer1Button: Button = findViewById(R.id.btnTrainer1)
        val trainer2Button: Button = findViewById(R.id.btnTrainer2)
        val trainer3Button: Button = findViewById(R.id.btnTrainer3)
        val trainer4Button: Button = findViewById(R.id.btnTrainer4)

        // --- Set up listener for Trainer 1 ---
        trainer1Button.setOnClickListener {
            startBattle(1) // Call our helper function and pass the number 1
        }

        // --- Set up listener for Trainer 2 ---
        trainer2Button.setOnClickListener {
            startBattle(2) // Pass the number 2
        }

        // --- Set up listener for Trainer 3 ---
        trainer3Button.setOnClickListener {
            startBattle(3) // Pass the number 3
        }

        // --- Set up listener for Trainer 4 ---
        trainer4Button.setOnClickListener {
            startBattle(4) // Pass the number 4
        }
    }

    /**
     * A helper function to start the BattleActivity, add the trainer ID,
     * and apply our custom fade transition.
     */
    private fun startBattle(trainerId: Int) {
        // Create the Intent to go from this screen (MapActivity) to BattleActivity
        val intent = Intent(this, BattleActivity::class.java)

        // This is the key part: We add the trainerId (1, 2, 3, or 4)
        // so the BattleActivity knows WHICH enemy to load.
        intent.putExtra("TRAINER_ID", trainerId)

        // Start the battle screen
        startActivity(intent)

        // Apply our custom sequential fade transition (that we built in the /anim folder)
        // It uses: R.anim.enter_fade_in_delayed (for the new screen)
        // and:     R.anim.exit_fade_out (for this current screen)
        overridePendingTransition(R.anim.enter_fade_in_delayed, R.anim.exit_fade_out)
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