package com.example.fintrack

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun TransactionListScreen(transactions: List<Transaction>, onDelete: (Long) -> Unit) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Text("Riwayat Transaksi", fontWeight = FontWeight.Bold, fontSize = 20.sp, modifier = Modifier.padding(bottom = 8.dp)) }
        items(transactions) { tx ->
            TransactionItem(tx, onDelete = { onDelete(tx.id) })
        }
        if (transactions.isEmpty()) {
            item {
                Box(modifier = Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                    Text("Belum ada transaksi", color = Color.Gray)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionScreen(onSave: (Transaction) -> Unit, onCancel: () -> Unit) {
    var amount by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("expense") }
    var category by remember { mutableStateOf("Makanan") }
    var description by remember { mutableStateOf("") }

    val categories = if(type == "income") listOf("Gaji", "Bonus", "Investasi", "Lainnya")
    else listOf("Makanan", "Transportasi", "Belanja", "Tagihan", "Hiburan")

    Column(modifier = Modifier.padding(16.dp).fillMaxSize()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onCancel) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") }
            Text("Tambah Transaksi", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Toggle Type
        Row(modifier = Modifier.fillMaxWidth().background(Color(0xFFE5E7EB), RoundedCornerShape(8.dp)).padding(4.dp)) {
            Button(
                onClick = { type = "expense" },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = if(type == "expense") Color.White else Color.Transparent),
                elevation = ButtonDefaults.buttonElevation(0.dp)
            ) {
                Text("Pengeluaran", color = if(type == "expense") Color.Red else Color.Gray)
            }
            Button(
                onClick = { type = "income" },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = if(type == "income") Color.White else Color.Transparent),
                elevation = ButtonDefaults.buttonElevation(0.dp)
            ) {
                Text("Pemasukan", color = if(type == "income") Color.Green else Color.Gray)
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedTextField(
            value = amount,
            onValueChange = { amount = it },
            label = { Text("Jumlah (Rp)") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            textStyle = LocalTextStyle.current.copy(fontSize = 24.sp, fontWeight = FontWeight.Bold)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Simple Dropdown (Using Scrollable Row for MVP)
        Text("Kategori", fontSize = 14.sp, color = Color.Gray)
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()).padding(vertical = 8.dp)) {
            categories.forEach { cat ->
                FilterChip(
                    selected = category == cat,
                    onClick = { category = cat },
                    label = { Text(cat) },
                    modifier = Modifier.padding(end = 8.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Deskripsi (Opsional)") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = {
                if (amount.isNotEmpty()) {
                    onSave(
                        Transaction(
                            amount = amount.toDoubleOrNull() ?: 0.0,
                            type = type,
                            category = category,
                            description = description,
                            paymentMethod = "Cash" // Default for MVP
                        )
                    )
                }
            },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Simpan Transaksi", fontSize = 18.sp)
        }
    }
}