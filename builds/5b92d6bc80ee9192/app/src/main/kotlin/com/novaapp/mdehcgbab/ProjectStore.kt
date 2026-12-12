package com.novaapp.mdehcgbab

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject

class ProjectStore(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("nova_cut_prefs", Context.MODE_PRIVATE)

    fun saveProjects(projects: List<VideoProject>) {
        val rootArray = JSONArray()
        for (project in projects) {
            val pObj = JSONObject()
            pObj.put("id", project.id)
            pObj.put("name", project.name)
            pObj.put("updatedAt", project.updatedAt)
            pObj.put("resolution", project.resolution)
            pObj.put("fps", project.fps)
            pObj.put("noWatermark", project.noWatermark)

            val clipsArr = JSONArray()
            for (c in project.clips) {
                val cObj = JSONObject()
                cObj.put("id", c.id)
                cObj.put("title", c.title)
                cObj.put("type", c.type)
                cObj.put("durationSec", c.durationSec.toDouble())
                cObj.put("speed", c.speed.toDouble())
                cObj.put("isReversed", c.isReversed)
                cObj.put("filterName", c.filterName)
                cObj.put("effectName", c.effectName)
                cObj.put("transitionName", c.transitionName)
                cObj.put("volume", c.volume)
                cObj.put("textContent", c.textContent)
                cObj.put("isGreenScreen", c.isGreenScreen)
                cObj.put("hasKeyframe", c.hasKeyframe)
                clipsArr.put(cObj)
            }
            pObj.put("clips", clipsArr)
            rootArray.put(pObj)
        }
        prefs.edit().putString("projects_json", rootArray.toString()).apply()
    }

    fun loadProjects(): MutableList<VideoProject> {
        val result = mutableListOf<VideoProject>()
        val raw = prefs.getString("projects_json", null) ?: return defaultStarterProjects()
        try {
            val rootArray = JSONArray(raw)
            for (i in 0 until rootArray.length()) {
                val pObj = rootArray.getJSONObject(i)
                val project = VideoProject(
                    id = pObj.getString("id"),
                    name = pObj.getString("name"),
                    updatedAt = pObj.optLong("updatedAt", System.currentTimeMillis()),
                    resolution = pObj.optString("resolution", "1080p"),
                    fps = pObj.optInt("fps", 30),
                    noWatermark = pObj.optBoolean("noWatermark", true)
                )

                val clipsArr = pObj.optJSONArray("clips")
                if (clipsArr != null) {
                    for (j in 0 until clipsArr.length()) {
                        val cObj = clipsArr.getJSONObject(j)
                        val clip = ClipItem(
                            id = cObj.getString("id"),
                            title = cObj.getString("title"),
                            type = cObj.getString("type"),
                            durationSec = cObj.getDouble("durationSec").toFloat(),
                            speed = cObj.optDouble("speed", 1.0).toFloat(),
                            isReversed = cObj.optBoolean("isReversed", false),
                            filterName = cObj.optString("filterName", "Normal"),
                            effectName = cObj.optString("effectName", "None"),
                            transitionName = cObj.optString("transitionName", "None"),
                            volume = cObj.optInt("volume", 100),
                            textContent = cObj.optString("textContent", ""),
                            isGreenScreen = cObj.optBoolean("isGreenScreen", false),
                            hasKeyframe = cObj.optBoolean("hasKeyframe", false)
                        )
                        project.clips.add(clip)
                    }
                }
                result.add(project)
            }
        } catch (_: Exception) {
            return defaultStarterProjects()
        }
        return if (result.isEmpty()) defaultStarterProjects() else result
    }

    private fun defaultStarterProjects(): MutableList<VideoProject> {
        val p1 = VideoProject(
            id = "proj_demo_1",
            name = "ঢাকা ভ্লগ ও ট্রাভেল রিলস",
            updatedAt = System.currentTimeMillis() - 3600000L,
            resolution = "4K",
            fps = 60
        )
        p1.clips.add(ClipItem("c1", "ভিডিও ক্লিপ ১ (Intro)", "video", 4.5f, 1.0f, false, "Cinematic", "Glitch", "Fade", 100, "", false, true))
        p1.clips.add(ClipItem("c2", "ব্যাকগ্রাউন্ড গান - লোফাই বিট", "audio", 6.0f, 1.0f, false, "Normal", "None", "None", 85, "", false, false))
        p1.clips.add(ClipItem("c3", "স্বাগতম Nova Cut এ!", "text", 3.0f, 1.0f, false, "Normal", "None", "Zoom", 0, "স্বাগতম Nova Cut এ!", false, true))

        val p2 = VideoProject(
            id = "proj_demo_2",
            name = "TikTok ট্রেন্ডিং শর্ট কাট",
            updatedAt = System.currentTimeMillis() - 86400000L,
            resolution = "1080p",
            fps = 30
        )
        p2.clips.add(ClipItem("c4", "নাচ ক্লিপ (Slow Mo)", "video", 5.0f, 0.5f, false, "Vintage", "Shake", "Slide", 100, "", true, false))

        return mutableListOf(p1, p2)
    }
}