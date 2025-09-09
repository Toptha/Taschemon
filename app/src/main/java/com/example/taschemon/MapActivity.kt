package com.example.taschemon // Your package name

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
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
}