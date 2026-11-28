package com.isetr.tp5app.repository

import com.isetr.tp5app.Data.Etudiant
import com.isetr.tp5app.Data.EtudiantApi
import okhttp3.ResponseBody
import retrofit2.Response

class EtudiantRepository(private val api: EtudiantApi) {

    suspend fun getEtudiants(): Response<List<Etudiant>> = api.getEtudiants()

    suspend fun addEtudiant(etudiant: Etudiant): Response<Etudiant> =
        api.addEtudiant(etudiant)

    suspend fun updateEtudiant(etudiant: Etudiant): Response<ResponseBody> =
        api.updateEtudiant(etudiant)

    suspend fun deleteEtudiant(cin: Int): Response<ResponseBody> =
        api.deleteEtudiant(cin)
}