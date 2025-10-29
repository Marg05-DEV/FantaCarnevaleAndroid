package com.example.fantacarnevale.fragments

import android.os.Bundle
import android.util.Log
import android.view.ContextMenu
import android.view.LayoutInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.RecyclerView
import androidx.transition.Visibility
import com.example.fantacarnevale.R
import com.example.fantacarnevale.adapters.GruppiMascheratiAdapter
import com.example.fantacarnevale.databinding.FragmentSquadraBinding
import com.example.fantacarnevale.models.GruppoMascherato
import com.example.fantacarnevale.utils.PositionHolder
import com.example.fantacarnevale.viewmodels.GruppiViewModel
import com.example.fantacarnevale.viewmodels.UtenteViewModel
import com.google.android.material.textfield.TextInputEditText

class SquadraFragment: Fragment() {
    lateinit var binding: FragmentSquadraBinding
    val gruppiViewModel: GruppiViewModel by viewModels()
    val utenteViewModel: UtenteViewModel by viewModels()
    val positionHolder = PositionHolder(0)

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = DataBindingUtil.inflate<FragmentSquadraBinding>(inflater, R.layout.fragment_squadra, container, false)
        (activity as AppCompatActivity).setSupportActionBar(binding.squadraToolbar)
        registerForContextMenu(binding.recyclerViewGruppi)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val recyclerView: RecyclerView = binding.recyclerViewGruppi
        recyclerView.adapter = GruppiMascheratiAdapter(arrayListOf(), positionHolder)

        val gruppiAdapter: GruppiMascheratiAdapter = recyclerView.adapter as GruppiMascheratiAdapter

        utenteViewModel.ascoltaUtente()
        gruppiViewModel.ascoltagruppiCollection()

        val textViewList = arrayListOf(
            mapOf(
                "nome" to binding.textView10,
                "card" to binding.firstTeamCard,
                "btn" to binding.button16
            ),
            mapOf(
                "nome" to binding.textView18,
                "card" to binding.secondTeamCard,
                "btn" to binding.button17
            ),
            mapOf(
                "nome" to binding.textView20,
                "card" to binding.thirdTeamCard,
                "btn" to binding.button18
            )
        )

