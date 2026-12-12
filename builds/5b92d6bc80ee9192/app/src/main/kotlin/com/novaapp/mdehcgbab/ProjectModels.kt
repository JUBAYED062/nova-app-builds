package com.novaapp.mdehcgbab

import java.io.Serializable

data class ClipItem(
    val id: String,
    var title: String,
    var type: String, // "video", "photo", "audio", "text"
    var durationSec: Float,
    var speed: Float = 1.0f,
    var isReversed: Boolean = false,
    var filterName: String = "Normal",
    var effectName: String = "None",
    var transitionName: String = "None",
    var volume: Int = 100,
    var textContent: String = "",
    var isGreenScreen: Boolean = false,
    var hasKeyframe: Boolean = false
) : Serializable

data class VideoProject(
    val id: String,
    var name: String,
    var updatedAt: Long,
    var resolution: String = "1080p",
    var fps: Int = 30,
    var noWatermark: Boolean = true,
    var clips: MutableList<ClipItem> = mutableListOf()
) : Serializable