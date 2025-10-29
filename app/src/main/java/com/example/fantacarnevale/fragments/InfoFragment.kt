package com.example.fantacarnevale.fragments

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.fragment.app.commit
import androidx.fragment.app.replace
import androidx.navigation.NavOptions
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.fragment.findNavController
import androidx.navigation.navOptions
import com.example.fantacarnevale.R
import com.example.fantacarnevale.databinding.FragmentInfoBinding

class InfoFragment: Fragment() {
    lateinit var binding: FragmentInfoBinding

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = DataBindingUtil.inflate<FragmentInfoBinding>(inflater, R.layout.fragment_info, container, false)
        (activity as AppCompatActivity).setSupportActionBar(binding.infoToolbar)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val navHostFragment = childFragmentManager.findFragmentById(R.id.nav_host_info) as NavHostFragment
        val navController = navHostFragment.navController

        if (!binding.regolamentoChoice.isChecked && !binding.bonusMalusChoice.isChecked && !binding.infoChoice.isChecked)
            binding.regolamentoChoice.isChecked = true

        binding.toggleButton.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if(isChecked) {
                when(checkedId) {
                    binding.regolamentoChoice.id -> {
                        navController.navigate(
                            R.id.regolamentoInfoFragment,
                            null,
                            navOptions { popUpTo(R.id.info_navigation) { inclusive = false } }
                        )
                        Log.d("ProvaFRAGTEST", childFragmentManager.fragments.toString())
                        Log.v("ProvaSceltaBottone", "regolamento")
                    }
                    binding.bonusMalusChoice.id -> {
                        navController.navigate(
                            R.id.bonusMalusInfoFragment,
                            null,
                            navOptions { popUpTo(R.id.info_navigation) { inclusive = false } }
                        )
                        Log.d("ProvaFRAGTEST", childFragmentManager.fragments.toString())
                        Log.v("ProvaSceltaBottone", "bonus e malus")

                    }
                    binding.infoChoice.id -> {
                        navController.navigate(
                            R.id.carnevaleInfoFragment,
                            null,
                            navOptions { popUpTo(R.id.info_navigation) { inclusive = false } }
                        )
                        Log.d("ProvaFRAGTEST", childFragmentManager.fragments.toString())
                        Log.v("ProvaSceltaBottone", "carnevale info")
                    }
                }
            }
        }

        val current = navHostFragment.childFragmentManager.fragments.firstOrNull()
        Log.d("TEST", "Fragment visibile: $current")

    }
}