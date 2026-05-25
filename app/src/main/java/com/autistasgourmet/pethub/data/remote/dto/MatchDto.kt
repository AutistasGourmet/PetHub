package com.autistasgourmet.pethub.data.remote.dto

data class MatchDto(
    val id: String = "",
    val petId: String = "",
    val petName: String = "",
    val ownerId: String = "",
    val ownerName: String = "",
    val adopterId: String = "",
    val adopterName: String = "",
    val lastMessage: String = "",
    val lastSenderId: String = "",
    val timestamp: Long = 0
)
