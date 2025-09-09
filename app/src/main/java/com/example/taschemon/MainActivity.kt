package com.example.taschemon // Your package name

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Find the button from our XML
        val startGameButton: Button = findViewById(R.id.btnStartGame)

        // Set the listener to open the MapActivity
        startGameButton.setOnClickListener {
            // Create an Intent to go from this screen (this) to MapActivity
            val intent = Intent(this, MapActivity::class.java)
            startActivity(intent)
            //ANIMATION
            overridePendingTransition(R.anim.enter_fade_in_delayed, R.anim.exit_fade_out)
        }
    }
}