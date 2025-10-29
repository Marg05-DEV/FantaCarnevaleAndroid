package com.example.fantacarnevale.fragments

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.SearchView
import android.widget.SearchView.OnQueryTextListener
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.MenuHost
import androidx.core.view.MenuProvider
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.navigation.findNavController
import androidx.recyclerview.widget.RecyclerView
import com.example.fantacarnevale.R
import com.example.fantacarnevale.adapters.LegheAdapter
import com.example.fantacarnevale.databinding.FragmentSearchLegaBinding
import com.example.fantacarnevale.models.Lega
import com.example.fantacarnevale.utils.PositionHolder
import com.example.fantacarnevale.viewmodels.LegheViewModel

class SearchLegaFragment: Fragment(), MenuProvider {
    lateinit var binding: FragmentSearchLegaBinding
    val positionHolder = PositionHolder(0)
    var legheList: MutableList<Lega> = arrayListOf()
    val legheViewModel: LegheViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding =  DataBindingUtil.inflate<FragmentSearchLegaBinding>(inflater, R.layout.fragment_search_lega, container, false)
        (activity as AppCompatActivity).setSupportActionBar(binding.materialToolbar)
        Log.i("ProvaSearch", "1")

        val menuHost: MenuHost = requireActivity()
        menuHost.addMenuProvider(this, viewLifecycleOwner, Lifecycle.State.RESUMED)

        registerForContextMenu(binding.recyclerViewSearchLega)
        Log.i("ProvaSearch", "2")

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val recyclerView: RecyclerView = binding.recyclerViewSearchLega
        recyclerView.adapter = LegheAdapter(arrayListOf()) { pos ->
            goToInfoLega(pos)
        }

        val legheAdapter: LegheAdapter = recyclerView.adapter as LegheAdapter
        legheViewModel.ascoltaLegheCollection()

        legheViewModel.listLeghe.observe(viewLifecycleOwner) { listaLeghe ->
            Log.w("prova", "dentro observe -> ${legheViewModel.listLeghe.value}")

            legheList = legheViewModel.listLeghe.value?.toMutableList() ?: arrayListOf()
            recyclerView.adapter = LegheAdapter(legheList) { pos ->
                goToInfoLega(pos)
            }
        }

    }

    override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
        menuInflater.inflate(R.menu.leghe_toolbar_menu, menu)

        val searchView: SearchView = binding.materialToolbar.menu.findItem(R.id.action_search).actionView as SearchView

        val onQueryTextListener: OnQueryTextListener = object : OnQueryTextListener {
            override fun onQueryTextChange(p0: String?): Boolean {
                val legheAdapter: LegheAdapter = binding.recyclerViewSearchLega.adapter as LegheAdapter

                if (p0 != null) {
                    if (p0.isEmpty()) {
                        legheAdapter.changeList(legheList)
                    } else {
                        val filteredList = legheList.filter { it.nome?.contains(p0 as CharSequence, ignoreCase = true) == true }

                        if (filteredList.isEmpty()){
                            Toast.makeText(activity, "No Match found", Toast.LENGTH_SHORT).show()
                        } else {
                            legheAdapter.changeList(filteredList)
                        }
                    }
                }
                return false
            }

            override fun onQueryTextSubmit(p0: String?): Boolean {
                return false
            }
        }

        searchView.setOnQueryTextListener(onQueryTextListener)
        Log.v("WhyDontWork", "3")
    }

    override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
        TODO("Not yet implemented")
    }

    fun goToInfoLega(position: Int) {
        val recyclerView: RecyclerView = binding.recyclerViewSearchLega
        val legheAdapter: LegheAdapter = recyclerView.adapter as LegheAdapter
        val selected_lega = legheAdapter.legheList[position]

        Log.v("ProvaPosizioneCliccataLega", selected_lega.toString())

        val action = SearchLegaFragmentDirections.actionSearchLegaFragmentToLegaInfoFragment(selected_lega)
        view?.findNavController()?.navigate(action)

    }
}