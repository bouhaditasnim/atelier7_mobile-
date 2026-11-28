package com.isetr.tp5app.ui.detail

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.isetr.tp5app.EtudiantApplication
import com.isetr.tp5app.R
import com.isetr.tp5app.databinding.FragmentDetailBinding
import com.isetr.tp5app.viewModel.EtudiantViewModel
import com.isetr.tp5app.viewModel.EtudiantViewModelFactory

class DetailFragment : Fragment() {

    private var _binding: FragmentDetailBinding? = null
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
        _binding = FragmentDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Affichage de l'étudiant sélectionné dans les champs modifiables
        etudiantViewModel.etudiantSelectionne.observe(viewLifecycleOwner) { etudiant ->
            if (etudiant != null) {
                binding.etCin.setText(etudiant.cin.toString())
                binding.etNom.setText(etudiant.nom)
                binding.etPrenom.setText(etudiant.prenom)
                binding.etMail.setText(etudiant.mail)
                binding.etClasse.setText(etudiant.classe)
            }
        }

        binding.btnUpdate.setOnClickListener { modifierEtudiant() }
        binding.btnDelete.setOnClickListener { supprimerEtudiant() }

        // Résultat de la mise à jour
        etudiantViewModel.updateResult.observe(viewLifecycleOwner) { ok ->
            when (ok) {
                true -> {
                    Toast.makeText(requireContext(), "Étudiant modifié", Toast.LENGTH_SHORT).show()
                    etudiantViewModel.clearUpdateResult()
                }
                false -> {
                    Toast.makeText(requireContext(), "Échec de la modification", Toast.LENGTH_LONG).show()
                    etudiantViewModel.clearUpdateResult()
                }
                null -> Unit
            }
        }

        // Résultat de la suppression : retour à la liste
        etudiantViewModel.deleteResult.observe(viewLifecycleOwner) { ok ->
            when (ok) {
                true -> {
                    Toast.makeText(requireContext(), "Étudiant supprimé", Toast.LENGTH_SHORT).show()
                    etudiantViewModel.clearDeleteResult()
                    findNavController().navigate(R.id.action_detail_to_liste)
                }
                false -> {
                    Toast.makeText(requireContext(), "Échec de la suppression", Toast.LENGTH_LONG).show()
                    etudiantViewModel.clearDeleteResult()
                }
                null -> Unit
            }
        }
    }

    private fun modifierEtudiant() {
        val original = etudiantViewModel.etudiantSelectionne.value ?: return

        val nom = binding.etNom.text.toString().trim()
        val prenom = binding.etPrenom.text.toString().trim()
        val mail = binding.etMail.text.toString().trim()
        val classe = binding.etClasse.text.toString().trim()

        if (nom.isEmpty() || prenom.isEmpty() || mail.isEmpty() || classe.isEmpty()) {
            Toast.makeText(requireContext(), "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show()
            return
        }

        // Le CIN et le mot de passe restent ceux de l'étudiant d'origine
        etudiantViewModel.updateEtudiant(
            original.copy(nom = nom, prenom = prenom, mail = mail, classe = classe)
        )
    }

    private fun supprimerEtudiant() {
        val etudiant = etudiantViewModel.etudiantSelectionne.value ?: return
        etudiantViewModel.deleteEtudiant(etudiant)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}