package com.example.fantacarnevale.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.DialogFragment
import com.example.fantacarnevale.R
import com.example.fantacarnevale.databinding.FragmentAskNicknameBinding
import com.example.fantacarnevale.databinding.FragmentSquadraBinding

class AskNicknameDialogFragment(
        val onNicknameSet: (String) -> Unit
    ): DialogFragment() {

    lateinit var binding: FragmentAskNicknameBinding

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = DataBindingUtil.inflate<FragmentAskNicknameBinding>(inflater, R.layout.fragment_ask_nickname, container, false)


        binding.button11.setOnClickListener {
            val nickname = binding.editTextText.text.toString()
            if (nickname.isNotBlank()) {
                onNicknameSet(nickname)
                dismiss()
            } else {
                binding.editTextText.error = "Inserisci un nickname"
            }
        }

        return binding.root
    }

    override fun onStart() {
        super.onStart()
        dialog?.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }
}
