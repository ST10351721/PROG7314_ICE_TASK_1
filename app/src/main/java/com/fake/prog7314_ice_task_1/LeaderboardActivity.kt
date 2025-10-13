// LeaderboardActivity.kt
package com.example.snake2025

import android.os.Bundle
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import com.example.snake2025.databinding.ActivityLeaderboardBinding
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class LeaderboardActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLeaderboardBinding
    private val db by lazy { FirebaseFirestore.getInstance() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLeaderboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        loadTopTen()
    }

    private fun loadTopTen() {
        db.collection("scores")
            .orderBy("score", Query.Direction.DESCENDING)
            .limit(10)
            .get()
            .addOnSuccessListener { snap ->
                val list = snap.documents.map { doc ->
                    val username = doc.getString("username") ?: "Anon"
                    val score = doc.getLong("score") ?: 0L
                    "$username — $score"
                }
                binding.listView.adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, list)
            }
            .addOnFailureListener {
                binding.listView.adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, listOf("Failed to load"))
            }
    }
}
