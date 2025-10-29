package com.example.fantacarnevale.database

import android.util.Log
import com.example.fantacarnevale.models.Lega
import com.example.fantacarnevale.models.Previsione
import com.example.fantacarnevale.models.Utente
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.firestore

class PrevisioneDatabase {
    val db = Firebase.firestore

    fun listPrevisioniListener(onResult: (MutableList<Previsione>) -> Unit) {
        Log.i("Prova", "-----------------2.1.1----------")

        db.collection("previsioni")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    onResult(arrayListOf())
                    return@addSnapshotListener
                }
                Log.i("Prova", "-----------------2.1.2----------")

                val listPrevisioni: MutableList<Previsione> = arrayListOf()
                Log.i("Prova", "-----------------2.1.3----------")

                snapshot?.forEach {
                    Log.d("Prova", " -  ${it.id}  --- - ${it.data}")
                    it.data.forEach { data ->
                        Log.w("Prova", "${data} -> ${data.value.javaClass.toString()}")
                        Log.w("Prova", "data timestamp ${it.data.get("inizio")}")

                    }

                    listPrevisioni.add( Previsione(
                        id = it.id,
                        inizio = it.data.get("inizio") as Timestamp,
                        fine = it.data.get("fine") as Timestamp,
                        assegnato = (it.data.get("assegnato") as Long).toInt(),
                        scelte = it.data.get("scelte") as MutableList<String>,
                        domanda = it.data.get("domanda").toString(),
                        puntate = it.data.get("puntate") as MutableList<MutableMap<String, Any>>
                    ))
                    Log.d("Prova", " - ****** ${listPrevisioni.toString()}")

                }


                val now = Timestamp.now()
                onResult(listPrevisioni.sortedWith(compareBy(
                    { previsione ->
                        when {
                            previsione.assegnato == -1 && previsione.fine.seconds > now.seconds -> 0 // attivo nel futuro
                            previsione.assegnato == -1 && previsione.fine.seconds <= now.seconds -> 1 // scaduto ma non assegnato
                            previsione.assegnato >= 0 -> 2 // assegnato
                            else -> 3 // fallback
                        }
                    },
                    { previsione ->
                        when {
                            // Attivi nel futuro: dal più vicino alla scadenza al più lontano
                            previsione.assegnato == -1 && previsione.fine.seconds > now.seconds ->
                                previsione.fine.seconds
                            // Scaduti ma non assegnati: dal più recente al più lontano → ordine decrescente
                            previsione.assegnato == -1 && previsione.fine.seconds <= now.seconds ->
                                -previsione.fine.seconds
                            // Assegnati: dal più recente al più lontano → ordine decrescente
                            previsione.assegnato >= 0 ->
                                -previsione.fine.seconds
                            else -> 0L
                        }
                    }
                )).toMutableList())
            }
    }

    fun addPrevisione(domanda: String, dataFine: Timestamp, opzioni: List<String>, onComplete: (Boolean) -> Unit) {
        Log.w("prova", opzioni.toString())
        db.collection("previsioni")
            .add(Previsione(
                id = "",
                inizio = Timestamp.now(),
                fine = dataFine,
                domanda = domanda,
                assegnato = -1,
                scelte = opzioni.toMutableList(),
                puntate = arrayListOf()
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

    fun faiPuntata(previsione: Previsione, utente: Utente, puntata: Double, scelta: Int, onComplete: (Boolean) -> Unit) {
        db.collection("previsioni")
            .document(previsione.id)
            .get()
            .addOnSuccessListener { snapshot ->
                if (snapshot != null && snapshot.exists()) {
                    val listaPuntate = snapshot.get("puntate") as? MutableList<MutableMap<String, Any>> ?: mutableListOf()

                    var indexUtente = -1
                    var cont = 0

                    listaPuntate.forEach {
                        Log.e("Prova", "${(it.get("utente") as DocumentReference).path} ==? utente/${utente.uid}" )

                        if ((it.get("utente") as DocumentReference).path == "utenti/${utente.uid}") {
                            Log.e("Prova", "dentro uguaglianza utenti -> $cont")
                            indexUtente = cont
                        }
                        cont++
                    }

                    Log.e("Prova", indexUtente.toString())
                    if(indexUtente > -1) {
                        val totale = (listaPuntate[indexUtente]["punti"] as Number).toDouble().plus(puntata)
                        listaPuntate[indexUtente]["punti"] = totale
                    }
                    else {
                        val userRef = db.collection("utenti").document(utente.uid)
                        listaPuntate.add(
                            mutableMapOf(
                                "punti" to puntata,
                                "scelta" to scelta,
                                "utente" to userRef
                            )
                        )
                    }

                    db.collection("previsioni")
                        .document(previsione.id)
                        .update("puntate", listaPuntate)
                        .addOnSuccessListener {
                            db.collection("utenti")
                                .document(utente.uid)
                                .update("punti", utente.punti.minus(puntata))
                                .addOnSuccessListener {
                                    onComplete(true)
                                }
                        }
                }
            }

    }

    fun terminaPrevisione(previsione: Previsione, scelta: Int, onComplete: (Boolean) -> Unit){
        db.collection("previsioni")
            .document(previsione.id)
            .update("assegnato", scelta)
            .addOnSuccessListener {
                db.collection("previsioni")
                    .document(previsione.id)
                    .get()
                    .addOnSuccessListener { snapshot ->
                        if (snapshot != null && snapshot.exists()) {
                            val listaPuntate = snapshot.get("puntate") as? MutableList<MutableMap<String, Any>> ?: mutableListOf()

                            var totale = 0.0
                            var totaleVincitore = 0.0
                            var totVincitori = 0
                            listaPuntate.forEach {
                                totale += (it.get("punti") as Number).toDouble()
                                if ((it.get("scelta") as Number).toInt() == scelta) {
                                    totaleVincitore += (it.get("punti") as Number).toDouble()
                                    totVincitori++
                                }
                            }

                            var nuoviPunti = 0.0
                            var count = 0
                            listaPuntate.forEach {
                                count++
                                nuoviPunti = 0.0
                                if ((it.get("scelta") as Number).toInt() == scelta) {

                                    (it.get("utente") as DocumentReference)
                                        .get()
                                        .addOnSuccessListener { user ->
                                            nuoviPunti = user.get("punti") as Double
                                            val puntiDaAggiungere = ((it.get("punti") as Number).toDouble().times(totale))/totaleVincitore
                                            nuoviPunti += puntiDaAggiungere
                                            (it.get("utente") as DocumentReference)
                                                .update("punti", nuoviPunti)
                                                .addOnSuccessListener {
                                                    if (count == totVincitori) {
                                                        onComplete(true)
                                                    }
                                                }
                                        }
                                }
                            }
                        }
                    }
            }
    }


}