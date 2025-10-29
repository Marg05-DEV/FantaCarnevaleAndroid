package com.example.fantacarnevale.models

import com.google.firebase.firestore.DocumentReference

class Utente (
    var uid: String = "",
    var isAdmin: Boolean = false,
    var nickname: String = "",
    var squadra: MutableList<DocumentReference> = mutableListOf(),
    var squadraConfermata: Boolean = false,
    var punti: Double = 100.0,
    var isFirstLogin: Boolean = false
) {
    override fun toString(): String {
        return super.toString() + ": { uid: ${uid}, isAdmin: ${isAdmin}, nickname: ${nickname}, squadra: ${squadra}, squadraConfermata: ${squadraConfermata}, punti: ${punti}, isFirstLogin: ${isFirstLogin} }"
    }
}