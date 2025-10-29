package com.example.fantacarnevale.fragments

import android.content.DialogInterface
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.RecyclerView
import com.example.fantacarnevale.R
import com.example.fantacarnevale.adapters.ClassificaAdapter
import com.example.fantacarnevale.databinding.FragmentLegaInfoBinding
import com.example.fantacarnevale.models.Lega
import com.example.fantacarnevale.models.Utente
import com.example.fantacarnevale.utils.PositionHolder
import com.example.fantacarnevale.viewmodels.LegheViewModel
import com.example.fantacarnevale.viewmodels.UtenteViewModel

class LegaInfoFragment: Fragment() {
    lateinit var binding: FragmentLegaInfoBinding
    val utenteViewModel: UtenteViewModel by viewModels()
    val legheViewModel: LegheViewModel by viewModels()
    val positionHolder = PositionHolder(0)
    val args: LegaInfoFragmentArgs by navArgs()
    var actualLega: Lega? = null


    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        Log.d("Prova", "creata info fragment della lega")
        binding = DataBindingUtil.inflate<FragmentLegaInfoBinding>(inflater, R.layout.fragment_lega_info, container, false)
        (activity as AppCompatActivity).setSupportActionBar(binding.legaToolbar)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val selectedLega: Lega = args.selectedLega
        val recyclerView: RecyclerView = binding.recyclerViewLega


        binding.textView51.text = selectedLega.nome.toString()

        utenteViewModel.ascoltaUtente()
        legheViewModel.ascoltaLegheCollection()
        utenteViewModel.ascoltaUtentiCollection()

        legheViewModel.listLeghe.observe(viewLifecycleOwner) { listaLeghe ->
            Log.w("prova", "dentro observe -> ${legheViewModel.listLeghe.value}")
            Log.w("prova", "dentro observe -> ${listaLeghe}")

            legheViewModel.getLegaById(selectedLega.id.toString()) { lega ->
                Log.w("prova", "dentro observe -> ${lega}")

                actualLega = lega

                val membriPathList: MutableList<String> = arrayListOf()
                actualLega?.membri?.forEach {
                    membriPathList.add(it.path)

                }

                if (membriPathList.contains("utenti/${utenteViewModel.utente.value?.uid}")) {
                    binding.button12.text = getString(R.string.esci)
                    binding.button12.setOnClickListener { rimuoviUtenteFromMembri() }
                } else {
                    binding.button12.text = getString(R.string.unisciti)
                    binding.button12.setOnClickListener { addUtenteToMembri() }
                }
                Log.w("prova", "dentro observe -> ${actualLega}")

                var membri: MutableList<Utente> = arrayListOf<Utente>()

                actualLega?.membri?.forEach { it ->

                    utenteViewModel.getUtenteByRef(it) { u ->
                        membri.add(u)

                        if (membri.size == actualLega?.membri?.size) {
                            recyclerView.adapter = ClassificaAdapter(membri, positionHolder)
                            val classificaAdapter: ClassificaAdapter =
                                recyclerView.adapter as ClassificaAdapter
                        }
                    }
                }
            }
        }

        utenteViewModel.listUtenti.observe(viewLifecycleOwner) {
            var membri: MutableList<Utente> = arrayListOf<Utente>()
            legheViewModel.getLegaById(selectedLega.id.toString()) { lega ->
                actualLega = lega

                actualLega?.membri?.forEach { it ->

                    utenteViewModel.getUtenteByRef(it) { u ->
                        membri.add(u)

                        if (membri.size == (actualLega?.membri?.size ?: 0)) {
                            recyclerView.adapter = ClassificaAdapter(membri, positionHolder)
                            val classificaAdapter: ClassificaAdapter =
                                recyclerView.adapter as ClassificaAdapter
                        }
                    }
                }
            }

        }
    }

    fun rimuoviUtenteFromMembri(){
        Log.v("Prova", "dentroall'uscita dalla lega")
        requireContext().let { ctx ->
            Log.v("Prova", "dentroall'uscita dalla lega -***> $ctx")

            val builder = AlertDialog.Builder(ctx)
            builder.setTitle("Conferma uscita")
            builder.setMessage("Sei sicuro di voler uscire dalla lega? Questa azione non può essere annullata.")

            builder.setPositiveButton("Conferma") { dialog, _ ->
                legheViewModel.lasciaLega(
                    utenteViewModel.utente.value?.uid.toString(),
                    actualLega?.id.toString()
                ) { result ->
                    if (result) {
                        Toast.makeText(activity, "Sei uscito dalla lega", Toast.LENGTH_SHORT).show()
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


    fun addUtenteToMembri(){
        Log.v("Prova", "dentroall'entrata in lega")

        requireContext().let { ctx ->
            Log.v("Prova", "dentroall'entrata in lega -> $ctx")

            val input = EditText(ctx)
            input.hint = "Codice invito"

            val dialog = AlertDialog.Builder(ctx)
                .setTitle("Unisciti a una lega")
                .setMessage("Inserisci il codice invito della lega:")
                .setView(input)
                .setPositiveButton("Unisciti") { dialogInterface, _ ->
                    val codiceInvito = input.text.toString().trim()
                    if (codiceInvito.isNotEmpty()) {
                        if (codiceInvito == (actualLega?.codInvito ?: ""))
                            legheViewModel.unisciUtenteALega(
                                utenteViewModel.utente.value?.uid.toString(),
                                actualLega?.id.toString()
                            ) {
                                Toast.makeText(
                                    activity,
                                    "Ti sei unito alla lega ${actualLega?.nome}",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                    } else {
                        Toast.makeText(activity,"Inserisci un codice valido",Toast.LENGTH_SHORT).show()
                    }
                    dialogInterface.dismiss()
                }
                .setNegativeButton("Annulla") { dialogInterface, _ ->
                    dialogInterface.dismiss()
                }
                .create()

            dialog.show()
        }
    }
}