package com.autistasgourmet.pethub.data.remote.dto

data class MessageDto(
    val id: String = "",
    val senderId: String = "",
    val text: String = "",
    val timestamp: Long = 0
)
