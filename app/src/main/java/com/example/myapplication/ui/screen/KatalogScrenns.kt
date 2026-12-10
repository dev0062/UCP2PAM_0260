package com.example.myapplication.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.model.Hewan
import com.example.myapplication.ui.components.StatusBadge
import com.example.myapplication.ui.components.TanggalLahirCalendarField
import com.example.myapplication.ui.theme.*
import com.example.myapplication.utils.ValidationUtils
import com.example.myapplication.viewmodel.HewanViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeKatalogScreen(
    hewanViewModel: HewanViewModel,
    onNavigateToAdd: () -> Unit,
    onNavigateToDetail: (Int) -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    val uiState = hewanViewModel.uiState
    var showLogoutDialog by remember { mutableStateOf(false) }

    val allHewanList = uiState.allHewan
    val searchQuery = uiState.searchQuery
    val selectedStatusFilter = uiState.statusFilter
    val isLoading = uiState.isLoading
    val displayedHewanList = uiState.filteredHewan

    val totalCount = allHewanList.size
    val tersediaCount = remember(allHewanList) {
        allHewanList.count { it.status.equals("tersedia", ignoreCase = true) }
    }
    val terjualCount = remember(allHewanList) {
        allHewanList.count { it.status.equals("terjual", ignoreCase = true) }
    }

    LaunchedEffect(Unit) {
        hewanViewModel.fetchAllHewan()
    }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { msg ->
            Toast.makeText(context, "Gagal memuat katalog: $msg", Toast.LENGTH_SHORT).show()
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Konfirmasi Keluar") },
            text = { Text("Apakah Anda yakin ingin keluar dari akun TernakKU?") },
            confirmButton = {
                TextButton(onClick = {
                    showLogoutDialog = false
                    onLogout()
                }) {
                    Text("Keluar", color = DangerRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }

    val headerPulse = rememberInfiniteTransition(label = "headerPulse")
    val headerIconScale by headerPulse.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "headerIconScale"
    )
    val emptyFloatOffset by headerPulse.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "emptyFloat"
    )

    Scaffold(
        containerColor = SoftBackground,
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(EmeraldHeaderStart, TealHeaderEnd)
                        )
                    )
                    .statusBarsPadding()
                    .padding(horizontal = 18.dp, vertical = 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .graphicsLayer {
                                    scaleX = headerIconScale
                                    scaleY = headerIconScale
                                }
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Pets,
                                contentDescription = null,
                                tint = AmberContainer,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Katalog TernakKU",
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp,
                                color = Color.White
                            )
                            Text(
                                text = "Manajemen Data Hewan Ternak",
                                fontSize = 12.sp,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                    }

                    IconButton(
                        onClick = { showLogoutDialog = true },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.16f))
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = "Logout",
                            tint = Color.White
                        )
                    }
                }
            }
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onNavigateToAdd,
                containerColor = AmberAccent,
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp),
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Tambah Ternak", fontWeight = FontWeight.Bold) }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            // Dashboard Ringkasan Multi-Warna (Total = Teal, Tersedia = Emerald, Terjual = Coral)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp, bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DashboardStatCard(
                    title = "Total Hewan",
                    count = totalCount,
                    icon = Icons.Default.Pets,
                    accentColor = TealAccent,
                    containerColor = TealContainer,
                    isSelected = selectedStatusFilter == "Semua",
                    onClick = { hewanViewModel.onStatusFilterChange("Semua") },
                    modifier = Modifier.weight(1f)
                )
                DashboardStatCard(
                    title = "Tersedia",
                    count = tersediaCount,
                    icon = Icons.Default.CheckCircle,
                    accentColor = ForestGreenPrimary,
                    containerColor = ForestGreenContainer,
                    isSelected = selectedStatusFilter == "Tersedia",
                    onClick = { hewanViewModel.onStatusFilterChange("Tersedia") },
                    modifier = Modifier.weight(1f)
                )
                DashboardStatCard(
                    title = "Terjual",
                    count = terjualCount,
                    icon = Icons.Default.Sell,
                    accentColor = DangerRed,
                    containerColor = DangerContainer,
                    isSelected = selectedStatusFilter == "Terjual",
                    onClick = { hewanViewModel.onStatusFilterChange("Terjual") },
                    modifier = Modifier.weight(1f)
                )
            }

            // Progress Bar Rasio Ketersediaan Ternak (Beranimasi)
            if (totalCount > 0) {
                val targetRatio = tersediaCount.toFloat() / totalCount.toFloat()
                val animatedRatio by animateFloatAsState(
                    targetValue = targetRatio,
                    animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
                    label = "stokRatio"
                )
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color(0xFFE6ECF2)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                ) {
                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Stok Tersedia: ${(animatedRatio * 100).toInt()}%",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = ForestGreenPrimary
                            )
                            Text(
                                text = "Terjual: ${100 - (animatedRatio * 100).toInt()}%",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = DangerRed
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { animatedRatio },
                            color = ForestGreenPrimary,
                            trackColor = DangerContainer,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(50))
                        )
                    }
                }
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = {
                    hewanViewModel.onSearchQueryChange(it)
                },
                placeholder = { Text("Cari nama atau jenis hewan...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TealAccent) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = {
                            hewanViewModel.onSearchQueryChange("")
                        }) {
                            Icon(Icons.Default.Clear, contentDescription = "Hapus Pencarian", tint = TextSecondary)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(50),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = Color.White,
                    focusedContainerColor = Color.White,
                    focusedBorderColor = TealAccent,
                    unfocusedBorderColor = Color(0xFFDCE3EB)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            )

            // Filter Chip Status Multi-Warna (Semua / Tersedia / Terjual)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Semua", "Tersedia", "Terjual").forEach { statusOption ->
                    val selected = selectedStatusFilter == statusOption
                    val (chipBg, chipText) = when (statusOption) {
                        "Tersedia" -> ForestGreenContainer to ForestGreenPrimary
                        "Terjual" -> DangerContainer to DangerRed
                        else -> TealContainer to TealAccent
                    }
                    FilterChip(
                        selected = selected,
                        onClick = { hewanViewModel.onStatusFilterChange(statusOption) },
                        label = {
                            Text(
                                text = statusOption,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        leadingIcon = if (selected) {
                            {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        } else null,
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = Color.White,
                            selectedContainerColor = chipBg,
                            selectedLabelColor = chipText,
                            selectedLeadingIconColor = chipText
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = Color(0xFFDCE3EB),
                            selectedBorderColor = chipText
                        )
                    )
                }
            }

            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = ForestGreenPrimary)
                }
            } else if (displayedHewanList.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Inventory2,
                            contentDescription = null,
                            tint = TealAccent.copy(alpha = 0.7f),
                            modifier = Modifier
                                .size(58.dp)
                                .graphicsLayer { translationY = emptyFloatOffset }
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = if (selectedStatusFilter == "Semua") "Belum ada data hewan ternak" else "Tidak ada hewan dengan status $selectedStatusFilter",
                            color = TextSecondary,
                            fontSize = 15.sp
                        )
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 88.dp)
                ) {
                    items(displayedHewanList, key = { it.id }) { hewan ->
                        Box(modifier = Modifier.animateItem()) {
                            HewanItemCard(hewan = hewan, onClick = { onNavigateToDetail(hewan.id) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DashboardStatCard(
    title: String,
    count: Int,
    icon: ImageVector,
    accentColor: Color,
    containerColor: Color,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val animatedCount by animateIntAsState(
        targetValue = count,
        animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing),
        label = "statCount"
    )
    val cardScale by animateFloatAsState(
        targetValue = if (isSelected) 1.04f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "statScale"
    )
    val cardBg by animateColorAsState(
        targetValue = if (isSelected) containerColor.copy(alpha = 0.35f) else Color.White,
        animationSpec = tween(250),
        label = "statBg"
    )

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 4.dp else 1.dp),
        border = if (isSelected) BorderStroke(1.5.dp, accentColor) else BorderStroke(1.dp, Color(0xFFEAF0F6)),
        modifier = modifier
            .graphicsLayer {
                scaleX = cardScale
                scaleY = cardScale
            }
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(containerColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accentColor,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = animatedCount.toString(),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = accentColor
            )
            Text(
                text = title,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun HewanItemCard(hewan: Hewan, onClick: () -> Unit) {
    val palette = listOf(
        ForestGreenContainer to ForestGreenPrimary,
        TealContainer to TealAccent,
        AmberContainer to AmberAccent,
        IndigoContainer to IndigoAccent
    )
    val colorIndex = kotlin.math.abs(hewan.jenisHewan.lowercase().hashCode()) % palette.size
    val (avatarBg, avatarFg) = palette[colorIndex]

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, Color(0xFFEAF0F6)),
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize()
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier
                .padding(14.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(avatarBg),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = hewan.namaHewan.take(1).uppercase(),
                    color = avatarFg,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = hewan.namaHewan,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        color = TextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    StatusBadge(status = hewan.status)
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "${hewan.jenisHewan} • Lahir: ${ValidationUtils.formatTanggalDisplay(hewan.tanggalLahir)}",
                    fontSize = 13.sp,
                    color = TextSecondary
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(AmberContainer.copy(alpha = 0.7f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = ValidationUtils.formatRupiah(hewan.harga),
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = Color(0xFF92400E)
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = null,
                        tint = TealAccent,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailHewanScreen(
    hewanId: Int,
    hewanViewModel: HewanViewModel,
    onBack: () -> Unit,
    onNavigateToEdit: (Int) -> Unit
) {
    val context = LocalContext.current
    val uiState = hewanViewModel.uiState
    val hewan = uiState.selectedHewan
    val isLoading = uiState.isLoading
    val isDeleting = uiState.isDeleting

    // State untuk Pop-up Validasi Ulang Hapus
    var showDeleteDialog by remember { mutableStateOf(false) }
    var isDeleteConfirmed by remember { mutableStateOf(false) }

    // State untuk Pop-up Error jika gagal menghapus
    val deleteErrorMessage = uiState.deleteErrorMessage

    LaunchedEffect(hewanId) {
        hewanViewModel.clearDeleteState()
        hewanViewModel.fetchHewanById(hewanId)
    }

    LaunchedEffect(uiState.deleteSuccess) {
        if (uiState.deleteSuccess) {
            showDeleteDialog = false
            isDeleteConfirmed = false
            hewanViewModel.clearDeleteState()
            Toast.makeText(context, "Data hewan berhasil dihapus", Toast.LENGTH_SHORT).show()
            onBack()
        }
    }

    LaunchedEffect(deleteErrorMessage) {
        if (deleteErrorMessage != null) {
            showDeleteDialog = false
            isDeleteConfirmed = false
        }
    }

    // Pop-up Konfirmasi & Validasi Ulang Hapus Data
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = {
                if (!isDeleting) {
                    showDeleteDialog = false
                    isDeleteConfirmed = false
                }
            },
            icon = {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFEE2E2)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteForever,
                        contentDescription = null,
                        tint = DangerRed,
                        modifier = Modifier.size(30.dp)
                    )
                }
            },
            title = {
                Text(
                    text = "Yakin Ingin Menghapus Data?",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Tindakan ini bersifat permanen dan data hewan berikut tidak dapat dikembalikan lagi:",
                        fontSize = 14.sp,
                        color = TextSecondary
                    )

                    hewan?.let { item ->
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF9FAFB)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = item.namaHewan,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "${item.jenisHewan} • ${ValidationUtils.formatRupiah(item.harga)}",
                                    fontSize = 13.sp,
                                    color = TextSecondary
                                )
                            }
                        }
                    }

                    // Validasi ulang berupa checkbox persetujuan
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(enabled = !isDeleting) {
                                isDeleteConfirmed = !isDeleteConfirmed
                            }
                            .padding(vertical = 4.dp)
                    ) {
                        Checkbox(
                            checked = isDeleteConfirmed,
                            onCheckedChange = { if (!isDeleting) isDeleteConfirmed = it },
                            colors = CheckboxDefaults.colors(checkedColor = DangerRed)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Saya yakin ingin menghapus data ini secara permanen.",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextPrimary
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        hewanViewModel.deleteHewan(hewanId)
                    },
                    enabled = isDeleteConfirmed && !isDeleting,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DangerRed,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    if (isDeleting) {
                        CircularProgressIndicator(
                            color = Color.White,
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("Ya, Hapus Permanen", fontWeight = FontWeight.Bold)
                    }
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = {
                        showDeleteDialog = false
                        isDeleteConfirmed = false
                    },
                    enabled = !isDeleting,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Batal")
                }
            },
            shape = RoundedCornerShape(20.dp),
            containerColor = Color.White
        )
    }

    // Pop-up Peringatan jika proses hapus gagal
    if (deleteErrorMessage != null) {
        AlertDialog(
            onDismissRequest = { hewanViewModel.clearDeleteState() },
            icon = {
                Icon(Icons.Default.Warning, contentDescription = null, tint = AmberAccent, modifier = Modifier.size(32.dp))
            },
            title = { Text("Gagal Menghapus Data", fontWeight = FontWeight.Bold) },
            text = { Text(deleteErrorMessage.orEmpty(), fontSize = 14.sp, color = TextSecondary) },
            confirmButton = {
                Button(onClick = { hewanViewModel.clearDeleteState() }) {
                    Text("Tutup")
                }
            },
            shape = RoundedCornerShape(20.dp),
            containerColor = Color.White
        )
    }

    val headerPulse = rememberInfiniteTransition(label = "headerPulse")
    val headerIconScale by headerPulse.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "headerIconScale"
    )
    val emptyFloatOffset by headerPulse.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "emptyFloat"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detail Hewan Ternak", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { padding ->
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = ForestGreenPrimary)
            }
        } else {
            hewan?.let { item ->
                var detailVisible by remember(item.id) { mutableStateOf(false) }
                LaunchedEffect(item.id) { detailVisible = true }
                AnimatedVisibility(
                    visible = detailVisible,
                    enter = fadeIn(tween(400)) + slideInVertically(tween(400)) { it / 6 }
                ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Hero Banner Detail Bergradient
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(EmeraldHeaderStart, TealHeaderEnd)
                                    )
                                )
                                .padding(20.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(56.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(Color.White.copy(alpha = 0.2f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = item.namaHewan.take(1).uppercase(),
                                            fontSize = 24.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = AmberContainer
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = item.namaHewan,
                                            fontSize = 21.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                        Text(
                                            text = item.jenisHewan,
                                            fontSize = 14.sp,
                                            color = Color.White.copy(alpha = 0.85f)
                                        )
                                    }
                                }
                                StatusBadge(status = item.status)
                            }
                        }
                    }

                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        border = BorderStroke(1.dp, Color(0xFFE6ECF2)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            DetailInfoRow(
                                icon = Icons.Default.Category,
                                label = "Jenis Hewan",
                                value = item.jenisHewan,
                                iconTint = TealAccent,
                                iconBg = TealContainer
                            )
                            DetailInfoRow(
                                icon = Icons.Default.Cake,
                                label = "Tanggal Lahir",
                                value = ValidationUtils.formatTanggalDisplay(item.tanggalLahir),
                                iconTint = AmberAccent,
                                iconBg = AmberContainer
                            )
                            DetailInfoRow(
                                icon = Icons.Default.Payments,
                                label = "Harga Jual",
                                value = ValidationUtils.formatRupiah(item.harga),
                                valueColor = ForestGreenPrimary,
                                iconTint = ForestGreenPrimary,
                                iconBg = ForestGreenContainer
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = { onNavigateToEdit(item.id) },
                            colors = ButtonDefaults.buttonColors(containerColor = TealAccent),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Edit Data", fontWeight = FontWeight.SemiBold)
                        }

                        OutlinedButton(
                            onClick = {
                                isDeleteConfirmed = false
                                showDeleteDialog = true
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = DangerRed),
                            border = BorderStroke(1.dp, DangerRed.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Hapus Data", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
                }
            }
        }
    }
}

