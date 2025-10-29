package com.example.fantacarnevale.fragments

import android.os.Bundle
import android.util.Log
import android.view.ContextMenu
import android.view.LayoutInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.text.HtmlCompat
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.RecyclerView
import com.example.fantacarnevale.R
import com.example.fantacarnevale.adapters.RegolamentoAdapter
import com.example.fantacarnevale.databinding.FragmentInfoBonusMalusBinding
import com.example.fantacarnevale.models.BonusMalus
import com.example.fantacarnevale.models.GruppoMascherato
import com.example.fantacarnevale.models.Regole
import com.example.fantacarnevale.utils.PositionHolder
import com.example.fantacarnevale.viewmodels.GruppiViewModel
import com.example.fantacarnevale.viewmodels.InfoViewModel
import com.example.fantacarnevale.viewmodels.UtenteViewModel
import com.google.android.material.textfield.TextInputEditText
import java.text.SimpleDateFormat
import java.util.Locale

class BonusMalusInfoFragment: Fragment() {
    lateinit var binding: FragmentInfoBonusMalusBinding
    val utenteViewModel: UtenteViewModel by viewModels()
    val infoViewModel: InfoViewModel by viewModels()
    val gruppiViewModel: GruppiViewModel by viewModels()
    val positionHolder = PositionHolder(0)


    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = DataBindingUtil.inflate<FragmentInfoBonusMalusBinding>(inflater, R.layout.fragment_info_bonus_malus, container, false)
        registerForContextMenu(binding.recyclerViewBonusMalus)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val recyclerView: RecyclerView = binding.recyclerViewBonusMalus
        recyclerView.adapter = RegolamentoAdapter(arrayListOf(), positionHolder)

        val regolamentoAdapter: RegolamentoAdapter = recyclerView.adapter as RegolamentoAdapter

        utenteViewModel.ascoltaUtente()
        infoViewModel.ascoltaBonusMalusCollection()


        utenteViewModel.utente.observe(viewLifecycleOwner) { _ ->
            if (utenteViewModel.utente.value?.isAdmin == true) {
                binding.floatingActionButton4.visibility = View.VISIBLE
            } else {
                binding.floatingActionButton4.visibility = View.GONE
            }

            binding.floatingActionButton4.setOnClickListener {
                addBonusMalus()
            }
        }

        infoViewModel.bonusMalus.observe(viewLifecycleOwner) {

            val ultima_modifica = infoViewModel.bonusMalus.value.lastUpdate.toDate()
            val formatter = SimpleDateFormat("dd MMMM yyyy, HH:mm", Locale.getDefault())
            val formatted_ultima_modifica = formatter.format(ultima_modifica)
            val htmlLastEdit = "<b>Ultima Modifica:</b> <i>${formatted_ultima_modifica}</i>".trimIndent()
            binding.textView58.text = HtmlCompat.fromHtml(htmlLastEdit, HtmlCompat.FROM_HTML_MODE_LEGACY)

            val bonusMalus: BonusMalus = infoViewModel.bonusMalus.value

            regolamentoAdapter.changeList(bonusMalus.listBonusMalus)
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


        if (utenteViewModel.utente.value?.isAdmin == true) {
            Log.w("Prova", "contextMenu aperto dall'admin")
            editItem.isVisible = true
            removeItem.isVisible = true
            addPointsItem.isVisible = true
        }
        else {
            editItem.isVisible = false
            removeItem.isVisible = false
            addPointsItem.isVisible = false
        }

    }

