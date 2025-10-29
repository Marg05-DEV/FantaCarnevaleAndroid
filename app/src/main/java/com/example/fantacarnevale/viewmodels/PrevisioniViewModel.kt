package com.example.fantacarnevale.viewmodels

import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.fantacarnevale.database.LegaDatabase
import com.example.fantacarnevale.database.PrevisioneDatabase
import com.example.fantacarnevale.models.Lega
import com.example.fantacarnevale.models.Previsione
import com.example.fantacarnevale.models.Utente
import com.google.firebase.Timestamp

class PrevisioniViewModel: ViewModel() {
    val db = PrevisioneDatabase()

    private val _listPrevisioni = MutableLiveData<List<Previsione>>()
    val listPrevisioni: MutableLiveData<List<Previsione>>
        get() = _listPrevisioni


    fun ascoltaPrevisioniCollection() {

        db.listPrevisioniListener { list ->
            _listPrevisioni.postValue(list)
        }
    }

    fun addPrevisione(domanda: String, dataFine: Timestamp, opzioni: MutableList<String>, onReturn: (Boolean) -> Unit){
        db.addPrevisione(domanda, dataFine, opzioni.filter { it.isNotEmpty() }) {
            onReturn(true)
        }
    }

    fun faiPuntata(previsione: Previsione, utente: Utente, punti: Double, scelta: Int, onReturn: (Boolean) -> Unit) {
        db.faiPuntata(previsione, utente, punti, scelta) {
            onReturn(true)
        }
    }

    fun terminaPrevisione(previsione: Previsione, scelta: Int, onReturn: (Boolean) -> Unit) {
        db.terminaPrevisione(previsione, scelta) {
            onReturn(true)
        }
    }
}