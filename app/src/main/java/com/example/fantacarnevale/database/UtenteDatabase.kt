package com.example.fantacarnevale.database

import android.util.Log
import com.example.fantacarnevale.models.GruppoMascherato
import com.example.fantacarnevale.models.Utente
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.firestore

class UtenteDatabase {
    val db = Firebase.firestore

    fun utenteListener(user: FirebaseUser, onResult: (Utente?) -> Unit) {
        db.collection("utenti")
            .document(user.uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.w("ProvaErrORE", "in ERRORE: $error")
                    onResult(null)
                    return@addSnapshotListener
                }

                Log.v("ProvaVMDb", snapshot.toString())
                val utente = snapshot?.toObject(Utente::class.java)
                Log.v("ProvaVMDb2", utente.toString())

                onResult(utente)

            }
    }

    fun listUtentiListener(onResult: (MutableList<Utente>) -> Unit) {
        db.collection("utenti")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.w("ProvaErrORE", "in ERRORE: $error")
                    onResult(arrayListOf())
                    return@addSnapshotListener
                }

                Log.v("ProvaVMDb", snapshot.toString())
                val listUtenti: MutableList<Utente> = arrayListOf()
                snapshot?.forEach {
                    Log.v("ProvaFor in listUtentiListener", it.toString())

                    listUtenti.add(it.toObject(Utente::class.java))
                }
                Log.v("ProvaVMDb2", listUtenti.toString())

                listUtenti.sortBy { it.punti }

                onResult(listUtenti)
            }
    }

    fun initUtente(user: FirebaseUser, onComplete: (Boolean) -> Unit) {
        val newUtente = Utente(
            uid = user.uid,
            isAdmin = false,
            nickname = "",
            squadra = arrayListOf(),
            squadraConfermata = false,
            punti = 100.0,
            isFirstLogin = true
        )

        Log.v("ProvaAAAA", "dentro initUtente query pre")


        db.collection("utenti")
            .document(user.uid)
            .set(newUtente)
            .addOnSuccessListener { onComplete(true) }
            .addOnFailureListener { onComplete(false) }
    }

    fun updateNickname(user: FirebaseUser, newNickname: String, onComplete: (Boolean) -> Unit) {
        db.collection("utenti")
            .document(user.uid)
            .update("nickname", newNickname)
            .addOnSuccessListener { onComplete(true) }
            .addOnFailureListener { onComplete(false) }
    }

    fun notMoreFirstLogin(user: FirebaseUser) {
        db.collection("utenti")
            .document(user.uid)
            .update("firstLogin", false)
            .addOnSuccessListener { Log.v("ProvaChangeFirstLogin", "andata") }
            .addOnFailureListener { Log.v("ProvaChangeFirstLogin", "mah") }
    }

    fun addGruppoToSquadra(user: FirebaseUser, refAdd: DocumentReference){
        db.collection("utenti")
            .document(user.uid)
            .update("squadra", FieldValue.arrayUnion(refAdd))
    }

    fun confermaSquadra(user: FirebaseUser, onComplete: () -> Unit) {
        db.collection("utenti")
            .document(user.uid)
            .update("squadraConfermata", true)
            .addOnSuccessListener { onComplete() }
    }

    fun removeGruppoFromSquadra(user: FirebaseUser, ref: DocumentReference, onComplete: () -> Unit) {
        db.collection("utenti")
            .document(user.uid)
            .update("squadra", FieldValue.arrayRemove(ref))
            .addOnSuccessListener { onComplete() }

    }

    fun getUtenteRef(user: FirebaseUser, onComplete: (DocumentReference) -> Unit) {
        val userRef = db.collection("utenti").document(user.uid)
        onComplete(userRef)
    }

    fun getUtenteByRef(ref: DocumentReference, onComplete: (Utente) -> Unit) {
        Log.v("ProvaUtenteDB", "cDENTROx $ref -> ${ref.path}")
        Log.v("Prova", "-*-*-*-*-*-*-*--*-* ${db.document(ref.path)}")

        ref.get()
            .addOnSuccessListener { document ->
                Log.d("Prova", "*//*")

                Log.d("Prova", "fatto $document")
                val user = Utente(
                    uid = document.id,
                    isAdmin = document.data?.get("admin") as Boolean,
                    nickname = document.data?.get("nickname").toString(),
                    squadra = document.data?.get("squadra") as MutableList<DocumentReference>,
                    squadraConfermata = document.data?.get("squadraConfermata") as Boolean,
                    punti = (document.data?.get("punti") as Number).toDouble(),
                    isFirstLogin = document.data?.get("firstLogin") as Boolean )
                Log.d("Prova in UtenteDatabase", document.data.toString())
                onComplete(user)
            }
            .addOnFailureListener { exception ->
                Log.w("Prova", "hai fallito? $exception")
            }
        Log.d("ProvaFine", "5555555555 fine?")
    }

    fun assegnaBonus(gruppo: GruppoMascherato, bonus: Map<String, Any>, onComplete: (Boolean) -> Unit) {
        val gruppoRef = db.collection("gruppiMascherati").document(gruppo.id)
        val incremento = bonus.get("punti").toString().toLong()

        db.collection("utenti")
            .whereArrayContains("squadra", gruppoRef)
            .get()
            .addOnSuccessListener { result ->
                for (document in result) {
                    val squadraConfermata = document.getBoolean("squadraConfermata") ?: false
                    if (squadraConfermata) {
                        val puntiCorrenti = document.getLong("punti") ?: 0
                        val nuoviPunti = puntiCorrenti.plus(incremento)

                        db.collection("utenti").document(document.id)
                            .update("punti", nuoviPunti)
                            .addOnSuccessListener {
                                Log.d("Firestore", "Aggiornato ${document.id} a $nuoviPunti punti")
                                onComplete(true)
                            }
                    }
                }
            }
            .addOnFailureListener { e ->
                Log.e("Firestore", "Errore nella query", e)
            }
    }

}