@Composable
private fun DetailInfoRow(
    icon: ImageVector,
    label: String,
    value: String,
    valueColor: Color = TextPrimary,
    iconTint: Color = TextSecondary,
    iconBg: Color = Color(0xFFF3F6FA)
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(20.dp)
            )
        }
        Column {
            Text(
                text = label,
                fontSize = 12.sp,
                color = TextSecondary
            )
            Text(
                text = value,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = valueColor
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormHewanScreen(
    editHewanId: Int? = null,
    hewanViewModel: HewanViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val uiState = hewanViewModel.uiState
    val isEditMode = editHewanId != null

    var namaHewan by remember { mutableStateOf("") }
    var namaSymbolWarning by remember { mutableStateOf(false) }
    val jenisOptions = remember {
        listOf("Sapi", "Kambing", "Domba", "Kerbau", "Kuda", "Ayam", "Bebek", "Kelinci", "Lainnya")
    }
    var jenisExpanded by remember { mutableStateOf(false) }
    var selectedJenisOption by remember { mutableStateOf("") }
    var jenisHewan by remember { mutableStateOf("") }
    var jenisSymbolWarning by remember { mutableStateOf(false) }
    var tanggalLahirIso by remember { mutableStateOf("") }
    var hargaText by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("Tersedia") }
    var didPopulateEdit by remember(editHewanId) { mutableStateOf(false) }

    val isLoading = uiState.isLoading

    // State untuk Pop-up Peringatan Detail
    var warningTitle by remember { mutableStateOf<String?>(null) }
    var warningReason by remember { mutableStateOf<String?>(null) }
    var warningDetails by remember { mutableStateOf<List<String>>(emptyList()) }

    fun showWarning(title: String, reason: String, details: List<String> = emptyList()) {
        warningTitle = title
        warningReason = reason
        warningDetails = details
    }

    LaunchedEffect(Unit) {
        hewanViewModel.resetOperationState()
    }

    LaunchedEffect(editHewanId) {
        if (editHewanId != null) {
            hewanViewModel.fetchHewanById(editHewanId)
        }
    }

    LaunchedEffect(uiState.selectedHewan, editHewanId) {
        if (editHewanId != null && !didPopulateEdit) {
            uiState.selectedHewan?.let { existing ->
                if (existing.id == editHewanId) {
                    namaHewan = existing.namaHewan
                    val matchedPreset = jenisOptions.firstOrNull {
                        it != "Lainnya" && it.equals(existing.jenisHewan, ignoreCase = true)
                    }
                    if (matchedPreset != null) {
                        selectedJenisOption = matchedPreset
                        jenisHewan = matchedPreset
                    } else {
                        selectedJenisOption = "Lainnya"
                        jenisHewan = existing.jenisHewan
                    }
                    tanggalLahirIso = existing.tanggalLahir?.take(10).orEmpty()
                    hargaText = existing.harga.toString()
                    status = existing.status
                    didPopulateEdit = true
                }
            }
        }
    }

    LaunchedEffect(uiState.isOperationSuccess) {
        if (uiState.isOperationSuccess) {
            Toast.makeText(
                context,
                if (isEditMode) "Data berhasil diperbarui" else "Data berhasil disimpan",
                Toast.LENGTH_SHORT
            ).show()
            hewanViewModel.resetOperationState()
            onBack()
        }
    }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { err ->
            val (reason, details) = parseBackendError(400, err)
            showWarning(
                title = "Gagal Menyimpan Data",
                reason = reason,
                details = details.ifEmpty { listOf(err) }
            )
            hewanViewModel.resetOperationState()
        }
    }

    // Pop-up Peringatan dengan Penjelasan Penyebab
    if (warningReason != null) {
        AlertDialog(
            onDismissRequest = {
                warningTitle = null
                warningReason = null
                warningDetails = emptyList()
            },
            icon = {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFEF3C7)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        tint = AmberAccent,
                        modifier = Modifier.size(28.dp)
                    )
                }
            },
            title = {
                Text(
                    text = warningTitle ?: "Data Belum Dapat Disimpan",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = warningReason.orEmpty(),
                        fontSize = 14.sp,
                        color = TextPrimary
                    )
                    if (warningDetails.isNotEmpty()) {
                        HorizontalDivider(color = Color(0xFFEEEEEE))
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            warningDetails.forEach { detail ->
                                Text(
                                    text = "• $detail",
                                    fontSize = 13.sp,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        warningTitle = null
                        warningReason = null
                        warningDetails = emptyList()
                    },
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Mengerti & Perbaiki", fontWeight = FontWeight.SemiBold)
                }
            },
            shape = RoundedCornerShape(20.dp),
            containerColor = Color.White
        )
    }

    val headerPulse = rememberInfiniteTransition(label = "headerPulse")
    val headerIconScale by headerPulse.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "headerIconScale"
    )
    val emptyFloatOffset by headerPulse.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "emptyFloat"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (isEditMode) "Edit Data Hewan" else "Tambah Hewan Ternak",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    OutlinedTextField(
                        value = namaHewan,
                        onValueChange = { input ->
                            val filtered = input.filter { it.isLetterOrDigit() || it == ' ' || it == '-' }
                            namaSymbolWarning = filtered.length < input.length
                            if (filtered.length <= 60) namaHewan = filtered
                        },
                        isError = namaSymbolWarning,
                        label = { Text("Nama Hewan") },
                        placeholder = { Text("Contoh: Sapi Limousin") },
                        leadingIcon = { Icon(Icons.Default.Pets, contentDescription = null, tint = ForestGreenPrimary) },
                        supportingText = {
                            Text(
                                text = if (namaSymbolWarning) {
                                    "Simbol khusus tidak diperbolehkan (hanya huruf, angka, spasi, '-')"
                                } else {
                                    "${namaHewan.length}/60 karakter • Huruf, angka, spasi, '-'"
                                },
                                fontSize = 11.sp,
                                color = if (namaSymbolWarning) DangerRed else TextSecondary
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    ExposedDropdownMenuBox(
                        expanded = jenisExpanded,
                        onExpandedChange = { jenisExpanded = !jenisExpanded },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = selectedJenisOption,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Jenis Hewan") },
                            placeholder = { Text("Pilih jenis hewan ternak") },
                            leadingIcon = { Icon(Icons.Default.Category, contentDescription = null, tint = TealAccent) },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = jenisExpanded) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                        )
                        ExposedDropdownMenu(
                            expanded = jenisExpanded,
                            onDismissRequest = { jenisExpanded = false }
                        ) {
                            jenisOptions.forEach { option ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = if (option == "Lainnya") "Lainnya (Ketik Sendiri)" else option,
                                            fontWeight = if (selectedJenisOption == option) FontWeight.Bold else FontWeight.Normal
                                        )
                                    },
                                    onClick = {
                                        selectedJenisOption = option
                                        if (option != "Lainnya") {
                                            jenisHewan = option
                                            jenisSymbolWarning = false
                                        } else if (jenisOptions.contains(jenisHewan)) {
                                            jenisHewan = ""
                                        }
                                        jenisExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    if (selectedJenisOption == "Lainnya") {
                        OutlinedTextField(
                            value = jenisHewan,
                            onValueChange = { input ->
                                val filtered = input.filter { it.isLetterOrDigit() || it == ' ' || it == '-' }
                                jenisSymbolWarning = filtered.length < input.length
                                if (filtered.length <= 40) jenisHewan = filtered
                            },
                            isError = jenisSymbolWarning,
                            label = { Text("Tulis Jenis Hewan Lainnya") },
                            placeholder = { Text("Contoh: Entok / Kalkun / Puyuh") },
                            leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null, tint = TealAccent) },
                            supportingText = {
                                Text(
                                    text = if (jenisSymbolWarning) {
                                        "Simbol khusus tidak diperbolehkan (hanya huruf, angka, spasi, '-')"
                                    } else {
                                        "${jenisHewan.length}/40 karakter • Huruf, angka, spasi, '-'"
                                    },
                                    fontSize = 11.sp,
                                    color = if (jenisSymbolWarning) DangerRed else TextSecondary
                                )
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    TanggalLahirCalendarField(
                        isoDate = tanggalLahirIso,
                        onDateSelected = { tanggalLahirIso = it }
                    )

                    Column {
                        val parsedHarga = hargaText.toLongOrNull()
                        val isHargaKurang = parsedHarga != null && parsedHarga < 10_000L
                        OutlinedTextField(
                            value = hargaText,
                            onValueChange = { input ->
                                val digits = input.filter { it.isDigit() }.trimStart('0')
                                val value = digits.toLongOrNull()
                                if (digits.isEmpty() || (value != null && value <= Int.MAX_VALUE.toLong())) {
                                    hargaText = digits
                                }
                            },
                            isError = isHargaKurang,
                            label = { Text("Harga (Rp)") },
                            placeholder = { Text("Minimal 10000 (Contoh: 15000000)") },
                            leadingIcon = { Icon(Icons.Default.Payments, contentDescription = null, tint = AmberAccent) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            supportingText = {
                                when {
                                    isHargaKurang -> {
                                        Text(
                                            text = "Harga minimal Rp 10.000 (harga pasar ternak termurah)",
                                            fontSize = 11.sp,
                                            color = DangerRed
                                        )
                                    }
                                    parsedHarga != null && parsedHarga >= 10_000L -> {
                                        Text(
                                            text = "Preview: ${ValidationUtils.formatRupiah(parsedHarga)}",
                                            fontSize = 12.sp,
                                            color = ForestGreenPrimary,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                    else -> {
                                        Text(
                                            text = "Minimal Rp 10.000 (maks. Rp 2.147.483.647)",
                                            fontSize = 11.sp,
                                            color = TextSecondary
                                        )
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Column {
                        Text(
                            text = "Status Ketersediaan",
                            fontSize = 13.sp,
                            color = TextSecondary,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            listOf("Tersedia", "Terjual").forEach { option ->
                                val isSelected = status.equals(option, ignoreCase = true)
                                val (chipBg, chipFg) = if (option == "Tersedia") {
                                    ForestGreenContainer to ForestGreenPrimary
                                } else {
                                    DangerContainer to DangerRed
                                }
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { status = option },
                                    label = {
                                        Text(
                                            text = option,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                        )
                                    },
                                    leadingIcon = if (isSelected) {
                                        { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                                    } else null,
                                    colors = FilterChipDefaults.filterChipColors(
                                        containerColor = Color.White,
                                        selectedContainerColor = chipBg,
                                        selectedLabelColor = chipFg,
                                        selectedLeadingIconColor = chipFg
                                    ),
                                    border = FilterChipDefaults.filterChipBorder(
                                        enabled = true,
                                        selected = isSelected,
                                        borderColor = Color(0xFFDCE3EB),
                                        selectedBorderColor = chipFg
                                    )
                                )
                            }
                        }
                    }
                }
            }

            Button(
                onClick = {
                    val hargaVal = hargaText.toLongOrNull()
                    val isFutureDate = try {
                        tanggalLahirIso.isNotBlank() &&
                                java.time.LocalDate.parse(tanggalLahirIso).isAfter(java.time.LocalDate.now())
                    } catch (e: Exception) {
                        false
                    }

                    // Validasi sisi klien dengan penjelasan jelas
                    when {
                        namaHewan.isBlank() -> {
                            showWarning(
                                title = "Nama Hewan Belum Diisi",
                                reason = "Data tidak dapat disimpan karena kolom Nama Hewan masih kosong.",
                                details = listOf("Masukkan nama atau kode identitas hewan, misalnya \"Sapi Limousin\".")
                            )
                            return@Button
                        }
                        jenisHewan.isBlank() -> {
                            showWarning(
                                title = "Jenis Hewan Belum Diisi",
                                reason = "Data tidak dapat disimpan karena kolom Jenis Hewan masih kosong.",
                                details = listOf("Masukkan kategori ternak, misalnya \"Sapi\", \"Kambing\", atau \"Domba\".")
                            )
                            return@Button
                        }
                        isFutureDate -> {
                            showWarning(
                                title = "Tanggal Lahir Tidak Valid",
                                reason = "Tanggal lahir yang dipilih (${ValidationUtils.formatTanggalDisplay(tanggalLahirIso)}) melewati tanggal hari ini.",
                                details = listOf("Pilih tanggal lahir hewan yang sudah berlalu atau hari ini pada kalender.")
                            )
                            return@Button
                        }
                        hargaVal == null || hargaVal < 10_000L -> {
                            showWarning(
                                title = "Harga Belum Memenuhi Batas Minimal",
                                reason = "Nominal harga jual hewan minimal adalah Rp 10.000.",
                                details = listOf("Masukkan angka harga minimal 10000 dalam Rupiah tanpa titik atau koma.")
                            )
                            return@Button
                        }
                        hargaVal > Int.MAX_VALUE.toLong() -> {
                            showWarning(
                                title = "Nominal Harga Melebihi Batas",
                                reason = "Harga yang dimasukkan melebihi batas tipe integer database.",
                                details = listOf("Maksimal nominal harga yang diizinkan adalah Rp 2.147.483.647.")
                            )
                            return@Button
                        }
                    }

                    val normalizedStatus = if (status.equals("terjual", ignoreCase = true)) "terjual" else "tersedia"
                    if (isEditMode) {
                        hewanViewModel.updateHewan(
                            id = editHewanId!!,
                            namaHewan = namaHewan.trim(),
                            jenisHewan = jenisHewan.trim(),
                            tanggalLahir = tanggalLahirIso.takeIf { it.isNotBlank() },
                            harga = hargaVal,
                            status = normalizedStatus
                        )
                    } else {
                        hewanViewModel.createHewan(
                            namaHewan = namaHewan.trim(),
                            jenisHewan = jenisHewan.trim(),
                            tanggalLahir = tanggalLahirIso.takeIf { it.isNotBlank() },
                            harga = hargaVal,
                            status = normalizedStatus
                        )
                    }
                },
                enabled = !isLoading &&
                        namaHewan.trim().any { it.isLetterOrDigit() } &&
                        jenisHewan.trim().any { it.isLetterOrDigit() } &&
                        (hargaText.toLongOrNull() ?: 0L) >= 10_000L,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                } else {
                    Text(
                        text = if (isEditMode) "Perbarui Data" else "Simpan Data",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

private fun parseBackendError(httpCode: Int, rawErrorBody: String?): Pair<String, List<String>> {
    val rawText = rawErrorBody.orEmpty()

    // Terjemahkan error teknis Sequelize/validasi ke bahasa manusia
    val friendlyDetails = mutableListOf<String>()
    if (rawText.contains("nama", ignoreCase = true) && rawText.contains("null", ignoreCase = true)) {
        friendlyDetails.add("Nama hewan wajib diisi dan tidak boleh kosong.")
    }
    if (rawText.contains("jenis", ignoreCase = true) && rawText.contains("null", ignoreCase = true)) {
        friendlyDetails.add("Jenis hewan wajib diisi dan tidak boleh kosong.")
    }
    if (rawText.contains("harga", ignoreCase = true)) {
        friendlyDetails.add("Nominal harga tidak valid atau melebihi batas maksimal.")
    }
    if (rawText.contains("tanggal", ignoreCase = true)) {
        friendlyDetails.add("Format tanggal lahir tidak sesuai.")
    }

    if (friendlyDetails.isNotEmpty()) {
        return Pair(
            "Beberapa data belum sesuai dengan ketentuan penyimpanan:",
            friendlyDetails
        )
    }

    return when (httpCode) {
        400 -> Pair(
            "Data yang dimasukkan belum lengkap atau formatnya belum sesuai.",
            listOf("Pastikan nama hewan, jenis hewan, tanggal lahir, dan harga sudah terisi dengan benar.")
        )
        401, 403 -> Pair(
            "Sesi login Anda sudah berakhir.",
            listOf("Silakan keluar (Logout) lalu masuk kembali menggunakan akun Anda.")
        )
        else -> Pair(
            "Terjadi gangguan saat menyimpan data ke server.",
            listOf("Silakan periksa koneksi atau coba beberapa saat lagi.")
        )
    }
}