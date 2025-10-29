package com.example.fantacarnevale.adapters

import android.annotation.SuppressLint
import android.content.res.ColorStateList
import android.os.CountDownTimer
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.fantacarnevale.R
import com.example.fantacarnevale.models.Previsione
import com.example.fantacarnevale.utils.PositionHolder
import com.google.android.material.chip.Chip

class PrevisioniAdapter(var listPrevisioni: List<Previsione>, val positionHolder: PositionHolder): RecyclerView.Adapter<PrevisioniAdapter.PrevisioniViewHolder>() {

    class PrevisioniViewHolder(val row: View): RecyclerView.ViewHolder(row) {
        val domanda: TextView = row.findViewById(R.id.textView4)
        val timer: TextView = row.findViewById(R.id.textView_timer)
        val textViewOptions: List<TextView> = arrayListOf(
            row.findViewById(R.id.textViewOp1),
            row.findViewById(R.id.textViewOp2),
            row.findViewById(R.id.textViewOp3),
            row.findViewById(R.id.textViewOp4),
            row.findViewById(R.id.textViewOp5)
        )
        val chipOptions: List<Chip> = arrayListOf(
            row.findViewById(R.id.chipOp1),
            row.findViewById(R.id.chipOp2),
            row.findViewById(R.id.chipOp3),
            row.findViewById(R.id.chipOp4),
            row.findViewById(R.id.chipOp5)
        )

        val layoutOptions: List<ConstraintLayout> = arrayListOf(
            row.findViewById(R.id.constraintLayoutOp1),
            row.findViewById(R.id.constraintLayoutOp2),
            row.findViewById(R.id.constraintLayoutOp3),
            row.findViewById(R.id.constraintLayoutOp4),
            row.findViewById(R.id.constraintLayoutOp5)
        )

        var countDown: CountDownTimer? = null

        init {
            this.itemView.isLongClickable = true
        }
    }

    fun changeList(newList: List<Previsione>){
        this.listPrevisioni = newList
        notifyDataSetChanged()
    }

    // Returns a new ViewHolder
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PrevisioniViewHolder {
        val layout = LayoutInflater.from(parent.context)
            .inflate(R.layout.pronostico_item, parent, false)
        return PrevisioniViewHolder(layout)
    }


    // Returns size of data list
    override fun getItemCount(): Int {
        return listPrevisioni.size
    }

    // Displays data at a certain position
    override fun onBindViewHolder(holder: PrevisioniViewHolder, position: Int) {
        holder.domanda.text = listPrevisioni[holder.bindingAdapterPosition].domanda

        // Cancello timer precedente
        if (holder.countDown != null)
            holder.countDown!!.cancel()

        // Conversione del Timestamp Firestore → millisecondi
        val fineMillis = listPrevisioni[holder.bindingAdapterPosition].fine.toDate().time
        val currentMillis = System.currentTimeMillis()
        val millisToEnd = fineMillis - currentMillis

        if (millisToEnd > 0) {
            holder.countDown = object : CountDownTimer(millisToEnd, 1000) {
                override fun onTick(millisUntilFinished: Long) {
                    val seconds = (millisUntilFinished / 1000) % 60
                    val minutes = (millisUntilFinished / (1000 * 60)) % 60
                    val hours = (millisUntilFinished / (1000 * 60 * 60)) % 24
                    val days = (millisUntilFinished / (1000 * 60 * 60 * 24))

                    holder.timer.text = String.format(holder.itemView.context.getString(R.string.timer), days, hours, minutes, seconds)
                }

                override fun onFinish() {
                    holder.timer.text = holder.itemView.context.getString(R.string.terminato)
                }
            }.start()
        } else {
            if (listPrevisioni[holder.bindingAdapterPosition].assegnato < 0 )
                holder.timer.text = holder.itemView.context.getString(R.string.terminato)
            else {
                holder.timer.text = holder.itemView.context.getString(R.string.assegnato)
                holder.chipOptions[listPrevisioni[holder.bindingAdapterPosition].assegnato].chipBackgroundColor =
                    ColorStateList.valueOf(ContextCompat.getColor(holder.itemView.context, R.color.chip_positive))
                }
            }

        Log.w("Prova", "vedi un po")


        var contOption = 1
        var totale = 0.0
        listPrevisioni[holder.bindingAdapterPosition].puntate.forEach{ it ->
            Log.w("Prova", "dentro forEach TOTALE $it")

            totale += (it.get("punti") as Number).toDouble()
        }

        var totaleScelta = 0.0
        for (option in listPrevisioni[holder.bindingAdapterPosition].scelte) {
            totaleScelta = 0.0

            listPrevisioni[holder.bindingAdapterPosition].puntate.forEach{ it ->
                Log.w("Prova", "dentro forEach scelta parziale $it")
                if ((it.get("scelta") as Number).toInt() == contOption-1)
                    totaleScelta += (it.get("punti") as Number).toDouble()
            }

            holder.layoutOptions[contOption-1].visibility = View.VISIBLE

            holder.textViewOptions[contOption-1].text = listPrevisioni[holder.bindingAdapterPosition].scelte[contOption-1]

            var percentualeScelta: Double = 0.0
            if (totale > 0.0)
                percentualeScelta = (100 * totaleScelta)/totale

            holder.chipOptions[contOption-1].text = String.format(holder.itemView.context.getString(R.string.percentuale), percentualeScelta)
            contOption++
        }

        holder.itemView
            .setOnCreateContextMenuListener { menu, v, menuInfo ->
                positionHolder.position = holder.bindingAdapterPosition
            }
    }
}