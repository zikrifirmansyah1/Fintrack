package com.example.fintrack

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ReportScreen(
    income: Double,
    expense: Double,
    transactions: List<Transaction>,
    budgets: List<Budget>
) {
    // Hitung pengeluaran per kategori untuk bulan ini (Simplifikasi: ambil semua transaksi expense)
    val expenseByCategory = budgets.map { budget ->
        val spent = transactions
            .filter { it.type == "expense" && it.category == budget.category }
            .sumOf { it.amount }
        val percentage = if (budget.limit > 0) (spent / budget.limit) * 100 else 0.0
        Triple(budget.category, spent, percentage)
    }.sortedByDescending { it.second } // Urutkan dari pengeluaran terbesar

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { Text("Laporan Keuangan", fontWeight = FontWeight.Bold, fontSize = 20.sp) }

        // Summary Cards Row
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFDCFCE7)) // Green 50
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Total Pemasukan", fontSize = 12.sp, color = Color(0xFF166534))
                        Text(formatIDR(income), fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF15803D))
                    }
                }
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFEE2E2)) // Red 50
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Total Pengeluaran", fontSize = 12.sp, color = Color(0xFF991B1B))
                        Text(formatIDR(expense), fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFFB91C1C))
                    }
                }
            }
        }

        // Breakdown Card
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Breakdown Pengeluaran", fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 12.dp))

                    if (expenseByCategory.all { it.second == 0.0 }) {
                        Text("Belum ada pengeluaran tercatat.", fontSize = 14.sp, color = Color.Gray, modifier = Modifier.padding(vertical = 8.dp))
                    } else {
                        expenseByCategory.filter { it.second > 0 }.forEach { (category, spent, percentage) ->
                            Column(modifier = Modifier.padding(bottom = 12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(category, fontSize = 14.sp)
                                    Text(formatIDR(spent), fontSize = 14.sp, fontWeight = FontWeight.Medium)
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    LinearProgressIndicator(
                                        progress = (percentage / 100).toFloat().coerceIn(0f, 1f),
                                        modifier = Modifier.weight(1f).height(6.dp).clip(CircleShape),
                                        color = Color(0xFF6366F1), // Indigo
                                        trackColor = Color(0xFFE0E7FF)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("${percentage.toInt()}%", fontSize = 12.sp, color = Color.Gray)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}