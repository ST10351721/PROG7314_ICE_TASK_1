// MainActivity.kt
package com.example.snake2025

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.snake2025.databinding.ActivityMainBinding
import com.google.firebase.auth.FirebaseAuth

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private val auth by lazy { FirebaseAuth.getInstance() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // wire buttons to game view
        val gv = binding.gameView
        binding.btnUp.setOnClickListener { gv.changeDirection(GameView.Direction.UP) }
        binding.btnDown.setOnClickListener { gv.changeDirection(GameView.Direction.DOWN) }
        binding.btnLeft.setOnClickListener { gv.changeDirection(GameView.Direction.LEFT) }
        binding.btnRight.setOnClickListener { gv.changeDirection(GameView.Direction.RIGHT) }

        binding.btnAuth.setOnClickListener {
            startActivity(Intent(this, AuthActivity::class.java))
        }
        binding.btnLeaderboard.setOnClickListener {
            startActivity(Intent(this, LeaderboardActivity::class.java))
        }
    }

    override fun onStart() {
        super.onStart()
        // optional: check auth state, update btn text
        auth.currentUser?.let {
            binding.btnAuth.text = "Signed in: ${it.email}"
        }
    }
}
