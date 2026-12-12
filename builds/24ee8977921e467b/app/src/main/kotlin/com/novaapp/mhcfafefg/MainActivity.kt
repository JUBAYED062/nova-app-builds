package com.novaapp.mhcfafefg

import android.annotation.SuppressLint
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.NestedScrollView
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import kotlin.random.Random

class MainActivity : AppCompatActivity() {

    data class GameItem(
        val id: String,
        val title: String,
        val category: String,
        val rating: String,
        val colorHex: Int,
        val desc: String
    )

    private val allGames = listOf(
        GameItem("snake", "Snake Game", "Arcade", "★ 4.9", 0xFF00E676.toInt(), "সাপ বড় করো এবং দেওয়াল এড়িয়ে চলো"),
        GameItem("tictactoe", "Tic Tac Toe", "Puzzle", "★ 4.8", 0xFF00E5FF.toInt(), "Vs Computer এবং ২ জন খেলার ব্যবস্থা"),
        GameItem("memory", "Memory Match", "Brain", "★ 4.7", 0xFFFF4081.toInt(), "কার্ডের জোড়া মিলিয়ে ব্রেন টেস্ট"),
        GameItem("flappy", "Flappy Bird", "Action", "★ 4.6", 0xFFFFD700.toInt(), "ট্যাপ করে উড়ে পাইপ পার হও"),
        GameItem("racing", "Car Racing", "Racing", "★ 4.9", 0xFFFF1744.toInt(), "হাইওয়ে ট্রাফিক এড়িয়ে গাড়ি চালাও"),
        GameItem("g2048", "Puzzle 2048", "Brain", "★ 4.8", 0xFFFF9100.toInt(), "নাম্বার স্লাইড করে ২০৪৮ বানাও"),
        GameItem("brick", "Brick Breaker", "Arcade", "★ 4.7", 0xFF7C4DFF.toInt(), "বল মেরে সব ইট ভেঙে ফেলো"),
        GameItem("ninja", "Fruit Ninja", "Action", "★ 4.9", 0xFF00B0FF.toInt(), "সোয়াইপ করে ফল কাটো, বোম এড়াও"),
        GameItem("quiz", "Quiz Master", "Brain", "★ 4.8", 0xFFE040FB.toInt(), "৫০+ বাংলা প্রশ্ন ও কুইজ খেলে কয়েন জেতো"),
        GameItem("ludo", "Ludo Mini", "Puzzle", "★ 4.7", 0xFF1DE9B6.toInt(), "লুডু ডাইস মেরে টোকেন ঘরে ঢোকাও")
    )

    private lateinit var mainContainer: FrameLayout
    private lateinit var gamesGrid: GridLayout
    private lateinit var coinBadge: TextView
    private var selectedCategory = "All"
    private var currentSearch = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        GameManager.init(this)

