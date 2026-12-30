package com.novaapp.mcacbeaee

import android.app.DatePickerDialog
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.content.ContextCompat
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : AppCompatActivity() {

    private lateinit var dataManager: DataManager
    private lateinit var contentContainer: FrameLayout
    private val currencyFmt = DecimalFormat("#,##0.00")
    private var currentTab = 0 // 0: Home, 1: History, 2: Add, 3: Report, 4: Settings
    private var filterCategory = "All"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        dataManager = DataManager(this)

        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(ContextCompat.getColor(this@MainActivity, R.color.bg_light))
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        contentContainer = FrameLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        }
        rootLayout.addView(contentContainer)

        // Custom Bottom Navigation
        val bottomNav = buildBottomNav()
        rootLayout.addView(bottomNav)

        setContentView(rootLayout)

        showScreen(0)
    }

    private fun isBangla(): Boolean = dataManager.language == "BN"

    private fun t(en: String, bn: String): String = if (isBangla()) bn else en

    private fun formatAmount(amount: Double): String {
        return "৳" + currencyFmt.format(amount)
    }

    private fun showScreen(index: Int) {
        currentTab = index
        contentContainer.removeAllViews()
        when (index) {
            0 -> renderHomeScreen()
            1 -> renderHistoryScreen()
            2 -> showAddDialog()
            3 -> renderReportScreen()
            4 -> renderSettingsScreen()
        }
    }

    // ==========================================
    // 1. HOME SCREEN
    // ==========================================
    private fun renderHomeScreen() {
        val scroll = ScrollView(this).apply {
            layoutParams = FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT)
            isFillViewport = true
        }

        val mainCol = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(16), dp(16), dp(24))
        }

        // Header
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, 0, 0, dp(14))
        }

        val avatar = TextView(this).apply {
            text = dataManager.userName.firstOrNull()?.uppercase() ?: "A"
            textSize = 20f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            val sz = dp(44)
            layoutParams = LinearLayout.LayoutParams(sz, sz)
            background = ContextCompat.getDrawable(this@MainActivity, R.drawable.bg_circle_fab)
        }

        val titleCol = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                marginStart = dp(12)
            }
        }

        val greetingTv = TextView(this).apply {
            val greet = if (isBangla()) "শুভ সকাল, ${dataManager.userName}" else "Good morning, ${dataManager.userName}"
            text = greet
            textSize = 18f
            setTextColor(ContextCompat.getColor(context, R.color.text_primary))
            setTypeface(null, Typeface.BOLD)
        }

        val dateFmt = SimpleDateFormat("EEEE, d MMMM", Locale.ENGLISH)
        val dateTv = TextView(this).apply {
            text = dateFmt.format(Date())
            textSize = 12f
            setTextColor(ContextCompat.getColor(context, R.color.text_secondary))
        }

        titleCol.addView(greetingTv)
        titleCol.addView(dateTv)

        val hishabBadge = TextView(this).apply {
            text = "Hishab ৳"
            textSize = 13f
            setTypeface(null, Typeface.BOLD)
            setTextColor(ContextCompat.getColor(context, R.color.primary_dark))
            setPadding(dp(10), dp(6), dp(10), dp(6))
            background = ContextCompat.getDrawable(this@MainActivity, R.drawable.bg_chip_unselected)
        }

        header.addView(avatar)
        header.addView(titleCol)
        header.addView(hishabBadge)
        mainCol.addView(header)

        // Calculate Data
        val transactions = dataManager.getAllTransactions()
        val sdfDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val todayStr = sdfDate.format(Date())
        val currentMonth = SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(Date())

        var totalIncome = 0.0
        var totalExpense = 0.0
        var monthIncome = 0.0
        var monthExpense = 0.0
        var todayExpense = 0.0

        for (t in transactions) {
            if (t.type == "INCOME") {
                totalIncome += t.amount
                if (t.date.startsWith(currentMonth)) monthIncome += t.amount
            } else {
                totalExpense += t.amount
                if (t.date.startsWith(currentMonth)) monthExpense += t.amount
                if (t.date == todayStr) todayExpense += t.amount
            }
        }
        val totalBalance = totalIncome - totalExpense

        // Balance Card (Dark Green Gradient Card)
        val balanceCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = ContextCompat.getDrawable(this@MainActivity, R.drawable.bg_balance_card)
            setPadding(dp(20), dp(20), dp(20), dp(20))
            elevation = dp(6).toFloat()
        }

        val balLabel = TextView(this).apply {
            text = t("Total Balance", "মোট ব্যালেন্স").uppercase()
            textSize = 12f
            setTextColor(Color.parseColor("#D1FAE5"))
            letterSpacing = 0.05f
        }
        val balAmount = TextView(this).apply {
            text = formatAmount(totalBalance)
            textSize = 30f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
            setPadding(0, dp(4), 0, dp(14))
        }

        val splitRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            weightSum = 2f
        }

        val incBox = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }
        val incTitle = TextView(this).apply {
            text = "↓ " + t("This Month Income", "এই মাসের আয়")
            textSize = 12f
            setTextColor(Color.parseColor("#A7F3D0"))
        }
        val incVal = TextView(this).apply {
            text = formatAmount(monthIncome)
            textSize = 16f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
        }
        incBox.addView(incTitle)
        incBox.addView(incVal)

        val expBox = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }
        val expTitle = TextView(this).apply {
            text = "↑ " + t("This Month Expense", "এই মাসের ব্যয়")
            textSize = 12f
            setTextColor(Color.parseColor("#FECACA"))
        }
        val expVal = TextView(this).apply {
            text = formatAmount(monthExpense)
            textSize = 16f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
        }
        expBox.addView(expTitle)
        expBox.addView(expVal)

        splitRow.addView(incBox)
        splitRow.addView(expBox)

        balanceCard.addView(balLabel)
        balanceCard.addView(balAmount)
        balanceCard.addView(splitRow)
        mainCol.addView(balanceCard)

        // Spending Today & Weekly Chart Section
        val spendCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = ContextCompat.getDrawable(this@MainActivity, R.drawable.bg_rounded_card)
            setPadding(dp(16), dp(16), dp(16), dp(16))
            val lp = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            lp.topMargin = dp(16)
            layoutParams = lp
        }

        val spendRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val spendLeft = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }
        val spendSub = TextView(this).apply {
            text = t("Today's Spending", "আজকের খরচ")
            textSize = 13f
            setTextColor(ContextCompat.getColor(context, R.color.text_secondary))
        }
        val spendVal = TextView(this).apply {
            text = formatAmount(todayExpense)
            textSize = 22f
            setTypeface(null, Typeface.BOLD)
            setTextColor(ContextCompat.getColor(context, R.color.text_primary))
        }
        spendLeft.addView(spendSub)
        spendLeft.addView(spendVal)

        val budgetInfo = TextView(this).apply {
            val pct = if (dataManager.budgetLimit > 0) ((monthExpense / dataManager.budgetLimit) * 100).toInt() else 0
            text = t("Budget: $pct% used", "বাজেটের $pct% শেষ")
            textSize = 12f
            setTypeface(null, Typeface.BOLD)
            setTextColor(if (pct > 90) ContextCompat.getColor(context, R.color.expense_red) else ContextCompat.getColor(context, R.color.emerald))
            setPadding(dp(10), dp(6), dp(10), dp(6))
            background = ContextCompat.getDrawable(this@MainActivity, R.drawable.bg_chip_unselected)
        }
        spendRow.addView(spendLeft)
        spendRow.addView(budgetInfo)
        spendCard.addView(spendRow)

        // Mini Weekly Activity Bar visual
        val barContainer = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(70)).apply {
                topMargin = dp(14)
            }
            gravity = Gravity.BOTTOM
            weightSum = 7f
        }

        val days = listOf("Sat", "Sun", "Mon", "Tue", "Wed", "Thu", "Fri")
        val heights = listOf(35, 60, 40, 85, 45, 95, 50)
        for (i in 0..6) {
            val barCol = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER_HORIZONTAL or Gravity.BOTTOM
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f)
            }
            val barView = View(this).apply {
                val h = dp((heights[i] * 0.45).toInt())
                layoutParams = LinearLayout.LayoutParams(dp(14), h)
                background = ContextCompat.getDrawable(this@MainActivity, R.drawable.bg_chip_selected)
                if (i == 3) {
                    backgroundTintList = ColorStateList.valueOf(Color.parseColor("#059669"))
                } else {
                    backgroundTintList = ColorStateList.valueOf(Color.parseColor("#A7F3D0"))
                }
            }
            val dayLabel = TextView(this).apply {
                text = days[i]
                textSize = 10f
                setTextColor(ContextCompat.getColor(context, R.color.text_secondary))
                setPadding(0, dp(4), 0, 0)
            }
            barCol.addView(barView)
            barCol.addView(dayLabel)
            barContainer.addView(barCol)
        }
        spendCard.addView(barContainer)
        mainCol.addView(spendCard)

        // Category filter chips
        val filterScroll = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                topMargin = dp(16)
            }
        }
        val chipRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        val cats = listOf("All", "Food", "Transport", "Shopping", "Bills", "Health", "Other")
        for (cat in cats) {
            val chip = TextView(this).apply {
                text = cat
                textSize = 13f
                setPadding(dp(14), dp(8), dp(14), dp(8))
                val isSelected = (filterCategory == cat)
                background = ContextCompat.getDrawable(
                    this@MainActivity,
                    if (isSelected) R.drawable.bg_chip_selected else R.drawable.bg_chip_unselected
                )
                setTextColor(if (isSelected) Color.WHITE else ContextCompat.getColor(context, R.color.text_primary))
                setTypeface(null, if (isSelected) Typeface.BOLD else Typeface.NORMAL)
                setOnClickListener {
                    filterCategory = cat
                    renderHomeScreen()
                }
            }
            val lpChip = LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            lpChip.marginEnd = dp(8)
            chipRow.addView(chip, lpChip)
        }
        filterScroll.addView(chipRow)
        mainCol.addView(filterScroll)

        // Recent Transactions Title
        val sectionTitle = TextView(this).apply {
            text = t("Recent Transactions", "সাম্প্রতিক লেনদেন")
            textSize = 16f
            setTypeface(null, Typeface.BOLD)
            setTextColor(ContextCompat.getColor(context, R.color.text_primary))
            setPadding(0, dp(18), 0, dp(8))
        }
        mainCol.addView(sectionTitle)

        // Filter transactions
        val displayList = if (filterCategory == "All") transactions else transactions.filter { it.category.equals(filterCategory, ignoreCase = true) }
        val recent = displayList.take(10)

        if (recent.isEmpty()) {
            val emptyTv = TextView(this).apply {
                text = t("No transactions found", "কোন লেনদেন নেই")
                textSize = 14f
                setTextColor(ContextCompat.getColor(context, R.color.text_muted))
                setPadding(0, dp(20), 0, dp(20))
                gravity = Gravity.CENTER
            }
            mainCol.addView(emptyTv)
        } else {
            for (tx in recent) {
                mainCol.addView(createTransactionRow(tx))
            }
        }

        scroll.addView(mainCol)
        contentContainer.addView(scroll)
    }

    private fun createTransactionRow(tx: TransactionItem): View {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = ContextCompat.getDrawable(this@MainActivity, R.drawable.bg_rounded_card)
            setPadding(dp(14), dp(12), dp(14), dp(12))
            val lp = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            lp.topMargin = dp(8)
            layoutParams = lp
        }

        // Category icon avatar
        val iconBadge = TextView(this).apply {
            text = getCategoryIcon(tx.category, tx.type)
            textSize = 14f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            val sz = dp(40)
            layoutParams = LinearLayout.LayoutParams(sz, sz)
            background = ContextCompat.getDrawable(this@MainActivity, R.drawable.bg_circle_fab)
            val color = if (tx.type == "INCOME") Color.parseColor("#10B981") else getCatColor(tx.category)
            backgroundTintList = ColorStateList.valueOf(color)
        }

        val detailsCol = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                marginStart = dp(12)
            }
        }

        val catText = TextView(this).apply {
            text = tx.category
            textSize = 15f
            setTypeface(null, Typeface.BOLD)
            setTextColor(ContextCompat.getColor(context, R.color.text_primary))
        }

        val noteText = TextView(this).apply {
            text = if (tx.note.isNotEmpty()) "${tx.date} • ${tx.note}" else tx.date
            textSize = 12f
            setTextColor(ContextCompat.getColor(context, R.color.text_secondary))
        }
        detailsCol.addView(catText)
        detailsCol.addView(noteText)

        val amountText = TextView(this).apply {
            val prefix = if (tx.type == "INCOME") "+ " else "- "
            text = prefix + formatAmount(tx.amount)
            textSize = 15f
            setTypeface(null, Typeface.BOLD)
            setTextColor(
                if (tx.type == "INCOME") ContextCompat.getColor(context, R.color.income_green)
                else ContextCompat.getColor(context, R.color.expense_red)
            )
        }

        card.addView(iconBadge)
        card.addView(detailsCol)
        card.addView(amountText)

        card.setOnClickListener {
            showEditDeleteDialog(tx)
        }
        return card
    }

    private fun getCategoryIcon(category: String, type: String): String {
        if (type == "INCOME") return "৳"
        return when (category.lowercase()) {
            "food" -> "🍽️"
            "transport" -> "🚌"
            "shopping" -> "🛍️"
            "bills" -> "💡"
            "mobile recharge" -> "📱"
            "health" -> "💊"
            else -> "📦"
        }
    }

    private fun getCatColor(cat: String): Int {
        return when (cat.lowercase()) {
            "food" -> Color.parseColor("#EA580C")
            "transport" -> Color.parseColor("#2563EB")
            "shopping" -> Color.parseColor("#9333EA")
            "bills" -> Color.parseColor("#D97706")
            "mobile recharge" -> Color.parseColor("#0284C7")
            "health" -> Color.parseColor("#E11D48")
            else -> Color.parseColor("#4B5563")
        }
    }

    // ==========================================
    // 2. HISTORY SCREEN (Grouped by date)
    // ==========================================
    private fun renderHistoryScreen() {
        val scroll = ScrollView(this).apply {
            layoutParams = FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT)
            isFillViewport = true
        }
        val mainCol = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(16), dp(16), dp(24))
        }

        val title = TextView(this).apply {
            text = t("Transaction History", "লেনদেনের ইতিহাস")
            textSize = 22f
            setTypeface(null, Typeface.BOLD)
            setTextColor(ContextCompat.getColor(context, R.color.text_primary))
            setPadding(0, dp(8), 0, dp(16))
        }
        mainCol.addView(title)

        val list = dataManager.getAllTransactions()
        if (list.isEmpty()) {
            val empty = TextView(this).apply {
                text = t("No transactions saved yet.", "কোন লেনদেন রেকর্ড করা হয়নি।")
                textSize = 15f
                setTextColor(ContextCompat.getColor(context, R.color.text_muted))
                gravity = Gravity.CENTER
                setPadding(0, dp(40), 0, dp(40))
            }
            mainCol.addView(empty)
        } else {
            val grouped = list.groupBy { it.date }
            for ((date, txs) in grouped) {
                val dateHeader = TextView(this).apply {
                    text = date
                    textSize = 13f
                    setTypeface(null, Typeface.BOLD)
                    setTextColor(ContextCompat.getColor(context, R.color.primary_dark))
                    setPadding(dp(4), dp(12), dp(4), dp(4))
                }
                mainCol.addView(dateHeader)
                for (tx in txs) {
                    mainCol.addView(createTransactionRow(tx))
                }
            }
        }
        scroll.addView(mainCol)
        contentContainer.addView(scroll)
    }

    // ==========================================
    // 3. REPORT SCREEN (Category summary)
    // ==========================================
    private fun renderReportScreen() {
        val scroll = ScrollView(this).apply {
            layoutParams = FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT)
            isFillViewport = true
        }
        val mainCol = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(16), dp(16), dp(24))
        }

        val title = TextView(this).apply {
            text = t("Monthly Expense Report", "মাসিক খরচের হিসাব")
            textSize = 22f
            setTypeface(null, Typeface.BOLD)
            setTextColor(ContextCompat.getColor(context, R.color.text_primary))
            setPadding(0, dp(8), 0, dp(16))
        }
        mainCol.addView(title)

        val txs = dataManager.getAllTransactions().filter { it.type == "EXPENSE" }
        val catMap = mutableMapOf<String, Double>()
        var totalExp = 0.0
        for (tx in txs) {
            val c = catMap.getOrDefault(tx.category, 0.0) + tx.amount
            catMap[tx.category] = c
            totalExp += tx.amount
        }

        val summaryCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = ContextCompat.getDrawable(this@MainActivity, R.drawable.bg_balance_card)
            setPadding(dp(20), dp(20), dp(20), dp(20))
        }
        val sumTitle = TextView(this).apply {
            text = t("Total Expenses Recorded", "মোট খরচের হিসাব")
            textSize = 13f
            setTextColor(Color.parseColor("#D1FAE5"))
        }
        val sumAmount = TextView(this).apply {
            text = formatAmount(totalExp)
            textSize = 28f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
            setPadding(0, dp(4), 0, 0)
        }
        summaryCard.addView(sumTitle)
        summaryCard.addView(sumAmount)
        mainCol.addView(summaryCard)

        val breakdownTitle = TextView(this).apply {
            text = t("Expense by Category", "খাতভিত্তিক ব্যয়")
            textSize = 16f
            setTypeface(null, Typeface.BOLD)
            setTextColor(ContextCompat.getColor(context, R.color.text_primary))
            setPadding(0, dp(24), 0, dp(12))
        }
        mainCol.addView(breakdownTitle)

        if (catMap.isEmpty()) {
            val empty = TextView(this).apply {
                text = t("No expense data available", "কোন ব্যয়ের তথ্য নেই")
                textSize = 14f
                setTextColor(ContextCompat.getColor(context, R.color.text_muted))
                gravity = Gravity.CENTER
                setPadding(0, dp(30), 0, 0)
            }
            mainCol.addView(empty)
        } else {
            for ((category, amount) in catMap.toList().sortedByDescending { it.second }) {
                val pct = if (totalExp > 0) ((amount / totalExp) * 100).toInt() else 0
                val row = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    background = ContextCompat.getDrawable(this@MainActivity, R.drawable.bg_rounded_card)
                    setPadding(dp(14), dp(12), dp(14), dp(12))
                    val lp = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
                    lp.topMargin = dp(8)
                    layoutParams = lp
                }

                val topTextRow = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                }
                val name = TextView(this).apply {
                    text = "$category ($pct%)"
                    textSize = 14f
                    setTypeface(null, Typeface.BOLD)
                    setTextColor(ContextCompat.getColor(context, R.color.text_primary))
                    layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                }
                val amt = TextView(this).apply {
                    text = formatAmount(amount)
                    textSize = 14f
                    setTypeface(null, Typeface.BOLD)
                    setTextColor(ContextCompat.getColor(context, R.color.expense_red))
                }
                topTextRow.addView(name)
                topTextRow.addView(amt)

                // Progress Bar representation
                val progressBg = FrameLayout(this).apply {
                    layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(8)).apply {
                        topMargin = dp(8)
                    }
                    background = ContextCompat.getDrawable(this@MainActivity, R.drawable.bg_chip_unselected)
                }
                val progressFill = View(this).apply {
                    layoutParams = FrameLayout.LayoutParams((resources.displayMetrics.widthPixels * 0.8 * (pct / 100.0)).toInt().coerceAtLeast(dp(6)), dp(8))
                    background = ContextCompat.getDrawable(this@MainActivity, R.drawable.bg_chip_selected)
                    backgroundTintList = ColorStateList.valueOf(getCatColor(category))
                }
                progressBg.addView(progressFill)

                row.addView(topTextRow)
                row.addView(progressBg)
                mainCol.addView(row)
            }
        }

        scroll.addView(mainCol)
        contentContainer.addView(scroll)
    }

    // ==========================================
    // 4. SETTINGS SCREEN
    // ==========================================
    private fun renderSettingsScreen() {
        val scroll = ScrollView(this).apply {
            layoutParams = FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT)
            isFillViewport = true
        }
        val mainCol = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(16), dp(16), dp(24))
        }

        val title = TextView(this).apply {
            text = t("Settings", "সেটিংস")
            textSize = 22f
            setTypeface(null, Typeface.BOLD)
            setTextColor(ContextCompat.getColor(context, R.color.text_primary))
            setPadding(0, dp(8), 0, dp(20))
        }
        mainCol.addView(title)

        // User Profile Name
        val nameLabel = TextView(this).apply {
            text = t("Your Name", "আপনার নাম")
            textSize = 14f
            setTypeface(null, Typeface.BOLD)
            setTextColor(ContextCompat.getColor(context, R.color.text_primary))
            setPadding(0, dp(8), 0, dp(4))
        }
        val nameInput = EditText(this).apply {
            setText(dataManager.userName)
            background = ContextCompat.getDrawable(this@MainActivity, R.drawable.bg_rounded_card)
            setPadding(dp(14), dp(12), dp(14), dp(12))
        }
        mainCol.addView(nameLabel)
        mainCol.addView(nameInput)

        // Monthly Budget Setting
        val budgetLabel = TextView(this).apply {
            text = t("Monthly Budget Limit (৳)", "মাসিক খরচের বাজেট (৳)")
            textSize = 14f
            setTypeface(null, Typeface.BOLD)
            setTextColor(ContextCompat.getColor(context, R.color.text_primary))
            setPadding(0, dp(16), 0, dp(4))
        }
        val budgetInput = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
            setText(dataManager.budgetLimit.toInt().toString())
            background = ContextCompat.getDrawable(this@MainActivity, R.drawable.bg_rounded_card)
            setPadding(dp(14), dp(12), dp(14), dp(12))
        }
        mainCol.addView(budgetLabel)
        mainCol.addView(budgetInput)

        // Language Setting
        val langLabel = TextView(this).apply {
            text = t("App Language", "অ্যাপের ভাষা")
            textSize = 14f
            setTypeface(null, Typeface.BOLD)
            setTextColor(ContextCompat.getColor(context, R.color.text_primary))
            setPadding(0, dp(16), 0, dp(8))
        }
        mainCol.addView(langLabel)

        val langGroup = RadioGroup(this).apply {
            orientation = RadioGroup.HORIZONTAL
        }
        val rbEn = RadioButton(this).apply {
            text = "English"
            isChecked = dataManager.language == "EN"
        }
        val rbBn = RadioButton(this).apply {
            text = "বাংলা (Bangla)"
            isChecked = dataManager.language == "BN"
            setPadding(dp(12), 0, 0, 0)
        }
        langGroup.addView(rbEn)
        langGroup.addView(rbBn)
        mainCol.addView(langGroup)

        // Save Button
        val saveBtn = Button(this).apply {
            text = t("Save Changes", "সংরক্ষণ করুন")
            setBackgroundColor(ContextCompat.getColor(context, R.color.emerald))
            setTextColor(Color.WHITE)
            setTypeface(null, Typeface.BOLD)
            val lp = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(48)).apply {
                topMargin = dp(24)
            }
            layoutParams = lp
            setOnClickListener {
                dataManager.userName = nameInput.text.toString().trim().ifEmpty { "Ahmed" }
                val newLimit = budgetInput.text.toString().toDoubleOrNull() ?: 20000.0
                dataManager.budgetLimit = newLimit
                dataManager.language = if (rbBn.isChecked) "BN" else "EN"
                Toast.makeText(this@MainActivity, t("Settings Saved!", "সেটিংস সংরক্ষিত হয়েছে!"), Toast.LENGTH_SHORT).show()
                showScreen(0)
            }
        }
        mainCol.addView(saveBtn)

        scroll.addView(mainCol)
        contentContainer.addView(scroll)
    }

    // ==========================================
    // 5. ADD TRANSACTION (INCOME / EXPENSE DIALOG)
    // ==========================================
    private fun showAddDialog() {
        val dialogView = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(16), dp(20), dp(16))
        }

        var isExpense = true

        val switchRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            weightSum = 2f
        }

        val btnExpense = Button(this).apply {
            text = t("Add Expense", "ব্যয় যোগ")
            setBackgroundColor(ContextCompat.getColor(context, R.color.emerald))
            setTextColor(Color.WHITE)
            layoutParams = LinearLayout.LayoutParams(0, dp(42), 1f)
        }

        val btnIncome = Button(this).apply {
            text = t("Add Income", "আয় যোগ")
            setBackgroundColor(Color.LTGRAY)
            setTextColor(Color.BLACK)
            layoutParams = LinearLayout.LayoutParams(0, dp(42), 1f).apply {
                marginStart = dp(6)
            }
        }
        switchRow.addView(btnExpense)
        switchRow.addView(btnIncome)
        dialogView.addView(switchRow)

        // Amount input
        val amountInput = EditText(this).apply {
            hint = t("Amount in ৳ (e.g. 500)", "টাকার পরিমাণ (যেমন ৫০০)")
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
            background = ContextCompat.getDrawable(this@MainActivity, R.drawable.bg_rounded_card)
            setPadding(dp(12), dp(12), dp(12), dp(12))
            val lp = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                topMargin = dp(14)
            }
            layoutParams = lp
        }
        dialogView.addView(amountInput)

        // Category spinner
        val expenseCats = arrayOf("Food", "Transport", "Shopping", "Bills", "Mobile Recharge", "Health", "Other")
        val incomeCats = arrayOf("Salary", "Business", "Freelancing", "Gift", "Other")

        val spinner = Spinner(this).apply {
            background = ContextCompat.getDrawable(this@MainActivity, R.drawable.bg_rounded_card)
            val lp = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(48)).apply {
                topMargin = dp(10)
            }
            layoutParams = lp
        }

        fun updateSpinnerAdapter() {
            val arr = if (isExpense) expenseCats else incomeCats
            val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, arr)
            spinner.adapter = adapter
        }
        updateSpinnerAdapter()
        dialogView.addView(spinner)

        btnExpense.setOnClickListener {
            isExpense = true
            btnExpense.setBackgroundColor(ContextCompat.getColor(this, R.color.emerald))
            btnExpense.setTextColor(Color.WHITE)
            btnIncome.setBackgroundColor(Color.LTGRAY)
            btnIncome.setTextColor(Color.BLACK)
            updateSpinnerAdapter()
        }

        btnIncome.setOnClickListener {
            isExpense = false
            btnIncome.setBackgroundColor(ContextCompat.getColor(this, R.color.emerald))
            btnIncome.setTextColor(Color.WHITE)
            btnExpense.setBackgroundColor(Color.LTGRAY)
            btnExpense.setTextColor(Color.BLACK)
            updateSpinnerAdapter()
        }

        // Date selection
        val sdfDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        var selectedDate = sdfDate.format(Date())

        val dateBtn = Button(this).apply {
            text = "${t("Date:", "তারিখ:")} $selectedDate"
            background = ContextCompat.getDrawable(this@MainActivity, R.drawable.bg_rounded_card)
            setTextColor(ContextCompat.getColor(context, R.color.text_primary))
            val lp = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                topMargin = dp(10)
            }
            layoutParams = lp
            setOnClickListener {
                val cal = Calendar.getInstance()
                DatePickerDialog(this@MainActivity, { _, year, month, dayOfMonth ->
                    selectedDate = String.format("%04d-%02d-%02d", year, month + 1, dayOfMonth)
                    text = "${t("Date:", "তারিখ:")} $selectedDate"
                }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
            }
        }
        dialogView.addView(dateBtn)

        // Note Input
        val noteInput = EditText(this).apply {
            hint = t("Note (optional)", "মন্তব্য (ঐচ্ছিক)")
            background = ContextCompat.getDrawable(this@MainActivity, R.drawable.bg_rounded_card)
            setPadding(dp(12), dp(12), dp(12), dp(12))
            val lp = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                topMargin = dp(10)
            }
            layoutParams = lp
        }
        dialogView.addView(noteInput)

        val dialog = AlertDialog.Builder(this)
            .setTitle(t("New Transaction", "নতুন লেনদেন"))
            .setView(dialogView)
            .setPositiveButton(t("Save", "সংরক্ষণ"), null)
            .setNegativeButton(t("Cancel", "বাতিল"), null)
            .create()

        dialog.show()

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            val amtStr = amountInput.text.toString().trim()
            val amt = amtStr.toDoubleOrNull()
            if (amt == null || amt <= 0) {
                Toast.makeText(this, t("Please enter a valid amount", "সঠিক টাকার পরিমাণ দিন"), Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val chosenCat = spinner.selectedItem?.toString() ?: "Other"
            val newTx = TransactionItem(
                id = UUID.randomUUID().toString(),
                type = if (isExpense) "EXPENSE" else "INCOME",
                amount = amt,
                category = chosenCat,
                date = selectedDate,
                note = noteInput.text.toString().trim(),
                timestamp = System.currentTimeMillis()
            )
            dataManager.addTransaction(newTx)
            dialog.dismiss()
            showScreen(currentTab)
        }
    }

    private fun showEditDeleteDialog(tx: TransactionItem) {
        val options = arrayOf(t("Edit Note & Amount", "সম্পাদনা"), t("Delete", "মুছে ফেলুন"))
        AlertDialog.Builder(this)
            .setTitle(tx.category + " - " + formatAmount(tx.amount))
            .setItems(options) { _, which ->
                if (which == 0) {
                    showEditTransactionDialog(tx)
                } else {
                    dataManager.deleteTransaction(tx.id)
                    Toast.makeText(this, t("Deleted", "মুছে ফেলা হয়েছে"), Toast.LENGTH_SHORT).show()
                    showScreen(currentTab)
                }
            }
            .setNegativeButton(t("Close", "বন্ধ"), null)
            .show()
    }

    private fun showEditTransactionDialog(tx: TransactionItem) {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(10), dp(20), dp(10))
        }

        val amtInput = EditText(this).apply {
            hint = t("Amount", "পরিমাণ")
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
            setText(tx.amount.toString())
            background = ContextCompat.getDrawable(this@MainActivity, R.drawable.bg_rounded_card)
            setPadding(dp(12), dp(12), dp(12), dp(12))
        }
        val noteInput = EditText(this).apply {
            hint = t("Note", "মন্তব্য")
            setText(tx.note)
            background = ContextCompat.getDrawable(this@MainActivity, R.drawable.bg_rounded_card)
            setPadding(dp(12), dp(12), dp(12), dp(12))
            val lp = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                topMargin = dp(10)
            }
            layoutParams = lp
        }
        layout.addView(amtInput)
        layout.addView(noteInput)

        AlertDialog.Builder(this)
            .setTitle(t("Edit Transaction", "লেনদেন সম্পাদনা"))
            .setView(layout)
            .setPositiveButton(t("Update", "আপডেট")) { _, _ ->
                val amt = amtInput.text.toString().toDoubleOrNull() ?: tx.amount
                val note = noteInput.text.toString().trim()
                val updated = tx.copy(amount = amt, note = note)
                dataManager.updateTransaction(updated)
                showScreen(currentTab)
            }
            .setNegativeButton(t("Cancel", "বাতিল"), null)
            .show()
    }

    // ==========================================
    // BOTTOM NAVIGATION BAR
    // ==========================================
    private fun buildBottomNav(): View {
        val nav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(Color.WHITE)
            elevation = dp(12).toFloat()
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(60)
            )
            gravity = Gravity.CENTER_VERTICAL
            weightSum = 5f
        }

        val items = listOf(
            Triple(0, "🏠", t("Home", "হোম")),
            Triple(1, "📋", t("History", "ইতিহাস")),
            Triple(2, "+", t("Add", "যোগ")),
            Triple(3, "📊", t("Report", "রিপোর্ট")),
            Triple(4, "⚙️", t("Settings", "সেটিংস"))
        )

        for (item in items) {
            val (idx, icon, label) = item
            val tabCol = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f)
                isClickable = true
                isFocusable = true
            }

            if (idx == 2) {
                // Central Elevated Floating Action Button
                val fab = TextView(this).apply {
                    text = "+"
                    textSize = 28f
                    setTextColor(Color.WHITE)
                    gravity = Gravity.CENTER
                    val sz = dp(46)
                    layoutParams = LinearLayout.LayoutParams(sz, sz)
                    background = ContextCompat.getDrawable(this@MainActivity, R.drawable.bg_circle_fab)
                    elevation = dp(4).toFloat()
                }
                tabCol.addView(fab)
            } else {
                val iconTv = TextView(this).apply {
                    text = icon
                    textSize = 18f
                    gravity = Gravity.CENTER
                }
                val labelTv = TextView(this).apply {
                    text = label
                    textSize = 10f
                    setTextColor(ContextCompat.getColor(context, R.color.text_secondary))
                    gravity = Gravity.CENTER
                }
                tabCol.addView(iconTv)
                tabCol.addView(labelTv)
            }

            tabCol.setOnClickListener {
                if (idx == 2) {
                    showAddDialog()
                } else {
                    showScreen(idx)
                }
            }
            nav.addView(tabCol)
        }
        return nav
    }

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()
}