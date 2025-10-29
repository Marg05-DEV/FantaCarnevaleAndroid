package com.example.fantacarnevale.fragments

import android.os.Bundle
import android.text.InputType
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.fantacarnevale.R
import com.example.fantacarnevale.databinding.FragmentUserBinding
import com.example.fantacarnevale.interfaces.FragCoordinator
import com.example.fantacarnevale.viewmodels.UtenteViewModel
import com.firebase.ui.auth.AuthUI
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

class UserFragment: Fragment() {
    lateinit var binding: FragmentUserBinding
    val utenteViewModel: UtenteViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = DataBindingUtil.inflate<FragmentUserBinding>(inflater, R.layout.fragment_user, container, false)
        (activity as AppCompatActivity).setSupportActionBar(binding.userToolbar)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val user = Firebase.auth.currentUser
        binding.textView3.text = user?.displayName
        binding.editTextEmail.setText(user?.email)


        utenteViewModel.ascoltaUtente()

        utenteViewModel.utente.observe(viewLifecycleOwner) {
            Log.w("Prova", "${(utenteViewModel.utente.value == null).toString()}")
            binding.editTextNickname.setText(utenteViewModel.utente.value?.nickname)
        }

        binding.button9.setOnClickListener {
            if (binding.button9.text.toString() == getString(R.string.modifica)) {
                binding.editTextNickname.inputType = InputType.TYPE_CLASS_TEXT
                binding.editTextNickname.isFocusable = true
                binding.editTextNickname.isFocusableInTouchMode = true
                binding.editTextNickname.requestFocus()
                binding.button9.text = getString(R.string.confirm)
            }
            else if (binding.button9.text.toString() == getString(R.string.confirm)) {
                Log.v("ProvaModificaNick", "dentro conferma")

                binding.button9.text = getString(R.string.modifica)
                utenteViewModel.updateNickname(binding.editTextNickname.text.toString()) { msg ->
                    Toast.makeText(activity, msg, Toast.LENGTH_LONG).show()
                    if (msg != "Il nome utente è stato modificato in ${utenteViewModel.utente.value?.nickname}") {
                        binding.editTextNickname.setText(utenteViewModel.utente.value?.nickname)
                    }
                    binding.editTextNickname.isFocusable = false
                    binding.editTextNickname.isFocusableInTouchMode = false
                    binding.editTextNickname.inputType = InputType.TYPE_NULL
                }
            }
            Log.v("ProvaModificaNick", "finito bottone")

        }

        val myActivity = activity

        binding.button2.setOnClickListener {
            if (myActivity != null) {
                AuthUI.getInstance()
                    .signOut(myActivity)
                    .addOnCompleteListener {
                        if (myActivity is FragCoordinator)
                            myActivity.signOut()
                    }
            }
        }
    }
}