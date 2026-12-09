package com.example.myapplication.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.myapplication.R
import com.example.myapplication.viewmodel.HewanViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormHewanScreen(
    hewanId: Int?,
    hewanViewModel: HewanViewModel,
    onNavigateBack: () -> Unit
) {
    val isEditMode = hewanId != null
    val uiState = hewanViewModel.uiState

    var nama by remember { mutableStateOf("") }
    var jenis by remember { mutableStateOf("") }
    var tanggalLahir by remember { mutableStateOf("") }
    var harga by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("tersedia") }
    var localError by remember { mutableStateOf<String?>(null) }

    val emptyFieldsError = stringResource(R.string.error_empty_fields)
    val invalidPriceError = stringResource(R.string.error_invalid_price)

    // Jika mode edit, isi form dengan data yang sudah dipilih sebelumnya
    LaunchedEffect(hewanId) {
        if (isEditMode && hewanId != null) {
            val existing = uiState.allHewan.find { it.id == hewanId } ?: uiState.selectedHewan
            if (existing != null) {
                nama = existing.namaHewan
                jenis = existing.jenisHewan
                tanggalLahir = existing.tanggalLahir ?: ""
                harga = existing.harga.toString()
                status = existing.status
            }
        }
    }

    LaunchedEffect(uiState.isOperationSuccess) {
        if (uiState.isOperationSuccess) {
            hewanViewModel.resetOperationState()
            onNavigateBack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(
                            if (isEditMode) R.string.form_edit_title else R.string.form_add_title
                        )
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back)
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = nama,
                onValueChange = { nama = it },
                label = { Text(stringResource(R.string.detail_nama)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = jenis,
                onValueChange = { jenis = it },
                label = { Text(stringResource(R.string.detail_jenis)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = tanggalLahir,
                onValueChange = { tanggalLahir = it },
                label = { Text(stringResource(R.string.detail_tanggal_lahir)) },
                placeholder = { Text(stringResource(R.string.hint_tanggal_lahir)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = harga,
                onValueChange = { harga = it },
                label = { Text(stringResource(R.string.detail_harga)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Pilihan Status ENUM ('tersedia' atau 'terjual') sesuai model Sequelize
            Text(
                text = stringResource(R.string.detail_status),
                style = MaterialTheme.typography.labelLarge
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FilterChip(
                    selected = status == "tersedia",
                    onClick = { status = "tersedia" },
                    label = { Text(stringResource(R.string.status_tersedia)) }
                )
                FilterChip(
                    selected = status == "terjual",
                    onClick = { status = "terjual" },
                    label = { Text(stringResource(R.string.status_terjual)) }
                )
            }

            val displayedError = localError ?: uiState.errorMessage
            if (!displayedError.isNullOrEmpty()) {
                Text(
                    text = displayedError,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    localError = null
                    val parsedHarga = harga.toLongOrNull()
                    if (nama.isBlank() || jenis.isBlank() || harga.isBlank()) {
                        localError = emptyFieldsError
                    } else if (parsedHarga == null || parsedHarga < 0) {
                        localError = invalidPriceError
                    } else {
                        if (isEditMode && hewanId != null) {
                            hewanViewModel.updateHewan(
                                id = hewanId,
                                namaHewan = nama,
                                jenisHewan = jenis,
                                tanggalLahir = tanggalLahir,
                                harga = parsedHarga,
                                status = status
                            )
                        } else {
                            hewanViewModel.createHewan(
                                namaHewan = nama,
                                jenisHewan = jenis,
                                tanggalLahir = tanggalLahir,
                                harga = parsedHarga,
                                status = status
                            )
                        }
                    }
                },
                enabled = !uiState.isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text(
                        stringResource(
                            if (isEditMode) R.string.btn_update else R.string.btn_save
                        )
                    )
                }
            }
        }
    }
}