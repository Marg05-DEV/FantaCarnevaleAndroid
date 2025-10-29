package com.example.fantacarnevale.models

class GruppoMascherato (
    var id: String = "",
    var nome: String = ""
) {
    override fun toString(): String {
        return super.toString() + ": { id: ${id}, nome: ${nome} }"
    }
}
