package com.example.fantacarnevale.viewmodels

import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.fantacarnevale.database.GruppoDatabase
import com.example.fantacarnevale.models.GruppoMascherato
import com.google.firebase.firestore.DocumentReference

class GruppiViewModel: ViewModel() {
    val db = GruppoDatabase()

    private val _listGruppi = MutableLiveData<List<GruppoMascherato>>()
    val listGruppi: MutableLiveData<List<GruppoMascherato>>
        get() = _listGruppi


    fun ascoltagruppiCollection() {

        db.listGruppiListener { list ->
            _listGruppi.postValue(list)
        }

    }

    fun recuperaGruppo(gruppoNome: String, onReturn: (DocumentReference) -> Unit) {
        db.getGruppoRefByNome(gruppoNome) { ref ->
            onReturn(ref)
        }
    }

    fun getGruppoByRef(ref: DocumentReference, onReturn: (GruppoMascherato) -> Unit) {
        db.getObjectByDocReference(ref) { obj ->
            if (obj != null) {
                onReturn(obj)
            }
        }
    }

    fun addGruppo(nome: String, onReturn: (Boolean) -> Unit) {
        db.addGruppo(nome) {
            onReturn(true)
        }
    }

    fun editGruppo(gruppoDaModificare: GruppoMascherato, nome: String, onReturn: (Boolean) -> Unit) {
        db.editGruppo(gruppoDaModificare, nome) {
            onReturn(true)
        }
    }

    fun removeGruppo(gruppoDaModificare: GruppoMascherato, onReturn: (Boolean) -> Unit) {
        db.removeGruppo(gruppoDaModificare){
            onReturn(true)
        }
    }
}