package com.example.taschemon // Your package name

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.* // Imports Button, GridLayout, ImageView, LinearLayout, TextView, Toast

class BattleActivity : AppCompatActivity() {

    // --- State Variables (from your code + new ones) ---
    private var currentEnemySpriteId: Int = 0
    private var currentEnemyHurtSpriteId: Int = 0
    private var playerHP = 100
    private var enemyHP = 100

    // --- UI Elements ---
    // We declare all the UI parts we need to control
    private lateinit var enemyImageView: ImageView
    private lateinit var playerImageView: ImageView
    private lateinit var enemyHpText: TextView
    private lateinit var playerHpText: TextView
    private lateinit var battleLogText: TextView
    private lateinit var playerChoiceLayout: LinearLayout
    private lateinit var attackMenuLayout: GridLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_battle)

        // --- 1. Find ALL UI elements ---
        // We must find every view we want to change and store it in our variables
        enemyImageView = findViewById(R.id.enemyMonImage) // You already had this
        playerImageView = findViewById(R.id.playerMonImage)
        enemyHpText = findViewById(R.id.enemyHpText)
        playerHpText = findViewById(R.id.playerHpText)
        battleLogText = findViewById(R.id.battleLogText)
        playerChoiceLayout = findViewById(R.id.playerChoiceLayout)
        attackMenuLayout = findViewById(R.id.attackMenuLayout)

        // --- 2. Your Setup Logic (Kept exactly as you wrote it) ---
        val trainerId = intent.getIntExtra("TRAINER_ID", 1)

        when (trainerId) {
            1 -> {
                currentEnemySpriteId = R.drawable.enemy_mon_blonde
                // IMPORTANT: You must create and link a real hurt sprite here!
                currentEnemyHurtSpriteId = R.drawable.enemy_mon_blonde // Example: update this line
            }
            2 -> {
                currentEnemySpriteId = R.drawable.enemy_mon_blackblue
                currentEnemyHurtSpriteId = R.drawable.enemy_mon_blackblue // Example: update this line
            }
            3 -> {
                currentEnemySpriteId = R.drawable.enemy_mon_darkie
                currentEnemyHurtSpriteId = R.drawable.enemy_mon_darkie // Example: update this line
            }
            4 -> {
                currentEnemySpriteId = R.drawable.enemy_mon_bluehair
                currentEnemyHurtSpriteId = R.drawable.enemy_mon_bluehair // Example: update this line
            }
            else -> {
                currentEnemySpriteId = R.drawable.enemy_mon_blonde
                currentEnemyHurtSpriteId = R.drawable.enemy_mon_blonde // Example: update this line
            }
        }

        // --- 3. Load Initial State ---
        enemyImageView.setImageResource(currentEnemySpriteId)
        battleLogText.text = "Trainer ${trainerId} wants to battle!"
        updateHpText() // Set the initial HP text "HP: 100"

        // --- 4. Setup Button Listeners (All new logic) ---
        val fightButton: Button = findViewById(R.id.btnFight)
        val runButton: Button = findViewById(R.id.btnRun)

        fightButton.setOnClickListener {
            // When "Fight" is clicked, swap the menus
            playerChoiceLayout.visibility = View.GONE
            attackMenuLayout.visibility = View.VISIBLE
            battleLogText.text = "Choose your move!"
        }

        runButton.setOnClickListener {
            Toast.makeText(this, "You ran away safely!", Toast.LENGTH_SHORT).show()
            finish() // Close this activity and go back to the map
        }

        // --- 5. Setup Attack Button Listeners ---
        val attack1: Button = findViewById(R.id.btnAttack1)
        val attack2: Button = findViewById(R.id.btnAttack2)
        val attack3: Button = findViewById(R.id.btnAttack3)
        val attack4: Button = findViewById(R.id.btnAttack4)

        attack1.setOnClickListener { performPlayerAttack(15) } // Tackle deals 15 damage
        attack2.setOnClickListener { performPlayerAttack(20) } // Scratch deals 20 damage
        attack3.setOnClickListener { performPlayerAttack(30) } // Slam deals 30 damage
        attack4.setOnClickListener { performPlayerAttack(50) } // Hyper Beam deals 50 damage
    }

    // --- ALL THE HELPER FUNCTIONS FOR BATTLE ---
    // These all go inside your class, but *after* the onCreate { ... } block

    private fun updateHpText() {
        playerHpText.text = "HP: $playerHP"
        enemyHpText.text = "HP: $enemyHP"
    }

    private fun performPlayerAttack(damage: Int) {
        // Hide attack menu to prevent spam-clicking
        attackMenuLayout.visibility = View.GONE

        // --- Player's Turn ---
        enemyHP -= damage
        if (enemyHP < 0) enemyHP = 0 // HP can't go below zero
        updateHpText()
        battleLogText.text = "You dealt $damage damage!"
        enemyImageView.setImageResource(currentEnemyHurtSpriteId) // Show the hurt sprite

        // Use a Handler to create a delay. This makes it feel like a "turn".
        Handler(Looper.getMainLooper()).postDelayed({
            // After 1 sec, change sprite back to normal
            enemyImageView.setImageResource(currentEnemySpriteId)

            // Check if enemy is defeated
            if (enemyHP <= 0) {
                endBattle(didPlayerWin = true) // Player wins!
            } else {
                // If not defeated, it's the enemy's turn
                performEnemyAttack()
            }
        }, 1000) // 1000ms = 1 second delay
    }

    private fun performEnemyAttack() {
        val enemyDamage = 20 // Enemy always does 20 damage
        battleLogText.text = "Enemy attacks and deals $enemyDamage damage!"

        // --- Enemy's Turn ---
        playerHP -= enemyDamage
        if (playerHP < 0) playerHP = 0
        updateHpText()
        playerImageView.setImageResource(R.drawable.pandore) // Show player hurt sprite

        // Wait another second
        Handler(Looper.getMainLooper()).postDelayed({
            // Change player sprite back
            playerImageView.setImageResource(R.drawable.pandore)

            // Check if player is defeated
            if (playerHP <= 0) {
                endBattle(didPlayerWin = false) // Player loses!
            } else {
                // Turn is over. Show the "Fight/Run" menu again.
                battleLogText.text = "What will you do?"
                playerChoiceLayout.visibility = View.VISIBLE
            }
        }, 1000) // 1 second delay
    }

    private fun endBattle(didPlayerWin: Boolean) {
        // This function navigates to the Victory/Defeat screen
        val intent = Intent(this, VictoryActivity::class.java)
        intent.putExtra("BATTLE_WON", didPlayerWin)
        startActivity(intent)
        finish() // Close the battle screen
    }
}