package com.example.fintrack

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog

// --- IMPORT IKON ---
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp

@Composable
fun DashboardScreen(
    balance: Double,
    income: Double,
    expense: Double,
    transactions: List<Transaction>,
    budgets: List<Budget>,
    onSeeAll: () -> Unit,
    onUpdateBudget: (String, Double) -> Unit // Callback baru untuk update budget
) {
    // State untuk Dialog Edit Budget
    var showEditDialog by remember { mutableStateOf(false) }
    var selectedBudget by remember { mutableStateOf<Budget?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Saldo Card
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier
                        .background(Brush.horizontalGradient(listOf(Color(0xFF2563EB), Color(0xFF4F46E5))))
                        .padding(20.dp)
                    ) {
                        Column {
                            Text("Total Saldo", color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp)
                            Text(formatIDR(balance), color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Bold)

                            Row(modifier = Modifier.padding(top = 20.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Filled.TrendingUp, contentDescription = null, tint = Color(0xFF86EFAC), modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Pemasukan", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                                    }
                                    Text(formatIDR(income), color = Color.White, fontWeight = FontWeight.SemiBold)
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Filled.TrendingDown, contentDescription = null, tint = Color(0xFFFCA5A5), modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Pengeluaran", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                                    }
                                    Text(formatIDR(expense), color = Color.White, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }
            }

            // Budget Alerts
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Status Budget Bulan Ini", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    // (Opsional) Bisa tambah tombol (+) di sini jika ingin fitur tambah kategori baru
                }

                Spacer(modifier = Modifier.height(8.dp))

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    budgets.forEach { budget ->
                        val spent = transactions
                            .filter { it.type == "expense" && it.category == budget.category }
                            .sumOf { it.amount }
                        val progress = if (budget.limit > 0) (spent / budget.limit).toFloat().coerceIn(0f, 1f) else 0f

                        Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(budget.category, fontWeight = FontWeight.Medium)

                                    // Tombol Edit
                                    IconButton(
                                        onClick = {
                                            selectedBudget = budget
                                            showEditDialog = true
                                        },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(Icons.Filled.Edit, contentDescription = "Edit", tint = Color.Gray, modifier = Modifier.size(16.dp))
                                    }
                                }

                                Spacer(modifier = Modifier.height(4.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("${(progress * 100).toInt()}%", fontWeight = FontWeight.Bold,
                                        color = if(progress > 0.9f) Color.Red else Color.Gray, fontSize = 12.sp)
                                }

                                LinearProgressIndicator(
                                    progress = progress,
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp).height(8.dp).clip(CircleShape),
                                    color = if(progress > 0.9f) Color.Red else if(progress > 0.7f) Color(0xFFEAB308) else Color(0xFF22C55E)
                                )

                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Terpakai: ${formatIDR(spent)}", fontSize = 10.sp, color = Color.Gray)
                                    Text("Limit: ${formatIDR(budget.limit)}", fontSize = 10.sp, color = Color.Gray)
                                }
                            }
                        }
                    }
                }
            }

            // Recent Transactions
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Transaksi Terakhir", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    TextButton(onClick = onSeeAll) { Text("Lihat Semua") }
                }
            }

            items(transactions.take(5)) { tx ->
                TransactionItem(tx, onDelete = {})
            }
        }

        // --- DIALOG EDIT BUDGET ---
        if (showEditDialog && selectedBudget != null) {
            EditBudgetDialog(
                budget = selectedBudget!!,
                onDismiss = { showEditDialog = false },
                onSave = { newLimit ->
                    onUpdateBudget(selectedBudget!!.category, newLimit)
                    showEditDialog = false
                }
            )
        }
    }
}

@Composable
fun EditBudgetDialog(budget: Budget, onDismiss: () -> Unit, onSave: (Double) -> Unit) {
    var limit by remember { mutableStateOf(budget.limit.toInt().toString()) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Edit Budget ${budget.category}", fontWeight = FontWeight.Bold, fontSize = 18.sp)

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = limit,
                    onValueChange = { limit = it },
                    label = { Text("Batas Anggaran (Rp)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Batal")
                    }
                    Button(
                        onClick = {
                            val newLimit = limit.toDoubleOrNull()
                            if (newLimit != null) {
                                onSave(newLimit)
                            }
                        },
                        modifier = Modifier.padding(start = 8.dp)
                    ) {
                        Text("Simpan")
                    }
                }
            }
        }
    }
}