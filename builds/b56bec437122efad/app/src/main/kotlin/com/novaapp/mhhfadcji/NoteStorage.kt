package com.novaapp.mhhfadcji

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class NoteStorage(context: Context) {
    private val prefs = context.getSharedPreferences("app_notes_prefs", Context.MODE_PRIVATE)

    fun getNotes(): MutableList<Note> {
        val jsonString = prefs.getString("notes_json", "[]") ?: "[]"
        val list = mutableListOf<Note>()
        try {
            val array = JSONArray(jsonString)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                list.add(
                    Note(
                        id = obj.getString("id"),
                        title = obj.optString("title", ""),
                        content = obj.optString("content", ""),
                        timestamp = obj.optLong("timestamp", System.currentTimeMillis())
                    )
                )
            }
        } catch (_: Exception) {
        }
        list.sortByDescending { it.timestamp }
        return list
    }

    fun saveNotes(notes: List<Note>) {
        val array = JSONArray()
        for (note in notes) {
            val obj = JSONObject()
            obj.put("id", note.id)
            obj.put("title", note.title)
            obj.put("content", note.content)
            obj.put("timestamp", note.timestamp)
            array.put(obj)
        }
        prefs.edit().putString("notes_json", array.toString()).apply()
    }
}