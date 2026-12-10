package com.example.myapplication.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.ui.theme.ForestGreenPrimary
import com.example.myapplication.ui.theme.TextSecondary
import com.example.myapplication.utils.PasswordValidationResult
import com.example.myapplication.utils.ValidationUtils

@Composable
fun StatusBadge(status: String) {
    val isTersedia = status.equals("Tersedia", ignoreCase = true)
    val bgColor by animateColorAsState(
        targetValue = if (isTersedia) Color(0xFFECFDF5) else Color(0xFFFEF2F2),
        animationSpec = tween(300),
        label = "statusBg"
    )
    val textColor by animateColorAsState(
        targetValue = if (isTersedia) Color(0xFF15803D) else Color(0xFFDC2626),
        animationSpec = tween(300),
        label = "statusText"
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bgColor)
            .padding(horizontal = 9.dp, vertical = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(RoundedCornerShape(50))
                .background(textColor)
        )
        Text(
            text = if (isTersedia) "Tersedia" else "Terjual",
            color = textColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun PasswordChecklist(validation: PasswordValidationResult) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp, start = 4.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        PasswordRuleRow(met = validation.hasMinLength, text = "Minimal 8 karakter")
        PasswordRuleRow(met = validation.hasUppercase, text = "Minimal 1 huruf besar (A-Z)")
        PasswordRuleRow(met = validation.hasLowercase, text = "Minimal 1 huruf kecil (a-z)")
        PasswordRuleRow(met = validation.hasDigit, text = "Minimal 1 angka (0-9)")
    }
}

@Composable
private fun PasswordRuleRow(met: Boolean, text: String) {
    val iconScale by animateFloatAsState(
        targetValue = if (met) 1.15f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "ruleScale"
    )
    val tintColor by animateColorAsState(
        targetValue = if (met) ForestGreenPrimary else TextSecondary,
        animationSpec = tween(250),
        label = "ruleColor"
    )

    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = if (met) Icons.Filled.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
            contentDescription = null,
            tint = tintColor,
            modifier = Modifier
                .size(16.dp)
                .graphicsLayer {
                    scaleX = iconScale
                    scaleY = iconScale
                }
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = text,
            fontSize = 12.sp,
            color = tintColor,
            fontWeight = if (met) FontWeight.Medium else FontWeight.Normal
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TanggalLahirCalendarField(
    isoDate: String,
    onDateSelected: (String) -> Unit
) {
    var showDatePicker by remember { mutableStateOf(false) }
    val initialMillis = remember(isoDate) { ValidationUtils.isoDateToMillis(isoDate) }
    val today = remember { java.time.LocalDate.now() }
    val minDate = remember(today) { today.minusYears(25) }
    val minDateMillis = remember(minDate) {
        minDate.atStartOfDay(java.time.ZoneOffset.UTC)
            .toInstant()
            .toEpochMilli()
    }
    val todayEndMillis = remember(today) {
        today.atTime(23, 59, 59)
            .atZone(java.time.ZoneOffset.UTC)
            .toInstant()
            .toEpochMilli()
    }
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = initialMillis,
        yearRange = minDate.year..today.year,
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                return utcTimeMillis in minDateMillis..todayEndMillis
            }

            override fun isSelectableYear(year: Int): Boolean {
                return year in minDate.year..today.year
            }
        }
    )

    Box(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = if (isoDate.isBlank()) "" else ValidationUtils.formatTanggalDisplay(isoDate),
            onValueChange = {},
            readOnly = true,
            label = { Text("Tanggal Lahir") },
            placeholder = { Text("Ketuk untuk memilih tanggal") },
            supportingText = {
                Text(
                    text = "Rentang tahun ${minDate.year} – ${today.year} (maks. hari ini)",
                    fontSize = 11.sp,
                    color = TextSecondary
                )
            },
            trailingIcon = {
                IconButton(onClick = { showDatePicker = true }) {
                    Icon(
                        imageVector = Icons.Default.DateRange,
                        contentDescription = "Pilih Tanggal Lahir",
                        tint = ForestGreenPrimary
                    )
                }
            },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .clickable { showDatePicker = true }
        )
    }

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            if (millis <= todayEndMillis) {
                                onDateSelected(ValidationUtils.millisToIsoDate(millis))
                            }
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("Pilih", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Batal")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}