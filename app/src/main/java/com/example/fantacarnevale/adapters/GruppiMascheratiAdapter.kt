package com.example.fantacarnevale.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.fantacarnevale.R
import com.example.fantacarnevale.models.GruppoMascherato
import com.example.fantacarnevale.utils.PositionHolder

class GruppiMascheratiAdapter(var gruppiList: List<GruppoMascherato>, val positionHolder: PositionHolder): RecyclerView.Adapter<GruppiMascheratiAdapter.GruppoViewHolder>() {

    class GruppoViewHolder(val row: View): RecyclerView.ViewHolder(row) {
        val gruppoNome: TextView = row.findViewById(R.id.textView41)

        init {
            this.itemView.isLongClickable = true
        }
    }

    fun changeList(newList: List<GruppoMascherato>){
        this.gruppiList = newList
        notifyDataSetChanged()
    }

    // Returns a new ViewHolder
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GruppoViewHolder {
        val layout = LayoutInflater.from(parent.context)
            .inflate(R.layout.gruppo_mascherato_item, parent, false)
        return GruppoViewHolder(layout)
    }

    // Returns size of data list
    override fun getItemCount(): Int {
        return gruppiList.size
    }

    // Displays data at a certain position
    override fun onBindViewHolder(holder: GruppoViewHolder, position: Int) {
        holder.gruppoNome.text = gruppiList[position].nome

        holder.itemView
            .setOnCreateContextMenuListener { menu, v, menuInfo ->
                positionHolder.position = position
            }
    }
}