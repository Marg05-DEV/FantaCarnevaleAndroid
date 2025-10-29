package com.example.fantacarnevale.database

import android.util.Log
import com.example.fantacarnevale.models.GruppoMascherato
import com.google.firebase.Firebase
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.firestore

class GruppoDatabase {
    val db = Firebase.firestore

    fun listGruppiListener(onResult: (MutableList<GruppoMascherato>) -> Unit) {
        db.collection("gruppiMascherati")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.w("ProvaErrORE", "in ERRORE: $error")
                    onResult(arrayListOf())
                    return@addSnapshotListener
                }

                val listGruppi: MutableList<GruppoMascherato> = arrayListOf()

                snapshot?.forEach {
                    listGruppi.add(it.toObject(GruppoMascherato::class.java))
                }

                listGruppi.sortBy { it.nome }

                onResult(listGruppi)
            }
    }

    fun getObjectByDocReference(ref: DocumentReference, onReturn: (GruppoMascherato?) -> Unit) {
        db.document(ref.path)
            .get()
            .addOnSuccessListener { snapshot ->
                val gruppo = snapshot?.toObject(GruppoMascherato::class.java)
                onReturn(gruppo)
            }

    }

    fun getGruppoRefByNome(nome: String, onComplete: (DocumentReference) -> Unit) {
        db.collection("gruppiMascherati")
            .whereEqualTo("nome", nome)
            .get()
            .addOnSuccessListener { snapshot ->
                onComplete(snapshot.first().reference)
            }
    }

    fun addGruppo(nome: String, onComplete: (Boolean) -> Unit) {
        db.collection("gruppiMascherati")
            .add(GruppoMascherato(
                nome = nome,
                id = ""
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

    fun editGruppo(gruppoMascherato: GruppoMascherato, nome: String, onComplete: (Boolean) -> Unit) {
        db.collection("gruppiMascherati")
            .document(gruppoMascherato.id)
            .update("nome", nome)
            .addOnSuccessListener {
                onComplete(true)
            }
    }

    fun removeGruppo(gruppoMascherato: GruppoMascherato, onComplete: (Boolean) -> Unit) {
        db.collection("gruppiMascherati")
            .document(gruppoMascherato.id)
            .delete()
            .addOnSuccessListener {
                onComplete(true)
            }
    }
}