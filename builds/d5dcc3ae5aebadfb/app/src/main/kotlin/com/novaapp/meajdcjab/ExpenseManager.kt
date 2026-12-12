package com.novaapp.meajdcjab

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject

class ExpenseManager(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("expense_tracker_prefs", Context.MODE_PRIVATE)

    fun getExpenses(): MutableList<ExpenseItem> {
        val list = mutableListOf<ExpenseItem>()
        val jsonString = prefs.getString("expenses_list", null) ?: return list
        try {
            val array = JSONArray(jsonString)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                list.add(
                    ExpenseItem(
                        id = obj.getLong("id"),
                        title = obj.getString("title"),
                        amount = obj.getDouble("amount"),
                        category = obj.getString("category"),
                        date = obj.getString("date")
                    )
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list
    }

    fun saveExpenses(list: List<ExpenseItem>) {
        val array = JSONArray()
        for (item in list) {
            val obj = JSONObject()
            obj.put("id", item.id)
            obj.put("title", item.title)
            obj.put("amount", item.amount)
            obj.put("category", item.category)
            obj.put("date", item.date)
            array.put(obj)
        }
        prefs.edit().putString("expenses_list", array.toString()).apply()
    }
}