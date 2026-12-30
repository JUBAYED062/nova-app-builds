package com.novaapp.mcacbeaee

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class TransactionItem(
    val id: String,
    val type: String, // "EXPENSE" or "INCOME"
    val amount: Double,
    val category: String,
    val date: String, // yyyy-MM-dd
    val note: String,
    val timestamp: Long
)

class DataManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("hishab_prefs", Context.MODE_PRIVATE)

    var language: String
        get() = prefs.getString("key_lang", "EN") ?: "EN"
        set(value) = prefs.edit().putString("key_lang", value).apply()

    var userName: String
        get() = prefs.getString("key_username", "Ahmed") ?: "Ahmed"
        set(value) = prefs.edit().putString("key_username", value).apply()

    var budgetLimit: Double
        get() = prefs.getFloat("key_budget", 20000f).toDouble()
        set(value) = prefs.edit().putFloat("key_budget", value.toFloat()).apply()

    fun getAllTransactions(): MutableList<TransactionItem> {
        val jsonStr = prefs.getString("transactions_json", null)
        val list = mutableListOf<TransactionItem>()
        if (jsonStr.isNullOrEmpty()) {
            val initial = getSampleData()
            saveAllTransactions(initial)
            return initial
        }
        try {
            val arr = JSONArray(jsonStr)
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                list.add(
                    TransactionItem(
                        id = obj.getString("id"),
                        type = obj.getString("type"),
                        amount = obj.getDouble("amount"),
                        category = obj.getString("category"),
                        date = obj.getString("date"),
                        note = obj.optString("note", ""),
                        timestamp = obj.optLong("timestamp", System.currentTimeMillis())
                    )
                )
            }
        } catch (_: Exception) { }
        list.sortByDescending { it.timestamp }
        return list
    }

    fun saveAllTransactions(list: List<TransactionItem>) {
        val arr = JSONArray()
        for (item in list) {
            val obj = JSONObject()
            obj.put("id", item.id)
            obj.put("type", item.type)
            obj.put("amount", item.amount)
            obj.put("category", item.category)
            obj.put("date", item.date)
            obj.put("note", item.note)
            obj.put("timestamp", item.timestamp)
            arr.put(obj)
        }
        prefs.edit().putString("transactions_json", arr.toString()).apply()
    }

    fun addTransaction(item: TransactionItem) {
        val list = getAllTransactions()
        list.add(0, item)
        saveAllTransactions(list)
    }

    fun updateTransaction(updated: TransactionItem) {
        val list = getAllTransactions()
        val index = list.indexOfFirst { it.id == updated.id }
        if (index != -1) {
            list[index] = updated
            saveAllTransactions(list)
        }
    }

    fun deleteTransaction(id: String) {
        val list = getAllTransactions()
        list.removeAll { it.id == id }
        saveAllTransactions(list)
    }

    private fun getSampleData(): MutableList<TransactionItem> {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val today = sdf.format(Date())
        val now = System.currentTimeMillis()
        return mutableListOf(
            TransactionItem("t1", "INCOME", 45000.0, "Salary", today, "Monthly Salary", now - 86400000L * 2),
            TransactionItem("t2", "EXPENSE", 450.0, "Food", today, "Kacchi Biryani & Borhani", now - 3600000L * 2),
            TransactionItem("t3", "EXPENSE", 120.0, "Transport", today, "Rickshaw & Metro Rail", now - 3600000L * 5),
            TransactionItem("t4", "EXPENSE", 1200.0, "Shopping", today, "Groceries at Shwapno", now - 86400000L),
            TransactionItem("t5", "EXPENSE", 500.0, "Mobile Recharge", today, "bKash Flexiload", now - 86400000L * 3),
            TransactionItem("t6", "EXPENSE", 1800.0, "Bills", today, "DESCO Electricity bill", now - 86400000L * 4)
        )
    }
}