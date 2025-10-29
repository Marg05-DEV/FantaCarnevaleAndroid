package com.example.fantacarnevale.models

import com.google.firebase.Timestamp

class Previsione (
    val id: String,
    val inizio: Timestamp,
    val fine: Timestamp,
    val assegnato: Int,
    val scelte: MutableList<String> = mutableListOf(),
    val domanda: String,
    val puntate: MutableList<MutableMap<String, Any>> = mutableListOf()
)