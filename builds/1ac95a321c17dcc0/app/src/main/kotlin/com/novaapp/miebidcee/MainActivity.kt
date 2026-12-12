package com.novaapp.miebidcee

import android.animation.ObjectAnimator
import android.app.Dialog
import android.content.Context
import android.content.SharedPreferences
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.InputType
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    private lateinit var prefs: SharedPreferences
    private lateinit var rootLayout: LinearLayout
    private lateinit var contentFrame: FrameLayout
    private lateinit var bottomNav: LinearLayout

    private var activeThemeColor: Int = Color.parseColor("#7C3AED")
    private val navItems = ArrayList<Pair<String, TextView>>()

    data class QuizQuestion(
        val question: String,
        val options: List<String>,
        val answerIndex: Int
    )

    private data class CategoryItem(
        val title: String,
        val subtitle: String,
        val icon: String,
        val accentColor: Int,
        val onClick: () -> Unit
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = getSharedPreferences("nova_app_prefs", Context.MODE_PRIVATE)
        activeThemeColor = prefs.getInt("theme_color", Color.parseColor("#7C3AED"))

        buildMainInterface()
        showHomeView()
    }

    private fun dp(dp: Int): Int =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dp.toFloat(), resources.displayMetrics).toInt()

    private fun buildMainInterface() {
        rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(ContextCompat.getColor(context, R.color.bg_dark))
            layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        }

        contentFrame = FrameLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f)
        }
        rootLayout.addView(contentFrame)

        buildBottomNavigation()
        setContentView(rootLayout)
    }

    private fun buildBottomNavigation() {
        bottomNav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(ContextCompat.getColor(context, R.color.nav_bg))
            setPadding(dp(16), dp(10), dp(16), dp(12))
            elevation = dp(16).toFloat()
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        }

        val tabs = listOf(
            Triple("হোম", "🏠", 0),
            Triple("ফেভারিট", "⭐", 1),
            Triple("প্রোফাইল", "👤", 2)
        )

        navItems.clear()
        for (tab in tabs) {
            val tabView = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                isClickable = true
                isFocusable = true
            }

            val iconView = TextView(this).apply {
                text = tab.second
                textSize = 20f
                gravity = Gravity.CENTER
            }

            val labelView = TextView(this).apply {
                text = tab.first
                textSize = 12f
                typeface = Typeface.DEFAULT_BOLD
                gravity = Gravity.CENTER
                setTextColor(if (tab.third == 0) activeThemeColor else ContextCompat.getColor(context, R.color.text_muted))
                setPadding(0, dp(4), 0, 0)
            }

            tabView.addView(iconView)
            tabView.addView(labelView)

            tabView.setOnClickListener {
                animateClick(tabView)
                highlightTab(tab.third)
                when (tab.third) {
                    0 -> showHomeView()
                    1 -> showFavoritesView()
                    2 -> showProfileView()
                }
            }

            navItems.add(Pair(tab.first, labelView))
            bottomNav.addView(tabView)
        }

        rootLayout.addView(bottomNav)
    }

    private fun highlightTab(selectedIndex: Int) {
        for (i in 0 until navItems.size) {
            if (i == selectedIndex) {
                navItems[i].second.setTextColor(activeThemeColor)
            } else {
                navItems[i].second.setTextColor(ContextCompat.getColor(this, R.color.text_muted))
            }
        }
    }

    private fun showHomeView() {
        contentFrame.removeAllViews()

        val homeScrollView = ScrollView(this).apply {
            layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
            isVerticalScrollBarEnabled = false
        }

        val homeContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(24), dp(16), dp(24))
            layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        }

        val headerCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(24), dp(22), dp(24))
            background = ContextCompat.getDrawable(context, R.drawable.bg_gradient_header)
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        }

        val titleView = TextView(this).apply {
            text = "এক অ্যাপ, হাজারো আইডিয়া"
            textSize = 22f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
        }

        val subTitleView = TextView(this).apply {
            text = "দেখে নিন এই অ্যাপ কি কি বানাতে পারে"
            textSize = 14f
            setTextColor(Color.parseColor("#E0E7FF"))
            setPadding(0, dp(6), 0, 0)
        }

        headerCard.addView(titleView)
        headerCard.addView(subTitleView)
        homeContainer.addView(headerCard)

        val sectionLabel = TextView(this).apply {
            text = "ক্যাটাগরি সমূহ"
            textSize = 16f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(ContextCompat.getColor(context, R.color.white))
            setPadding(dp(4), dp(22), 0, dp(12))
        }
        homeContainer.addView(sectionLabel)

        val categories = listOf(
            CategoryItem("ক্যালকুলেটর", "যোগ, বিয়োগ, গুণ, ভাগ", "🔢", Color.parseColor("#7C3AED")) { openCalculatorDialog() },
            CategoryItem("টু-ডু লিস্ট", "টাস্ক যোগ ও ডিলিট করুন", "✅", Color.parseColor("#3B82F6")) { openTodoListDialog() },
            CategoryItem("নোটপ্যাড", "নোট লিখুন ও সেভ করুন", "📝", Color.parseColor("#EC4899")) { openNotesDialog() },
            CategoryItem("কাউন্টার", "ক্লিক করে সংখ্যা বাড়ান", "⏱️", Color.parseColor("#10B981")) { openCounterDialog() },
            CategoryItem("কুইজ গেম", "৫টি প্রশ্ন ও লাইভ স্কোর", "🏆", Color.parseColor("#F59E0B")) { openQuizDialog() },
            CategoryItem("কালার প্যালেট", "অ্যাপের রঙ পরিবর্তন", "🎨", Color.parseColor("#06B6D4")) { openColorPaletteDialog() }
        )

        for (i in categories.indices step 2) {
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                    setMargins(0, 0, 0, dp(12))
                }
            }

            row.addView(createCategoryCard(categories[i]))

            if (i + 1 < categories.size) {
                val spacer = View(this).apply {
                    layoutParams = LinearLayout.LayoutParams(dp(12), ViewGroup.LayoutParams.MATCH_PARENT)
                }
                row.addView(spacer)
                row.addView(createCategoryCard(categories[i + 1]))
            }

            homeContainer.addView(row)
        }

        homeScrollView.addView(homeContainer)
        contentFrame.addView(homeScrollView)
    }

    private fun createCategoryCard(item: CategoryItem): View {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(18), dp(16), dp(18))
            background = ContextCompat.getDrawable(context, R.drawable.bg_card_rounded)
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            isClickable = true
            isFocusable = true
        }

        val iconBadge = TextView(this).apply {
            text = item.icon
            textSize = 22f
            gravity = Gravity.CENTER
            val size = dp(46)
            layoutParams = LinearLayout.LayoutParams(size, size).apply {
                setMargins(0, 0, 0, dp(12))
            }
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.argb(45, Color.red(item.accentColor), Color.green(item.accentColor), Color.blue(item.accentColor)))
                setStroke(dp(1), item.accentColor)
            }
        }

        val title = TextView(this).apply {
            text = item.title
            textSize = 15f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
        }

        val subtitle = TextView(this).apply {
            text = item.subtitle
            textSize = 11f
            setTextColor(ContextCompat.getColor(context, R.color.text_muted))
            setPadding(0, dp(4), 0, 0)
        }

        card.addView(iconBadge)
        card.addView(title)
        card.addView(subtitle)

        card.setOnClickListener {
            animateClick(card)
            item.onClick()
        }

        return card
    }

    private fun createBaseDialog(): Dialog {
        val dialog = Dialog(this)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        return dialog
    }

    private fun openCalculatorDialog() {
        val dialog = createBaseDialog()
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(20), dp(20), dp(20))
            background = ContextCompat.getDrawable(context, R.drawable.bg_dialog_rounded)
        }

        val title = TextView(this).apply {
            text = "🔢 স্মার্ট ক্যালকুলেটর"
            textSize = 18f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
        }
        container.addView(title)

        val display = TextView(this).apply {
            text = "0"
            textSize = 32f
            gravity = Gravity.END
            setTextColor(Color.WHITE)
            typeface = Typeface.MONOSPACE
            setPadding(dp(14), dp(18), dp(14), dp(18))
            background = ContextCompat.getDrawable(context, R.drawable.bg_card_rounded)
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                setMargins(0, dp(16), 0, dp(16))
            }
        }
        container.addView(display)

        var firstOperand = 0.0
        var currentOp = ""
        var isNewOp = true

        val grid = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        }

        val buttons = arrayOf(
            arrayOf("C", "⌫", "%", "/"),
            arrayOf("7", "8", "9", "*"),
            arrayOf("4", "5", "6", "-"),
            arrayOf("1", "2", "3", "+"),
            arrayOf("0", ".", "=")
        )

        for (rowButtons in buttons) {
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                    setMargins(0, 0, 0, dp(8))
                }
            }

            for (label in rowButtons) {
                val weight = if (label == "=") 2f else 1f
                val btn = Button(this).apply {
                    text = label
                    textSize = 18f
                    setTextColor(Color.WHITE)
                    layoutParams = LinearLayout.LayoutParams(0, dp(50), weight).apply {
                        setMargins(dp(3), 0, dp(3), 0)
                    }
                    val isOp = label in listOf("/", "*", "-", "+", "=")
                    background = GradientDrawable().apply {
                        shape = GradientDrawable.RECTANGLE
                        cornerRadius = dp(12).toFloat()
                        setColor(if (isOp) activeThemeColor else Color.parseColor("#252843"))
                    }
                    setOnClickListener {
                        when (label) {
                            "C" -> {
                                display.text = "0"
                                firstOperand = 0.0
                                currentOp = ""
                                isNewOp = true
                            }
                            "⌫" -> {
                                if (display.text.length > 1) {
                                    display.text = display.text.substring(0, display.text.length - 1)
                                } else {
                                    display.text = "0"
                                    isNewOp = true
                                }
                            }
                            "+", "-", "*", "/" -> {
                                firstOperand = display.text.toString().toDoubleOrNull() ?: 0.0
                                currentOp = label
                                isNewOp = true
                            }
                            "=" -> {
                                val secondOperand = display.text.toString().toDoubleOrNull() ?: 0.0
                                val result = when (currentOp) {
                                    "+" -> firstOperand + secondOperand
                                    "-" -> firstOperand - secondOperand
                                    "*" -> firstOperand * secondOperand
                                    "/" -> if (secondOperand != 0.0) firstOperand / secondOperand else Double.NaN
                                    else -> secondOperand
                                }
                                display.text = if (result.isNaN()) "ত্রুটি" else if (result % 1.0 == 0.0) result.toLong().toString() else "%.4f".format(result)
                                isNewOp = true
                                currentOp = ""
                            }
                            "%" -> {
                                val v = (display.text.toString().toDoubleOrNull() ?: 0.0) / 100.0
                                display.text = v.toString()
                                isNewOp = true
                            }
                            else -> {
                                if (isNewOp || display.text == "0") {
                                    display.text = label
                                    isNewOp = false
                                } else {
                                    display.append(label)
                                }
                            }
                        }
                    }
                }
                row.addView(btn)
            }
            grid.addView(row)
        }

        container.addView(grid)
        dialog.setContentView(container)
        dialog.show()
    }

    private fun openTodoListDialog() {
        val dialog = createBaseDialog()
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(20), dp(20), dp(20))
            background = ContextCompat.getDrawable(context, R.drawable.bg_dialog_rounded)
        }

        val header = TextView(this).apply {
            text = "✅ টু-ডু লিস্ট"
            textSize = 18f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
        }
        container.addView(header)

        val inputRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                setMargins(0, dp(14), 0, dp(14))
            }
        }

        val input = EditText(this).apply {
            hint = "নতুন টাস্ক লিখুন..."
            setHintTextColor(Color.GRAY)
            setTextColor(Color.WHITE)
            textSize = 14f
            background = ContextCompat.getDrawable(context, R.drawable.bg_card_rounded)
            setPadding(dp(12), dp(10), dp(12), dp(10))
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                setMargins(0, 0, dp(8), 0)
            }
        }

        val addBtn = Button(this).apply {
            text = "যোগ"
            setTextColor(Color.WHITE)
            background = GradientDrawable().apply {
                cornerRadius = dp(10).toFloat()
                setColor(activeThemeColor)
            }
        }
        inputRow.addView(input)
        inputRow.addView(addBtn)
        container.addView(inputRow)

        val listScroll = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(220))
        }

        val listContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        listScroll.addView(listContainer)
        container.addView(listScroll)

        val tasksPref = prefs.getString("todo_items", "বই পড়া,মার্কেট যাওয়া,কোডিং অনুশীলন") ?: ""
        val taskList = ArrayList(tasksPref.split(",").filter { it.isNotBlank() })

        fun saveTasks() {
            prefs.edit().putString("todo_items", taskList.joinToString(",")).apply()
        }

        fun refreshList() {
            listContainer.removeAllViews()
            if (taskList.isEmpty()) {
                val empty = TextView(this).apply {
                    text = "কোন টাস্ক নেই! নতুন টাস্ক যোগ করুন।"
                    setTextColor(Color.GRAY)
                    textSize = 13f
                    setPadding(0, dp(20), 0, dp(20))
                    gravity = Gravity.CENTER
                }
                listContainer.addView(empty)
                return
            }

            for ((idx, task) in taskList.withIndex()) {
                val itemRow = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    setPadding(dp(10), dp(8), dp(10), dp(8))
                    background = ContextCompat.getDrawable(context, R.drawable.bg_card_rounded)
                    layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                        setMargins(0, dp(4), 0, dp(4))
                    }
                }

                val cb = CheckBox(this).apply {
                    buttonTintList = ContextCompat.getColorStateList(context, R.color.cyan_accent)
                }

                val text = TextView(this).apply {
                    this.text = task
                    setTextColor(Color.WHITE)
                    textSize = 14f
                    layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                        setMargins(dp(6), 0, dp(6), 0)
                    }
                }

                cb.setOnCheckedChangeListener { _, isChecked ->
                    if (isChecked) {
                        text.paint.isStrikeThruText = true
                        text.setTextColor(Color.GRAY)
                    } else {
                        text.paint.isStrikeThruText = false
                        text.setTextColor(Color.WHITE)
                    }
                    text.invalidate()
                }

                val deleteBtn = TextView(this).apply {
                    this.text = "🗑️"
                    textSize = 16f
                    setPadding(dp(6), dp(6), dp(6), dp(6))
                    setOnClickListener {
                        taskList.removeAt(idx)
                        saveTasks()
                        refreshList()
                    }
                }

                itemRow.addView(cb)
                itemRow.addView(text)
                itemRow.addView(deleteBtn)
                listContainer.addView(itemRow)
            }
        }

        addBtn.setOnClickListener {
            val text = input.text.toString().trim()
            if (text.isNotEmpty()) {
                taskList.add(0, text)
                saveTasks()
                input.setText("")
                refreshList()
            }
        }

        refreshList()
        dialog.setContentView(container)
        dialog.show()
    }

    private fun openNotesDialog() {
        val dialog = createBaseDialog()
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(20), dp(20), dp(20))
            background = ContextCompat.getDrawable(context, R.drawable.bg_dialog_rounded)
        }

        val header = TextView(this).apply {
            text = "📝 দ্রুত নোটপ্যাড"
            textSize = 18f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
        }
        container.addView(header)

        val noteInput = EditText(this).apply {
            hint = "এখানে আপনার ভাবনা লিখুন..."
            setHintTextColor(Color.GRAY)
            setTextColor(Color.WHITE)
            textSize = 14f
            gravity = Gravity.TOP or Gravity.START
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE
            background = ContextCompat.getDrawable(context, R.drawable.bg_card_rounded)
            setPadding(dp(14), dp(14), dp(14), dp(14))
            setText(prefs.getString("saved_quick_note", ""))
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(180)).apply {
                setMargins(0, dp(14), 0, dp(14))
            }
        }
        container.addView(noteInput)

        val saveBtn = Button(this).apply {
            text = "সংরক্ষণ করুন"
            setTextColor(Color.WHITE)
            background = GradientDrawable().apply {
                cornerRadius = dp(12).toFloat()
                setColor(activeThemeColor)
            }
            setOnClickListener {
                val savedText = noteInput.text.toString()
                prefs.edit().putString("saved_quick_note", savedText).apply()
                Toast.makeText(this@MainActivity, "নোট সংরক্ষিত হয়েছে!", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            }
        }
        container.addView(saveBtn)

        dialog.setContentView(container)
        dialog.show()
    }

    private fun openCounterDialog() {
        val dialog = createBaseDialog()
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(20), dp(20), dp(20), dp(20))
            background = ContextCompat.getDrawable(context, R.drawable.bg_dialog_rounded)
        }

        val header = TextView(this).apply {
            text = "⏱️ ডিজিটাল কাউন্টার"
            textSize = 18f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
        }
        container.addView(header)

        var count = prefs.getInt("counter_val", 0)

        val counterDisplay = TextView(this).apply {
            text = count.toString()
            textSize = 48f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(ContextCompat.getColor(context, R.color.emerald_accent))
            gravity = Gravity.CENTER
            setPadding(0, dp(24), 0, dp(24))
        }
        container.addView(counterDisplay)

        val btnRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        }

        val btnMinus = Button(this).apply {
            text = "-১"
            textSize = 16f
            setTextColor(Color.WHITE)
            layoutParams = LinearLayout.LayoutParams(0, dp(48), 1f).apply {
                setMargins(dp(4), 0, dp(4), 0)
            }
            background = GradientDrawable().apply {
                cornerRadius = dp(10).toFloat()
                setColor(Color.parseColor("#EF4444"))
            }
            setOnClickListener {
                if (count > 0) count--
                counterDisplay.text = count.toString()
                prefs.edit().putInt("counter_val", count).apply()
            }
        }

        val btnReset = Button(this).apply {
            text = "রিসেট"
            textSize = 14f
            setTextColor(Color.WHITE)
            layoutParams = LinearLayout.LayoutParams(0, dp(48), 1f).apply {
                setMargins(dp(4), 0, dp(4), 0)
            }
            background = GradientDrawable().apply {
                cornerRadius = dp(10).toFloat()
                setColor(Color.parseColor("#374151"))
            }
            setOnClickListener {
                count = 0
                counterDisplay.text = "0"
                prefs.edit().putInt("counter_val", count).apply()
            }
        }

        val btnPlus = Button(this).apply {
            text = "+১"
            textSize = 16f
            setTextColor(Color.WHITE)
            layoutParams = LinearLayout.LayoutParams(0, dp(48), 1f).apply {
                setMargins(dp(4), 0, dp(4), 0)
            }
            background = GradientDrawable().apply {
                cornerRadius = dp(10).toFloat()
                setColor(ContextCompat.getColor(context, R.color.emerald_accent))
            }
            setOnClickListener {
                count++
                counterDisplay.text = count.toString()
                prefs.edit().putInt("counter_val", count).apply()
            }
        }

        btnRow.addView(btnMinus)
        btnRow.addView(btnReset)
        btnRow.addView(btnPlus)
        container.addView(btnRow)

        dialog.setContentView(container)
        dialog.show()
    }

    private fun openQuizDialog() {
        val dialog = createBaseDialog()
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(20), dp(20), dp(20))
            background = ContextCompat.getDrawable(context, R.drawable.bg_dialog_rounded)
        }

        val questions = listOf(
            QuizQuestion("বাংলাদেশের জাতীয় ফুল কোনটি?", listOf("গোলাপ", "শাপলা", "বেলি", "সূর্যমুখী"), 1),
            QuizQuestion("পৃথিবীর বৃহত্তম মহাসাগর কোনটি?", listOf("আটলান্টিক", "প্রশান্ত", "ভারত", "উত্তর"), 1),
            QuizQuestion("সূর্যের সবচেয়ে নিকটতম গ্রহ কোনটি?", listOf("শুক্র", "মঙ্গল", "বুধ", "বৃহস্পতি"), 2),
            QuizQuestion("কম্পিউটারের মস্তিষ্ক কাকে বলা হয়?", listOf("RAM", "ROM", "CPU", "GPU"), 2),
            QuizQuestion("পদ্মা সেতু কত কিলোমিটার দীর্ঘ?", listOf("৬.১৫ কিমি", "৫.৮ কিমি", "৭.২ কিমি", "৪.৯ কিমি"), 0)
        )

        var curIndex = 0
        var score = 0

        val qNumber = TextView(this).apply {
            textSize = 12f
            setTextColor(ContextCompat.getColor(context, R.color.text_muted))
        }
        val qTitle = TextView(this).apply {
            textSize = 17f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            setPadding(0, dp(4), 0, dp(16))
        }

        val optionsLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        container.addView(qNumber)
        container.addView(qTitle)
        container.addView(optionsLayout)

        fun loadQuestion(idx: Int) {
            optionsLayout.removeAllViews()
            if (idx >= questions.size) {
                qNumber.text = "ফলাফল"
                qTitle.text = "অভিনন্দন! আপনার স্কোর: $score / ${questions.size}"
                val restartBtn = Button(this).apply {
                    text = "আবার খেলুন"
                    setTextColor(Color.WHITE)
                    background = GradientDrawable().apply {
                        cornerRadius = dp(12).toFloat()
                        setColor(activeThemeColor)
                    }
                    setOnClickListener {
                        score = 0
                        loadQuestion(0)
                    }
                }
                optionsLayout.addView(restartBtn)
                return
            }

            val q = questions[idx]
            qNumber.text = "প্রশ্ন ${idx + 1} / ${questions.size}"
            qTitle.text = q.question

            for ((optIdx, option) in q.options.withIndex()) {
                val btn = Button(this).apply {
                    text = option
                    textSize = 14f
                    setTextColor(Color.WHITE)
                    background = GradientDrawable().apply {
                        cornerRadius = dp(10).toFloat()
                        setColor(Color.parseColor("#232742"))
                        setStroke(dp(1), Color.parseColor("#373E68"))
                    }
                    layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                        setMargins(0, dp(4), 0, dp(4))
                    }
                    setOnClickListener {
                        if (optIdx == q.answerIndex) {
                            score++
                            Toast.makeText(this@MainActivity, "সঠিক উত্তর! 🎉", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(this@MainActivity, "ভুল উত্তর! ❌", Toast.LENGTH_SHORT).show()
                        }
                        curIndex = idx + 1
                        loadQuestion(curIndex)
                    }
                }
                optionsLayout.addView(btn)
            }
        }

        loadQuestion(0)
        dialog.setContentView(container)
        dialog.show()
    }

    private fun openColorPaletteDialog() {
        val dialog = createBaseDialog()
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(20), dp(20), dp(20))
            background = ContextCompat.getDrawable(context, R.drawable.bg_dialog_rounded)
        }

        val header = TextView(this).apply {
            text = "🎨 থিম ও রঙ নির্বাচন"
            textSize = 18f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            setPadding(0, 0, 0, dp(14))
        }
        container.addView(header)

        val colors = listOf(
            Pair("বেগুনি (ডিফল্ট)", "#7C3AED"),
            Pair("নীল", "#3B82F6"),
            Pair("গোলাপী", "#EC4899"),
            Pair("সবুজ", "#10B981"),
            Pair("সায়ান", "#06B6D4"),
            Pair("কমলা", "#F59E0B")
        )

        for (item in colors) {
            val colorVal = Color.parseColor(item.second)
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(12), dp(10), dp(12), dp(10))
                background = ContextCompat.getDrawable(context, R.drawable.bg_card_rounded)
                layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                    setMargins(0, dp(4), 0, dp(4))
                }
                isClickable = true
                isFocusable = true
            }

            val dot = View(this).apply {
                val size = dp(24)
                layoutParams = LinearLayout.LayoutParams(size, size).apply {
                    setMargins(0, 0, dp(12), 0)
                }
                background = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setColor(colorVal)
                }
            }

            val name = TextView(this).apply {
                text = item.first
                setTextColor(Color.WHITE)
                textSize = 15f
            }

            row.addView(dot)
            row.addView(name)

            row.setOnClickListener {
                activeThemeColor = colorVal
                prefs.edit().putInt("theme_color", activeThemeColor).apply()
                Toast.makeText(this@MainActivity, "রঙ পরিবর্তিত হয়েছে!", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
                highlightTab(0)
            }

            container.addView(row)
        }

        dialog.setContentView(container)
        dialog.show()
    }

    private fun showFavoritesView() {
        contentFrame.removeAllViews()

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(24), dp(20), dp(24))
            layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        }

        val title = TextView(this).apply {
            text = "⭐ সংরক্ষিত ও প্রিয়"
            textSize = 22f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            setPadding(0, 0, 0, dp(16))
        }
        layout.addView(title)

        val quickNote = prefs.getString("saved_quick_note", "") ?: ""
        val noteCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(16), dp(16), dp(16))
            background = ContextCompat.getDrawable(context, R.drawable.bg_card_rounded)
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                setMargins(0, 0, 0, dp(12))
            }
        }

        val noteHeader = TextView(this).apply {
            text = "সংরক্ষিত নোট:"
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(ContextCompat.getColor(context, R.color.cyan_accent))
            textSize = 14f
        }
        val noteContent = TextView(this).apply {
            text = if (quickNote.isNotBlank()) quickNote else "এখনো কোনো নোট সংরক্ষণ করা হয়নি।"
            setTextColor(Color.WHITE)
            textSize = 14f
            setPadding(0, dp(6), 0, 0)
        }
        noteCard.addView(noteHeader)
        noteCard.addView(noteContent)
        layout.addView(noteCard)

        val counterVal = prefs.getInt("counter_val", 0)
        val counterCard = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(16), dp(16), dp(16), dp(16))
            background = ContextCompat.getDrawable(context, R.drawable.bg_card_rounded)
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        }

        val counterInfo = TextView(this).apply {
            text = "সর্বশেষ কাউন্টার মান:"
            setTextColor(Color.WHITE)
            textSize = 14f
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }
        val counterValueText = TextView(this).apply {
            text = "$counterVal"
            textSize = 20f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(ContextCompat.getColor(context, R.color.emerald_accent))
        }

        counterCard.addView(counterInfo)
        counterCard.addView(counterValueText)
        layout.addView(counterCard)

        contentFrame.addView(layout)
    }

    private fun showProfileView() {
        contentFrame.removeAllViews()

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(20), dp(36), dp(20), dp(20))
            layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        }

        val avatar = TextView(this).apply {
            text = "🚀"
            textSize = 42f
            gravity = Gravity.CENTER
            val size = dp(90)
            layoutParams = LinearLayout.LayoutParams(size, size).apply {
                setMargins(0, 0, 0, dp(16))
            }
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(activeThemeColor)
            }
        }

        val name = TextView(this).apply {
            text = "ব্যবহারকারী প্রোফাইল"
            textSize = 20f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
        }

        val role = TextView(this).apply {
            text = "অফলাইন পাওয়ার ইউজার"
            textSize = 13f
            setTextColor(ContextCompat.getColor(context, R.color.text_muted))
            setPadding(0, dp(4), 0, dp(24))
        }

        val infoCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(16), dp(16), dp(16))
            background = ContextCompat.getDrawable(context, R.drawable.bg_card_rounded)
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        }

        val appVersion = TextView(this).apply {
            text = "ভার্সন: ১.০.০"
            setTextColor(Color.WHITE)
            textSize = 14f
            setPadding(0, dp(6), 0, dp(6))
        }

        val offlineState = TextView(this).apply {
            text = "স্ট্যাটাস: ১০০% অফলাইন ও নিরাপদ"
            setTextColor(ContextCompat.getColor(context, R.color.emerald_accent))
            textSize = 14f
            setPadding(0, dp(6), 0, dp(6))
        }

        infoCard.addView(appVersion)
        infoCard.addView(offlineState)

        layout.addView(avatar)
        layout.addView(name)
        layout.addView(role)
        layout.addView(infoCard)

        contentFrame.addView(layout)
    }

    private fun animateClick(v: View) {
        val scaleX = ObjectAnimator.ofFloat(v, "scaleX", 0.95f, 1f)
        val scaleY = ObjectAnimator.ofFloat(v, "scaleY", 0.95f, 1f)
        scaleX.duration = 100
        scaleY.duration = 100
        scaleX.start()
        scaleY.start()
    }
}