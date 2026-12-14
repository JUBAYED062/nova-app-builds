package com.novaapp.mhhfadcji

import android.app.AlertDialog
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.text.TextUtils
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class MainActivity : AppCompatActivity() {

    private lateinit var storage: NoteStorage
    private val notesList = mutableListOf<Note>()

    private lateinit var rootLayout: FrameLayout
    private lateinit var notesContainer: LinearLayout
    private lateinit var emptyView: TextView
    private val dateFormat = SimpleDateFormat("MMM dd, yyyy  HH:mm", Locale.getDefault())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        storage = NoteStorage(this)

        rootLayout = FrameLayout(this).apply {
            setBackgroundColor(ContextCompat.getColor(context, R.color.bg_dark))
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        val contentLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        // Header Title
        val headerTitle = TextView(this).apply {
            text = getString(R.string.notes_title)
            textSize = 28f
            setTypeface(null, Typeface.BOLD)
            setTextColor(ContextCompat.getColor(context, R.color.text_primary))
            setPadding(dp(20), dp(24), dp(20), dp(12))
        }
        contentLayout.addView(headerTitle)

        // Empty state view
        emptyView = TextView(this).apply {
            text = getString(R.string.empty_notes)
            textSize = 16f
            gravity = Gravity.CENTER
            setTextColor(ContextCompat.getColor(context, R.color.text_secondary))
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            )
            layoutParams = params
            visibility = View.GONE
        }

        // Scrollable Notes list
        val scrollView = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
            isFillViewport = true
        }

        notesContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), 0, dp(16), dp(80)) // padding at bottom for FAB
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }

        scrollView.addView(notesContainer)
        contentLayout.addView(scrollView)
        rootLayout.addView(contentLayout)
        rootLayout.addView(emptyView)

        // Floating Action Button
        val fab = Button(this).apply {
            text = "+"
            textSize = 30f
            setTypeface(null, Typeface.NORMAL)
            setTextColor(ContextCompat.getColor(context, R.color.bg_dark))
            background = ContextCompat.getDrawable(context, R.drawable.bg_button_accent)
            val size = dp(56)
            val params = FrameLayout.LayoutParams(size, size).apply {
                gravity = Gravity.BOTTOM or Gravity.END
                marginEnd = dp(24)
                bottomMargin = dp(24)
            }
            layoutParams = params
            setOnClickListener {
                showEditDialog(null)
            }
        }
        rootLayout.addView(fab)

        setContentView(rootLayout)
        loadNotes()
    }

    private fun loadNotes() {
        notesList.clear()
        notesList.addAll(storage.getNotes())
        renderNotes()
    }

    private fun renderNotes() {
        notesContainer.removeAllViews()

        if (notesList.isEmpty()) {
            emptyView.visibility = View.VISIBLE
            return
        }
        emptyView.visibility = View.GONE

        for (note in notesList) {
            val cardView = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                background = ContextCompat.getDrawable(context, R.drawable.bg_card_selector)
                setPadding(dp(16), dp(16), dp(16), dp(16))
                val params = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    bottomMargin = dp(12)
                }
                layoutParams = params

                setOnClickListener {
                    showEditDialog(note)
                }

                setOnLongClickListener {
                    showDeleteConfirmDialog(note)
                    true
                }
            }

            if (note.title.isNotBlank()) {
                val titleTv = TextView(this).apply {
                    text = note.title
                    textSize = 18f
                    setTypeface(null, Typeface.BOLD)
                    setTextColor(ContextCompat.getColor(context, R.color.text_primary))
                    maxLines = 1
                    ellipsize = TextUtils.TruncateAt.END
                }
                cardView.addView(titleTv)
            }

            if (note.content.isNotBlank()) {
                val contentTv = TextView(this).apply {
                    text = note.content
                    textSize = 14f
                    setTextColor(ContextCompat.getColor(context, R.color.text_secondary))
                    maxLines = 3
                    ellipsize = TextUtils.TruncateAt.END
                    if (note.title.isNotBlank()) {
                        setPadding(0, dp(4), 0, 0)
                    }
                }
                cardView.addView(contentTv)
            }

            val dateTv = TextView(this).apply {
                text = dateFormat.format(Date(note.timestamp))
                textSize = 11f
                setTextColor(Color.parseColor("#666666"))
                setPadding(0, dp(8), 0, 0)
            }
            cardView.addView(dateTv)

            notesContainer.addView(cardView)
        }
    }

    private fun showEditDialog(existingNote: Note?) {
        val isEditing = existingNote != null

        val dialogLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(16), dp(20), dp(8))
        }

        val titleInput = EditText(this).apply {
            hint = getString(R.string.title_hint)
            setText(existingNote?.title ?: "")
            setTextColor(ContextCompat.getColor(context, R.color.text_primary))
            setHintTextColor(ContextCompat.getColor(context, R.color.text_secondary))
            textSize = 18f
            setTypeface(null, Typeface.BOLD)
            background = null
            setPadding(0, dp(8), 0, dp(8))
        }
        dialogLayout.addView(titleInput)

        val divider = View(this).apply {
            setBackgroundColor(ContextCompat.getColor(context, R.color.border_card))
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(1)).apply {
                setMargins(0, dp(4), 0, dp(12))
            }
        }
        dialogLayout.addView(divider)

        val contentInput = EditText(this).apply {
            hint = getString(R.string.content_hint)
            setText(existingNote?.content ?: "")
            setTextColor(ContextCompat.getColor(context, R.color.text_primary))
            setHintTextColor(ContextCompat.getColor(context, R.color.text_secondary))
            textSize = 15f
            minLines = 5
            maxLines = 10
            gravity = Gravity.TOP or Gravity.START
            background = null
            setPadding(0, 0, 0, dp(8))
        }
        dialogLayout.addView(contentInput)

        val builder = AlertDialog.Builder(this)
            .setTitle(if (isEditing) getString(R.string.edit_note) else getString(R.string.new_note))
            .setView(dialogLayout)
            .setPositiveButton(getString(R.string.save)) { dialog, _ ->
                val title = titleInput.text.toString().trim()
                val content = contentInput.text.toString().trim()

                if (title.isNotEmpty() || content.isNotEmpty()) {
                    if (isEditing) {
                        val index = notesList.indexOfFirst { it.id == existingNote!!.id }
                        if (index != -1) {
                            notesList[index] = existingNote!!.copy(
                                title = title,
                                content = content,
                                timestamp = System.currentTimeMillis()
                            )
                        }
                    } else {
                        val newNote = Note(
                            id = UUID.randomUUID().toString(),
                            title = title,
                            content = content,
                            timestamp = System.currentTimeMillis()
                        )
                        notesList.add(0, newNote)
                    }
                    notesList.sortByDescending { it.timestamp }
                    storage.saveNotes(notesList)
                    renderNotes()
                }
                dialog.dismiss()
            }
            .setNegativeButton(getString(R.string.cancel)) { dialog, _ ->
                dialog.dismiss()
            }

        if (isEditing) {
            builder.setNeutralButton(getString(R.string.delete)) { dialog, _ ->
                dialog.dismiss()
                showDeleteConfirmDialog(existingNote)
            }
        }

        builder.show()
    }

    private fun showDeleteConfirmDialog(note: Note) {
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.delete_confirm_title))
            .setMessage(getString(R.string.delete_confirm_message))
            .setPositiveButton(getString(R.string.delete)) { dialog, _ ->
                notesList.removeAll { it.id == note.id }
                storage.saveNotes(notesList)
                renderNotes()
                dialog.dismiss()
            }
            .setNegativeButton(getString(R.string.cancel)) { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun dp(value: Int): Int {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            value.toFloat(),
            resources.displayMetrics
        ).toInt()
    }
}