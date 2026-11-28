package com.isetr.tp5app.viewModel

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.isetr.tp5app.Data.Etudiant
import com.isetr.tp5app.repository.EtudiantRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class EtudiantViewModel(private val repository: EtudiantRepository) : ViewModel() {

    private val _etudiants = MutableLiveData<MutableList<Etudiant>>()
    val etudiants: LiveData<MutableList<Etudiant>> = _etudiants

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    private val _etudiantSelectionne = MutableLiveData<Etudiant?>()
    val etudiantSelectionne: LiveData<Etudiant?> = _etudiantSelectionne

    private val _addResult = MutableLiveData<Etudiant?>()
    val addResult: LiveData<Etudiant?> = _addResult

    private val _updateResult = MutableLiveData<Boolean?>()
    val updateResult: LiveData<Boolean?> = _updateResult

    private val _deleteResult = MutableLiveData<Boolean?>()
    val deleteResult: LiveData<Boolean?> = _deleteResult

    init {
        getAllEtudiants()
    }

    private fun getAllEtudiants() {
        _errorMessage.postValue(null)

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val response = repository.getEtudiants()
                val errorMsg = "Erreur de serveur: ${response.code()}"

                if (response.isSuccessful && response.body() != null) {
                    val etudiantsList = response.body()!!
                    if (etudiantsList.isNotEmpty()) {
                        Log.d("API_CALL", "Liste étudiant trouvée.")
                        _etudiants.postValue(etudiantsList.toMutableList())
                        _errorMessage.postValue(null)
                    } else {
                        Log.d("API_CALL", "Aucun étudiant trouvé.")
                        _etudiants.postValue(mutableListOf())
                        _errorMessage.postValue("Aucun étudiant trouvé.")
                    }
                } else {
                    _errorMessage.postValue(errorMsg)
                    _etudiants.postValue(mutableListOf())
                    Log.e("API_CALL", errorMsg)
                }
            } catch (e: Exception) {
                _errorMessage.postValue("Erreur de connexion. Vérifiez l'URL de l'API.")
                _etudiants.postValue(mutableListOf())
                Log.e("API_CALL", "Erreur réseau/parsing: ${e.message}", e)
            }
        }
    }

    fun addNewEtudiant(newEtudiant: Etudiant) {
        _errorMessage.postValue(null)
        _addResult.postValue(null)

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val response = repository.addEtudiant(newEtudiant)
                if (response.isSuccessful && response.body() != null) {
                    _addResult.postValue(response.body())
                    getAllEtudiants()
                } else {
                    val errorMsg = "Erreur lors de l'ajout (Code: ${response.code()})."
                    _errorMessage.postValue(errorMsg)
                    _addResult.postValue(null)
                    Log.e("API_CALL", errorMsg)
                }
            } catch (e: Exception) {
                _errorMessage.postValue("Erreur réseau lors de l'ajout.")
                _addResult.postValue(null)
                Log.e("API_CALL", "Erreur réseau/parsing (POST): ${e.message}", e)
            }
        }
    }

    fun updateEtudiant(etudiant: Etudiant) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val response = repository.updateEtudiant(etudiant)
                if (response.isSuccessful) {
                    _etudiantSelectionne.postValue(etudiant)
                    _updateResult.postValue(true)
                    getAllEtudiants() // rafraîchit la liste
                } else {
                    Log.e("API_CALL", "Erreur mise à jour (Code: ${response.code()})")
                    _updateResult.postValue(false)
                }
            } catch (e: Exception) {
                Log.e("API_CALL", "Erreur réseau (PUT): ${e.message}", e)
                _updateResult.postValue(false)
            }
        }
    }

    fun deleteEtudiant(etudiant: Etudiant) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val response = repository.deleteEtudiant(etudiant.cin)
                if (response.isSuccessful) {
                    _etudiantSelectionne.postValue(null)
                    _deleteResult.postValue(true)
                    getAllEtudiants() // rafraîchit la liste
                } else {
                    Log.e("API_CALL", "Erreur suppression (Code: ${response.code()})")
                    _deleteResult.postValue(false)
                }
            } catch (e: Exception) {
                Log.e("API_CALL", "Erreur réseau (DELETE): ${e.message}", e)
                _deleteResult.postValue(false)
            }
        }
    }

    fun selectEtudiant(etudiant: Etudiant) {
        _etudiantSelectionne.value = etudiant
    }

    fun clearAddResult() { _addResult.value = null }
    fun clearUpdateResult() { _updateResult.value = null }
    fun clearDeleteResult() { _deleteResult.value = null }
}