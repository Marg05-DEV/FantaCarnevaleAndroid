package com.example.fantacarnevale.models

import com.google.firebase.Timestamp

class Regole (
    val lastUpdate: Timestamp,
    val listRegole: MutableList<String> = mutableListOf()
)