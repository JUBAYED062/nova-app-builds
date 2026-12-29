package com.novaapp.maaeefdba

data class Message(
    val id: Long,
    val text: String,
    val isMe: Boolean,
    val time: String
)