package com.example.fantacarnevale.fragments

import android.os.Bundle
import android.util.Log
import android.view.ContextMenu
import android.view.LayoutInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.text.HtmlCompat
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.RecyclerView
import com.example.fantacarnevale.R
import com.example.fantacarnevale.adapters.GruppiMascheratiAdapter
import com.example.fantacarnevale.adapters.LegheAdapter
import com.example.fantacarnevale.adapters.RegolamentoAdapter
import com.example.fantacarnevale.databinding.FragmentInfoRegolamentoBinding
import com.example.fantacarnevale.models.GruppoMascherato
import com.example.fantacarnevale.models.Lega
import com.example.fantacarnevale.models.Regole
import com.example.fantacarnevale.utils.PositionHolder
import com.example.fantacarnevale.viewmodels.InfoViewModel
import com.example.fantacarnevale.viewmodels.UtenteViewModel
import com.google.android.material.textfield.TextInputEditText
import java.text.SimpleDateFormat
import java.util.Locale

class RegolamentoInfoFragment:Fragment() {
    lateinit var binding: FragmentInfoRegolamentoBinding
    val utenteViewModel: UtenteViewModel by viewModels()
    val infoViewModel: InfoViewModel by viewModels()
    val positionHolder = PositionHolder(0)


    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = DataBindingUtil.inflate<FragmentInfoRegolamentoBinding>(inflater, R.layout.fragment_info_regolamento, container, false)
        registerForContextMenu(binding.recyclerViewRegolamento)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val recyclerView: RecyclerView = binding.recyclerViewRegolamento
        recyclerView.adapter = RegolamentoAdapter(arrayListOf(), positionHolder)

        val regolamentoAdapter: RegolamentoAdapter = recyclerView.adapter as RegolamentoAdapter

        utenteViewModel.ascoltaUtente()
        infoViewModel.ascoltaRegoleCollection()

        utenteViewModel.utente.observe(viewLifecycleOwner) { _ ->
            if (utenteViewModel.utente.value?.isAdmin == true) {
                binding.floatingActionButton3.visibility = View.VISIBLE
            } else {
                binding.floatingActionButton3.visibility = View.GONE
            }

            binding.floatingActionButton3.setOnClickListener {
                addRegola()
            }
        }

