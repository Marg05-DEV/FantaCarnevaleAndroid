package com.example.fantacarnevale.models

import android.os.Parcel
import android.os.Parcelable
import com.google.firebase.firestore.DocumentReference

class Lega(
    var id: String? = "",
    var nome: String? = "",
    var codInvito: String? = "",
    var membri: MutableList<DocumentReference> = mutableListOf()
): Parcelable {

    constructor(parcel: Parcel) : this(
        parcel.readString(),
        parcel.readString(),
        parcel.readString(),
        mutableListOf()
    ) {
    }

    override fun toString(): String {
        return "{id: $id, nome: $nome, codInvito: $codInvito, membri: $membri}"
    }


    override fun describeContents(): Int = 0

    override fun writeToParcel(p0: Parcel, p1: Int) {
        p0.writeString(id)
        p0.writeString(nome)
        p0.writeString(codInvito)
    }

    companion object CREATOR : Parcelable.Creator<Lega> {
        override fun createFromParcel(parcel: Parcel): Lega {
            return Lega(parcel)
        }

        override fun newArray(size: Int): Array<Lega?> {
            return arrayOfNulls(size)
        }
    }
}