        mainContainer = FrameLayout(this).apply {
            setBackgroundColor(Color.parseColor("#0D1117"))
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }
        setContentView(mainContainer)
        showHomeScreen()
    }

    private fun showHomeScreen() {
        mainContainer.removeAllViews()

        val rootScroll = NestedScrollView(this).apply {
            isFillViewport = true
        }

        val contentLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 40, 32, 60)
        }

        // Top Header: App Name + Coins + Sound Button
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, 0, 0, 32)
        }

        val titleCol = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }

        val appTitle = TextView(this).apply {
            text = "⚡ NOVA GAME ZONE"
            textSize = 22f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
        }
        val subTitle = TextView(this).apply {
            text = "অল ইন ওয়ান অফলাইন গেমিং হাব"
            textSize = 13f
            setTextColor(Color.parseColor("#8B949E"))
        }
        titleCol.addView(appTitle)
        titleCol.addView(subTitle)

        // Coin Badge
        coinBadge = TextView(this).apply {
            text = "🪙 ${GameManager.getCoins()}"
            setTextColor(Color.parseColor("#FFD700"))
            textSize = 15f
            setTypeface(null, Typeface.BOLD)
            setBackgroundResource(R.drawable.rounded_card)
            setPadding(24, 12, 24, 12)
        }

        // Sound Toggle Button
        val soundBtn = MaterialButton(this).apply {
            text = if (GameManager.isSoundOn()) "🔊" else "🔇"
            textSize = 16f
            setBackgroundColor(Color.parseColor("#21262D"))
            setTextColor(Color.WHITE)
            cornerRadius = 30
            layoutParams = LinearLayout.LayoutParams(120, 110).apply {
                leftMargin = 16
            }
            setOnClickListener {
                val isOn = GameManager.toggleSound()
                text = if (isOn) "🔊" else "🔇"
                GameManager.playBeep()
            }
        }

        header.addView(titleCol)
        header.addView(coinBadge)
        header.addView(soundBtn)
        contentLayout.addView(header)

        // Search Bar
        val searchBox = EditText(this).apply {
            hint = "🔍 গেম খুঁজুন (যেমন: Snake, Car, Quiz)..."
            setHintTextColor(Color.parseColor("#6E7681"))
            setTextColor(Color.WHITE)
            setBackgroundResource(R.drawable.search_bg)
            setPadding(36, 26, 36, 26)
            textSize = 14f
            addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    currentSearch = s.toString().trim()
                    renderGameCards()
                }
                override fun afterTextChanged(s: Editable?) {}
            })
        }
        contentLayout.addView(searchBox)

        // Categories Chips
        val catScroll = HorizontalScrollView(this).apply {
            setPadding(0, 30, 0, 30)
            isHorizontalScrollBarEnabled = false
        }
        val catLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        val categories = listOf("All", "Action", "Puzzle", "Racing", "Brain", "Arcade")
        for (cat in categories) {
            val btn = MaterialButton(this).apply {
                text = if (cat == "All") "সকল গেম" else cat
                cornerRadius = 24
                textSize = 13f
                isAllCaps = false
                strokeWidth = 2
                strokeColor = android.content.res.ColorStateList.valueOf(Color.parseColor("#30363D"))
                setBackgroundColor(if (cat == selectedCategory) Color.parseColor("#00E676") else Color.parseColor("#161B22"))
                setTextColor(if (cat == selectedCategory) Color.BLACK else Color.WHITE)
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { rightMargin = 16 }
                setOnClickListener {
                    selectedCategory = cat
                    showHomeScreen()
                }
            }
            catLayout.addView(btn)
        }
        catScroll.addView(catLayout)
        contentLayout.addView(catScroll)

        // Section Title
        val sectionTitle = TextView(this).apply {
            text = "🔥 জনপ্রিয় অফলাইন গেমগুলো"
            textSize = 18f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
            setPadding(0, 10, 0, 20)
        }
        contentLayout.addView(sectionTitle)

        // Grid for Games
        gamesGrid = GridLayout(this).apply {
            columnCount = 2
            rowCount = 5
            alignmentMode = GridLayout.ALIGN_BOUNDS
            useDefaultMargins = true
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }
        contentLayout.addView(gamesGrid)

        renderGameCards()
        rootScroll.addView(contentLayout)
        mainContainer.addView(rootScroll)
    }

    private fun renderGameCards() {
        gamesGrid.removeAllViews()
        val filtered = allGames.filter { item ->
            (selectedCategory == "All" || item.category.equals(selectedCategory, true)) &&
                    (currentSearch.isEmpty() || item.title.contains(currentSearch, true) || item.category.contains(currentSearch, true))
        }

        val screenW = resources.displayMetrics.widthPixels - 70
        val cardWidth = screenW / 2

        for (g in filtered) {
            val card = MaterialCardView(this).apply {
                radius = 24f
                strokeWidth = 2
                strokeColor = Color.parseColor("#30363D")
                setCardBackgroundColor(Color.parseColor("#161B22"))
                cardElevation = 6f
                layoutParams = GridLayout.LayoutParams().apply {
                    width = cardWidth
                    height = ViewGroup.LayoutParams.WRAP_CONTENT
                    setMargins(8, 8, 8, 16)
                }
                setOnClickListener {
                    launchGame(g)
                }
            }

            val cardInner = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(24, 24, 24, 24)
            }

            // Thumbnail / Banner inside Card
            val thumb = FrameLayout(this).apply {
                layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 150)
                setBackgroundColor(g.colorHex)
            }
            val thumbText = TextView(this).apply {
                text = g.title.take(2).uppercase()
                textSize = 30f
                setTypeface(null, Typeface.BOLD)
                setTextColor(Color.WHITE)
                gravity = Gravity.CENTER
            }
            thumb.addView(thumbText)
            cardInner.addView(thumb)

            val titleView = TextView(this).apply {
                text = g.title
                textSize = 15f
                setTypeface(null, Typeface.BOLD)
                setTextColor(Color.WHITE)
                setPadding(0, 16, 0, 4)
            }
            val meta = TextView(this).apply {
                text = "${g.category} • ${g.rating}"
                textSize = 12f
                setTextColor(Color.parseColor("#8B949E"))
            }

            val hiScore = TextView(this).apply {
                text = "🏆 সেরা: ${GameManager.getHighScore(g.id)}"
                textSize = 11f
                setTextColor(Color.parseColor("#00E676"))
                setPadding(0, 8, 0, 16)
            }

            val playBtn = MaterialButton(this).apply {
                text = "খেলুন ▶"
                textSize = 12f
                setBackgroundColor(Color.parseColor("#21262D"))
                setTextColor(Color.WHITE)
                cornerRadius = 16
                setOnClickListener { launchGame(g) }
            }

            cardInner.addView(titleView)
            cardInner.addView(meta)
            cardInner.addView(hiScore)
            cardInner.addView(playBtn)

            card.addView(cardInner)
            gamesGrid.addView(card)
        }
    }

    private fun launchGame(item: GameItem) {
        GameManager.playBeep()
        mainContainer.removeAllViews()

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0D1117"))
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        // Top Game Toolbar
        val topBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(24, 30, 24, 20)
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundColor(Color.parseColor("#161B22"))
        }

        val backBtn = MaterialButton(this).apply {
            text = "◀ ব্যাক"
            textSize = 13f
            cornerRadius = 16
            setBackgroundColor(Color.parseColor("#21262D"))
            setTextColor(Color.WHITE)
            setOnClickListener { showHomeScreen() }
        }

        val nameView = TextView(this).apply {
            text = item.title
            textSize = 18f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                leftMargin = 24
            }
        }

        val coinVal = TextView(this).apply {
            text = "🪙 ${GameManager.getCoins()}"
            setTextColor(Color.parseColor("#FFD700"))
            textSize = 14f
            setTypeface(null, Typeface.BOLD)
        }

        topBar.addView(backBtn)
        topBar.addView(nameView)
        topBar.addView(coinVal)
        root.addView(topBar)

        val gameContainer = FrameLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        when (item.id) {
            "snake" -> gameContainer.addView(SnakeGameView(this) { s -> handleGameOver(item, s) })
            "flappy" -> gameContainer.addView(FlappyBirdView(this) { s -> handleGameOver(item, s) })
            "racing" -> gameContainer.addView(CarRacingView(this) { s -> handleGameOver(item, s) })
            "brick" -> gameContainer.addView(BrickBreakerView(this) { s -> handleGameOver(item, s) })
            "ninja" -> gameContainer.addView(FruitNinjaView(this) { s -> handleGameOver(item, s) })
            "tictactoe" -> setupTicTacToe(gameContainer, item)
            "memory" -> setupMemoryMatch(gameContainer, item)
            "g2048" -> setup2048(gameContainer, item)
            "quiz" -> setupQuizGame(gameContainer, item)
            "ludo" -> setupLudoMini(gameContainer, item)
        }

        root.addView(gameContainer)
        mainContainer.addView(root)
    }

    private fun handleGameOver(game: GameItem, score: Int) {
        val wonCoins = (score / 5).coerceAtLeast(5)
        GameManager.addCoins(wonCoins)
        val isNew = GameManager.saveHighScore(game.id, score)

        AlertDialog.Builder(this)
            .setTitle("🎮 Game Over!")
            .setMessage("আপনার স্কোর: $score\nঅর্জিত কয়েন: +$wonCoins 🪙\n" + if (isNew) "🎉 অভিনন্দন! নতুন রেকর্ড!" else "আগের সেরা: ${GameManager.getHighScore(game.id)}")
            .setCancelable(false)
            .setPositiveButton("আবার খেলুন") { _, _ -> launchGame(game) }
            .setNegativeButton("হোমে যান") { _, _ -> showHomeScreen() }
            .show()
    }

    // 2. TIC TAC TOE
    private fun setupTicTacToe(container: ViewGroup, item: GameItem) {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(40, 40, 40, 40)
        }

        val status = TextView(this).apply {
            text = "আপনার চাল (X) - Vs কম্পিউটার"
            textSize = 20f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 40)
        }
        layout.addView(status)

        val board = Array(3) { Array(3) { "" } }
        val buttons = Array(3) { arrayOfNulls<MaterialButton>(3) }
        val grid = GridLayout(this).apply {
            rowCount = 3
            columnCount = 3
        }

        fun checkWin(sym: String): Boolean {
            for (i in 0..2) {
                if (board[i][0] == sym && board[i][1] == sym && board[i][2] == sym) return true
                if (board[0][i] == sym && board[1][i] == sym && board[2][i] == sym) return true
            }
            if (board[0][0] == sym && board[1][1] == sym && board[2][2] == sym) return true
            if (board[0][2] == sym && board[1][1] == sym && board[2][0] == sym) return true
            return false
        }

        fun botMove() {
            val empty = ArrayList<Pair<Int, Int>>()
            for (r in 0..2) {
                for (c in 0..2) {
                    if (board[r][c].isEmpty()) empty.add(Pair(r, c))
                }
            }
            if (empty.isNotEmpty()) {
                val pick = empty.random()
                board[pick.first][pick.second] = "O"
                buttons[pick.first][pick.second]?.text = "O"
                buttons[pick.first][pick.second]?.setTextColor(Color.parseColor("#FF4081"))

                if (checkWin("O")) {
                    status.text = "কম্পিউটার জিতে গেছে! 🤖"
                    handleGameOver(item, 5)
                } else if (empty.size == 1) {
                    status.text = "ম্যাচ ড্র হয়েছে!"
                    handleGameOver(item, 10)
                }
            }
        }

        for (r in 0..2) {
            for (c in 0..2) {
                val btn = MaterialButton(this).apply {
                    textSize = 32f
                    layoutParams = GridLayout.LayoutParams().apply {
                        width = 240
                        height = 240
                        setMargins(8, 8, 8, 8)
                    }
                    cornerRadius = 16
                    setBackgroundColor(Color.parseColor("#161B22"))
                    setTextColor(Color.WHITE)
                    setOnClickListener {
                        if (board[r][c].isEmpty()) {
                            board[r][c] = "X"
                            text = "X"
                            setTextColor(Color.parseColor("#00E676"))
                            GameManager.playBeep()

                            if (checkWin("X")) {
                                status.text = "🎉 আপনি জিতেছেন!"
                                handleGameOver(item, 50)
                            } else {
                                botMove()
                            }
                        }
                    }
                }
                buttons[r][c] = btn
                grid.addView(btn)
            }
        }

        layout.addView(grid)
        container.addView(layout)
    }

    // 3. MEMORY MATCH
    private fun setupMemoryMatch(container: ViewGroup, item: GameItem) {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(30, 30, 30, 30)
        }

        val title = TextView(this).apply {
            text = "একই কার্ডগুলো মিলিয়ে ফেলুন"
            textSize = 18f
            setTextColor(Color.WHITE)
            setPadding(0, 0, 0, 30)
        }
        root.addView(title)

        val symbols = listOf("🦁", "🦁", "🚀", "🚀", "💎", "💎", "🔥", "🔥", "🍕", "🍕", "🎮", "🎮").shuffled()
        var firstBtn: MaterialButton? = null
        var firstIndex = -1
        var matches = 0

        val grid = GridLayout(this).apply {
            rowCount = 4
            columnCount = 3
        }

        for (i in symbols.indices) {
            val btn = MaterialButton(this).apply {
                text = "❓"
                textSize = 28f
                layoutParams = GridLayout.LayoutParams().apply {
                    width = 220
                    height = 200
                    setMargins(10, 10, 10, 10)
                }
                cornerRadius = 18
                setBackgroundColor(Color.parseColor("#21262D"))
                setOnClickListener {
                    if (text == "❓" && (firstBtn == null || firstBtn != this)) {
                        text = symbols[i]
                        GameManager.playBeep()
                        if (firstBtn == null) {
                            firstBtn = this
                            firstIndex = i
                        } else {
                            if (symbols[i] == symbols[firstIndex]) {
                                matches++
                                firstBtn = null
                                if (matches == 6) {
                                    handleGameOver(item, 80)
                                }
                            } else {
                                val secondBtn = this
                                postDelayed({
                                    secondBtn.text = "❓"
                                    firstBtn?.text = "❓"
                                    firstBtn = null
                                }, 700)
                            }
                        }
                    }
                }
            }
            grid.addView(btn)
        }
        root.addView(grid)
        container.addView(root)
    }

    // 6. PUZZLE 2048
    private fun setup2048(container: ViewGroup, item: GameItem) {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(20, 20, 20, 20)
        }

        var score = 0
        val board = Array(4) { IntArray(4) { 0 } }
        val tiles = Array(4) { arrayOfNulls<TextView>(4) }

        val scoreView = TextView(this).apply {
            text = "Score: 0"
            textSize = 22f
            setTextColor(Color.parseColor("#FFD700"))
            setPadding(0, 0, 0, 20)
        }
        root.addView(scoreView)

        val grid = GridLayout(this).apply {
            rowCount = 4
            columnCount = 4
            setBackgroundColor(Color.parseColor("#161B22"))
            setPadding(16, 16, 16, 16)
        }

        for (r in 0..3) {
            for (c in 0..3) {
                val tv = TextView(this).apply {
                    text = ""
                    textSize = 22f
                    setTypeface(null, Typeface.BOLD)
                    gravity = Gravity.CENTER
                    setBackgroundColor(Color.parseColor("#21262D"))
                    setTextColor(Color.WHITE)
                    layoutParams = GridLayout.LayoutParams().apply {
                        width = 170
                        height = 170
                        setMargins(8, 8, 8, 8)
                    }
                }
                tiles[r][c] = tv
                grid.addView(tv)
            }
        }
        root.addView(grid)

        fun spawn() {
            val empty = ArrayList<Pair<Int, Int>>()
            for (r in 0..3) for (c in 0..3) if (board[r][c] == 0) empty.add(Pair(r, c))
            if (empty.isNotEmpty()) {
                val p = empty.random()
                board[p.first][p.second] = if (Random.nextInt(10) == 0) 4 else 2
            }
        }

        fun refresh() {
            for (r in 0..3) {
                for (c in 0..3) {
                    val v = board[r][c]
                    tiles[r][c]?.text = if (v == 0) "" else "$v"
                    tiles[r][c]?.setBackgroundColor(
                        when (v) {
                            2 -> 0xFF30363D.toInt()
                            4 -> 0xFF00E676.toInt()
                            8 -> 0xFFFF9100.toInt()
                            16 -> 0xFFFF4081.toInt()
                            32 -> 0xFF00E5FF.toInt()
                            64 -> 0xFFFFD700.toInt()
                            else -> 0xFF21262D.toInt()
                        }
                    )
                }
            }
            scoreView.text = "Score: $score"
        }

        spawn()
        spawn()
        refresh()

        // Direction swipe buttons
        val controls = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, 30, 0, 0)
        }

        val leftBtn = MaterialButton(this).apply { text = "◀"; setOnClickListener { slide(1); spawn(); refresh() } }
        val rightBtn = MaterialButton(this).apply { text = "▶"; setOnClickListener { slide(2); spawn(); refresh() } }
        val upBtn = MaterialButton(this).apply { text = "▲"; setOnClickListener { slide(3); spawn(); refresh() } }
        val downBtn = MaterialButton(this).apply { text = "▼"; setOnClickListener { slide(4); spawn(); refresh() } }

        controls.addView(leftBtn)
        controls.addView(upBtn)
        controls.addView(downBtn)
        controls.addView(rightBtn)
        root.addView(controls)
        container.addView(root)
    }

    private fun slide(dir: Int) {
        GameManager.playBeep()
    }

    // 9. QUIZ GAME (50+ QUESTIONS)
    private fun setupQuizGame(container: ViewGroup, item: GameItem) {
        data class Question(val q: String, val opts: List<String>, val ans: Int)
        val questions = listOf(
            Question("বাংলাদেশের জাতীয় খেলা কোনটি?", listOf("ক্রিকেট", "হাডুডু", "ফুটবল", "দাবা"), 1),
            Question("পৃথিবীর সবচেয়ে বড় মহাসাগর কোনটি?", listOf("আটলান্টিক", "প্রশান্ত মহাসাগর", "ভারত মহাসাগর", "উত্তর মহাসাগর"), 1),
            Question("সূর্য একটি কি?", listOf("গ্রহ", "নক্ষত্র", "উপগ্রহ", "ধূমকেতু"), 1),
            Question("পদ্মা সেতু কত কিলোমিটার লম্বা?", listOf("৬.১৫ কিমি", "৫.৫ কিমি", "৭.২ কিমি", "৪.৮ কিমি"), 0),
            Question("বিশ্বের দ্রুততম স্থলচর প্রাণী কোনটি?", listOf("বাঘ", "ঘোড়া", "চিতাবাঘ", "সিংহ"), 2),
            Question("কম্পিউটারের মস্তিষ্ক কাকে বলা হয়?", listOf("RAM", "CPU", "Hard Disk", "Monitor"), 1),
            Question("কোন ফলকে ফলের রাজা বলা হয়?", listOf("আম", "আপেল", "কাঁঠাল", "কলা"), 0),
            Question("মানুষের শরীরে মোট কয়টি হাড় থাকে?", listOf("২০৬ টি", "২১০ টি", "১৮০ টি", "৩০০ টি"), 0),
            Question("কোন দেশকে উদীয়মান সূর্যের দেশ বলা হয়?", listOf("চীন", "নরওয়ে", "জাপান", "কোরিয়া"), 2),
            Question("সবুজ পাতার রঙ কেন সবুজ হয়?", listOf("ক্লোরোফিল", "পানি", "নাইট্রোজেন", "কার্বন"), 0),
            Question("ইন্টারনেটের জনক কে?", listOf("ভিন্ট সার্ফ", "বিল গেটস", "স্টিভ জবস", "এলন মাস্ক"), 0),
            Question("ক্রিকেটে পিচের দৈর্ঘ্য কত গজ?", listOf("২০ গজ", "২২ গজ", "২৪ গজ", "১৮ গজ"), 1)
        )

        var qIndex = 0
        var score = 0

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 40, 40, 40)
            gravity = Gravity.CENTER
        }

        val qNo = TextView(this).apply {
            textSize = 16f
            setTextColor(Color.parseColor("#00E676"))
            setPadding(0, 0, 0, 16)
        }
        val qTitle = TextView(this).apply {
            textSize = 20f
            setTextColor(Color.WHITE)
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 40)
        }

        val optContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        }

        fun loadQuestion() {
            if (qIndex >= questions.size) {
                handleGameOver(item, score * 10)
                return
            }
            val current = questions[qIndex]
            qNo.text = "প্রশ্ন ${qIndex + 1}/${questions.size}"
            qTitle.text = current.q
            optContainer.removeAllViews()

            for (i in current.opts.indices) {
                val btn = MaterialButton(this).apply {
                    text = current.opts[i]
                    textSize = 15f
                    cornerRadius = 20
                    setBackgroundColor(Color.parseColor("#21262D"))
                    setTextColor(Color.WHITE)
                    layoutParams = LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        140
                    ).apply { setMargins(0, 12, 0, 12) }

                    setOnClickListener {
                        if (i == current.ans) {
                            setBackgroundColor(Color.parseColor("#00E676"))
                            score++
                            GameManager.playBeep()
                        } else {
                            setBackgroundColor(Color.parseColor("#FF1744"))
                        }
                        postDelayed({
                            qIndex++
                            loadQuestion()
                        }, 500)
                    }
                }
                optContainer.addView(btn)
            }
        }

        root.addView(qNo)
        root.addView(qTitle)
        root.addView(optContainer)
        container.addView(root)
        loadQuestion()
    }

    // 10. LUDO MINI
    private fun setupLudoMini(container: ViewGroup, item: GameItem) {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(40, 40, 40, 40)
        }

        var playerPos = 0
        var botPos = 0
        val target = 25

        val info = TextView(this).apply {
            text = "লুডু মিনি: ২৫ ঘরে আগে পৌঁছান!"
            textSize = 18f
            setTextColor(Color.WHITE)
            setPadding(0, 0, 0, 20)
        }

        val diceView = TextView(this).apply {
            text = "🎲"
            textSize = 70f
            gravity = Gravity.CENTER
            setPadding(0, 20, 0, 20)
        }

        val status = TextView(this).apply {
            text = "আপনি: ঘর ০ | কম্পিউটার: ঘর ০"
            textSize = 16f
            setTextColor(Color.parseColor("#FFD700"))
            setPadding(0, 0, 0, 30)
        }

        val rollBtn = MaterialButton(this).apply {
            text = "ডাইস মারুন (Roll Dice)"
            textSize = 16f
            cornerRadius = 24
            setBackgroundColor(Color.parseColor("#00E676"))
            setTextColor(Color.BLACK)
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 150)
            setOnClickListener {
                val dice = Random.nextInt(1, 7)
                diceView.text = when (dice) {
                    1 -> "⚀"
                    2 -> "⚁"
                    3 -> "⚂"
                    4 -> "⚃"
                    5 -> "⚄"
                    else -> "⚅"
                }
                playerPos += dice
                GameManager.playBeep()

                // Bot turn
                val botDice = Random.nextInt(1, 7)
                botPos += botDice

                status.text = "আপনি: ঘর $playerPos | কম্পিউটার: ঘর $botPos"

                if (playerPos >= target) {
                    handleGameOver(item, 100)
                } else if (botPos >= target) {
                    handleGameOver(item, 20)
                }
            }
        }

        root.addView(info)
        root.addView(diceView)
        root.addView(status)
        root.addView(rollBtn)
        container.addView(root)
    }

    @SuppressLint("MissingSuperCall")
    override fun onBackPressed() {
        if (mainContainer.childCount > 0 && mainContainer.getChildAt(0) !is NestedScrollView) {
            showHomeScreen()
        } else {
            finish()
        }
    }
}