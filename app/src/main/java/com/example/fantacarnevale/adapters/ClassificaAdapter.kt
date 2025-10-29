package com.example.fantacarnevale.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.fantacarnevale.R
import com.example.fantacarnevale.models.Utente
import com.example.fantacarnevale.utils.PositionHolder
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

class ClassificaAdapter(var utentiList: List<Utente>, val positionHolder: PositionHolder): RecyclerView.Adapter<ClassificaAdapter.UtenteViewHolder>() {

    class UtenteViewHolder(val row: View): RecyclerView.ViewHolder(row) {
        val utenteNickname: TextView = row.findViewById(R.id.textView26)
        val utenteImage: ImageView = row.findViewById(R.id.imageView3)
        val utentePosizione: TextView = row.findViewById(R.id.textView29)
        val utentePunti: TextView = row.findViewById(R.id.textView28)

        /*
        init {
            this.itemView.isLongClickable = true
        }*/
    }

    fun changeList(newList: List<Utente>){
        this.utentiList = newList.sortedByDescending { it.punti }
        notifyDataSetChanged()
    }

    // Returns a new ViewHolder
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UtenteViewHolder {
        val layout = LayoutInflater.from(parent.context)
            .inflate(R.layout.user_rank_item, parent, false)
        return UtenteViewHolder(layout)
    }

    // Returns size of data list
    override fun getItemCount(): Int {
        return utentiList.size
    }

    // Displays data at a certain position
    override fun onBindViewHolder(holder: UtenteViewHolder, position: Int) {

        holder.utenteNickname.text = utentiList[position].nickname

        val currentUser = Firebase.auth.currentUser
        var userImage: Int = R.drawable.user_placeholder

        if (utentiList[position].uid == currentUser?.uid) {
             userImage = when (position) {
                0 -> R.drawable.gold_medal_you_user
                1 -> R.drawable.silver_medal_you_user
                2 -> R.drawable.bronze_medal_you_user
                else -> R.drawable.you_user
            }
        }
        else {
            userImage = when (position) {
                0 -> R.drawable.gold_medal_user
                1 -> R.drawable.silver_medal_user
                2 -> R.drawable.bronze_medal_user
                else -> R.drawable.user_placeholder
            }
        }

        holder.utenteImage.setImageResource(userImage)
        holder.utentePosizione.text = holder.itemView.context.getString(R.string.rank, position+1)
        when (position) {
            0 -> holder.utentePosizione.setTextColor(holder.itemView.context.getColor(R.color.gold))
            1 -> holder.utentePosizione.setTextColor(holder.itemView.context.getColor(R.color.silver))
            2 -> holder.utentePosizione.setTextColor(holder.itemView.context.getColor(R.color.bronze))
            else -> holder.utentePosizione.setTextColor(holder.itemView.context.getColor(R.color.red))
        }
        holder.utentePunti.text = holder.itemView.context.getString(R.string.points, utentiList[position].punti)
        /*
        holder.itemView
            .setOnCreateContextMenuListener { menu, v, menuInfo ->
                positionHolder.position = position
            }*/
    }
}