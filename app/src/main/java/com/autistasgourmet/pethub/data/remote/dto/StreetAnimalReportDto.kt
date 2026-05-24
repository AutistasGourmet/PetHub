package com.autistasgourmet.pethub.data.remote.dto

data class StreetAnimalReportDto(
    val id: String = "",
    val reporterEmail: String = "",
    val reporterName: String = "",
    val description: String = "",
    val address: String = "",
    val photos: List<String> = emptyList(),
    val timestamp: Long = 0L
)
