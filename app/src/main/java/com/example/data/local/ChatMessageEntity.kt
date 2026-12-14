package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val text: String,
    val sender: String, // "USER" or "SUFIYA"
    val language: String, // "ENGLISH", "HINDI", "BANGLA"
    val timestamp: Long = System.currentTimeMillis(),
    val isError: Boolean = false
)
