package com.isetr.tp5app

import android.app.Application
import com.isetr.tp5app.Data.RetrofitInstance
import com.isetr.tp5app.repository.EtudiantRepository

class EtudiantApplication : Application() {
    val repository by lazy { EtudiantRepository(RetrofitInstance.api) }
}