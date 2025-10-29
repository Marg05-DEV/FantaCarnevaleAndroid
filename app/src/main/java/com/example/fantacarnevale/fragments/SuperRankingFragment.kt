package com.example.fantacarnevale.fragments

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.RecyclerView
import com.example.fantacarnevale.R
import com.example.fantacarnevale.adapters.ClassificaAdapter
import com.example.fantacarnevale.databinding.FragmentSuperRankingBinding
import com.example.fantacarnevale.models.Utente
import com.example.fantacarnevale.utils.PositionHolder
import com.example.fantacarnevale.viewmodels.UtenteViewModel

class SuperRankingFragment: Fragment() {
    lateinit var binding: FragmentSuperRankingBinding
    val utenteViewModel: UtenteViewModel by viewModels()
    val positionHolder = PositionHolder(0)


    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding =  DataBindingUtil.inflate<FragmentSuperRankingBinding>(inflater, R.layout.fragment_super_ranking, container, false)
        (activity as AppCompatActivity).setSupportActionBar(binding.rankingToolbar)

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val recyclerView: RecyclerView = binding.recyclerViewUtenti
        recyclerView.adapter = ClassificaAdapter(arrayListOf(), positionHolder)
        val classificaAdapter: ClassificaAdapter = recyclerView.adapter as ClassificaAdapter


        utenteViewModel.ascoltaUtentiCollection()

        utenteViewModel.listUtenti.observe(viewLifecycleOwner) { listaUtenti ->
            val sortedListaUtenti = listaUtenti.sortedByDescending { it.punti }
            Log.w("Prova", sortedListaUtenti.toString())
            classificaAdapter.changeList(sortedListaUtenti)
        }


        binding.button20.setOnClickListener { parentFragmentManager.popBackStack() }
    }
}