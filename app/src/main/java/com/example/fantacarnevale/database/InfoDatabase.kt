package com.example.fantacarnevale.database

import android.util.Log
import com.example.fantacarnevale.models.BonusMalus
import com.example.fantacarnevale.models.GruppoMascherato
import com.example.fantacarnevale.models.InfoCarnevale
import com.example.fantacarnevale.models.Lega
import com.example.fantacarnevale.models.Regole
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.firestore
import java.util.Date

class InfoDatabase {
    val db = Firebase.firestore

    fun listRegoleListener(onResult: (Regole) -> Unit) {
        db.collection("info").document("regolamento")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    onResult(Regole(
                        lastUpdate = Timestamp(Date()),
                        listRegole = arrayListOf()
                    ))
                    return@addSnapshotListener
                }

                val regolamento: Regole = Regole (
                    lastUpdate = snapshot?.data?.get("ultimaModifica") as Timestamp,
                    listRegole = snapshot?.data?.get("regole") as MutableList<String>
                )

                onResult(regolamento)
            }
    }

    fun listBonusMalusListener(onResult: (BonusMalus) -> Unit) {
        db.collection("info").document("bonusMalus")
            .addSnapshotListener { snapshot, error ->
                Log.w("Prova", "1B")

                if (error != null) {
                    onResult(BonusMalus(
                        lastUpdate = Timestamp(Date()),
                        listBonusMalus = arrayListOf()
                    ))
                    return@addSnapshotListener
                }

                Log.w("Prova", "---> ${snapshot}")

                val bonusMalus: BonusMalus = BonusMalus (
                    lastUpdate = snapshot?.data?.get("ultimaModifica") as Timestamp,
                    listBonusMalus = snapshot?.data?.get("listaBonusMalus") as MutableList<MutableMap<String, Any>>
                )
                Log.w("Prova", "B")

                onResult(bonusMalus)
            }
    }

    fun infoCarnevaleListener(onResult: (InfoCarnevale) -> Unit) {
        db.collection("info").document("infoCarnevale")
            .addSnapshotListener { snapshot, error ->
                Log.w("Prova", "1B")

                if (error != null) {
                    onResult(InfoCarnevale(
                        lastUpdate = Timestamp(Date()),
                        info = ""
                    ))
                    return@addSnapshotListener
                }

                Log.w("Prova", "---> ${snapshot}")

                val infoCarnevale: InfoCarnevale = InfoCarnevale (
                    lastUpdate = snapshot?.data?.get("ultimaModifica") as Timestamp,
                    info = snapshot?.data?.get("testo").toString()
                )
                Log.w("Prova", "B")

                onResult(infoCarnevale)
            }
    }

    fun addRegola(regola: String, onComplete: (Boolean) -> Unit) {
        db.collection("info")
            .document("regolamento")
            .update("regole", FieldValue.arrayUnion(regola),
                "ultimaModifica", Timestamp.now())
            .addOnSuccessListener {documentRef ->
                onComplete(true)
            }
    }

    fun editRegola(oldRegola: String, newRegola: String, pos: Int, onComplete: (Boolean) -> Unit) {
        db.collection("info")
            .document("regolamento")
            .get()
            .addOnSuccessListener { snapshot ->
                if (snapshot != null && snapshot.exists()) {
                    val regole = snapshot.get("regole") as? MutableList<String> ?: mutableListOf()

                    val index = regole.indexOf(oldRegola)
                    Log.w("ProvaModRegola", "$index ==? $pos")

                    if (index != -1) {
                        regole[index] = newRegola

                        db.collection("info")
                            .document("regolamento")
                            .update(
                            "regole", regole,
                            "ultimaModifica", Timestamp.now())
                            .addOnSuccessListener {
                                onComplete(true)
                            }
                    }
                }
            }
    }




    fun removeRegola(regola: String, onComplete: (Boolean) -> Unit) {
        db.collection("info")
            .document("regolamento")
            .update("regole", FieldValue.arrayRemove(regola),
                "ultimaModifica", Timestamp.now())
            .addOnSuccessListener {
                onComplete(true)
            }
    }

    fun addBonusMalus(bonus: Map<String, Any>, onComplete: (Boolean) -> Unit) {
        db.collection("info")
            .document("bonusMalus")
            .update("listaBonusMalus", FieldValue.arrayUnion(bonus),
                "ultimaModifica", Timestamp.now())
            .addOnSuccessListener {documentRef ->
                onComplete(true)
            }
    }

    fun editBonusMalus(bonus: Map<String, Any>, pos: Int, onComplete: (Boolean) -> Unit) {
        db.collection("info")
            .document("bonusMalus")
            .get()
            .addOnSuccessListener { snapshot ->
                if (snapshot != null && snapshot.exists()) {
                    val listaBonus = snapshot.get("listaBonusMalus") as? MutableList<Map<String, Any>> ?: mutableListOf()

                    if (pos != -1) {
                        listaBonus[pos] = bonus

                        db.collection("info")
                            .document("bonusMalus")
                            .update(
                                "listaBonusMalus", listaBonus,
                                "ultimaModifica", Timestamp.now())
                            .addOnSuccessListener {
                                onComplete(true)
                            }
                    }
                }
            }
    }

    fun removeBonusMalus(bonus: Map<String, Any>, pos: Int, onComplete: (Boolean) -> Unit) {
        db.collection("info")
            .document("bonusMalus")
            .get()
            .addOnSuccessListener { snapshot ->
                if (snapshot != null && snapshot.exists()) {
                    Log.w("ProvaRimuovibonusmalus", "listaBonusMalus = ${snapshot.get("listaBonusMalus")}")

                    val listaBonus = snapshot.get("listaBonusMalus") as? MutableList<Map<String, Any>> ?: mutableListOf()

                    if (pos != -1) {
                        listaBonus.removeAt(pos)

                        db.collection("info")
                            .document("bonusMalus")
                            .update(
                                "listaBonusMalus", listaBonus,
                                "ultimaModifica", Timestamp.now())
                            .addOnSuccessListener {
                                onComplete(true)
                            }
                    }
                }
            }
    }

    fun editInfo(testo: String, onComplete: (Boolean) -> Unit) {
        db.collection("info")
            .document("infoCarnevale")
            .update(
            "testo", testo,
            "ultimaModifica", Timestamp.now())
            .addOnSuccessListener {
                    onComplete(true)
            }
    }


}