    override fun onContextItemSelected(item: MenuItem): Boolean {
        val regolamentoAdapter: RegolamentoAdapter = binding.recyclerViewBonusMalus.adapter as RegolamentoAdapter
        return when (item.itemId) {
            R.id.context_edit -> {
                var regolaDaModificare = regolamentoAdapter.voci.get(positionHolder.position) as Map<String, Any>
                editBonusMalus(regolaDaModificare, positionHolder.position)
                true
            }
            R.id.context_remove -> {
                var regolaDaRimuovere = regolamentoAdapter.voci.get(positionHolder.position) as Map<String, Any>
                rimuoviBonusMalus(regolaDaRimuovere, positionHolder.position)
                true
            }
            R.id.context_add_points -> {
                var bonusMalus = regolamentoAdapter.voci.get(positionHolder.position) as Map<String, Any>
                assegnaBonusMalus(bonusMalus, positionHolder.position)
                true
            }
            else -> return false
        }
    }

    fun addBonusMalus() {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_cu_bonus, null)

        val titoloEditText = dialogView.findViewById<TextInputEditText>(R.id.editTextTitolo)
        val testoEditText = dialogView.findViewById<TextInputEditText>(R.id.editTextTesto)
        val puntiEditText = dialogView.findViewById<TextInputEditText>(R.id.editTextPunti)

        val dialog = AlertDialog.Builder(requireContext())
            .setTitle("Crea nuovo bonus/malus")
            .setView(dialogView)
            .setPositiveButton("Crea", null)
            .setNegativeButton("Annulla") { dialogInterface, _ -> dialogInterface.dismiss() }
            .create()

        dialog.setOnShowListener {
            val positiveButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            positiveButton.setOnClickListener {
                val nuovoTitolo = titoloEditText.text.toString().trim()
                val nuovoTesto = testoEditText.text.toString().trim()
                val nuovoPunti = puntiEditText.text.toString().trim()

                var not_error: Boolean = true

                if (nuovoTitolo.isEmpty()) {
                    not_error = false
                    titoloEditText.error = "Inserisci un titolo valido"
                }
                if (nuovoTesto.isEmpty()) {
                    not_error = false
                    testoEditText.error = "Inserisci un testo valido"
                }
                if (nuovoPunti.isEmpty()) {
                    not_error = false
                    puntiEditText.error = "Inserisci un punteggio valido"
                }

                if (not_error){
                    infoViewModel.addBonusMalus(nuovoTitolo, nuovoTesto, nuovoPunti) {
                        Toast.makeText(activity, "Hai aggiunto il nuovo bonus/malus", Toast.LENGTH_SHORT).show()
                    }
                    dialog.dismiss()
                }
            }
        }

