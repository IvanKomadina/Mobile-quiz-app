package com.example.quiz

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.ListView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.*

class MyTopResultsActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore
    private lateinit var listView: ListView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_my_results)

        auth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()

        listView = findViewById(R.id.listResults)

        loadMyResults()
    }

    private fun loadMyResults() {
        val user = auth.currentUser ?: return

        firestore.collection("results")
            .whereEqualTo("userId", user.uid)
            .orderBy("score", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .orderBy("timeTaken", com.google.firebase.firestore.Query.Direction.ASCENDING)
            .get()
            .addOnSuccessListener { documents ->
                val results = mutableListOf<String>()

                for (doc in documents) {
                    val score = doc.getLong("score") ?: 0
                    val timeTaken = doc.getLong("timeTaken") ?: 0
                    val timestamp = doc.getLong("timestamp") ?: 0
                    results.add(
                        "Score: $score | Time: ${formatTime(timeTaken)} | ${formatDate(timestamp)}"
                    )
                }

                listView.adapter = ArrayAdapter(
                    this,
                    android.R.layout.simple_list_item_1,
                    results
                )
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed to load results", Toast.LENGTH_LONG).show()
            }
    }

    private fun formatDate(timestamp: Long): String {
        val sdf = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }

    private fun formatTime(timeMillis: Long): String {
        val seconds = timeMillis / 1000
        val minutes = seconds / 60
        val remainingSeconds = seconds % 60
        return String.format(Locale.getDefault(), "%02d:%02d", minutes, remainingSeconds)
    }
}
