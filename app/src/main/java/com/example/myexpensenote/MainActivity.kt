package com.example.myexpensenote

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myexpensenote.data.ExpenseType
import com.example.myexpensenote.ui.components.SlideToRecord
import com.example.myexpensenote.ui.theme.MyExpenseNoteTheme
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyExpenseNoteTheme {
                MainScreen(
                    onSettingsClick = {
                        startActivity(Intent(this, SettingsActivity::class.java))
                    },
                    onReportClick = {
                        startActivity(Intent(this, ReportActivity::class.java))
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    viewModel: ExpenseViewModel = viewModel(),
    onSettingsClick: () -> Unit,
    onReportClick: () -> Unit
) {
    val currentProfile by viewModel.currentProfile.collectAsState()
    val allProfiles by viewModel.allProfiles.collectAsState()
    
    var amount by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf(ExpenseType.EXPENSE) }
    var showProfileDialog by remember { mutableStateOf(false) }
    
    Scaffold(
        topBar = {
            Column {
                Spacer(modifier = Modifier.height(16.dp)) // Margin top sama dengan slider
                TopAppBar(
                    title = {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(end = 20.dp), // Hanya padding kanan
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // 1. Tombol Laporan (kiri) - Style sama dengan profil
                        Button(
                            onClick = onReportClick,
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier.height(40.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        ) {
                            Text(
                                text = stringResource(R.string.laporan),
                                fontWeight = FontWeight.Medium
                            )
                        }
                        
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // 2. Profile button dengan dropdown - Max width & arrow di kanan
                            Button(
                                onClick = { showProfileDialog = true },
                                shape = RoundedCornerShape(20.dp),
                                modifier = Modifier
                                    .height(40.dp)
                                    .widthIn(max = 150.dp), // Max width
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val profileName = currentProfile?.name ?: "Profil"
                                    val displayName = if (profileName.length > 13) {
                                        profileName.take(13) + "..."
                                    } else {
                                        profileName
                                    }
                                    Text(
                                        text = displayName,
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("▼", fontSize = 12.sp) // Arrow tetap di kanan
                                }
                            }
                            
                            // 3. Tombol Pengaturan (kanan) - Tanpa divider
                            IconButton(
                                onClick = onSettingsClick,
                                modifier = Modifier.size(40.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Settings,
                                    contentDescription = stringResource(R.string.pengaturan)
                                )
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
                )
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Divider di bawah app bar (sebelum form)
            HorizontalDivider(
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
            )
            
            // Input Section (Formulir)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 20.dp, vertical = 16.dp), // Margin sama kiri-kanan
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Pertanyaan 1: Tipe Transaksi (Google Form style)
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Tipe Transaksi",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    
                    // Radio Button - Fully Rounded (Pill Shape)
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Pengeluaran
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedType = ExpenseType.EXPENSE },
                            shape = RoundedCornerShape(50), // Fully rounded
                            color = if (selectedType == ExpenseType.EXPENSE) 
                                MaterialTheme.colorScheme.primaryContainer 
                            else MaterialTheme.colorScheme.surfaceVariant,
                            border = androidx.compose.foundation.BorderStroke(
                                width = 1.5.dp,
                                color = if (selectedType == ExpenseType.EXPENSE) 
                                    MaterialTheme.colorScheme.primary 
                                else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.Start,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = selectedType == ExpenseType.EXPENSE,
                                    onClick = { selectedType = ExpenseType.EXPENSE },
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = stringResource(R.string.pengeluaran),
                                    fontSize = 14.sp,
                                    fontWeight = if (selectedType == ExpenseType.EXPENSE) 
                                        FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                        
                        // Pendapatan
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedType = ExpenseType.INCOME },
                            shape = RoundedCornerShape(50), // Fully rounded
                            color = if (selectedType == ExpenseType.INCOME) 
                                MaterialTheme.colorScheme.primaryContainer 
                            else MaterialTheme.colorScheme.surfaceVariant,
                            border = androidx.compose.foundation.BorderStroke(
                                width = 1.5.dp,
                                color = if (selectedType == ExpenseType.INCOME) 
                                    MaterialTheme.colorScheme.primary 
                                else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.Start,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = selectedType == ExpenseType.INCOME,
                                    onClick = { selectedType = ExpenseType.INCOME },
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = stringResource(R.string.pendapatan),
                                    fontSize = 14.sp,
                                    fontWeight = if (selectedType == ExpenseType.INCOME) 
                                        FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }
                
                // Keterangan Input - Single-line (Max 200 karakter)
                OutlinedTextField(
                    value = title,
                    onValueChange = { 
                        if (it.length <= 200) { // Max 200 karakter
                            title = it 
                        }
                    },
                    label = { 
                        Text(
                            text = stringResource(R.string.keterangan),
                            fontSize = 12.sp // Lebih kecil
                        ) 
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true, // Single-line
                    supportingText = {
                        Text(
                            text = "${title.length}/200",
                            fontSize = 10.sp
                        )
                    }
                )
                
                // Nominal Input dengan placeholder dinamis
                OutlinedTextField(
                    value = amount,
                    onValueChange = { newValue ->
                        // Only allow numbers
                        if (newValue.isEmpty() || newValue.all { it.isDigit() }) {
                            amount = newValue
                        }
                    },
                    label = { 
                        Text(
                            text = if (selectedType == ExpenseType.EXPENSE)
                                stringResource(R.string.nominal_pengeluaran)
                            else
                                stringResource(R.string.nominal_pendapatan),
                            fontSize = 12.sp // Lebih kecil
                        )
                    },
                    placeholder = {
                        Text(
                            text = if (selectedType == ExpenseType.EXPENSE)
                                stringResource(R.string.nominal_pengeluaran)
                            else
                                stringResource(R.string.nominal_pendapatan),
                            fontSize = 12.sp // Lebih kecil
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    prefix = { Text("Rp ", fontSize = 12.sp) }
                )
            }
            
            // Divider di bawah formulir
            HorizontalDivider(
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
            )
            
            // PREVIEW NOTA (seperti kertas fisik)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(MaterialTheme.colorScheme.background)
                    .padding(20.dp), // Margin sama dengan form
                verticalArrangement = Arrangement.Top
            ) {
                // Card Preview Nota dengan left border accent
                val isDarkTheme = androidx.compose.foundation.isSystemInDarkTheme()
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isDarkTheme)
                            MaterialTheme.colorScheme.surfaceVariant // Abu-abu gelap untuk dark mode
                        else
                            Color(0xFFFFFBF5) // Warna krem kertas untuk light mode
                    ),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = 4.dp // Lebih kecil
                    ),
                    shape = RoundedCornerShape(0.dp), // SQUARE - No rounded
                    border = androidx.compose.foundation.BorderStroke(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f) // Border untuk dark mode
                    )
                ) {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        // Left Border Accent
                        Box(
                            modifier = Modifier
                                .width(4.dp)
                                .fillMaxHeight()
                                .background(
                                    if (selectedType == ExpenseType.EXPENSE)
                                        Color(0xFFE53935) // Merah untuk pengeluaran
                                    else
                                        Color(0xFF43A047) // Hijau untuk pendapatan
                                )
                        )
                        
                        // Content
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp), // Padding seperti kertas
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                        // Header: Tanggal dan Badge
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = getCurrentDateWithDay(),
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant // Dynamic color
                            )
                            
                            // Badge kecil
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = if (selectedType == ExpenseType.EXPENSE) 
                                    Color(0xFFFFEBEE) // Pink muda
                                else 
                                    Color(0xFFE8F5E9), // Hijau muda
                                border = androidx.compose.foundation.BorderStroke(
                                    width = 1.dp,
                                    color = if (selectedType == ExpenseType.EXPENSE) 
                                        Color(0xFFE53935) 
                                    else 
                                        Color(0xFF43A047)
                                )
                            ) {
                                Text(
                                    text = if (selectedType == ExpenseType.EXPENSE) "Pengeluaran" else "Pendapatan",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = if (selectedType == ExpenseType.EXPENSE) 
                                        Color(0xFFE53935) 
                                    else 
                                        Color(0xFF43A047),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                        
                        // Divider tipis
                        androidx.compose.material3.HorizontalDivider(
                            thickness = 0.5.dp,
                            color = Color(0xFFBDBDBD)
                        )
                        
                        // Nominal
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Nominal",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = if (amount.isNotEmpty()) 
                                    formatCurrency(amount.toDoubleOrNull() ?: 0.0)
                                else "Rp 0",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        
                        // Keterangan - Column layout (atas-bawah)
                        Column(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Keterangan",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (title.isNotBlank()) title else "-",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface,
                                lineHeight = 16.sp // Line height untuk multi-line
                            )
                        }
                        
                        // Profil
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Profil",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = currentProfile?.name ?: "Profil",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        }
                    }
                }
            }
            
            // Slide to Record dengan warna dinamis
            // Slider dengan border untuk dark mode
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                    )
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.surface
                ) {
                    SlideToRecord(
                        onSlideComplete = {
                            val amountValue = amount.toDoubleOrNull()
                            if (amountValue != null && amountValue > 0 && title.isNotBlank()) {
                                viewModel.addExpense(title, amountValue, selectedType.name)
                                amount = ""
                                title = ""
                                selectedType = ExpenseType.EXPENSE
                            }
                        },
                        enabled = amount.toDoubleOrNull() != null && 
                                 amount.toDoubleOrNull()!! > 0 && 
                                 title.isNotBlank(),
                        expenseType = selectedType, // Pass type untuk warna
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        }
    }
    
    // Profile Selection Dialog
    if (showProfileDialog) {
        AlertDialog(
            onDismissRequest = { showProfileDialog = false },
            title = { Text(stringResource(R.string.change_profile)) },
            text = {
                LazyColumn(
                    modifier = Modifier.heightIn(max = 400.dp) // Max height
                ) {
                    items(allProfiles.size) { index ->
                        val profile = allProfiles[index]
                        // Item profil tanpa background
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.selectProfile(profile)
                                    showProfileDialog = false
                                }
                        ) {
                            Text(
                                text = profile.name + if (profile.isDefault) " (Default)" else "",
                                modifier = Modifier.padding(16.dp),
                                fontWeight = if (profile.id == currentProfile?.id) 
                                    FontWeight.Bold else FontWeight.Normal,
                                color = if (profile.id == currentProfile?.id)
                                    MaterialTheme.colorScheme.primary
                                else
                                    MaterialTheme.colorScheme.onSurface
                            )
                            // Divider kecuali item terakhir
                            if (index < allProfiles.size - 1) {
                                HorizontalDivider(
                                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showProfileDialog = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
}

fun formatCurrency(amount: Double): String {
    val format = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
    return format.format(amount)
}

fun formatTimestamp(timestamp: Long): String {
    val sdf = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id", "ID"))
    return sdf.format(Date(timestamp))
}

fun getCurrentDate(): String {
    val sdf = SimpleDateFormat("dd MMM yyyy", Locale("id", "ID"))
    return sdf.format(Date())
}

fun getCurrentDateWithDay(): String {
    val sdf = SimpleDateFormat("EEEE, dd MMMM yyyy", Locale("id", "ID"))
    return sdf.format(Date())
}
