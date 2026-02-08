package com.example.quiz

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import android.os.CountDownTimer
import android.view.View
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class QuizActivity : AppCompatActivity() {

    private lateinit var progressBar: ProgressBar
    private lateinit var questions: List<Question>
    private var questionsLoaded = false
    private var currentQuestionIndex = 0
    private var score = 0

    private lateinit var tvQuestion: TextView
    private lateinit var radioGroup: RadioGroup
    private lateinit var radioButtons: List<RadioButton>
    private lateinit var btnNext: Button

    private lateinit var tvTimer: TextView
    private var timeLeftInMillis: Long = 100000 // 100 seconds
    private var timer: CountDownTimer? = null
    private var elapsedTime: Long = 0

    private lateinit var auth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_quiz)

        auth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()

        tvQuestion = findViewById(R.id.tvQuestion)
        radioGroup = findViewById(R.id.rgAnswers)
        btnNext = findViewById(R.id.btnNext)
        tvTimer = findViewById(R.id.tvTimer)

        radioButtons = listOf(
            findViewById(R.id.rb0),
            findViewById(R.id.rb1),
            findViewById(R.id.rb2),
            findViewById(R.id.rb3)
        )

        progressBar = findViewById(R.id.progressBar)
        tvQuestion.visibility = View.GONE

        loadQuestions()

        if (savedInstanceState != null) {
            currentQuestionIndex = savedInstanceState.getInt("currentQuestionIndex")
            score = savedInstanceState.getInt("score")
            timeLeftInMillis = savedInstanceState.getLong("timeLeftInMillis")
            elapsedTime = savedInstanceState.getLong("elapsedTime")
        } else {
            timeLeftInMillis = 100000
            elapsedTime = 0
        }

        btnNext.setOnClickListener {
            checkAnswer()
            currentQuestionIndex++

            if (currentQuestionIndex < questions.size) {
                showQuestion()
            } else {
                endQuiz()
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)

        outState.putInt("currentQuestionIndex", currentQuestionIndex)
        outState.putInt("score", score)
        outState.putLong("timeLeftInMillis", timeLeftInMillis)
        outState.putLong("elapsedTime", elapsedTime)
    }

    private fun showQuestion() {
        radioGroup.clearCheck()
        val question = questions[currentQuestionIndex]
        tvQuestion.text = question.questionText

        for (i in radioButtons.indices) {
            radioButtons[i].text = question.options[i]
        }
    }

    private fun checkAnswer() {
        val selectedId = radioGroup.checkedRadioButtonId
        if (selectedId == -1) return

        val selectedIndex = radioButtons.indexOfFirst { it.id == selectedId }
        if (selectedIndex == questions[currentQuestionIndex].correctAnswerIndex) {
            score++
        } else {
            score = (score - 1).coerceAtLeast(0)
        }
    }

    private fun loadQuestions() {
        firestore.collection("questions")
            .get()
            .addOnSuccessListener { result ->
                val allQuestions = result.documents.mapNotNull { doc ->
                    doc.toObject(Question::class.java)
                }

                questions = allQuestions.shuffled().take(10)

                progressBar.visibility = View.GONE
                tvQuestion.visibility = View.VISIBLE
                for (rb in radioButtons) rb.visibility = View.VISIBLE
                btnNext.visibility = View.VISIBLE

                showQuestion()
                startTimer()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed to load questions", Toast.LENGTH_LONG).show()
            }
    }


    private fun startTimer() {
        timer?.cancel()

        timer = object : CountDownTimer(timeLeftInMillis, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val tickDuration = 1000L
                elapsedTime += tickDuration
                timeLeftInMillis = millisUntilFinished
                updateTimerUI()
            }

            override fun onFinish() {
               endQuiz()
            }
        }.start()
    }

    @SuppressLint("SetTextI18n")
    private fun updateTimerUI() {
        val seconds = timeLeftInMillis / 1000
        tvTimer.text = "Time: $seconds"
    }

    private fun endQuiz() {
        val timeTaken = elapsedTime // milisekunde

        if (score >= 5) {
            val intent = Intent(this, CelebrationActivity::class.java)
            intent.putExtra("score", score)
            intent.putExtra("timeTaken", timeTaken)
            startActivity(intent)
        } else {
            Toast.makeText(this, "Quiz finished! Score: $score", Toast.LENGTH_LONG).show()
        }

        finish()
    }

    override fun onPause() {
        super.onPause()
        timer?.cancel()
    }

    override fun onResume() {
        super.onResume()
        if (questionsLoaded && timeLeftInMillis > 0) {
            startTimer()
        }
    }
}
