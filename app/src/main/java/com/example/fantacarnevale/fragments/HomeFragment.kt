package com.example.fantacarnevale.fragments

import android.icu.text.DecimalFormat
import android.os.Bundle
import android.util.Log
import android.view.ContextMenu
import android.view.LayoutInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.findNavController
import androidx.navigation.fragment.NavHostFragment
import androidx.recyclerview.widget.RecyclerView
import com.example.fantacarnevale.R
import com.example.fantacarnevale.adapters.ClassificaAdapter
import com.example.fantacarnevale.adapters.GruppiMascheratiAdapter
import com.example.fantacarnevale.adapters.PrevisioniAdapter
import com.example.fantacarnevale.databinding.DialogAggiungiPrevisioneBinding
import com.example.fantacarnevale.databinding.FragmentHomeBinding
import com.example.fantacarnevale.models.GruppoMascherato
import com.example.fantacarnevale.models.Previsione
import com.example.fantacarnevale.utils.PositionHolder
import com.example.fantacarnevale.viewmodels.PrevisioniViewModel
import com.example.fantacarnevale.viewmodels.UtenteViewModel
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.FirebaseUserMetadata
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentReference
import kotlinx.serialization.StringFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HomeFragment: Fragment() {
    lateinit var binding: FragmentHomeBinding
    val utenteViewModel: UtenteViewModel by viewModels()
    val previsioniViewModel: PrevisioniViewModel by viewModels()
    val positionHolder = PositionHolder(0)

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = DataBindingUtil.inflate<FragmentHomeBinding>(inflater, R.layout.fragment_home, container, false)
        (activity as AppCompatActivity).setSupportActionBar(binding.homeToolbar)
        registerForContextMenu(binding.recyclerViewPronostici)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.button6.setOnClickListener {
            view.findNavController().navigate(R.id.action_homeFragment_to_superRankingFragment)
        }

        val recyclerView: RecyclerView = binding.recyclerViewPronostici
        recyclerView.adapter = PrevisioniAdapter(arrayListOf(), positionHolder)

        val previsioniAdapter: PrevisioniAdapter = recyclerView.adapter as PrevisioniAdapter

        previsioniViewModel.ascoltaPrevisioniCollection()
        utenteViewModel.ascoltaUtente()
        utenteViewModel.ascoltaUtentiCollection()

        previsioniViewModel.listPrevisioni.observe(viewLifecycleOwner) {
            val listPrevisioni = previsioniViewModel.listPrevisioni.value

            listPrevisioni?.let { previsioniAdapter.changeList(it) }
        }

        utenteViewModel.utente.observe(viewLifecycleOwner) {
            if (utenteViewModel.utente.value?.isFirstLogin == true && utenteViewModel.utente.value?.nickname == "") {
                utenteViewModel.notMoreFirstLogin()
                AskNicknameDialogFragment { nickname ->
                    utenteViewModel.updateNickname(nickname) { newNick ->
                        Toast.makeText(
                            activity,
                            "Il tuo nome utente è $newNick. Benvenuto!",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }.show(childFragmentManager, "NicknameDialog")
            }

            if (utenteViewModel.utente.value?.isAdmin == true) {
                binding.floatingActionButton1.visibility = View.VISIBLE
            } else {
                binding.floatingActionButton1.visibility = View.GONE
            }

            binding.floatingActionButton1.setOnClickListener {
                addPrevisione()
            }

        }


        utenteViewModel.listUtenti.observe(viewLifecycleOwner) { _ ->
            val listUtenti = utenteViewModel.listUtenti.value.sortedByDescending { it.punti }
            Log.w("Prova", listUtenti.toString())

            if (listUtenti != null) {
                if(listUtenti.isNotEmpty()) {
                    setPartialRankingItem(1)
                }
                if(listUtenti.size >= 2) {
                    setPartialRankingItem(2)
                }
                if(listUtenti.size >= 3) {
                    setPartialRankingItem(3)
                }
                setPartialRankingItem(0)
            }
        }
    }

    override fun onCreateContextMenu(
        menu: ContextMenu,
        v: View,
        menuInfo: ContextMenu.ContextMenuInfo?
    ) {
        super.onCreateContextMenu(menu, v, menuInfo)
        activity?.menuInflater?.inflate(R.menu.previsioni_context_menu, menu)
        val puntataItem = menu.findItem(R.id.context_puntata)
        val terminaItem = menu.findItem(R.id.context_termina)

        val previsioniAdapter: PrevisioniAdapter = binding.recyclerViewPronostici.adapter as PrevisioniAdapter
        val previsione = previsioniAdapter.listPrevisioni.get(positionHolder.position)

        utenteViewModel.utente.observe(viewLifecycleOwner) {
            if (previsione.fine.seconds > Timestamp.now().seconds) {
                puntataItem.isVisible = true
            }
            else {
                puntataItem.isVisible = false
                if (utenteViewModel.utente.value?.isAdmin == true && previsione.assegnato < 0) {
                    terminaItem.isVisible = true
                } else {
                    terminaItem.isVisible = false
                }
            }

        }



    }


    override fun onContextItemSelected(item: MenuItem): Boolean {
        val previsioniAdapter: PrevisioniAdapter = binding.recyclerViewPronostici.adapter as PrevisioniAdapter
        return when (item.itemId) {
            R.id.context_puntata -> {
                val previsione = previsioniAdapter.listPrevisioni.get(positionHolder.position)
                puntaSuPrevisione(previsione)
                true
            }
            R.id.context_termina -> {
                val previsione = previsioniAdapter.listPrevisioni.get(positionHolder.position)
                terminaPrevisione(previsione)
                true
            }
            else -> return false
        }
    }


    private fun setPartialRankingItem(item: Int) {
        val listUtenti = utenteViewModel.listUtenti.value.sortedByDescending { it.punti }
        val id_map: Map<String, Any> = when (item) {
            1 -> mapOf(
                "nick" to binding.textView8,
                "points" to binding.textView9)
            2 -> mapOf(
                "nick" to binding.textView12,
                "points" to binding.textView13)
            3 -> mapOf(
                "nick" to binding.textView14,
                "points" to binding.textView15)
            0 -> mapOf(
                "nick" to binding.textView16,
                "points" to binding.textView17)
            else -> mapOf()
        }
        var index = item - 1

        if(item == 0) {
            val currentUser = Firebase.auth.currentUser
            index = listUtenti.indexOfFirst { it.uid == currentUser?.uid }
            binding.textView33.text = context?.getString(R.string.rank, index+1)
        }


        (id_map["nick"] as TextView).text =
            listUtenti?.get(index)?.nickname ?: ""

        (id_map["points"] as TextView).text =
            context?.getString(R.string.points, listUtenti?.get(index)?.punti ?: 0.0)
    }

    fun addPrevisione() {
        val dialogView  = DataBindingUtil.inflate<DialogAggiungiPrevisioneBinding>(
            LayoutInflater.from(requireContext()),
            R.layout.dialog_aggiungi_previsione,
            null,
            false
        )

        val domandaEditText = dialogView.editTextDomanda
        val dataFineEditText = dialogView.editTextDataFine
        val listOpzioniEditText = arrayListOf(
            dialogView.editTextOp1,
            dialogView.editTextOp2,
            dialogView.editTextOp3,
            dialogView.editTextOp4,
            dialogView.editTextOp5
        )

        val dialog = AlertDialog.Builder(requireContext())
            .setTitle("Crea nuova previsione")
            .setView(dialogView.root)
            .setPositiveButton("Crea", null)
            .setNegativeButton("Annulla") { dialogInterface, _ -> dialogInterface.dismiss() }
            .create()

        var date: Date? = null

        dataFineEditText.setOnFocusChangeListener { _, hasFocus ->
            if (!hasFocus) { // L'utente ha lasciato il campo
                val input = dataFineEditText.text.toString().trim()
                val pattern = "dd/MM/yyyy HH:mm"
                val sdf = SimpleDateFormat(pattern, Locale.getDefault())
                sdf.isLenient = false // impone che la data sia valida (es. niente 32/13/2025)


                try {
                    date = sdf.parse(input)
                    dataFineEditText.error = null
                } catch (e: Exception) {
                    dataFineEditText.error = "Formato data/ora non valido (usa $pattern)"
                }
            }
        }

        dialog.setOnShowListener {
            val positiveButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            positiveButton.setOnClickListener {
                val domanda = domandaEditText.text.toString().trim()
                Log.w("Prova", domanda)
                val dataFine = dataFineEditText.text.toString().trim()
                Log.w("Prova", dataFine)

                val opzioniStringArray: MutableList<String> = arrayListOf()
                var emptyCount = 0
                listOpzioniEditText.forEach {
                    opzioniStringArray.add(it.text.toString().trim())
                    if (it.text.toString().trim().isEmpty())
                        emptyCount++
                }

                var notError = true

                if (domanda.isEmpty()) {
                    notError = false
                    domandaEditText.error = "Inserisci una domanda valida"
                }
                if (dataFine.isEmpty()) {
                    notError = false
                    dataFineEditText.error = "Inserisci una data valida"
                }
                if (emptyCount > 3) {
                    notError = false
                    listOpzioniEditText.forEach {
                        if (it.text.toString().trim().isEmpty()) {
                            it.error = "Inserisci almeno 2 opzioni"
                        }
                    }
                }
                if (dataFineEditText.error != null){
                    notError = false
                }
                if (notError)  {
                    if (date != null) {
                        val timestamp = Timestamp(date!!)
                        previsioniViewModel.addPrevisione(domanda, timestamp, opzioniStringArray) {
                            Toast.makeText(
                                activity,
                                "Hai aggiunto il nuovo pronostico",
                                Toast.LENGTH_SHORT
                            ).show()

                        }
                    }
                    dialog.dismiss()
                }
            }
        }

        dialog.show()
    }

    fun puntaSuPrevisione(previsione: Previsione) {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_aggiungi_puntata, null)

        var clickedPosition = -1
        var sceltaFatta: String = ""


        val sceltaSelector = dialogView.findViewById<AutoCompleteTextView>(R.id.autoCompleteScelte)
        val puntiEditText = dialogView.findViewById<TextInputEditText>(R.id.editTextPunti)

        var puntataEsistente = false
        var indexEsistente = -1
        var cont = 0

        previsione.puntate.forEach {
            Log.w("Prova", "${(it.get("utente") as DocumentReference).path} ==? utenti/${utenteViewModel.utente.value?.uid}")
            if ((it.get("utente") as DocumentReference).path == "utenti/${utenteViewModel.utente.value?.uid}") {
                puntataEsistente = true
                indexEsistente = (it.get("scelta") as Number).toInt()
            }
            cont++
        }

        Log.w("Prova", "quind ha gia puntato $puntataEsistente -> $indexEsistente")

        if (puntataEsistente) {
            val adapter = ArrayAdapter(requireContext(), R.layout.scelte_tv_item, arrayListOf(previsione.scelte[indexEsistente]))
            sceltaSelector.setAdapter(adapter)
            sceltaFatta = previsione.scelte[indexEsistente]
            sceltaSelector.setText(sceltaFatta)
        } else {
            val adapter = ArrayAdapter(requireContext(), R.layout.scelte_tv_item, previsione.scelte)
            sceltaSelector.setAdapter(adapter)
        }

        sceltaSelector.setOnItemClickListener { _, _, position, _ ->
            clickedPosition = position
            sceltaFatta = previsione.scelte[position]
        }

        val dialog = AlertDialog.Builder(requireContext())
            .setTitle("Fai una puntata")
            .setView(dialogView)
            .setPositiveButton("Punta", null)
            .setNegativeButton("Annulla") { dialogInterface, _ -> dialogInterface.dismiss() }
            .create()

        dialog.setOnShowListener {
            val positiveButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            positiveButton.setOnClickListener {
                val punti = puntiEditText.text.toString().trim()

                var notError = true

                if (punti.isEmpty()) {
                    notError = false
                    puntiEditText.error = "Inserisci un punteggio valido"
                } else {
                    if (punti.toDouble() < 0 || punti.toDouble() > utenteViewModel.utente.value?.punti!!) {
                        notError = false
                        puntiEditText.error =
                            "I punti devono essere compresi fra 0 e ${utenteViewModel.utente.value?.punti}"
                    }
                }
                if (sceltaFatta == "") {
                    notError = false
                    sceltaSelector.error = "Fai una scelta"
                }
                if (notError)  {

                    utenteViewModel.utente.value?.let { it1 ->
                        previsioniViewModel.faiPuntata(previsione,
                            it1,punti.toDouble(), clickedPosition) {
                            Toast.makeText(
                                activity,
                                "Hai aggiunto il nuovo pronostico",
                                Toast.LENGTH_SHORT
                            ).show()

                        }
                    }
                    dialog.dismiss()
                }

            }

        }

        dialog.show()
    }

    fun terminaPrevisione(previsione: Previsione) {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_termina_previsione, null)

        var clickedPosition = -1
        var sceltaFatta: String = ""


        val sceltaSelector = dialogView.findViewById<AutoCompleteTextView>(R.id.autoCompleteScelteVincitore)


        val adapter = ArrayAdapter(requireContext(), R.layout.scelte_tv_item, previsione.scelte)
        sceltaSelector.setAdapter(adapter)

        sceltaSelector.setOnItemClickListener { _, _, position, _ ->
            clickedPosition = position
            sceltaFatta = previsione.scelte[position]
        }

        val dialog = AlertDialog.Builder(requireContext())
            .setTitle("Scegli il vincitore")
            .setView(dialogView)
            .setPositiveButton("OK", null)
            .setNegativeButton("Annulla") { dialogInterface, _ -> dialogInterface.dismiss() }
            .create()

        dialog.setOnShowListener {
            val positiveButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            positiveButton.setOnClickListener {

                if (sceltaFatta == "") {
                    sceltaSelector.error = "Fai una scelta"
                }
                else{
                    utenteViewModel.utente.value?.let { it1 ->
                        previsioniViewModel.terminaPrevisione(previsione, clickedPosition) {
                            Toast.makeText(
                                activity,
                                "Hai scelto il vincitore",
                                Toast.LENGTH_SHORT
                            ).show()

                        }
                    }
                    dialog.dismiss()
                }

            }

        }

        dialog.show()
    }

}