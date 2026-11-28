
package com.isetr.tp5app.ui.liste

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.isetr.tp5app.EtudiantApplication
import com.isetr.tp5app.R
import com.isetr.tp5app.databinding.FragmentListeBinding
import com.isetr.tp5app.viewModel.EtudiantViewModel
import com.isetr.tp5app.viewModel.EtudiantViewModelFactory

class ListeFragment : Fragment() {

    private lateinit var etudiantAdapter: EtudAdapter
    private var _binding: FragmentListeBinding? = null
    private val binding get() = _binding!!

    // ViewModel partagé avec les autres fragments
    private val etudiantViewModel: EtudiantViewModel by activityViewModels {
        val app = requireActivity().application as EtudiantApplication
        EtudiantViewModelFactory(app.repository)
    }
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        _binding = FragmentListeBinding.inflate(
            inflater, container, false
        )

        binding.textListe.text = "Liste des Etudiants"

        return binding.root
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        // Charger le RecyclerView
        fillRecyclerView()

        // Observer les LiveData
        observeLiveData()
    }

    // Initialiser le RecyclerView et son Adapter
    private fun fillRecyclerView() {

        binding.recyclerView.layoutManager =
            LinearLayoutManager(requireContext())

        binding.recyclerView.setHasFixedSize(true)

        etudiantAdapter = EtudAdapter(
            mutableListOf(),

            onItemClicked = { etudiant ->
                etudiantViewModel.selectEtudiant(etudiant)

                findNavController().navigate(
                    R.id.action_liste_to_detail
                )
            }
        )

        binding.recyclerView.adapter = etudiantAdapter
    }

    // Observer les changements des LiveData
    private fun observeLiveData() {

        // Observation de la liste des étudiants
        etudiantViewModel.etudiants.observe(viewLifecycleOwner) { etudiants ->

            etudiantAdapter.updateList(etudiants)

            if (etudiants.isNotEmpty()) {

                // Liste disponible
                binding.recyclerView.visibility = View.VISIBLE
                binding.textError.visibility = View.GONE

            } else {

                // Liste vide ou erreur
                val message = etudiantViewModel.errorMessage.value

                binding.textError.text =
                    message ?: "Aucun étudiant trouvé."

                binding.textError.visibility = View.VISIBLE
                binding.recyclerView.visibility = View.GONE
            }
        }

        // Observation des messages d'erreur
        etudiantViewModel.errorMessage.observe(viewLifecycleOwner) { errorMsg ->

            if (errorMsg != null) {

                binding.textError.text = errorMsg

                binding.textError.visibility = View.VISIBLE
                binding.recyclerView.visibility = View.GONE

            } else {

                // Masquer le message d'erreur si la liste contient des données
                if (!etudiantViewModel.etudiants.value.isNullOrEmpty()) {
                    binding.textError.visibility = View.GONE
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
