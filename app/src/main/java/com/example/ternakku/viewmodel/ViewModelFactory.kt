package com.example.ternakku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.ternakku.api.RetrofitClient
import com.example.ternakku.repository.TernakRepository

class ViewModelFactory : ViewModelProvider.Factory {

    private val repository = TernakRepository(
        RetrofitClient.instance
    )

    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {
        return when {
            modelClass.isAssignableFrom(AuthViewModel::class.java) ->
                AuthViewModel(repository) as T

            modelClass.isAssignableFrom(HewanViewModel::class.java) ->
                HewanViewModel(repository) as T

            else -> throw IllegalArgumentException(
                "ViewModel tidak ditemukan"
            )
        }
    }

}