        dialog.show()
    }

    fun editBonusMalus(regolaDaModificare: Map<String, Any>, pos: Int) {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_cu_bonus, null)

        val titoloEditText = dialogView.findViewById<TextInputEditText>(R.id.editTextTitolo)
        titoloEditText.setText(regolaDaModificare.get("titolo").toString())

        val testoEditText = dialogView.findViewById<TextInputEditText>(R.id.editTextTesto)
        testoEditText.setText(regolaDaModificare.get("testo").toString())

        val puntiEditText = dialogView.findViewById<TextInputEditText>(R.id.editTextPunti)
        puntiEditText.setText(regolaDaModificare.get("punti").toString())


        val dialog = AlertDialog.Builder(requireContext())
            .setTitle("Modifica bonus/malus")
            .setView(dialogView)
            .setPositiveButton("Modifica", null)
            .setNegativeButton("Annulla") { dialogInterface, _ -> dialogInterface.dismiss() }
            .create()

        dialog.setOnShowListener {
            val positiveButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            positiveButton.setOnClickListener {
                val nuovoTitolo = titoloEditText.text.toString().trim()
                val nuovoTesto = testoEditText.text.toString().trim()
                val nuovoPunti = puntiEditText.text.toString().trim()

                var not_error: Boolean = true

                if (nuovoTitolo.isEmpty()) {
                    not_error = false
                    titoloEditText.error = "Inserisci un titolo valido"
                }

                if (nuovoTesto.isEmpty()) {
                    not_error = false
                    testoEditText.error = "Inserisci un testo valido"
                }

                if (nuovoPunti.isEmpty()) {
                    not_error = false
                    puntiEditText.error = "Inserisci un punteggio valido"
                }
                if (nuovoTitolo == regolaDaModificare.get("titolo").toString() &&
                    nuovoTesto == regolaDaModificare.get("testo").toString() &&
                    nuovoPunti == regolaDaModificare.get("punti").toString()) {
                    not_error = false
                    titoloEditText.error = "I dati inseriti sono invariati"
                    titoloEditText.error = "I dati inseriti sono invariati"
                    titoloEditText.error = "I dati inseriti sono invariati"
                }

                if (not_error){
                    infoViewModel.editBonusMalus(nuovoTitolo, nuovoTesto, nuovoPunti, pos) {
                        Toast.makeText(activity, "Hai modificato il bonus/malus", Toast.LENGTH_SHORT).show()
                    }
                    dialog.dismiss()
                }
            }
        }

        dialog.show()
    }

    fun rimuoviBonusMalus(regolaDaRimuovere: Map<String, Any>, pos: Int) {
        Log.w("ProvaRimuovibonusmalus", regolaDaRimuovere.toString())
        val dialog = AlertDialog.Builder(requireContext())
            .setTitle("Conferma rimuovi bonus/malus")
            .setMessage("Sei sicuro di voler rimuovere questo bonus/malus? Questa azione non può essere annullata.")
            .setPositiveButton("Conferma") { dialog, _ ->
                Log.w("ProvaRimuovibonusmalus", "-----------------------")

                infoViewModel.removeBonusMalus(regolaDaRimuovere, pos) { result ->
                    if (result) {
                        Toast.makeText(activity,"Hai rimosso il bonus/malus", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton("Annulla") { dialogInterface, _ -> dialogInterface.dismiss() }

        dialog.show()
    }

    fun assegnaBonusMalus(bonusDaAssegnare: Map<String, Any>, pos: Int) {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_assegna_punti_bonusmalus, null)
        var clickedPosition = -1
        var gruppoSelezionato: GruppoMascherato? = null
        val gruppoSelector = dialogView.findViewById<AutoCompleteTextView>(R.id.autoCompleteGruppi)

        gruppiViewModel.ascoltagruppiCollection()

        gruppiViewModel.listGruppi.observe(viewLifecycleOwner) {
            val listNomiGruppi: MutableList<String> = mutableListOf()
            gruppiViewModel.listGruppi.value.forEach{
                listNomiGruppi.add(it.nome)
            }

            val adapter = ArrayAdapter(requireContext(), R.layout.gruppo_tv_item, listNomiGruppi)
            gruppoSelector.setAdapter(adapter)

            gruppoSelector.setOnItemClickListener { _, _, position, _ ->
                clickedPosition = position
                gruppoSelezionato = gruppiViewModel.listGruppi.value[position]
            }

            val dialog = AlertDialog.Builder(requireContext())
                .setTitle("Assegna bonus/malus")
                .setMessage("Hai scelto di assegnare \"${bonusDaAssegnare.get("titolo")}\" dal valore di punti ${bonusDaAssegnare.get("punti").toString()}. Scegli a quale gruppo assegnarlo:")
                .setView(dialogView)
                .setPositiveButton("Assegna", null)
                .setNegativeButton("Annulla") { dialogInterface, _ -> dialogInterface.dismiss() }
                .create()

            dialog.setOnShowListener {
                val positiveButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                positiveButton.setOnClickListener {

                    var not_error: Boolean = true

                    if (gruppoSelezionato == null) {
                        not_error = false
                        gruppoSelector.error = "Scegli un gruppo"
                    }

                    if (not_error){
                        gruppoSelezionato?.let { it1 ->
                            utenteViewModel.assegnaBonus(it1, bonusDaAssegnare) {
                                Toast.makeText(activity, "Hai assegnato il bonus/malus", Toast.LENGTH_SHORT).show()
                            }
                        }
                        dialog.dismiss()
                    }
                }
            }

            dialog.show()
        }

    }
}