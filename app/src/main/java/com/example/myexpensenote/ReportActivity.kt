package com.example.myexpensenote

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Environment
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myexpensenote.data.Expense
import com.example.myexpensenote.data.ExpenseType
import com.example.myexpensenote.ui.theme.MyExpenseNoteTheme
import java.io.File
import java.io.FileWriter
import java.text.SimpleDateFormat
import java.util.*

class ReportActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyExpenseNoteTheme {
                ReportScreen(
                    onBackClick = { finish() }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportScreen(
    viewModel: ExpenseViewModel = viewModel(),
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val currentProfile by viewModel.currentProfile.collectAsState()
    val expenses by viewModel.expenses.collectAsState()
    
    // State untuk filter bulan
    var selectedMonth by remember { mutableStateOf(Calendar.getInstance().get(Calendar.MONTH)) }
    var selectedYear by remember { mutableStateOf(Calendar.getInstance().get(Calendar.YEAR)) }
    var showMonthPicker by remember { mutableStateOf(false) }
    
    // State untuk edit expense
    var showEditDialog by remember { mutableStateOf(false) }
    var selectedExpense by remember { mutableStateOf<Expense?>(null) }
    
    // Filter expenses berdasarkan bulan dan tahun yang dipilih
    val filteredExpenses = expenses.filter { expense ->
        val cal = Calendar.getInstance()
        cal.timeInMillis = expense.timestamp
        cal.get(Calendar.MONTH) == selectedMonth && cal.get(Calendar.YEAR) == selectedYear
    }.sortedByDescending { it.timestamp }
    
    // Hitung NET (Pendapatan - Pengeluaran)
    val totalIncome = filteredExpenses
        .filter { it.type == ExpenseType.INCOME.name }
        .sumOf { it.amount }
    val totalExpense = filteredExpenses
        .filter { it.type == ExpenseType.EXPENSE.name }
        .sumOf { it.amount }
    val netAmount = totalIncome - totalExpense
    
    // Format bulan dan tahun
    val monthYearFormat = SimpleDateFormat("MMMM yyyy", Locale("id", "ID"))
    val calendar = Calendar.getInstance()
    calendar.set(Calendar.MONTH, selectedMonth)
    calendar.set(Calendar.YEAR, selectedYear)
    val monthYearText = monthYearFormat.format(calendar.time)
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        text = stringResource(R.string.laporan),
                        fontWeight = FontWeight.Bold
                    ) 
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Kembali"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        floatingActionButton = {
            // Tombol Export CSV - Sticky pojok kanan bawah
            FloatingActionButton(
                onClick = {
                    exportToCSV(context, filteredExpenses, monthYearText, currentProfile?.name ?: "Profil")
                },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(
                    imageVector = Icons.Default.Share,
                    contentDescription = "Export CSV"
                )
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Header Section - Margin 20dp
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Filter Bulan (Dropdown) - Padding lebih kecil
                OutlinedCard(
                    onClick = { showMonthPicker = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp), // Padding lebih kecil
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = monthYearText,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text("▼", fontSize = 12.sp)
                    }
                }
                
                // Header Section - Seperti Nota (Simple)
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    // Profil
                    Row {
                        Text(
                            text = "Profil: ",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = currentProfile?.name ?: "Profil",
                            fontSize = 14.sp
                        )
                    }
                    
                    // Net - Text biasa tanpa styling
                    Row {
                        Text(
                            text = "Net: ",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "${if (netAmount >= 0) "+" else ""}${formatCurrency(netAmount)}",
                            fontSize = 14.sp,
                            color = if (netAmount >= 0)
                                com.example.myexpensenote.ui.theme.Success
                            else
                                com.example.myexpensenote.ui.theme.Error
                        )
                    }
                }
            }
            
            
            // List Transaksi - Dengan Divider
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp)
            ) {
                if (filteredExpenses.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Tidak ada transaksi",
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    items(filteredExpenses.size) { index ->
                        val expense = filteredExpenses[index]
                        ExpenseItemCard(
                            expense = expense,
                            onClick = {
                                selectedExpense = expense
                                showEditDialog = true
                            }
                        )
                        // Divider setelah setiap item kecuali yang terakhir
                        if (index < filteredExpenses.size - 1) {
                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 8.dp),
                                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                            )
                        }
                    }
                }
            }
        }
    }
    
    // Month Picker Dialog
    if (showMonthPicker) {
        MonthPickerDialog(
            selectedMonth = selectedMonth,
            selectedYear = selectedYear,
            onDismiss = { showMonthPicker = false },
            onConfirm = { month, year ->
                selectedMonth = month
                selectedYear = year
                showMonthPicker = false
            }
        )
    }
    
    // Edit/Delete Dialog
    if (showEditDialog && selectedExpense != null) {
        EditExpenseDialog(
            expense = selectedExpense!!,
            onDismiss = { showEditDialog = false },
            onDelete = {
                viewModel.deleteExpense(selectedExpense!!)
                showEditDialog = false
            }
        )
    }
}

