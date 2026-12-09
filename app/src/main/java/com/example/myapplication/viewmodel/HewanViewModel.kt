package com.example.myapplication.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.model.Hewan
import com.example.myapplication.model.HewanRequest
import com.example.myapplication.repository.TernakRepository
import kotlinx.coroutines.launch

data class HewanUiState(
    val isLoading: Boolean = false,
    val allHewan: List<Hewan> = emptyList(),
    val filteredHewan: List<Hewan> = emptyList(),
    val selectedHewan: Hewan? = null,
    val searchQuery: String = "",
    val isOperationSuccess: Boolean = false,
    val errorMessage: String? = null
)

class HewanViewModel(private val repository: TernakRepository) : ViewModel() {

    var uiState by mutableStateOf(HewanUiState())
        private set

    // READ ALL
    fun fetchAllHewan() {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            val result = repository.getAllHewan()
            result.fold(
                onSuccess = { list ->
                    uiState = uiState.copy(
                        isLoading = false,
                        allHewan = list,
                        filteredHewan = applyFilter(list, uiState.searchQuery)
                    )
                },
                onFailure = { error ->
                    uiState = uiState.copy(
                        isLoading = false,
                        errorMessage = error.message
                    )
                }
            )
        }
    }

    // SEARCH (Filter berdasarkan nama atau jenis hewan)
    fun onSearchQueryChange(query: String) {
        uiState = uiState.copy(
            searchQuery = query,
            filteredHewan = applyFilter(uiState.allHewan, query)
        )
    }

    private fun applyFilter(list: List<Hewan>, query: String): List<Hewan> {
        if (query.isBlank()) return list
        return list.filter { hewan ->
            hewan.namaHewan.contains(query, ignoreCase = true) ||
                    hewan.jenisHewan.contains(query, ignoreCase = true)
        }
    }

    // READ DETAIL BY ID
    fun fetchHewanById(id: Int) {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null, selectedHewan = null)
            val result = repository.getHewanById(id)
            result.fold(
                onSuccess = { hewan ->
                    uiState = uiState.copy(isLoading = false, selectedHewan = hewan)
                },
                onFailure = { error ->
                    uiState = uiState.copy(isLoading = false, errorMessage = error.message)
                }
            )
        }
    }

    // CREATE
    fun createHewan(
        namaHewan: String,
        jenisHewan: String,
        tanggalLahir: String?,
        harga: Long,
        status: String
    ) {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null, isOperationSuccess = false)
            val cleanDate = if (tanggalLahir.isNullOrBlank()) null else tanggalLahir.trim()
            val request = HewanRequest(
                nama = namaHewan.trim(),
                jenis = jenisHewan.trim(),
                tanggalLahir = cleanDate,
                harga = harga,
                status = status
            )
            val result = repository.createHewan(request)
            result.fold(
                onSuccess = {
                    uiState = uiState.copy(isLoading = false, isOperationSuccess = true)
                    fetchAllHewan()
                },
                onFailure = { error ->
                    uiState = uiState.copy(isLoading = false, errorMessage = error.message)
                }
            )
        }
    }

    // UPDATE
    fun updateHewan(
        id: Int,
        namaHewan: String,
        jenisHewan: String,
        tanggalLahir: String?,
        harga: Long,
        status: String
    ) {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null, isOperationSuccess = false)
            val cleanDate = if (tanggalLahir.isNullOrBlank()) null else tanggalLahir.trim()
            val request = HewanRequest(
                nama = namaHewan.trim(),
                jenis = jenisHewan.trim(),
                tanggalLahir = cleanDate,
                harga = harga,
                status = status
            )
            val result = repository.updateHewan(id, request)
            result.fold(
                onSuccess = {
                    uiState = uiState.copy(isLoading = false, isOperationSuccess = true)
                    fetchAllHewan()
                },
                onFailure = { error ->
                    uiState = uiState.copy(isLoading = false, errorMessage = error.message)
                }
            )
        }
    }

    // DELETE
    fun deleteHewan(id: Int) {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null, isOperationSuccess = false)
            val result = repository.deleteHewan(id)
            result.fold(
                onSuccess = {
                    uiState = uiState.copy(isLoading = false, isOperationSuccess = true)
                    fetchAllHewan()
                },
                onFailure = { error ->
                    uiState = uiState.copy(isLoading = false, errorMessage = error.message)
                }
            )
        }
    }

    fun resetOperationState() {
        uiState = uiState.copy(isOperationSuccess = false, errorMessage = null)
    }
}