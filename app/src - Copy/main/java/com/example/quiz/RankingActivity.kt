package com.example.quiz

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class RankingActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ranking)

        val rank = intent.getIntExtra("rank", 0)

        val btnBack = findViewById<Button>(R.id.btnBackMenu)
        val tvRank = findViewById<TextView>(R.id.tvRank)

        tvRank.text = "Ovo je $rank. najbolji rezultat"

        btnBack.setOnClickListener {
            finish()
        }

    }
}