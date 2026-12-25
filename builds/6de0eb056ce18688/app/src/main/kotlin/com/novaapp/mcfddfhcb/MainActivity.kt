package com.novaapp.mcfddfhcb

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout

class MainActivity : AppCompatActivity() {

    private lateinit var tvProgress: TextView
    private lateinit var tvHighScore: TextView
    private lateinit var tvQuestion: TextView
    private lateinit var btnOption1: Button
    private lateinit var btnOption2: Button
    private lateinit var btnOption3: Button
    private lateinit var btnOption4: Button
    private lateinit var cardQuiz: ConstraintLayout
    private lateinit var layoutResult: ConstraintLayout
    private lateinit var tvFinalScore: TextView
    private lateinit var btnRestart: Button

    private lateinit var sharedPreferences: SharedPreferences

    private val questions = listOf(
        Question(
            "বাংলাদেশের দীর্ঘতম নদীর নাম কী?",
            listOf("পদ্মা", "যমুনা", "মেঘনা", "ব্রহ্মপুত্র"),
            2
        ),
        Question(
            "سورج (সূর্য) কোন দিক থেকে উদিত হয়?",
            listOf("পশ্চিম", "দক্ষিণ", "পূর্ব", "উত্তর"),
            2
        ),
        Question(
            "পাচঁটি মৌলিক পদার্থের মধ্যে তরল ধাতু কোনটি?",
            listOf("পারদ", "লোহা", "তামা", "সোনা"),
            0
        ),
        Question(
            "বাংলাদেশের জাতীয় ফুলের নাম কী?",
            listOf("গোলাপ", "শাপলা", "জবা", "বেলী"),
            1
        ),
        Question(
            "পৃথিবীর সবচেয়ে বড় মহাদেশ কোনটি?",
            listOf("আফ্রিকা", "ইউরোপ", "এশিয়া", "অস্ট্রেলিয়া"),
            2
        )
    )

    private var currentQuestionIndex = 0
    private var score = 0
    private var highScore = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        sharedPreferences = getSharedPreferences("QuizPrefs", Context.MODE_PRIVATE)
        highScore = sharedPreferences.getInt("HIGH_SCORE", 0)

        tvProgress = findViewById(R.id.tvProgress)
        tvHighScore = findViewById(R.id.tvHighScore)
        tvQuestion = findViewById(R.id.tvQuestion)
        btnOption1 = findViewById(R.id.btnOption1)
        btnOption2 = findViewById(R.id.btnOption2)
        btnOption3 = findViewById(R.id.btnOption3)
        btnOption4 = findViewById(R.id.btnOption4)
        cardQuiz = findViewById(R.id.cardQuiz)
        layoutResult = findViewById(R.id.layoutResult)
        tvFinalScore = findViewById(R.id.tvFinalScore)
        btnRestart = findViewById(R.id.btnRestart)

        updateHighScoreText()

        val optionButtons = listOf(btnOption1, btnOption2, btnOption3, btnOption4)

        for (i in optionButtons.indices) {
            optionButtons[i].setOnClickListener {
                checkAnswer(i)
            }
        }

        btnRestart.setOnClickListener {
            restartQuiz()
        }

        loadQuestion()
    }

    private fun loadQuestion() {
        cardQuiz.visibility = View.VISIBLE
        layoutResult.visibility = View.GONE

        val q = questions[currentQuestionIndex]
        tvProgress.text = "প্রশ্ন ${currentQuestionIndex + 1} / ${questions.size}"
        tvQuestion.text = q.questionText

        btnOption1.text = q.options[0]
        btnOption2.text = q.options[1]
        btnOption3.text = q.options[2]
        btnOption4.text = q.options[3]
    }

    private fun checkAnswer(selectedIndex: Int) {
        val q = questions[currentQuestionIndex]
        if (selectedIndex == q.correctIndex) {
            score++
        }

        currentQuestionIndex++
        if (currentQuestionIndex < questions.size) {
            loadQuestion()
        } else {
            showResult()
        }
    }

    private fun showResult() {
        cardQuiz.visibility = View.GONE
        layoutResult.visibility = View.VISIBLE
        tvFinalScore.text = "আপনার স্কোর: ${questions.size} এর মধ্যে $score"

        if (score > highScore) {
            highScore = score
            sharedPreferences.edit().putInt("HIGH_SCORE", highScore).apply()
            updateHighScoreText()
        }
    }

    private fun restartQuiz() {
        currentQuestionIndex = 0
        score = 0
        loadQuestion()
    }

    private fun updateHighScoreText() {
        tvHighScore.text = "সর্বোচ্চ স্কোর: $highScore"
    }
}