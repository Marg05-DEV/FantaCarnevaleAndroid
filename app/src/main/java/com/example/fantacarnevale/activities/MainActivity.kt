package com.example.fantacarnevale.activities

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.databinding.DataBindingUtil
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.example.fantacarnevale.R
import com.example.fantacarnevale.databinding.ActivityMainBinding
import com.example.fantacarnevale.interfaces.FragCoordinator
import com.example.fantacarnevale.viewmodels.UtenteViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.FirebaseUserMetadata
import com.google.firebase.auth.auth

class  MainActivity : AppCompatActivity(), FragCoordinator {
    lateinit var binding: ActivityMainBinding
    val utenteViewModel: UtenteViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding: ActivityMainBinding = DataBindingUtil.setContentView(this, R.layout.activity_main)

        val autologin = intent.getBooleanExtra("autologin", true)
        utenteViewModel.checkAndInitUtente(autologin)
        Log.v("ProvaModificaNick", "my VM in MainAct ${utenteViewModel}")
        Log.v("ProvaModificaNick", "my user in MainAct ${utenteViewModel.utente.value}")


        val navHostFragment = supportFragmentManager.findFragmentById(R.id.nav_host) as NavHostFragment
        val navController = navHostFragment.navController
        binding.bottomNavigationView.setupWithNavController(navController)
    }

    override fun signOut() {
        startActivity(Intent(this, AuthActivity::class.java))
        this.finish()
    }
}