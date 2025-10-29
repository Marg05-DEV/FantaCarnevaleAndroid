package com.example.fantacarnevale.adapters

import android.content.res.ColorStateList
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.text.HtmlCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.fantacarnevale.R
import com.example.fantacarnevale.models.Regole
import com.example.fantacarnevale.utils.PositionHolder
import com.google.android.material.chip.Chip

class RegolamentoAdapter(var voci: List<Any>, val positionHolder: PositionHolder): RecyclerView.Adapter<RegolamentoAdapter.RegolamentoViewHolder>() {

    class RegolamentoViewHolder(val row: View): RecyclerView.ViewHolder(row) {
        val testo: TextView = row.findViewById(R.id.textView53)
        val titolo: TextView = row.findViewById(R.id.textView_titolo)
        val punti: Chip = row.findViewById(R.id.chip_punti)

        init {
            this.itemView.isLongClickable = true
        }
    }

    fun changeList(newList: List<Any>){
        this.voci = newList
        notifyDataSetChanged()
    }

    // Returns a new ViewHolder
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RegolamentoViewHolder {
        val layout = LayoutInflater.from(parent.context)
            .inflate(R.layout.regolamento_item, parent, false)
        return RegolamentoViewHolder(layout)
    }

    override fun getItemViewType(position: Int): Int {
        var viewType = 0 //Default is 1

        if (voci[position] is String) {
            viewType = 0 // Se 0 sarà una regola
        }
        else if(voci[position] is MutableMap<*, *>) {
            viewType = 1 // Se 0 sarà una regola
        }
        return viewType
    }

    // Returns size of data list
    override fun getItemCount(): Int {
        return voci.size
    }

    // Displays data at a certain position
    override fun onBindViewHolder(holder: RegolamentoViewHolder, position: Int) {
        Log.w("Prova", "---inRegolamentoAdapter ----> ${voci[position].toString()}")

        if (holder.itemViewType == 0) {

            holder.testo.text = voci[position].toString()
            holder.titolo.visibility = View.GONE
            holder.punti.visibility = View.GONE
        }
        else if(holder.itemViewType == 1) {
            var regola = voci[position] as MutableMap<*, *>

            holder.testo.text = regola.get("testo").toString()
            holder.titolo.text = regola.get("titolo").toString()
            holder.punti.text = regola.get("punti").toString()

            var punti = 0
            if ((regola.get("punti").toString()).all { char -> char.isDigit() || (char == '-') })
                punti = regola.get("punti").toString().toInt()
            if (punti  >= 0) {
                // Colore verde
                holder.punti.chipBackgroundColor = ColorStateList.valueOf(ContextCompat.getColor(holder.itemView.context , R.color.chip_positive))
            } else {
                // Colore rosso
                holder.punti.chipBackgroundColor = ColorStateList.valueOf(ContextCompat.getColor(holder.itemView.context, R.color.chip_negative))
            }

            holder.titolo.visibility = View.VISIBLE
            holder.punti.visibility = View.VISIBLE
        }


        holder.itemView
            .setOnCreateContextMenuListener { menu, v, menuInfo ->
                positionHolder.position = position
            }
    }
}


