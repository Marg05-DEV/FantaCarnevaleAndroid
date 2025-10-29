package com.example.fantacarnevale.viewmodels

import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.fantacarnevale.database.InfoDatabase
import com.example.fantacarnevale.models.BonusMalus
import com.example.fantacarnevale.models.InfoCarnevale
import com.example.fantacarnevale.models.Regole

class InfoViewModel : ViewModel() {
    val db = InfoDatabase()

    private val _regole = MutableLiveData<Regole>()
    val regole: MutableLiveData<Regole>
        get() = _regole

    private val _bonusMalus = MutableLiveData<BonusMalus>()
    val bonusMalus: MutableLiveData<BonusMalus>
        get() = _bonusMalus

    private val _infoCarnevale = MutableLiveData<InfoCarnevale>()
    val infoCarnevale: MutableLiveData<InfoCarnevale>
        get() = _infoCarnevale

    fun ascoltaRegoleCollection() {
        db.listRegoleListener { obj ->
            _regole.postValue(obj)
        }
    }

    fun ascoltaBonusMalusCollection() {
        db.listBonusMalusListener { obj ->
            _bonusMalus.postValue(obj)
        }
    }

    fun ascoltaInfoCarnevale() {
        db.infoCarnevaleListener { obj ->
            infoCarnevale.postValue(obj)
        }
    }

    fun addRegola(regola: String, onReturn: (Boolean) -> Unit) {
        db.addRegola(regola) {
            onReturn(true)
        }
    }

    fun editRegola(oldRegola: String, newRegola: String, pos: Int, onReturn: (Boolean) -> Unit) {
        db.editRegola(oldRegola, newRegola, pos) {
            onReturn(true)
        }
    }

    fun removeRegola(regola: String, pos: Int, onReturn: (Boolean) -> Unit) {
        db.removeRegola(regola){
            onReturn(true)
        }
    }

    fun addBonusMalus(titolo: String, testo: String, punti: String, onReturn: (Boolean) -> Unit) {
        val bonus = mapOf(
            "titolo" to titolo,
            "testo" to testo,
            "punti" to punti.toInt()
        )
        db.addBonusMalus(bonus) {
            onReturn(true)
        }
    }

    fun editBonusMalus(titolo: String, testo: String, punti: String, pos: Int, onReturn: (Boolean) -> Unit) {
        val newBonus = mapOf(
            "titolo" to titolo,
            "testo" to testo,
            "punti" to punti.toInt()
        )
        db.editBonusMalus(newBonus, pos) {
            onReturn(true)
        }
    }

    fun removeBonusMalus(bonus: Map<String, Any>, pos: Int, onReturn: (Boolean) -> Unit) {
        Log.w("ProvaRimuovibonusmalus", "22222 ${bonus.toString()}")

        db.removeBonusMalus(bonus, pos) {
            onReturn(true)
        }
    }

    fun editInfo(testo: String, onReturn: (Boolean) -> Unit) {
        db.editInfo(testo) {
            onReturn(true)
        }
    }

}