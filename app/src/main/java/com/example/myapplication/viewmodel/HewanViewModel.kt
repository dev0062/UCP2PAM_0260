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
    val rawSearchHewan: List<Hewan> = emptyList(),
    val filteredHewan: List<Hewan> = emptyList(),
    val selectedHewan: Hewan? = null,
    val searchQuery: String = "",
    val statusFilter: String = "Semua",
    val isOperationSuccess: Boolean = false,
    val isDeleting: Boolean = false,
    val deleteSuccess: Boolean = false,
    val deleteErrorMessage: String? = null,
    val errorMessage: String? = null
)

class HewanViewModel(private val repository: TernakRepository) : ViewModel() {

    var uiState by mutableStateOf(HewanUiState())
        private set

    // READ ALL (termasuk search via backend ?search=)
    fun fetchAllHewan(query: String = uiState.searchQuery) {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            val result = repository.getAllHewan(query)
            result.fold(
                onSuccess = { list ->
                    val updatedAll = if (query.isBlank()) list else uiState.allHewan
                    uiState = uiState.copy(
                        isLoading = false,
                        allHewan = updatedAll,
                        rawSearchHewan = list,
                        filteredHewan = applyStatusFilter(list, uiState.statusFilter)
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

    // SEARCH (memanggil endpoint backend ?search=)
    fun onSearchQueryChange(query: String) {
        uiState = uiState.copy(searchQuery = query)
        fetchAllHewan(query)
    }

    // FILTER STATUS (Semua / Tersedia / Terjual)
    fun onStatusFilterChange(status: String) {
        uiState = uiState.copy(
            statusFilter = status,
            filteredHewan = applyStatusFilter(uiState.rawSearchHewan, status)
        )
    }

    private fun applyStatusFilter(list: List<Hewan>, statusFilter: String): List<Hewan> {
        return when (statusFilter) {
            "Tersedia" -> list.filter { it.status.equals("tersedia", ignoreCase = true) }
            "Terjual" -> list.filter { it.status.equals("terjual", ignoreCase = true) }
            else -> list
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
            uiState = uiState.copy(
                isDeleting = true,
                deleteSuccess = false,
                deleteErrorMessage = null
            )
            val result = repository.deleteHewan(id)
            result.fold(
                onSuccess = {
                    uiState = uiState.copy(isDeleting = false, deleteSuccess = true)
                    fetchAllHewan()
                },
                onFailure = { error ->
                    uiState = uiState.copy(
                        isDeleting = false,
                        deleteErrorMessage = error.message ?: "Gagal menghapus data hewan"
                    )
                }
            )
        }
    }

    fun clearDeleteState() {
        uiState = uiState.copy(deleteSuccess = false, deleteErrorMessage = null)
    }

    fun resetOperationState() {
        uiState = uiState.copy(isOperationSuccess = false, errorMessage = null)
    }
}