        infoViewModel.regole.observe(viewLifecycleOwner) {
            val ultima_modifica = infoViewModel.regole.value.lastUpdate.toDate()
            val formatter = SimpleDateFormat("dd MMMM yyyy, HH:mm", Locale.getDefault())
            val formatted_ultima_modifica = formatter.format(ultima_modifica)
            val htmlLastEdit =
                "<b>Ultima Modifica:</b> <i>${formatted_ultima_modifica}</i>".trimIndent()
            binding.textView57.text =
                HtmlCompat.fromHtml(htmlLastEdit, HtmlCompat.FROM_HTML_MODE_LEGACY)

            val regole: Regole = infoViewModel.regole.value
            regolamentoAdapter.changeList(regole.listRegole.toList())
        }
    }

    override fun onCreateContextMenu(
        menu: ContextMenu,
        v: View,
        menuInfo: ContextMenu.ContextMenuInfo?
    ) {
        super.onCreateContextMenu(menu, v, menuInfo)

        Log.w("Prova", "contextMenu aperto")
        activity?.menuInflater?.inflate(R.menu.regolamento_context_menu, menu)
        val editItem = menu.findItem(R.id.context_edit)
        val removeItem = menu.findItem(R.id.context_remove)
        val addPointsItem = menu.findItem(R.id.context_add_points)

        addPointsItem.isVisible = false

        if (utenteViewModel.utente.value?.isAdmin == true) {
            Log.w("Prova", "contextMenu aperto dall'admin")
            editItem.isVisible = true
            removeItem.isVisible = true
        }
        else {
            editItem.isVisible = false
            removeItem.isVisible = false
        }

    }

    override fun onContextItemSelected(item: MenuItem): Boolean {
        val regolamentoAdapter: RegolamentoAdapter = binding.recyclerViewRegolamento.adapter as RegolamentoAdapter
        return when (item.itemId) {
            R.id.context_edit -> {
                var regolaDaModificare = regolamentoAdapter.voci.get(positionHolder.position).toString()
                editRegola(regolaDaModificare, positionHolder.position)
                true
            }
            R.id.context_remove -> {
                Log.w("pROVA", "Rimuovi regola context menu")
                var regolaDaRimuovere = regolamentoAdapter.voci.get(positionHolder.position).toString()
                Log.w("pROVA", "Rimuovi regola context menu $regolaDaRimuovere")

                rimuoviRegola(regolaDaRimuovere, positionHolder.position)
                Log.w("pROVA", "Rimuovi regola context menu 3")

                true
            }/*
            R.id.context_add_points -> {
                var regolaDaAssegnare = regolamentoAdapter.voci.get(positionHolder.position)
                (regolaDaAssegnare)
                true
            }*/
            else -> return false
        }
    }

    fun addRegola() {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_cu_regola, null)

        val regolaEditText = dialogView.findViewById<TextInputEditText>(R.id.editTextRegola)

        val dialog = AlertDialog.Builder(requireContext())
            .setTitle("Crea nuova regola")
            .setView(dialogView)
            .setPositiveButton("Crea", null)
            .setNegativeButton("Annulla") { dialogInterface, _ -> dialogInterface.dismiss() }
            .create()

        dialog.setOnShowListener {
            val positiveButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            positiveButton.setOnClickListener {
                val nuovaRegola = regolaEditText.text.toString().trim()
                if (nuovaRegola.isEmpty()) {
                    regolaEditText.error = "Inserisci una regola valida"
                } else {
                    infoViewModel.addRegola(nuovaRegola) {
                        Toast.makeText(activity, "Hai aggiunto la nuova regola", Toast.LENGTH_SHORT).show()
                    }
                    dialog.dismiss()
                }
            }
        }

        dialog.show()
    }

    fun editRegola(regolaDaModificare: String, pos: Int) {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_cu_regola, null)

        val nomeEditText = dialogView.findViewById<TextInputEditText>(R.id.editTextRegola)
        nomeEditText.setText(regolaDaModificare)

        val dialog = AlertDialog.Builder(requireContext())
            .setTitle("Modifica regola")
            .setView(dialogView)
            .setPositiveButton("Modifica", null)
            .setNegativeButton("Annulla") { dialogInterface, _ -> dialogInterface.dismiss() }
            .create()

        dialog.setOnShowListener {
            val positiveButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            positiveButton.setOnClickListener {
                val regola = nomeEditText.text.toString().trim()
                if (regola.isEmpty()) {
                    nomeEditText.error = "Inserisci una regola valida"
                }
                else if(regola == regolaDaModificare) {
                    nomeEditText.error = "I dati inseriti sono invariati"
                }
                else{
                    infoViewModel.editRegola(regolaDaModificare, regola, pos) {
                        Toast.makeText(activity, "Hai modificato la regola", Toast.LENGTH_SHORT).show()

                    }
                    dialog.dismiss()
                }
            }
        }

        dialog.show()
    }

    fun rimuoviRegola(regolaDaRimuovere: String, pos: Int) {
        val dialog = AlertDialog.Builder(requireContext())
            .setTitle("Conferma rimuovi regola")
            .setMessage("Sei sicuro di voler rimuovere questa regola? Questa azione non può essere annullata.")
            .setPositiveButton("Conferma") { dialog, _ ->
                infoViewModel.removeRegola(regolaDaRimuovere, pos) { result ->
                    if (result) {
                        Toast.makeText(activity,"Hai rimosso la regola", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton("Annulla") { dialogInterface, _ -> dialogInterface.dismiss() }

        dialog.show()

    }


}