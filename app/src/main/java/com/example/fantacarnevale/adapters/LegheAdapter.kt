package com.example.fantacarnevale.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.fantacarnevale.R
import com.example.fantacarnevale.models.Lega
import com.example.fantacarnevale.utils.PositionHolder

class LegheAdapter(var legheList: List<Lega>, val onClick: (Int) -> Unit): RecyclerView.Adapter<LegheAdapter.LegaViewHolder>() {

    class LegaViewHolder(val row: View): RecyclerView.ViewHolder(row) {
        val legaNome: TextView = row.findViewById(R.id.textView50)
        val legaMembri: TextView = row.findViewById(R.id.textView11)

        init {
            this.itemView.isLongClickable = true
        }
    }

    fun changeList(newList: List<Lega>){
        this.legheList = newList
        notifyDataSetChanged()
    }

    // Returns a new ViewHolder
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LegaViewHolder {
        val layout = LayoutInflater.from(parent.context)
            .inflate(R.layout.lega_item, parent, false)
        return LegaViewHolder(layout)
    }

    // Returns size of data list
    override fun getItemCount(): Int {
        return legheList.size
    }

    // Displays data at a certain position
    override fun onBindViewHolder(holder: LegaViewHolder, position: Int) {

        holder.legaNome.text = legheList[position].nome
        holder.legaMembri.text = holder.itemView.context.getString(R.string.membri, legheList[position].membri.size)

        holder.itemView
            .setOnClickListener {
                onClick(position)
            }
    }

}