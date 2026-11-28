package com.isetr.tp5app.ui.liste

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.isetr.tp5app.Data.Etudiant
import com.isetr.tp5app.databinding.ItemEtudBinding

class EtudAdapter(
    private val etudiants: MutableList<Etudiant>,
    private val onItemClicked: (Etudiant) -> Unit,
    private val onItemLongClicked: (Etudiant) -> Boolean = { false }
) : RecyclerView.Adapter<EtudAdapter.EtudiantViewHolder>() {

    inner class EtudiantViewHolder(private val binding: ItemEtudBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(etudiant: Etudiant) {
            binding.tvId.text = "CIN : ${etudiant.cin}"
            binding.tvClasse.text =
                "${etudiant.nom} ${etudiant.prenom} - Classe : ${etudiant.classe}"
            binding.tvMail.text = "Mail : ${etudiant.mail}"

            binding.root.setOnClickListener {
                onItemClicked(etudiant)
            }
            binding.root.setOnLongClickListener {
                onItemLongClicked(etudiant)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EtudiantViewHolder {
        val binding = ItemEtudBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return EtudiantViewHolder(binding)
    }

    override fun onBindViewHolder(holder: EtudiantViewHolder, position: Int) {
        holder.bind(etudiants[position])
    }

    override fun getItemCount() = etudiants.size

    fun trierLesDonnees(actionType: String) {
        when (actionType) {
            "SORT_NAME" -> etudiants.sortBy { e -> e.cin }
            "SORT_CLASS" -> etudiants.sortBy { e -> e.classe }
        }
        notifyDataSetChanged()
    }

    fun deleteEtudiant(etudiant: Etudiant) {
        val index = etudiants.indexOf(etudiant)
        if (index != -1) {
            etudiants.removeAt(index)
            notifyItemRemoved(index)
        }
    }

    fun updateList(newList: List<Etudiant>) {
        etudiants.clear()
        etudiants.addAll(newList)
        notifyDataSetChanged()
    }
}