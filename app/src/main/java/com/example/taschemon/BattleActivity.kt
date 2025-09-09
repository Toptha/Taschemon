package com.example.taschemon // Your package name

import android.content.Intent
import android.os.Build
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.WindowInsets
import android.view.WindowInsetsController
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
            // ADD THIS LINE FOR THE FADE ANIMATION:
            overridePendingTransition(R.anim.enter_fade_in_delayed, R.anim.exit_fade_out)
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
        attackMenuLayout.visibility = View.GONE

        // --- Player's Turn ---
        battleLogText.text = "You used an attack!"

        // --- NEW: Player Attack Animation ---
        playerImageView.animate()
            .translationXBy(200f) // Move 200 pixels to the right
            .setDuration(200)      // Over 200 milliseconds
            .withEndAction {        // What to do when this animation finishes
                // When player slides forward, then deal damage and animate enemy hurt
                enemyHP -= damage
                if (enemyHP < 0) enemyHP = 0
                updateHpText()
                battleLogText.text = "Enemy took $damage damage!"
                enemyImageView.setImageResource(currentEnemyHurtSpriteId) // Show enemy hurt sprite

                // Then, animate player moving back
                playerImageView.animate()
                    .translationXBy(-200f) // Move 200 pixels back to original position
                    .setDuration(200)
                    .start() // Start the player moving back animation
            }
            .start() // Start the player moving forward animation

        // Use a Handler to create a short delay for sprite change and next turn
        // This delay should be longer than the animation duration to allow it to play
        Handler(Looper.getMainLooper()).postDelayed({
            enemyImageView.setImageResource(currentEnemySpriteId) // Change enemy sprite back to normal

            if (enemyHP <= 0) {
                endBattle(didPlayerWin = true)
            } else {
                performEnemyAttack()
            }
        }, 1200) // Adjusted delay: 200ms (move out) + 200ms (move back) + 800ms for hurt sprite visibility
    }


    private fun performEnemyAttack() {
        val enemyDamage = 20
        battleLogText.text = "Enemy attacks!"

        // --- NEW: Enemy Attack Animation ---
        enemyImageView.animate()
            .translationXBy(-200f) // Move 200 pixels to the left
            .setDuration(200)
            .withEndAction {
                // When enemy slides forward, then deal damage and animate player hurt
                playerHP -= enemyDamage
                if (playerHP < 0) playerHP = 0
                updateHpText()
                battleLogText.text = "You took $enemyDamage damage!"
                playerImageView.setImageResource(R.drawable.pandore) // Show player hurt sprite

                // Then, animate enemy moving back
                enemyImageView.animate()
                    .translationXBy(200f) // Move 200 pixels back
                    .setDuration(200)
                    .start()
            }
            .start() // Start the enemy moving forward animation

        Handler(Looper.getMainLooper()).postDelayed({
            playerImageView.setImageResource(R.drawable.pandore) // Change player sprite back

            if (playerHP <= 0) {
                endBattle(didPlayerWin = false)
            } else {
                battleLogText.text = "What will you do?"
                playerChoiceLayout.visibility = View.VISIBLE
            }
        }, 1200) // Adjusted delay
    }

    private fun endBattle(didPlayerWin: Boolean) {
        if (didPlayerWin) {
            // --- PLAYER WON ---
            val intent = Intent(this, VictoryActivity::class.java)
            intent.putExtra("BATTLE_WON", true)
            startActivity(intent)
            // ADD THIS LINE FOR THE FADE ANIMATION:
            overridePendingTransition(R.anim.enter_fade_in_delayed, R.anim.exit_fade_out)
            finish()

        } else {
            // --- PLAYER LOST ---
            Toast.makeText(this, "You were defeated!", Toast.LENGTH_LONG).show()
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