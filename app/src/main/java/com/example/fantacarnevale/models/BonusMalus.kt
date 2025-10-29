package com.example.fantacarnevale.models

import com.google.firebase.Timestamp

class BonusMalus (
    val lastUpdate: Timestamp,
    val listBonusMalus: MutableList<MutableMap<String, Any>> = arrayListOf()
)