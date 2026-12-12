package com.novaapp.meajdcjab

import android.app.AlertDialog
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : AppCompatActivity() {

    private lateinit var expenseManager: ExpenseManager
    private val expenseList = mutableListOf<ExpenseItem>()
    private lateinit var tvTotalExpense: TextView
    private lateinit var listContainer: LinearLayout
    private lateinit var tvEmpty: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        expenseManager = ExpenseManager(this)

        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(resources.getColor(R.color.bg_light))
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        // Header Toolbar
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(resources.getColor(R.color.primary))
            setPadding(40, 48, 40, 48)
            elevation = 6f
        }
        val headerTitle = TextView(this).apply {
            text = "দৈনিক খরচের হিসাব"
            textSize = 20f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
        }
        header.addView(headerTitle)
        rootLayout.addView(header)

        // Summary Card
        val summaryCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundResource(R.drawable.bg_card)
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(32, 32, 32, 16)
            }
            layoutParams = params
            setPadding(40, 40, 40, 40)
            elevation = 4f
        }

        val tvLabel = TextView(this).apply {
            text = "মোট খরচ"
            textSize = 14f
            setTextColor(resources.getColor(R.color.text_secondary))
        }
        tvTotalExpense = TextView(this).apply {
            text = "৳ 0.00"
            textSize = 28f
            setTypeface(null, Typeface.BOLD)
            setTextColor(resources.getColor(R.color.expense_red))
            setPadding(0, 8, 0, 0)
        }
        summaryCard.addView(tvLabel)
        summaryCard.addView(tvTotalExpense)
        rootLayout.addView(summaryCard)

        // Action Button: Add Expense
        val btnAdd = Button(this).apply {
            text = "+ নতুন খরচ যোগ করুন"
            setTextColor(Color.WHITE)
            setBackgroundColor(resources.getColor(R.color.accent))
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(32, 8, 32, 16)
            }
            layoutParams = params
            setOnClickListener { showAddExpenseDialog() }
        }
        rootLayout.addView(btnAdd)

        // Scrollable List Container
        val scrollView = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        }

        val scrollContent = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 8, 32, 32)
        }

        tvEmpty = TextView(this).apply {
            text = "এখনও কোনো খরচ যোগ করা হয়নি"
            textSize = 15f
            setTextColor(resources.getColor(R.color.text_secondary))
            gravity = Gravity.CENTER
            setPadding(0, 100, 0, 0)
        }
        scrollContent.addView(tvEmpty)

        listContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        scrollContent.addView(listContainer)
        scrollView.addView(scrollContent)
        rootLayout.addView(scrollView)

        setContentView(rootLayout)

        loadExpenses()
    }

    private fun loadExpenses() {
        expenseList.clear()
        expenseList.addAll(expenseManager.getExpenses())
        renderList()
    }

    private fun renderList() {
        listContainer.removeAllViews()
        var total = 0.0

        if (expenseList.isEmpty()) {
            tvEmpty.visibility = View.VISIBLE
        } else {
            tvEmpty.visibility = View.GONE
            for (item in expenseList.reversed()) {
                total += item.amount
                val itemView = createExpenseItemView(item)
                listContainer.addView(itemView)
            }
        }

        tvTotalExpense.text = String.format(Locale.getDefault(), "৳ %.2f", total)
    }

    private fun createExpenseItemView(item: ExpenseItem): View {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundResource(R.drawable.bg_card)
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(0, 0, 0, 16)
            }
            layoutParams = params
            setPadding(32, 28, 32, 28)
            elevation = 2f
            gravity = Gravity.CENTER_VERTICAL
        }

        val textContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }

        val tvTitle = TextView(this).apply {
            text = item.title
            textSize = 16f
            setTypeface(null, Typeface.BOLD)
            setTextColor(resources.getColor(R.color.text_primary))
        }

        val tvMeta = TextView(this).apply {
            text = "${item.category} • ${item.date}"
            textSize = 12f
            setTextColor(resources.getColor(R.color.text_secondary))
            setPadding(0, 4, 0, 0)
        }

        textContainer.addView(tvTitle)
        textContainer.addView(tvMeta)
        card.addView(textContainer)

        val tvAmount = TextView(this).apply {
            text = String.format(Locale.getDefault(), "-৳%.2f", item.amount)
            textSize = 15f
            setTypeface(null, Typeface.BOLD)
            setTextColor(resources.getColor(R.color.expense_red))
            setPadding(16, 0, 16, 0)
        }
        card.addView(tvAmount)

        val btnDelete = Button(this).apply {
            text = "মুছুন"
            textSize = 12f
            setTextColor(resources.getColor(R.color.expense_red))
            setBackgroundColor(Color.TRANSPARENT)
            setOnClickListener {
                confirmDelete(item)
            }
        }
        card.addView(btnDelete)

        return card
    }

    private fun showAddExpenseDialog() {
        val dialogLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 32, 48, 16)
        }

        val etTitle = EditText(this).apply {
            hint = "খরচের নাম (যেমন: বাজার, ভাড়া)"
            setBackgroundResource(R.drawable.bg_input)
            setPadding(24, 24, 24, 24)
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = 24
            }
            layoutParams = params
        }

        val etAmount = EditText(this).apply {
            hint = "টাকার পরিমাণ"
            inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
            setBackgroundResource(R.drawable.bg_input)
            setPadding(24, 24, 24, 24)
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = 24
            }
            layoutParams = params
        }

        val categories = arrayOf("খাবার", "যাতায়াত", "কেনাকাটা", "বিল", "চিকিৎসা", "অন্যান্য")
        val spinner = Spinner(this).apply {
            adapter = ArrayAdapter(
                this@MainActivity,
                android.R.layout.simple_spinner_dropdown_item,
                categories
            )
            setBackgroundResource(R.drawable.bg_input)
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = 16
            }
            layoutParams = params
        }

        dialogLayout.addView(etTitle)
        dialogLayout.addView(etAmount)
        dialogLayout.addView(spinner)

        AlertDialog.Builder(this)
            .setTitle("খরচ যোগ করুন")
            .setView(dialogLayout)
            .setPositiveButton("সংরক্ষণ") { _, _ ->
                val title = etTitle.text.toString().trim()
                val amountStr = etAmount.text.toString().trim()
                val category = spinner.selectedItem?.toString() ?: "অন্যান্য"

                if (title.isNotEmpty() && amountStr.isNotEmpty()) {
                    val amount = amountStr.toDoubleOrNull() ?: 0.0
                    if (amount > 0) {
                        val currentDate = SimpleDateFormat("dd MMM, yyyy", Locale.getDefault()).format(Date())
                        val newItem = ExpenseItem(
                            id = System.currentTimeMillis(),
                            title = title,
                            amount = amount,
                            category = category,
                            date = currentDate
                        )
                        expenseList.add(newItem)
                        expenseManager.saveExpenses(expenseList)
                        renderList()
                    } else {
                        Toast.makeText(this, "সঠিক পরিমাণ লিখুন", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(this, "সব তথ্য পূরণ করুন", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("বাতিল", null)
            .show()
    }

    private fun confirmDelete(item: ExpenseItem) {
        AlertDialog.Builder(this)
            .setTitle("খরচ মুছে ফেলুন")
            .setMessage("আপনি কি নিশ্চিতভাবে এই খরচটি মুছে ফেলতে চান?")
            .setPositiveButton("হ্যাঁ") { _, _ ->
                expenseList.removeAll { it.id == item.id }
                expenseManager.saveExpenses(expenseList)
                renderList()
            }
            .setNegativeButton("না", null)
            .show()
    }
}