@Composable
fun ExpenseItemCard(
    expense: Expense,
    onClick: () -> Unit
) {
    val dateTimeFormat = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id", "ID"))
    val dateTime = dateTimeFormat.format(Date(expense.timestamp))
    
    val isExpense = expense.type == ExpenseType.EXPENSE.name
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier.fillMaxWidth()
        ) {
            // Left Border Accent
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .fillMaxHeight()
                    .background(
                        if (isExpense)
                            com.example.myexpensenote.ui.theme.Error // Orange
                        else
                            com.example.myexpensenote.ui.theme.Success // Hijau
                    )
            )
            
            // Content
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Tanggal & Waktu (UTAMA)
                Text(
                    text = dateTime,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                
                // Keterangan
                Text(
                    text = expense.title,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                
                // Nominal dengan +/- prefix
                Text(
                    text = "${if (isExpense) "-" else "+"}${formatCurrency(expense.amount)}",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isExpense) 
                        com.example.myexpensenote.ui.theme.Error // Orange
                    else 
                        com.example.myexpensenote.ui.theme.Success // Hijau
                )
            }
        }
    }
}

@Composable
fun EditExpenseDialog(
    expense: Expense,
    onDismiss: () -> Unit,
    onDelete: () -> Unit
) {
    val dateTimeFormat = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id", "ID"))
    val dateTime = dateTimeFormat.format(Date(expense.timestamp))
    val isExpense = expense.type == ExpenseType.EXPENSE.name
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Detail Transaksi", fontSize = 14.sp) },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Tanggal: $dateTime", fontSize = 14.sp)
                Text("Keterangan: ${expense.title}", fontSize = 14.sp)
                Text("Nominal: ${formatCurrency(expense.amount)}", fontSize = 14.sp)
                Text("Tipe: ${if (isExpense) "Pengeluaran" else "Pendapatan"}", fontSize = 14.sp)
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDelete,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                )
            ) {
                Text("Hapus", fontSize = 14.sp)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Tutup", fontSize = 14.sp)
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MonthPickerDialog(
    selectedMonth: Int,
    selectedYear: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int, Int) -> Unit
) {
    var month by remember { mutableStateOf(selectedMonth) }
    var year by remember { mutableStateOf(selectedYear) }
    
    val months = listOf(
        "Januari", "Februari", "Maret", "April", "Mei", "Juni",
        "Juli", "Agustus", "September", "Oktober", "November", "Desember"
    )
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Pilih Bulan", fontSize = 14.sp) },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Month Dropdown
                var expandedMonth by remember { mutableStateOf(false) }
                ExposedDropdownMenuBox(
                    expanded = expandedMonth,
                    onExpandedChange = { expandedMonth = it }
                ) {
                    OutlinedTextField(
                        value = months[month],
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Bulan", fontSize = 14.sp) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedMonth) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(),
                        textStyle = LocalTextStyle.current.copy(fontSize = 14.sp)
                    )
                    ExposedDropdownMenu(
                        expanded = expandedMonth,
                        onDismissRequest = { expandedMonth = false }
                    ) {
                        months.forEachIndexed { index, monthName ->
                            DropdownMenuItem(
                                text = { Text(monthName, fontSize = 14.sp) },
                                onClick = {
                                    month = index
                                    expandedMonth = false
                                }
                            )
                        }
                    }
                }
                
                // Year Dropdown
                var expandedYear by remember { mutableStateOf(false) }
                val years = (2020..2030).toList()
                ExposedDropdownMenuBox(
                    expanded = expandedYear,
                    onExpandedChange = { expandedYear = it }
                ) {
                    OutlinedTextField(
                        value = year.toString(),
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Tahun", fontSize = 14.sp) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedYear) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(),
                        textStyle = LocalTextStyle.current.copy(fontSize = 14.sp)
                    )
                    ExposedDropdownMenu(
                        expanded = expandedYear,
                        onDismissRequest = { expandedYear = false }
                    ) {
                        years.forEach { y ->
                            DropdownMenuItem(
                                text = { Text(y.toString(), fontSize = 14.sp) },
                                onClick = {
                                    year = y
                                    expandedYear = false
                                }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(month, year) }) {
                Text("OK", fontSize = 14.sp)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", fontSize = 14.sp)
            }
        }
    )
}

fun exportToCSV(context: Context, expenses: List<Expense>, monthYear: String, profileName: String) {
    try {
        val fileName = "Laporan_${monthYear.replace(" ", "_")}_${profileName}.csv"
        val file = File(context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), fileName)
        
        FileWriter(file).use { writer ->
            // Header CSV
            writer.append("Tanggal,Waktu,Keterangan,Tipe,Nominal\n")
            
            // Data
            val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale("id", "ID"))
            val timeFormat = SimpleDateFormat("HH:mm", Locale("id", "ID"))
            
            expenses.forEach { expense ->
                val date = dateFormat.format(Date(expense.timestamp))
                val time = timeFormat.format(Date(expense.timestamp))
                val type = if (expense.type == ExpenseType.EXPENSE.name) "Pengeluaran" else "Pendapatan"
                val amount = expense.amount.toString()
                
                writer.append("$date,$time,${expense.title},$type,$amount\n")
            }
        }
        
        // Share CSV file
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        
        val shareIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_STREAM, uri)
            type = "text/csv"
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        
        context.startActivity(Intent.createChooser(shareIntent, "Bagikan Laporan CSV"))
        
        Toast.makeText(context, "CSV berhasil dibuat: $fileName", Toast.LENGTH_LONG).show()
    } catch (e: Exception) {
        Toast.makeText(context, "Gagal membuat CSV: ${e.message}", Toast.LENGTH_LONG).show()
    }
}
