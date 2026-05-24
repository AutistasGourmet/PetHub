package com.autistasgourmet.pethub.domain.model

data class Match(
    val id: String = "",
    val petId: String,
    val petName: String,
    val ownerId: String, // email del dueño
    val ownerName: String = "",
    val adopterId: String, // uid del adoptante
    val adopterName: String,
    val lastMessage: String = "",
    val lastSenderId: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
