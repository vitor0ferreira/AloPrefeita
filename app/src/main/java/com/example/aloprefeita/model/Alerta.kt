package com.example.aloprefeita.model

import java.sql.Timestamp
import java.time.LocalDateTime

data class Alerta(
    val id: String,
    val title: String,
    val category: String,
    val description: String?,
    val status: String,
    val latitude: Double,
    val longitude: Double,
    val photos: List<String>,
    val userId: String
)