        utenteViewModel.utente.observe(viewLifecycleOwner) {
            if (utenteViewModel.utente.value?.isAdmin == true) {
                binding.floatingActionButton2.visibility = View.VISIBLE
            } else {
                binding.floatingActionButton2.visibility = View.GONE
            }

            binding.floatingActionButton2.setOnClickListener {
                addGruppo()
            }

            val squadra = utenteViewModel.utente.value?.squadra

            binding.button7.isEnabled =
                !(utenteViewModel.utente.value?.squadraConfermata ?: false || squadra?.size != 3)

            binding.button7.setOnClickListener {
                utenteViewModel.confermaSquadra {
                    Toast.makeText(activity, "La tua squadra è confermata", Toast.LENGTH_SHORT)
                        .show()
                }
            }

            if (utenteViewModel.utente.value?.squadraConfermata == true) {
                textViewList.forEach {
                    it.get("btn")?.isEnabled = false
                }
            } else {
                textViewList.forEach {
                    it.get("btn")?.isEnabled = true
                }
            }

            for (i in 0..2) {
                textViewList[i]["btn"]?.setOnClickListener {
                    squadra?.get(i)?.let { it1 ->
                        utenteViewModel.removeGruppoFromSquadra(it1) {
                            Toast.makeText(
                                activity,
                                "Gruppo mascherato rimosso dalla tua squadra",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }

                try {
                    squadra?.get(i)?.let { it1 ->
                        gruppiViewModel.getGruppoByRef(it1) { obj ->
                            textViewList[i]["card"]?.isVisible = true
                            (textViewList[i]["nome"] as TextView).text = obj.nome
                        }
                    }
                } catch (e: IndexOutOfBoundsException) {
                    textViewList[i]["card"]?.isVisible = false
                }
            }

        }

        gruppiViewModel.listGruppi.observe(viewLifecycleOwner) { listaGruppi ->
            listaGruppi?.let { gruppiAdapter.changeList(it) }
            val squadra = utenteViewModel.utente.value?.squadra


            for (i in 0..2) {
                textViewList[i]["btn"]?.setOnClickListener {
                    squadra?.get(i)?.let { it1 ->
                        utenteViewModel.removeGruppoFromSquadra(it1) {
                            Toast.makeText(
                                activity,
                                "Gruppo mascherato rimosso dalla tua squadra",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }

                try {
                    squadra?.get(i)?.let {
                        gruppiViewModel.getGruppoByRef(it) { obj ->
                            textViewList[i]["card"]?.isVisible = true
                            (textViewList[i]["nome"] as TextView).text = obj.nome
                        }
                    }
                } catch (e: IndexOutOfBoundsException) {
                    textViewList[i]["card"]?.isVisible = false
                }
            }
        }
    }

    override fun onCreateContextMenu(
        menu: ContextMenu,
        v: View,
        menuInfo: ContextMenu.ContextMenuInfo?
    ) {
        super.onCreateContextMenu(menu, v, menuInfo)
        activity?.menuInflater?.inflate(R.menu.gruppi_context_menu, menu)
        val addItem = menu.findItem(R.id.context_add)
        val editItem = menu.findItem(R.id.context_edit)
        val removeItem = menu.findItem(R.id.context_remove)

        Log.i("Prova", "context menu creato")

        utenteViewModel.utente.observe(viewLifecycleOwner) {
            if (utenteViewModel.utente.value?.isAdmin == true) {
                editItem.isVisible = true
                removeItem.isVisible = true
            }
            else {
                editItem.isVisible = false
                removeItem.isVisible = false
            }

            if(utenteViewModel.utente.value?.squadraConfermata == true || utenteViewModel.utente.value?.squadra?.size == 3)
                addItem.isVisible = false
            else addItem.isVisible = true
        } // fine callback

    }

    override fun onContextItemSelected(item: MenuItem): Boolean {
        val gruppiAdapter: GruppiMascheratiAdapter = binding.recyclerViewGruppi.adapter as GruppiMascheratiAdapter

        Log.i("Prova", "context menu item selezionato")

        return when (item.itemId) {
            R.id.context_add -> {
                var gruppoDaAggiungere = gruppiAdapter.gruppiList.get(positionHolder.position).nome

                gruppiViewModel.recuperaGruppo(gruppoDaAggiungere) { ref ->
                    utenteViewModel.addGruppoToSquadra(ref) { text ->
                        Toast.makeText(activity, text, Toast.LENGTH_SHORT).show()
                    }
                }

                true
            }
            R.id.context_edit -> {
                var gruppoDaModificare = gruppiAdapter.gruppiList.get(positionHolder.position)
                    editGruppo(gruppoDaModificare)
                true
            }
            R.id.context_remove -> {
                var gruppoDaRimuovere = gruppiAdapter.gruppiList.get(positionHolder.position)
                rimuoviGruppo(gruppoDaRimuovere)
                true
            }
            else -> return false
        }
    }

    fun addGruppo() {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_cu_gruppo, null)

        val nomeEditText = dialogView.findViewById<TextInputEditText>(R.id.editTextNomeGruppo)

        val dialog = AlertDialog.Builder(requireContext())
            .setTitle("Crea nuovo gruppo")
            .setView(dialogView)
            .setPositiveButton("Crea", null)
            .setNegativeButton("Annulla") { dialogInterface, _ -> dialogInterface.dismiss() }
            .create()

        dialog.setOnShowListener {
            val positiveButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            positiveButton.setOnClickListener {
                val nomeGruppo = nomeEditText.text.toString().trim()

                if (nomeGruppo.isEmpty()) {
                    nomeEditText.error = "Inserisci un nome valido"
                }
                else {
                    gruppiViewModel.addGruppo(nomeGruppo) {
                        Toast.makeText(activity, "Hai aggiunto il nuovo gruppo", Toast.LENGTH_SHORT).show()

                    }
                    dialog.dismiss()
                }
            }
        }

        dialog.show()
    }

    fun editGruppo(gruppoDaModificare: GruppoMascherato) {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_cu_gruppo, null)

        val nomeEditText = dialogView.findViewById<TextInputEditText>(R.id.editTextNomeGruppo)
        nomeEditText.setText(gruppoDaModificare.nome)

        val dialog = AlertDialog.Builder(requireContext())
            .setTitle("Modifica gruppo")
            .setView(dialogView)
            .setPositiveButton("Modifica", null)
            .setNegativeButton("Annulla") { dialogInterface, _ -> dialogInterface.dismiss() }
            .create()

        dialog.setOnShowListener {
            val positiveButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            positiveButton.setOnClickListener {
                val nomeGruppo = nomeEditText.text.toString().trim()
                if (nomeGruppo.isEmpty()) {
                    nomeEditText.error = "Inserisci un nome valido"
                }
                else if(nomeGruppo == gruppoDaModificare.nome) {
                    nomeEditText.error = "I dati inseriti sono invariati"
                }
                else{
                    gruppiViewModel.editGruppo(gruppoDaModificare, nomeGruppo) {
                        Toast.makeText(activity, "Hai modificato ${gruppoDaModificare.nome}", Toast.LENGTH_SHORT).show()

                    }
                    dialog.dismiss()
                }
            }
        }

        dialog.show()
    }

    fun rimuoviGruppo(gruppoDaRimuovere: GruppoMascherato){
        requireContext().let { ctx ->

            val builder = AlertDialog.Builder(ctx)
            builder.setTitle("Conferma rimuovi gruppo")
            builder.setMessage("Sei sicuro di voler rimuovere questo gruppo? Questa azione non può essere annullata.")

            builder.setPositiveButton("Conferma") { dialog, _ ->
                gruppiViewModel.removeGruppo(gruppoDaRimuovere) { result ->
                    if (result) {
                        Toast.makeText(activity, "Hai rimosso ${gruppoDaRimuovere.nome}", Toast.LENGTH_SHORT).show()
                    }
                }
                dialog.dismiss()
            }

            builder.setNegativeButton("Annulla") { dialog, _ ->
                dialog.dismiss()
            }

            val dialog = builder.create()
            dialog.show()
        }
    }
}