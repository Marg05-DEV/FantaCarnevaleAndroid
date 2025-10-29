package com.example.fantacarnevale.fragments

import android.os.Bundle
import android.text.Html
import android.text.Spanned
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.text.HtmlCompat
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.fantacarnevale.R
import com.example.fantacarnevale.databinding.FragmentInfoCarnevaleBinding
import com.example.fantacarnevale.models.InfoCarnevale
import com.example.fantacarnevale.viewmodels.InfoViewModel
import com.example.fantacarnevale.viewmodels.UtenteViewModel
import com.google.android.material.textfield.TextInputEditText
import java.text.SimpleDateFormat
import java.util.Locale

class CarnevaleInfoFragment : Fragment() {
    lateinit var binding: FragmentInfoCarnevaleBinding
    val utenteViewModel: UtenteViewModel by viewModels()
    val infoViewModel: InfoViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = DataBindingUtil.inflate<FragmentInfoCarnevaleBinding>(inflater, R.layout.fragment_info_carnevale, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        utenteViewModel.ascoltaUtente()
        infoViewModel.ascoltaInfoCarnevale()

        utenteViewModel.utente.observe(viewLifecycleOwner) { _ ->
            if (utenteViewModel.utente.value?.isAdmin == true) {
                binding.floatingActionButton5.visibility = View.VISIBLE
            } else {
                binding.floatingActionButton5.visibility = View.GONE
            }

            binding.floatingActionButton5.setOnClickListener {
                editInfo(
                    HtmlCompat.toHtml(binding.textView55.text as Spanned, HtmlCompat.TO_HTML_PARAGRAPH_LINES_CONSECUTIVE))
            }
        }

        infoViewModel.infoCarnevale.observe(viewLifecycleOwner) {
            val ultima_modifica = infoViewModel.infoCarnevale.value.lastUpdate.toDate()
            val formatter = SimpleDateFormat("dd MMMM yyyy, HH:mm", Locale.getDefault())
            val formatted_ultima_modifica = formatter.format(ultima_modifica)
            val htmlLastEdit =
                "<b>Ultima Modifica:</b> <i>${formatted_ultima_modifica}</i>".trimIndent()
            binding.textView56.text =
                HtmlCompat.fromHtml(htmlLastEdit, HtmlCompat.FROM_HTML_MODE_LEGACY)

            val infoCarnevale: InfoCarnevale = infoViewModel.infoCarnevale.value

            val htmlText = infoViewModel.infoCarnevale.value.info.trimIndent()
            binding.textView55.text =
                HtmlCompat.fromHtml(htmlText, HtmlCompat.FROM_HTML_MODE_LEGACY)
        }


    }

    fun editInfo(testo: String) {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_edit_info, null)

        val infoEditText = dialogView.findViewById<TextInputEditText>(R.id.editTextInfo)
        infoEditText.setText(testo)


        val dialog = AlertDialog.Builder(requireContext())
            .setTitle("Modifica info carnevale")
            .setView(dialogView)
            .setPositiveButton("Modifica", null)
            .setNegativeButton("Annulla") { dialogInterface, _ -> dialogInterface.dismiss() }
            .create()

        dialog.setOnShowListener {
            val positiveButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            positiveButton.setOnClickListener {
                val nuovoTesto = infoEditText.text.toString().trim()

                var not_error: Boolean = true

                if (nuovoTesto.isEmpty()) {
                    not_error = false
                    infoEditText.error = "Inserisci un titolo valido"
                }

                if (nuovoTesto == testo) {
                    not_error = false
                    infoEditText.error = "I dati inseriti sono invariati"
                }

                if (not_error){
                    infoViewModel.editInfo(nuovoTesto) {
                        Toast.makeText(activity, "Hai modificato le info", Toast.LENGTH_SHORT).show()
                    }
                    dialog.dismiss()
                }
            }
        }

        dialog.show()
    }
}
