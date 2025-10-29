package com.example.fantacarnevale.viewmodels

import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.fantacarnevale.database.LegaDatabase
import com.example.fantacarnevale.models.GruppoMascherato
import com.example.fantacarnevale.models.Lega
import com.example.fantacarnevale.models.Utente

class LegheViewModel : ViewModel() {
    val db = LegaDatabase()

    private val _listLeghe = MutableLiveData<List<Lega>>()
    val listLeghe: MutableLiveData<List<Lega>>
        get() = _listLeghe


    fun ascoltaLegheCollection() {
        db.listLegheListener { list ->
            _listLeghe.postValue(list)
            Log.w("prova", "fatto ascoltaLeghe")
        }
    }

    fun getLegaById(id: String, onReturn: (Lega) -> Unit) {
        db.getLegaById(id) { result ->
            onReturn(result)
        }
    }

    fun lasciaLega(idUtente: String, idLega: String, onReturn: (Boolean) -> Unit) {
        db.removeUtenteFromLega(idUtente, idLega) { result ->
            onReturn(result)
        }
    }

    fun unisciUtenteALega(idUtente: String, idLega: String, onReturn: (Boolean) -> Unit) {
        db.unisciUtenteToLega(idUtente, idLega) { result ->
            onReturn(result)
        }
    }

    fun addLega(nome: String, cod: String, creator: Utente, onReturn: (Boolean) -> Unit){
        db.addLega(nome, cod, creator) {
            onReturn(true)
        }
    }
}