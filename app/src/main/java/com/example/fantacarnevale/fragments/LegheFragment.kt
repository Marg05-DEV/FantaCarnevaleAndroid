package com.example.fantacarnevale.fragments

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.findNavController
import androidx.recyclerview.widget.RecyclerView
import com.example.fantacarnevale.R
import com.example.fantacarnevale.adapters.LegheAdapter
import com.example.fantacarnevale.databinding.FragmentLegheBinding
import com.example.fantacarnevale.models.Lega
import com.example.fantacarnevale.viewmodels.LegheViewModel
import com.example.fantacarnevale.viewmodels.UtenteViewModel
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.firestore.DocumentReference

class LegheFragment: Fragment() {
    lateinit var binding: FragmentLegheBinding
    val utenteViewModel: UtenteViewModel by viewModels()
    val legheViewModel: LegheViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = DataBindingUtil.inflate<FragmentLegheBinding>(
            inflater,
            R.layout.fragment_leghe,
            container,
            false
        )
        (activity as AppCompatActivity).setSupportActionBar(binding.legheToolbar)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.button8.setOnClickListener {
            val action = LegheFragmentDirections.actionLegheFragmentToSearchLegaFragment()
            view.findNavController().navigate(action)
        }

        binding.button10.setOnClickListener {
            Log.w("Prova", "clicked add lega")
            addLega()
        }

        val recyclerView: RecyclerView = binding.recyclerViewMyLeghe

        recyclerView.adapter = LegheAdapter(arrayListOf()) { pos ->
            goToInfoLega(pos)
        }

        val legheAdapter: LegheAdapter = recyclerView.adapter as LegheAdapter

        legheViewModel.ascoltaLegheCollection()
        utenteViewModel.ascoltaUtente()

        legheViewModel.listLeghe.observe(viewLifecycleOwner) { listaLeghe ->
            utenteViewModel.getUtenteRef { ref ->
                val listLeghe: MutableList<Lega> =
                    legheViewModel.listLeghe.value?.toMutableList() ?: arrayListOf()

                val filteredListleghe = listLeghe.filter { it ->
                    for (userRef in it.membri) {
                        Log.w("Prova", " $it -> ${userRef.path} ?= ${ref.path}")
                        if (userRef.path == ref.path) {
                            Log.w("Prova", "------ si")
                            return@filter true
                        }
                    }
                    Log.w("Prova", "------ NO")
                    return@filter false
                }
                filteredListleghe.let {
                    Log.w("ProvaaAdsa", filteredListleghe.toString())
                    legheAdapter.changeList(it)
                }
            }
        }
    }

    fun goToInfoLega(position: Int) {
        val recyclerView: RecyclerView = binding.recyclerViewMyLeghe
        val legheAdapter: LegheAdapter = recyclerView.adapter as LegheAdapter
        val selected_lega = legheAdapter.legheList[position]

        val action = LegheFragmentDirections.actionLegheFragmentToLegaInfoFragment(selected_lega)
        view?.findNavController()?.navigate(action)

    }

    fun addLega() {
        val dialogView =
            LayoutInflater.from(requireContext()).inflate(R.layout.dialog_add_lega, null)

        val nomeEditText = dialogView.findViewById<TextInputEditText>(R.id.editTextNome)
        val codEditText = dialogView.findViewById<TextInputEditText>(R.id.editTextCodInvito)

        val dialog = AlertDialog.Builder(requireContext())
            .setTitle("Crea lega")
            .setView(dialogView)
            .setPositiveButton("Crea", null)
            .setNegativeButton("Annulla") { dialogInterface, _ -> dialogInterface.dismiss() }
            .create()

        dialog.setOnShowListener {
            val positiveButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            positiveButton.setOnClickListener {
                val nome = nomeEditText.text.toString().trim()
                val codice = codEditText.text.toString().trim()

                var not_error = true

                if (nome.isEmpty())
                    not_error = false
                    nomeEditText.error = "Inserisci un nome valido"
                if (codice.isEmpty()) {
                    not_error = false
                    codEditText.error = "Inserisci un codice invito valido"
                }
                if (not_error) {
                    utenteViewModel.utente.value?.let { it1 ->
                        legheViewModel.addLega(nome, codice, it1) {
                            Toast.makeText(
                                activity,
                                "Hai aggiunto la nuova lega",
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