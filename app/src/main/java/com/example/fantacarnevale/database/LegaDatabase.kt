package com.example.fantacarnevale.database

import android.util.Log
import com.example.fantacarnevale.models.GruppoMascherato
import com.example.fantacarnevale.models.Lega
import com.example.fantacarnevale.models.Utente
import com.google.firebase.Firebase
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.firestore

class LegaDatabase {
    val db = Firebase.firestore

    fun listLegheListener(onResult: (MutableList<Lega>) -> Unit) {
        db.collection("leghe")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    onResult(arrayListOf())
                    return@addSnapshotListener
                }

                val listLeghe: MutableList<Lega> = arrayListOf()
                snapshot?.forEach {
                    Log.d("Prova", " -  ${it.id}  --- - ${it.data} + ${it.toObject(Lega::class.java).toString()}")

                    listLeghe.add(Lega(
                        id = it.id,
                        nome = it.data["nome"].toString(),
                        codInvito = it.data["codInvito"].toString(),
                        membri = it.data["membri"] as MutableList<DocumentReference>
                    ))
                    Log.d("Prova", " - ****** ${listLeghe.toString()}")

                }

                listLeghe.sortBy { it.nome }

                onResult(listLeghe)
            }
    }

    fun getLegaById(id: String, onComplete: (Lega) -> Unit) {
        db.collection("leghe")
            .document(id)
            .get()
            .addOnSuccessListener { document ->
                Log.v("ProvaDentroLegaDB", document.data.toString())
                val lega: Lega = Lega(
                    id = document.id,
                    nome = document.data?.get("nome").toString(),
                    codInvito = document.data?.get("codInvito").toString(),
                    membri = document.data?.get("membri") as MutableList<DocumentReference>
                )
                val membriRaw = document.data?.get("membri") as? List<*> ?: emptyList<Any>()
                membriRaw.forEachIndexed { index, it ->
                    Log.d("ProvaCheckMembri", "[$index] valore=$it, tipo=${it?.javaClass?.name}")
                }
                onComplete(lega)
            }
    }

    fun removeUtenteFromLega(user: String, lega: String, onComplete: (Boolean) -> Unit) {
        val utenteRef = db.collection("utenti").document(user)

        db.collection("leghe")
            .document(lega)
            .update("membri", FieldValue.arrayRemove(utenteRef))
            .addOnSuccessListener {
                onComplete(true)
            }

    }

    fun unisciUtenteToLega(user: String, lega: String, onComplete: (Boolean) -> Unit) {
        val utenteRef = db.collection("utenti").document(user)

        db.collection("leghe")
            .document(lega)
            .update("membri", FieldValue.arrayUnion(utenteRef))
            .addOnSuccessListener {
                onComplete(true)
            }

    }

    fun addLega(nome: String, cod: String, creator: Utente, onComplete: (Boolean) -> Unit) {
        val refCreator = db.collection("utenti").document(creator.uid)

        db.collection("leghe")
            .add(
                Lega(
                    nome = nome,
                    id = "",
                    codInvito = cod,
                    membri = arrayListOf(refCreator)
                ))
            .addOnSuccessListener {documentRef ->
                val idGenerato = documentRef.id
                Log.d("Firestore", "Gruppo creato con ID: $idGenerato")

                documentRef.update("id", idGenerato)
                    .addOnSuccessListener {
                        Log.d("Firestore", "Campo id aggiunto con successo")
                        onComplete(true)
                    }
                    .addOnFailureListener { e ->
                        Log.e("Firestore", "Errore nell'aggiornamento dell'id", e)
                        onComplete(false)
                    }
            }
    }

}