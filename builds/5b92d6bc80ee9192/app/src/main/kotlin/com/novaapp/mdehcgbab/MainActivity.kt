package com.novaapp.mdehcgbab

import android.animation.ValueAnimator
import android.app.AlertDialog
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var projectStore: ProjectStore
    private var projectList = mutableListOf<VideoProject>()
    private var currentProject: VideoProject? = null
    private var selectedClipIndex: Int = 0

    // UI Root views
    private lateinit var rootContainer: FrameLayout
    private var homeLayout: View? = null
    private var editorLayout: View? = null

    // Editor live views
    private var previewCanvasView: PreviewCanvasView? = null
    private var timelineContainer: LinearLayout? = null
    private var btnPlayPause: TextView? = null
    private var isPlaying = false
    private var playbackTime = 0.0f
    private val mainHandler = Handler(Looper.getMainLooper())

    private val tickerRunnable = object : Runnable {
        override fun run() {
            if (isPlaying) {
                playbackTime += 0.1f
                val activeClip = getSelectedClip()
                val maxDur = activeClip?.durationSec ?: 5.0f
                if (playbackTime > maxDur) {
                    playbackTime = 0.0f
                }
                previewCanvasView?.currentTimeSec = playbackTime
                previewCanvasView?.invalidate()
                mainHandler.postDelayed(this, 100)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        projectStore = ProjectStore(this)
        projectList = projectStore.loadProjects()

        rootContainer = FrameLayout(this).apply {
            setBackgroundColor(Color.parseColor("#121216"))
        }
        setContentView(rootContainer)

        showHomeScreen()
    }

    override fun onPause() {
        super.onPause()
        pausePlayback()
        saveState()
    }

    private fun saveState() {
        projectStore.saveProjects(projectList)
    }

    private fun showHomeScreen() {
        pausePlayback()
        rootContainer.removeAllViews()

        val mainScroll = ScrollView(this).apply { isFillViewport = true }
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 50, 40, 60)
            setBackgroundColor(Color.parseColor("#121216"))
        }

        // Title Header
        val headerLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val appTitle = TextView(this).apply {
            text = "Nova Cut"
            textSize = 28f
            setTextColor(Color.parseColor("#00E5FF"))
            typeface = Typeface.DEFAULT_BOLD
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }

        val proBadge = TextView(this).apply {
            text = "PRO UNLOCKED"
            textSize = 11f
            setTextColor(Color.BLACK)
            setBackgroundColor(Color.parseColor("#00E5FF"))
            setPadding(18, 8, 18, 8)
            typeface = Typeface.DEFAULT_BOLD
        }
        headerLayout.addView(appTitle)
        headerLayout.addView(proBadge)
        layout.addView(headerLayout)

        val subText = TextView(this).apply {
            text = "আলটিমেট মোবাইল ভিডিও এডিটর (CapCut স্টাইল)"
            textSize = 14f
            setTextColor(Color.parseColor("#9E9EA8"))
            setPadding(0, 10, 0, 40)
        }
        layout.addView(subText)

        // New Project Button
        val btnNewProject = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setBackgroundResource(R.drawable.bg_primary_button)
            setPadding(30, 36, 30, 36)
            isClickable = true
            setOnClickListener { showCreateProjectDialog() }
        }

        val plusIcon = TextView(this).apply {
            text = "+"
            textSize = 26f
            setTextColor(Color.BLACK)
            typeface = Typeface.DEFAULT_BOLD
            setPadding(0, 0, 16, 0)
        }
        val btnLabel = TextView(this).apply {
            text = "নতুন প্রজেক্ট তৈরি করুন"
            textSize = 18f
            setTextColor(Color.BLACK)
            typeface = Typeface.DEFAULT_BOLD
        }
        btnNewProject.addView(plusIcon)
        btnNewProject.addView(btnLabel)
        layout.addView(btnNewProject)

        // Section: My Projects
        val myProjectsTitle = TextView(this).apply {
            text = "আমার প্রজেক্ট সমূহ (${projectList.size})"
            textSize = 18f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            setPadding(0, 50, 0, 20)
        }
        layout.addView(myProjectsTitle)

        if (projectList.isEmpty()) {
            val emptyNotice = TextView(this).apply {
                text = "কোনো প্রজেক্ট নেই। ওপরের বাটনে চাপ দিয়ে নতুন প্রজেক্ট শুরু করুন!"
                setTextColor(Color.parseColor("#71717A"))
                textSize = 14f
                setPadding(0, 40, 0, 0)
            }
            layout.addView(emptyNotice)
        } else {
            for (proj in projectList) {
                val card = buildProjectCard(proj)
                layout.addView(card)
                val spacer = View(this).apply {
                    layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 20)
                }
                layout.addView(spacer)
            }
        }

        mainScroll.addView(layout)
        homeLayout = mainScroll
        rootContainer.addView(mainScroll)
    }

    private fun buildProjectCard(proj: VideoProject): View {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundResource(R.drawable.bg_rounded_card)
            setPadding(30, 26, 30, 26)
            isClickable = true
            setOnClickListener { openEditor(proj) }
        }

        val topRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val title = TextView(this).apply {
            text = proj.name
            textSize = 17f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }

        val qualityTag = TextView(this).apply {
            text = "${proj.resolution} • ${proj.fps}FPS"
            textSize = 11f
            setTextColor(Color.parseColor("#00E5FF"))
            typeface = Typeface.DEFAULT_BOLD
        }
        topRow.addView(title)
        topRow.addView(qualityTag)
        card.addView(topRow)

        val info = TextView(this).apply {
            text = "ক্লিপ সংখ্যা: ${proj.clips.size} টি | ওয়াটারমার্ক: ${if (proj.noWatermark) "মুক্ত" else "আছে"}"
            textSize = 13f
            setTextColor(Color.parseColor("#A1A1AA"))
            setPadding(0, 10, 0, 14)
        }
        card.addView(info)

        val btnDelete = TextView(this).apply {
            text = "মুছে ফেলুন"
            textSize = 12f
            setTextColor(Color.parseColor("#EF4444"))
            gravity = Gravity.END
            setOnClickListener {
                projectList.remove(proj)
                saveState()
                showHomeScreen()
            }
        }
        card.addView(btnDelete)

        return card
    }

    private fun showCreateProjectDialog() {
        val input = EditText(this).apply {
            hint = "প্রজেক্টের নাম লিখুন"
            setHintTextColor(Color.GRAY)
            setTextColor(Color.BLACK)
            setText("NovaCut_Project_${projectList.size + 1}")
        }
        AlertDialog.Builder(this)
            .setTitle("নতুন ভিডিও প্রজেক্ট")
            .setView(input)
            .setPositiveButton("তৈরি করুন") { _, _ ->
                val name = input.text.toString().ifBlank { "Nova_Edit_${System.currentTimeMillis() % 1000}" }
                val newProj = VideoProject(
                    id = "proj_${System.currentTimeMillis()}",
                    name = name,
                    updatedAt = System.currentTimeMillis()
                )
                // Default clips
                newProj.clips.add(ClipItem("c_${System.currentTimeMillis()}_1", "মেইন ভিডিও শট", "video", 5.0f, 1.0f, false, "Cinematic", "None", "Fade", 100, "", false, false))
                newProj.clips.add(ClipItem("c_${System.currentTimeMillis()}_2", "ব্যাকগ্রাউন্ড মিউজিক", "audio", 5.0f, 1.0f, false, "Normal", "None", "None", 90, "", false, false))
                newProj.clips.add(ClipItem("c_${System.currentTimeMillis()}_3", "সাবটাইটেল / ক্যাপশন", "text", 4.0f, 1.0f, false, "Normal", "None", "None", 0, "সরাসরি ফোন থেকেই ভাইরাল এডিট!", false, false))

                projectList.add(0, newProj)
                saveState()
                openEditor(newProj)
            }
            .setNegativeButton("বাতিল", null)
            .show()
    }

    private fun openEditor(project: VideoProject) {
        currentProject = project
        selectedClipIndex = 0
        playbackTime = 0.0f
        rootContainer.removeAllViews()

        val rootEditor = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0F0F14"))
        }

        // Top Toolbar
        val topBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(24, 16, 24, 16)
            setBackgroundColor(Color.parseColor("#18181E"))
        }

        val btnBack = TextView(this).apply {
            text = "← হোম"
            setTextColor(Color.WHITE)
            textSize = 16f
            setPadding(10, 10, 24, 10)
            setOnClickListener {
                pausePlayback()
                saveState()
                showHomeScreen()
            }
        }
        topBar.addView(btnBack)

        val projectTitle = TextView(this).apply {
            text = project.name
            setTextColor(Color.WHITE)
            textSize = 16f
            typeface = Typeface.DEFAULT_BOLD
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        topBar.addView(projectTitle)

        val btnExport = TextView(this).apply {
            text = "এক্সপোর্ট 4K"
            setTextColor(Color.BLACK)
            textSize = 13f
            typeface = Typeface.DEFAULT_BOLD
            setBackgroundResource(R.drawable.bg_primary_button)
            setPadding(28, 14, 28, 14)
            setOnClickListener { showExportDialog() }
        }
        topBar.addView(btnExport)
        rootEditor.addView(topBar)

        // Video Player Preview
        val previewContainer = FrameLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 520)
        }
        previewCanvasView = PreviewCanvasView(this).apply {
            activeClip = getSelectedClip()
            currentTimeSec = playbackTime
            isPlaying = this@MainActivity.isPlaying
        }
        previewContainer.addView(previewCanvasView)

        // Floating Play/Pause Button on Preview
        btnPlayPause = TextView(this).apply {
            text = "▶ প্লে"
            textSize = 14f
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor("#99000000"))
            setPadding(26, 14, 26, 14)
            val params = FrameLayout.LayoutParams(FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT)
            params.gravity = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
            params.bottomMargin = 20
            layoutParams = params
            setOnClickListener { togglePlayback() }
        }
        previewContainer.addView(btnPlayPause)
        rootEditor.addView(previewContainer)

        // Media Import Buttons Bar
        val importBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(16, 12, 16, 12)
            setBackgroundColor(Color.parseColor("#14141A"))
        }
        importBar.addView(createSmallActionBadge("+ ভিডিও যোগ") { addMediaClip("video") })
        importBar.addView(createSmallActionBadge("+ অডিও মিউজিক") { addMediaClip("audio") })
        importBar.addView(createSmallActionBadge("+ টেক্সট / ক্যাপশন") { addMediaClip("text") })
        importBar.addView(createSmallActionBadge("+ ছবি") { addMediaClip("photo") })
        rootEditor.addView(importBar)

        // Timeline Area (Tracks for Video, Audio, Text)
        val timelineScrollView = HorizontalScrollView(this).apply {
            setBackgroundColor(Color.parseColor("#121216"))
            setPadding(16, 16, 16, 16)
        }
        timelineContainer = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        timelineScrollView.addView(timelineContainer)
        rootEditor.addView(timelineScrollView, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 150))

        // Tool Action Buttons Scroll (CapCut Bottom Bar)
        val toolBarScroll = HorizontalScrollView(this).apply {
            setBackgroundColor(Color.parseColor("#17171F"))
            setPadding(12, 14, 12, 14)
        }
        val toolsLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        toolsLayout.addView(createToolButton("✂ স্প্লিট/কাট") { handleSplitClip() })
        toolsLayout.addView(createToolButton("⚡ গতি (Speed)") { showSpeedDialog() })
        toolsLayout.addView(createToolButton("🔄 রিভার্স") { handleReverseClip() })
        toolsLayout.addView(createToolButton("🎨 ফিল্টার (20+)") { showFilterPicker() })
        toolsLayout.addView(createToolButton("✨ ইফেক্টস (FX)") { showEffectsPicker() })
        toolsLayout.addView(createToolButton("🔀 ট্রানজিশন") { showTransitionPicker() })
        toolsLayout.addView(createToolButton("💬 অটো ক্যাপশন") { handleAutoCaptions() })
        toolsLayout.addView(createToolButton("🔊 ভলিউম") { showVolumeDialog() })
        toolsLayout.addView(createToolButton("🟩 গ্রিন স্ক্রিন") { handleGreenScreenToggle() })
        toolsLayout.addView(createToolButton("◆ কী-ফ্রেম") { handleKeyframeToggle() })
        toolsLayout.addView(createToolButton("📄 ডুপ্লিকেট") { handleDuplicateClip() })
        toolsLayout.addView(createToolButton("🗑 ক্লিপ ডিলিট") { handleDeleteClip() })

        toolBarScroll.addView(toolsLayout)
        rootEditor.addView(toolBarScroll)

        editorLayout = rootEditor
        rootContainer.addView(rootEditor)

        refreshTimeline()
    }

    private fun getSelectedClip(): ClipItem? {
        val proj = currentProject ?: return null
        if (proj.clips.isEmpty()) return null
        if (selectedClipIndex !in proj.clips.indices) {
            selectedClipIndex = 0
        }
        return proj.clips[selectedClipIndex]
    }

    private fun refreshTimeline() {
        val container = timelineContainer ?: return
        container.removeAllViews()
        val proj = currentProject ?: return

        for ((idx, clip) in proj.clips.withIndex()) {
            val clipBox = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(24, 16, 24, 16)

                val bgColor = when {
                    idx == selectedClipIndex -> Color.parseColor("#00E5FF")
                    clip.type == "video" -> Color.parseColor("#1E3A8A")
                    clip.type == "audio" -> Color.parseColor("#065F46")
                    clip.type == "text" -> Color.parseColor("#854D0E")
                    else -> Color.parseColor("#374151")
                }
                setBackgroundColor(bgColor)

                val params = LinearLayout.LayoutParams((clip.durationSec * 50).toInt() + 100, LinearLayout.LayoutParams.MATCH_PARENT)
                params.setMargins(8, 4, 8, 4)
                layoutParams = params

                setOnClickListener {
                    selectedClipIndex = idx
                    playbackTime = 0.0f
                    previewCanvasView?.activeClip = clip
                    previewCanvasView?.currentTimeSec = 0f
                    previewCanvasView?.invalidate()
                    refreshTimeline()
                }
            }

            val title = TextView(this).apply {
                text = clip.title
                textSize = 12f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(if (idx == selectedClipIndex) Color.BLACK else Color.WHITE)
                maxLines = 1
            }
            val meta = TextView(this).apply {
                text = "${clip.type.uppercase()} • ${String.format("%.1f", clip.durationSec)}s"
                textSize = 10f
                setTextColor(if (idx == selectedClipIndex) Color.DKGRAY else Color.LTGRAY)
            }
            clipBox.addView(title)
            clipBox.addView(meta)
            container.addView(clipBox)
        }

        previewCanvasView?.activeClip = getSelectedClip()
        previewCanvasView?.invalidate()
    }

    private fun togglePlayback() {
        isPlaying = !isPlaying
        btnPlayPause?.text = if (isPlaying) "⏸ পজ" else "▶ প্লে"
        previewCanvasView?.isPlaying = isPlaying
        if (isPlaying) {
            mainHandler.post(tickerRunnable)
        } else {
            mainHandler.removeCallbacks(tickerRunnable)
        }
    }

    private fun pausePlayback() {
        isPlaying = false
        btnPlayPause?.text = "▶ প্লে"
        previewCanvasView?.isPlaying = false
        mainHandler.removeCallbacks(tickerRunnable)
    }

    private fun createToolButton(label: String, onClick: () -> Unit): TextView {
        return TextView(this).apply {
            text = label
            textSize = 12f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            setBackgroundResource(R.drawable.bg_rounded_card)
            setPadding(26, 18, 26, 18)
            val p = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            p.setMargins(10, 0, 10, 0)
            layoutParams = p
            setOnClickListener { onClick() }
        }
    }

    private fun createSmallActionBadge(label: String, onClick: () -> Unit): TextView {
        return TextView(this).apply {
            text = label
            textSize = 11f
            setTextColor(Color.parseColor("#00E5FF"))
            setBackgroundColor(Color.parseColor("#1E2230"))
            setPadding(20, 12, 20, 12)
            val p = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            p.setMargins(8, 0, 8, 0)
            layoutParams = p
            setOnClickListener { onClick() }
        }
    }

    private fun addMediaClip(type: String) {
        val proj = currentProject ?: return
        val count = proj.clips.size + 1
        val newClip = when (type) {
            "video" -> ClipItem("c_${System.currentTimeMillis()}", "গ্যালারি ভিডিও $count", "video", 5.0f)
            "audio" -> ClipItem("c_${System.currentTimeMillis()}", "নতুন সাউন্ডট্র্যাক $count", "audio", 6.0f, volume = 90)
            "photo" -> ClipItem("c_${System.currentTimeMillis()}", "ফটো ফ্রেম $count", "photo", 3.0f)
            else -> ClipItem("c_${System.currentTimeMillis()}", "টেক্সট লেবেল $count", "text", 3.5f, textContent = "আপনার টেক্সট")
        }
        proj.clips.add(newClip)
        selectedClipIndex = proj.clips.size - 1
        refreshTimeline()
        Toast.makeText(this, "$type সফলভাবে ইম্পোর্ট করা হয়েছে!", Toast.LENGTH_SHORT).show()
    }

    private fun handleSplitClip() {
        val proj = currentProject ?: return
        val clip = getSelectedClip() ?: return
        if (clip.durationSec <= 1.0f) {
            Toast.makeText(this, "ক্লিপটি খুব ছোট, স্প্লিট করা যাবে না!", Toast.LENGTH_SHORT).show()
            return
        }
        val half = clip.durationSec / 2f
        clip.durationSec = half
        val newPart = clip.copy(
            id = "c_${System.currentTimeMillis()}",
            title = "${clip.title} (Part 2)",
            durationSec = half
        )
        proj.clips.add(selectedClipIndex + 1, newPart)
        refreshTimeline()
        Toast.makeText(this, "ক্লিপ দুটি ভাগে বিভক্ত (Split) হয়েছে!", Toast.LENGTH_SHORT).show()
    }

    private fun handleDuplicateClip() {
        val proj = currentProject ?: return
        val clip = getSelectedClip() ?: return
        val copy = clip.copy(id = "c_${System.currentTimeMillis()}", title = "${clip.title} (কপি)")
        proj.clips.add(selectedClipIndex + 1, copy)
        refreshTimeline()
        Toast.makeText(this, "ক্লিপ ডুপ্লিকেট হয়েছে!", Toast.LENGTH_SHORT).show()
    }

    private fun handleDeleteClip() {
        val proj = currentProject ?: return
        if (proj.clips.size <= 1) {
            Toast.makeText(this, "কমপক্ষে একটি ক্লিপ থাকতে হবে!", Toast.LENGTH_SHORT).show()
            return
        }
        proj.clips.removeAt(selectedClipIndex)
        selectedClipIndex = 0.coerceAtLeast(selectedClipIndex - 1)
        refreshTimeline()
        Toast.makeText(this, "ক্লিপ মুছে ফেলা হয়েছে", Toast.LENGTH_SHORT).show()
    }

    private fun handleReverseClip() {
        val clip = getSelectedClip() ?: return
        clip.isReversed = !clip.isReversed
        previewCanvasView?.invalidate()
        Toast.makeText(this, if (clip.isReversed) "রিভার্স ইফেক্ট যুক্ত হয়েছে!" else "রিভার্স বন্ধ করা হয়েছে", Toast.LENGTH_SHORT).show()
    }

    private fun handleGreenScreenToggle() {
        val clip = getSelectedClip() ?: return
        clip.isGreenScreen = !clip.isGreenScreen
        previewCanvasView?.invalidate()
        val msg = if (clip.isGreenScreen) "গ্রিন স্ক্রিন / ব্যাকগ্রাউন্ড রিমুভ প্রয়োগ করা হয়েছে!" else "গ্রিন স্ক্রিন সরানো হয়েছে"
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
    }

    private fun handleKeyframeToggle() {
        val clip = getSelectedClip() ?: return
        clip.hasKeyframe = !clip.hasKeyframe
        previewCanvasView?.invalidate()
        val msg = if (clip.hasKeyframe) "কী-ফ্রেম অ্যানিমেশন যুক্ত হয়েছে!" else "কী-ফ্রেম সরানো হয়েছে"
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
    }

    private fun handleAutoCaptions() {
        val clip = getSelectedClip() ?: return
        val captions = listOf(
            "লাইক এবং সাবস্ক্রাইব করুন!",
            "আজকের ভিডিওটা অসাধারণ হতে যাচ্ছে 🔥",
            "Nova Cut দিয়ে সহজে ভাইরাল এডিট করুন",
            "স্মার্ট এআই অটো ক্যাপশন সক্রিয়"
        )
        clip.textContent = captions.random()
        previewCanvasView?.invalidate()
        Toast.makeText(this, "AI অটো সাবটাইটেল জেনারেট হয়েছে!", Toast.LENGTH_SHORT).show()
    }

    private fun showSpeedDialog() {
        val clip = getSelectedClip() ?: return
        val speeds = arrayOf("0.5x (স্লো মোশন)", "0.75x", "1.0x (স্বাভাবিক)", "1.25x", "1.5x (ফাস্ট)", "2.0x (আল্ট্রা ফাস্ট)")
        val values = floatArrayOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f)

        AlertDialog.Builder(this)
            .setTitle("ভিডিও গতি নির্বাচন করুন")
            .setItems(speeds) { _, which ->
                clip.speed = values[which]
                previewCanvasView?.invalidate()
                Toast.makeText(this, "গতি সেট করা হয়েছে: ${speeds[which]}", Toast.LENGTH_SHORT).show()
            }
            .show()
    }

    private fun showFilterPicker() {
        val clip = getSelectedClip() ?: return
        val filters = arrayOf(
            "Normal", "Cinematic", "Vintage", "Bright", "Cyberpunk",
            "Black & White", "Warm Sunset", "Cool Blue", "Moody Dark",
            "HDR Vivid", "Film Grain", "Pastel Soft", "Golden Hour",
            "Retro 90s", "Bleach Bypass", "Sepia Tone", "Emerald",
            "Amber Glow", "Urban Shadow", "Monochrome Pro"
        )
        AlertDialog.Builder(this)
            .setTitle("২০+ কালার ফিল্টার নির্বাচন করুন")
            .setItems(filters) { _, which ->
                clip.filterName = filters[which]
                previewCanvasView?.invalidate()
                Toast.makeText(this, "ফিল্টার যুক্ত হয়েছে: ${filters[which]}", Toast.LENGTH_SHORT).show()
            }
            .show()
    }

    private fun showEffectsPicker() {
        val clip = getSelectedClip() ?: return
        val effects = arrayOf("None", "Glitch", "Blur", "Shake", "Zoom", "VHS", "Flash White", "RGB Split")
        AlertDialog.Builder(this)
            .setTitle("স্পেশাল ইফেক্ট (FX)")
            .setItems(effects) { _, which ->
                clip.effectName = effects[which]
                previewCanvasView?.invalidate()
                Toast.makeText(this, "ইফেক্ট কার্যকর হয়েছে: ${effects[which]}", Toast.LENGTH_SHORT).show()
            }
            .show()
    }

    private fun showTransitionPicker() {
        val clip = getSelectedClip() ?: return
        val transitions = arrayOf("None", "Fade", "Slide", "Zoom", "Glitch Transition", "Wipe Left", "Circle Open")
        AlertDialog.Builder(this)
            .setTitle("ট্রানজিশন ইফেক্ট")
            .setItems(transitions) { _, which ->
                clip.transitionName = transitions[which]
                previewCanvasView?.invalidate()
                Toast.makeText(this, "ট্রানজিশন সেট হয়েছে: ${transitions[which]}", Toast.LENGTH_SHORT).show()
            }
            .show()
    }

    private fun showVolumeDialog() {
        val clip = getSelectedClip() ?: return
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 20, 40, 20)
        }
        val label = TextView(this).apply {
            text = "ভলিউম লেভেল: ${clip.volume}%"
            textSize = 15f
            setTextColor(Color.BLACK)
        }
        val seekBar = SeekBar(this).apply {
            max = 200
            progress = clip.volume
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) {
                    label.text = "ভলিউম লেভেল: $progress%"
                    clip.volume = progress
                }
                override fun onStartTrackingTouch(sb: SeekBar?) {}
                override fun onStopTrackingTouch(sb: SeekBar?) {}
            })
        }
        container.addView(label)
        container.addView(seekBar)

        AlertDialog.Builder(this)
            .setTitle("ভলিউম ও ফেড কন্ট্রোল")
            .setView(container)
            .setPositiveButton("সংরক্ষণ", null)
            .show()
    }

    private fun showExportDialog() {
        pausePlayback()
        val proj = currentProject ?: return

        val view = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 30, 40, 30)
        }

        val resInfo = TextView(this).apply {
            text = "রেজোলিউশন নির্বাচন করুন:"
            setTextColor(Color.BLACK)
            typeface = Typeface.DEFAULT_BOLD
            textSize = 14f
        }
        view.addView(resInfo)

        val resOptions = arrayOf("1080p (FHD)", "2K (QHD)", "4K (Ultra HD)")
        var selectedRes = proj.resolution
        val resSpinner = TextView(this).apply {
            text = "বর্তমান: $selectedRes (ট্যাপ করে পরিবর্তন করুন)"
            setTextColor(Color.parseColor("#0077FE"))
            setPadding(0, 10, 0, 20)
            setOnClickListener {
                AlertDialog.Builder(this@MainActivity)
                    .setItems(resOptions) { _, which ->
                        selectedRes = when (which) {
                            0 -> "1080p"
                            1 -> "2K"
                            else -> "4K"
                        }
                        text = "বর্তমান: $selectedRes (ট্যাপ করে পরিবর্তন করুন)"
                    }.show()
            }
        }
        view.addView(resSpinner)

        val fpsInfo = TextView(this).apply {
            text = "ফ্রেমরেট: 30 FPS / 60 FPS (স্মুথ মোশন)"
            setTextColor(Color.DKGRAY)
            textSize = 13f
        }
        view.addView(fpsInfo)

        val watermarkInfo = TextView(this).apply {
            text = "✓ নো ওয়াটারমার্ক (No Watermark Pro Enabled)"
            setTextColor(Color.parseColor("#059669"))
            textSize = 13f
            typeface = Typeface.DEFAULT_BOLD
            setPadding(0, 10, 0, 10)
        }
        view.addView(watermarkInfo)

        AlertDialog.Builder(this)
            .setTitle("ভিডিও এক্সপোর্ট (Render)")
            .setView(view)
            .setPositiveButton("এক্সপোর্ট শুরু করুন") { _, _ ->
                proj.resolution = selectedRes
                startExportProcess(proj)
            }
            .setNegativeButton("বাতিল", null)
            .show()
    }

    private fun startExportProcess(proj: VideoProject) {
        val dialogView = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(50, 40, 50, 40)
            gravity = Gravity.CENTER_HORIZONTAL
        }

        val title = TextView(this).apply {
            text = "ভিডিও এক্সপোর্ট হচ্ছে..."
            textSize = 16f
            setTextColor(Color.BLACK)
            typeface = Typeface.DEFAULT_BOLD
        }
        dialogView.addView(title)

        val progressBar = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            isIndeterminate = false
            max = 100
            progress = 0
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 30).apply {
                setMargins(0, 24, 0, 16)
            }
        }
        dialogView.addView(progressBar)

        val percentText = TextView(this).apply {
            text = "0% সম্পন্ন"
            setTextColor(Color.DKGRAY)
            textSize = 13f
        }
        dialogView.addView(percentText)

        val exportDialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .setCancelable(false)
            .create()

        exportDialog.show()

        val animator = ValueAnimator.ofInt(0, 100).apply {
            duration = 2400
            addUpdateListener { va ->
                val v = va.animatedValue as Int
                progressBar.progress = v
                percentText.text = "$v% সম্পন্ন (${proj.resolution} @ ${proj.fps}fps)"
            }
        }
        animator.start()

        mainHandler.postDelayed({
            exportDialog.dismiss()
            showExportSuccessDialog(proj)
        }, 2600)
    }

    private fun showExportSuccessDialog(proj: VideoProject) {
        val msg = "আপনার ভিডিও সফলভাবে '${proj.resolution}' কোয়ালিটিতে গ্যালারিতে সেভ হয়েছে (Watermark ছাড়া)!"
        AlertDialog.Builder(this)
            .setTitle("অভিনন্দন! 🎉")
            .setMessage(msg)
            .setPositiveButton("শেয়ার করুন") { _, _ ->
                Toast.makeText(this, "সোশ্যাল মিডিয়ায় ভিডিও শেয়ার করার জন্য প্রস্তুত!", Toast.LENGTH_LONG).show()
            }
            .setNegativeButton("ঠিক আছে", null)
            .show()
    }
}