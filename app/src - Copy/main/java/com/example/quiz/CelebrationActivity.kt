package com.example.quiz

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class CelebrationActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore

    @SuppressLint("SetTextI18n")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_celebration)

        auth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()

        val score = intent.getIntExtra("score", 0)
        val timeTaken = intent.getLongExtra("timeTaken", 0) // u ms

        val tvScore = findViewById<TextView>(R.id.tvScore)
        val tvTime = findViewById<TextView>(R.id.tvTime)
        val btnSave = findViewById<Button>(R.id.btnSaveScore)
        val btnBack = findViewById<Button>(R.id.btnBackMenu)

        tvScore.text = "Score: $score"
        tvTime.text = "Time: ${timeTaken / 1000}s"

        btnSave.setOnClickListener {
            saveScore(score, timeTaken)
        }

        btnBack.setOnClickListener {
            finish()
        }
    }

    private fun saveScore(score: Int, timeTaken: Long) {
        val user = auth.currentUser ?: return

        val result = hashMapOf(
            "userId" to user.uid,
            "score" to score,
            "timeTaken" to timeTaken,
            "timestamp" to System.currentTimeMillis()
        )

        firestore.collection("results")
            .add(result)
            .addOnSuccessListener {
                Toast.makeText(this, "Score saved!", Toast.LENGTH_LONG).show()
                calculateRanking(score, timeTaken)
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed to save score", Toast.LENGTH_LONG).show()
            }
    }

    private fun calculateRanking(score: Int, timeTaken: Long) {
        firestore.collection("results")
            .get()
            .addOnSuccessListener { docs ->

                val sortedResults = docs.mapNotNull { doc ->
                    Triple(
                        doc.getLong("score") ?: 0,
                        doc.getLong("timeTaken") ?: Long.MAX_VALUE,
                        doc.id
                    )
                }.sortedWith(
                    compareByDescending<Triple<Long, Long, String>> { it.first }
                        .thenBy { it.second }
                )

                val myIndex = sortedResults.indexOfFirst {
                    it.first.toInt() == score && it.second == timeTaken
                }

                val rank = myIndex + 1

                val intent = Intent(this, RankingActivity::class.java)
                intent.putExtra("rank", rank)
                startActivity(intent)
                finish()
            }

    }

}
