package com.isetr.tp5app.ui.ajout

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.isetr.tp5app.Data.Etudiant
import com.isetr.tp5app.EtudiantApplication
import com.isetr.tp5app.R
import com.isetr.tp5app.databinding.FragmentAjoutBinding
import com.isetr.tp5app.viewModel.EtudiantViewModel
import com.isetr.tp5app.viewModel.EtudiantViewModelFactory

class AjoutFragment : Fragment() {

    private var _binding: FragmentAjoutBinding? = null
    private val binding get() = _binding!!

    private val etudiantViewModel: EtudiantViewModel by activityViewModels {
        val app = requireActivity().application as EtudiantApplication
        EtudiantViewModelFactory(app.repository)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAjoutBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnEnregistrer.setOnClickListener { ajouterEtudiant() }

        etudiantViewModel.addResult.observe(viewLifecycleOwner) { cree ->
            if (cree != null) {
                Toast.makeText(requireContext(), "Étudiant ajouté", Toast.LENGTH_SHORT).show()
                viderChamps()
                etudiantViewModel.clearAddResult()
                findNavController().navigate(R.id.action_ajout_to_liste)
            }
        }

        etudiantViewModel.errorMessage.observe(viewLifecycleOwner) { message ->
            if (message != null) {
                Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun ajouterEtudiant() {
        val cin = binding.etIdentifiant.text.toString().trim().toIntOrNull()
        if (cin == null) {
            Toast.makeText(requireContext(), "CIN invalide", Toast.LENGTH_SHORT).show()
            return
        }

        val nom = binding.etNom.text.toString().trim()
        val prenom = binding.etPrenom.text.toString().trim()
        val mail = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()
        val classe = binding.etClasse.text.toString().trim()

        if (nom.isEmpty() || prenom.isEmpty() || mail.isEmpty() ||
            password.isEmpty() || classe.isEmpty()
        ) {
            Toast.makeText(requireContext(), "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show()
            return
        }

        val nouvelEtudiant = Etudiant(
            cin = cin,
            nom = nom,
            prenom = prenom,
            mail = mail,
            password = password,
            classe = classe
        )
        etudiantViewModel.addNewEtudiant(nouvelEtudiant)
    }

    private fun viderChamps() {
        binding.etIdentifiant.text.clear()
        binding.etNom.text.clear()
        binding.etPrenom.text.clear()
        binding.etEmail.text.clear()
        binding.etPassword.text.clear()
        binding.etClasse.text.clear()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}