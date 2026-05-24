package com.autistasgourmet.pethub.domain.model

data class StreetAnimalReport(
    val id: String = "",
    val reporterEmail: String = "",
    val reporterName: String = "",
    val description: String = "",
    val address: String = "",
    val photos: List<String> = emptyList(),
    val timestamp: Long = 0L
)
