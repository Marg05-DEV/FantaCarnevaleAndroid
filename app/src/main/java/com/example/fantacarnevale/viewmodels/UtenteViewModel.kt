package com.example.fantacarnevale.viewmodels

import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.fantacarnevale.database.UtenteDatabase
import com.example.fantacarnevale.models.GruppoMascherato
import com.example.fantacarnevale.models.Utente
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUserMetadata
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentReference

class UtenteViewModel: ViewModel() {
    val user = Firebase.auth.currentUser
    val db = UtenteDatabase()

    private val _utente = MutableLiveData<Utente?>()
    val utente: MutableLiveData<Utente?>
        get() = _utente

    private val _listUtenti = MutableLiveData<List<Utente>>()
    val listUtenti: MutableLiveData<List<Utente>>
        get() = _listUtenti

    fun aggiornaUtente(utente: Utente?) {
        if (utente != null) {
            _utente.postValue(utente)
        }
    }


    fun checkAndInitUtente(autologin: Boolean) {
        Log.v("ProvaAAAA", "dentro checkInit")

        val metadata_user: FirebaseUserMetadata? = user?.metadata

        if (metadata_user?.creationTimestamp == metadata_user?.lastSignInTimestamp && !autologin) {

            if (user != null) {
                db.initUtente(user) { result ->
                    if (result) {
                        Log.v("ProvaNewUtente", "documento dell' utente ${user.uid} creato")
                    } else {
                        Log.v("ProvaNewUtente", "init FALLITO")

                    }
                }
            }
        }
        else {
            Log.v("Prova1", "Ciao ${user?.displayName}, ci rivediamo" )
        }
    }

    fun updateNickname(newNickname: String, onReturn: (String) -> Unit){
        if (newNickname.isEmpty())
            onReturn("Impossibile modificare il nome utente. Campo vuoto")
        else {
            if (user != null) {
                db.updateNickname(user, newNickname) { result ->
                    if (result) { onReturn("Il nome utente è stato modificato in ${newNickname}") }
                    else { onReturn("Errore nel modificare il nome utente") }
                }
            }
        }
    }

    fun ascoltaUtente() {
        if (user != null) {
            db.utenteListener(user) { utente ->
                aggiornaUtente(utente)
            }
        }
    }

    fun ascoltaUtentiCollection() {
        if (user != null) {
            db.listUtentiListener { list ->
                _listUtenti.postValue(list)
            }
        }
    }

    fun addGruppoToSquadra(ref: DocumentReference, onReturn: (String) -> Unit) {
        if (utente.value?.squadraConfermata == false) {
            if ((utente.value?.squadra?.size ?: 0) < 3) {
                val refGruppiSquadra: MutableList<String> = arrayListOf()
                utente.value?.squadra?.forEach{ it -> refGruppiSquadra.add(it.path)}
                if (ref.path !in refGruppiSquadra) {
                    if (user != null) {
                        db.addGruppoToSquadra(user, ref)
                        onReturn("Aggiunto gruppo alla tua squadra")
                    }
                }
                else onReturn("Gruppo già presente nella tua squadra")
            }
            else onReturn("Impossibile aggiungere gruppo. Squadra al completo")
        }
        else onReturn("Hai già confermato la tua squadra. Non puoi modificarla")
    }

    fun notMoreFirstLogin() {
        if (user != null) {
            db.notMoreFirstLogin(user)
            }
        }

    fun confermaSquadra(onReturn: () -> Unit) {
        if (user != null) {
            db.confermaSquadra(user) {
                onReturn()
            }
        }
    }

    fun removeGruppoFromSquadra(ref: DocumentReference, onReturn: () -> Unit) {
        if (user != null) {
            db.removeGruppoFromSquadra(user, ref) {
                onReturn()
            }
        }
    }

    fun getUtenteRef(onReturn: (DocumentReference) -> Unit) {
        if (user != null) {
            db.getUtenteRef(user) { ref ->
                onReturn(ref)
            }
        }
    }

    fun getUtenteByRef(ref: DocumentReference, onReturn: (Utente) -> Unit) {
        Log.v("ProvaUtenteVM", "dentroOO0000")
        db.getUtenteByRef(ref) { ut ->
            Log.d("Prova", "Non è che per sbaglio?")

            onReturn(ut)
        }
        Log.d("Prova", "Non è che per sbaglio, qui si????")

    }

    fun assegnaBonus(gruppo: GruppoMascherato, bonus: Map<String, Any>, onReturn: (Boolean) -> Unit) {
        db.assegnaBonus(gruppo, bonus) {
            onReturn(true)
        }
    }
}
