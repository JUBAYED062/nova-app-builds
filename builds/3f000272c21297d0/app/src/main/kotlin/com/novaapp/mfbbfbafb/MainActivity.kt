package com.novaapp.mfbbfbafb

import android.content.Context
import android.content.SharedPreferences
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import com.google.android.material.button.MaterialButton

class MainActivity : AppCompatActivity() {

    private lateinit var startContainer: LinearLayout
    private lateinit var quizContainer: ConstraintLayout
    private lateinit var resultContainer: LinearLayout

    private lateinit var textBestScore: TextView
    private lateinit var textProgress: TextView
    private lateinit var textQuestion: TextView
    private lateinit var textFinalScore: TextView

    private lateinit var btnStart: MaterialButton
    private lateinit var btnNext: MaterialButton
    private lateinit var btnPlayAgain: MaterialButton

    private lateinit var optionButtons: List<MaterialButton>

    private var currentQuestionIndex = 0
    private var score = 0
    private var selectedAnswerIndex = -1
    private var answered = false

    private lateinit var sharedPreferences: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        sharedPreferences = getSharedPreferences("quiz_prefs", Context.MODE_PRIVATE)

        initViews()
        setupListeners()
        updateBestScoreDisplay()
    }

    private fun initViews() {
        startContainer = findViewById(R.id.startContainer)
        quizContainer = findViewById(R.id.quizContainer)
        resultContainer = findViewById(R.id.resultContainer)

        textBestScore = findViewById(R.id.textBestScore)
        textProgress = findViewById(R.id.textProgress)
        textQuestion = findViewById(R.id.textQuestion)
        textFinalScore = findViewById(R.id.textFinalScore)

        btnStart = findViewById(R.id.btnStart)
        btnNext = findViewById(R.id.btnNext)
        btnPlayAgain = findViewById(R.id.btnPlayAgain)

        optionButtons = listOf(
            findViewById(R.id.btnOption1),
            findViewById(R.id.btnOption2),
            findViewById(R.id.btnOption3),
            findViewById(R.id.btnOption4)
        )
    }

    private fun setupListeners() {
        btnStart.setOnClickListener {
            startQuiz()
        }

        btnNext.setOnClickListener {
            currentQuestionIndex++
            if (currentQuestionIndex < QuizRepository.questions.size) {
                loadQuestion()
            } else {
                showResults()
            }
        }

        btnPlayAgain.setOnClickListener {
            startQuiz()
        }

        for (i in optionButtons.indices) {
            optionButtons[i].setOnClickListener {
                if (!answered) {
                    selectAnswer(i)
                }
            }
        }
    }

    private fun startQuiz() {
        currentQuestionIndex = 0
        score = 0
        startContainer.visibility = View.GONE
        resultContainer.visibility = View.GONE
        quizContainer.visibility = View.VISIBLE
        loadQuestion()
    }

    private fun loadQuestion() {
        answered = false
        selectedAnswerIndex = -1
        btnNext.visibility = View.INVISIBLE

        val question = QuizRepository.questions[currentQuestionIndex]
        textProgress.text = "Question ${currentQuestionIndex + 1}/${QuizRepository.questions.size}"
        textQuestion.text = question.text

        for (i in optionButtons.indices) {
            optionButtons[i].text = question.options[i]
            optionButtons[i].strokeColor = getColorStateList(R.color.primary)
            optionButtons[i].setTextColor(getColor(R.color.text_primary))
            optionButtons[i].isEnabled = true
        }
    }

    private fun selectAnswer(index: Int) {
        answered = true
        selectedAnswerIndex = index
        val question = QuizRepository.questions[currentQuestionIndex]

        if (index == question.correctIndex) {
            score++
            optionButtons[index].strokeColor = getColorStateList(android.R.color.holo_green_dark)
            optionButtons[index].setTextColor(Color.parseColor("#008000"))
        } else {
            optionButtons[index].strokeColor = getColorStateList(android.R.color.holo_red_dark)
            optionButtons[index].setTextColor(Color.parseColor("#FF0000"))
            
            // Highlight correct one too
            optionButtons[question.correctIndex].strokeColor = getColorStateList(android.R.color.holo_green_dark)
            optionButtons[question.correctIndex].setTextColor(Color.parseColor("#008000"))
        }

        for (button in optionButtons) {
            button.isEnabled = false
        }

        btnNext.visibility = View.VISIBLE
    }

    private fun showResults() {
        quizContainer.visibility = View.GONE
        resultContainer.visibility = View.VISIBLE

        textFinalScore.text = "Votre Score : $score / ${QuizRepository.questions.size}"

        val bestScore = sharedPreferences.getInt("best_score", 0)
        if (score > bestScore) {
            sharedPreferences.edit().putInt("best_score", score).apply()
        }
        updateBestScoreDisplay()
    }

    private fun updateBestScoreDisplay() {
        val bestScore = sharedPreferences.getInt("best_score", 0)
        textBestScore.text = "Meilleur Score : $bestScore / ${QuizRepository.questions.size}"
    }
}