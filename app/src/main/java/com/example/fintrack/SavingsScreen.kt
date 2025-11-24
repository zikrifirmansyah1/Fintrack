package com.example.fintrack

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog

@Composable
fun SavingsScreen(
    savings: List<SavingGoal>,
    onAddGoal: (String, Double) -> Unit,
    onDeposit: (Long, Double) -> Unit,
    onDelete: (Long) -> Unit // Parameter baru untuk hapus
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var showDepositDialog by remember { mutableStateOf<SavingGoal?>(null) }
    var showDeleteDialog by remember { mutableStateOf<SavingGoal?>(null) } // State dialog hapus

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { Text("Tabungan & Goals", fontWeight = FontWeight.Bold, fontSize = 20.sp) }

            // Tombol Tambah Target
            item {
                Button(
                    onClick = { showAddDialog = true },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEFF6FF)),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, tint = Color(0xFF1D4ED8))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Buat Target Baru", color = Color(0xFF1D4ED8), fontWeight = FontWeight.Bold)
                }
            }

            items(savings) { goal ->
                SavingItem(
                    goal = goal,
                    onDepositClick = { showDepositDialog = goal },
                    onDeleteClick = { showDeleteDialog = goal } // Trigger dialog hapus
                )
            }
        }

        // --- DIALOGS ---

        // 1. Dialog Tambah Goal
        if (showAddDialog) {
            AddGoalDialog(
                onDismiss = { showAddDialog = false },
                onConfirm = { name, target ->
                    onAddGoal(name, target)
                    showAddDialog = false
                }
            )
        }

        // 2. Dialog Deposit
        showDepositDialog?.let { goal ->
            DepositDialog(
                goalName = goal.name,
                onDismiss = { showDepositDialog = null },
                onConfirm = { amount ->
                    onDeposit(goal.id, amount)
                    showDepositDialog = null
                }
            )
        }

        // 3. Dialog Konfirmasi Hapus (BARU)
        showDeleteDialog?.let { goal ->
            AlertDialog(
                onDismissRequest = { showDeleteDialog = null },
                title = { Text("Hapus Target?") },
                text = { Text("Apakah Anda yakin ingin menghapus target '${goal.name}'? Data yang dihapus tidak bisa dikembalikan.") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            onDelete(goal.id)
                            showDeleteDialog = null
                        },
                        colors = ButtonDefaults.textButtonColors(contentColor = Color.Red)
                    ) {
                        Text("Hapus")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteDialog = null }) {
                        Text("Batal")
                    }
                },
                containerColor = Color.White
            )
        }
    }
}

@Composable
fun SavingItem(
    goal: SavingGoal,
    onDepositClick: () -> Unit,
    onDeleteClick: () -> Unit // Callback baru
) {
    val progress = if (goal.target > 0) (goal.current / goal.target).toFloat().coerceIn(0f, 1f) else 0f
    val percentage = (progress * 100).toInt()
    val isCompleted = progress >= 1f

    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                // Info Nama & Target
                Column(modifier = Modifier.weight(1f)) {
                    Text(goal.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text("Target: ${formatIDR(goal.target)}", fontSize = 12.sp, color = Color.Gray)
                }

                // Persentase & Tombol Hapus
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .background(
                                if (isCompleted) Color(0xFFDCFCE7) else Color(0xFFDBEAFE),
                                RoundedCornerShape(8.dp)
                            )
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            "$percentage%",
                            color = if (isCompleted) Color(0xFF166534) else Color(0xFF1E40AF),
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // Tombol Hapus Kecil
                    IconButton(
                        onClick = onDeleteClick,
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Hapus",
                            tint = Color.Gray,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            LinearProgressIndicator(
                progress = progress,
                modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)),
                color = if (isCompleted) Color(0xFF22C55E) else Color(0xFF3B82F6),
                trackColor = Color(0xFFF3F4F6)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(formatIDR(goal.current), fontWeight = FontWeight.SemiBold, fontSize = 14.sp)

                if (!isCompleted) {
                    Button(
                        onClick = onDepositClick,
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                        modifier = Modifier.height(32.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1F2937))
                    ) {
                        Text("+ Setor", fontSize = 12.sp)
                    }
                } else {
                    Text("Tercapai! 🎉", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF16A34A))
                }
            }
        }
    }
}

@Composable
fun AddGoalDialog(onDismiss: () -> Unit, onConfirm: (String, Double) -> Unit) {
    var name by remember { mutableStateOf("") }
    var target by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Target Baru", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nama Goal") })
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = target,
                    onValueChange = { target = it },
                    label = { Text("Target (Rp)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                Spacer(modifier = Modifier.height(20.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Batal") }
                    Button(onClick = {
                        if (name.isNotEmpty() && target.isNotEmpty()) {
                            onConfirm(name, target.toDoubleOrNull() ?: 0.0)
                        }
                    }) { Text("Simpan") }
                }
            }
        }
    }
}

@Composable
fun DepositDialog(goalName: String, onDismiss: () -> Unit, onConfirm: (Double) -> Unit) {
    var amount by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Setor ke $goalName", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text("Jumlah (Rp)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                Spacer(modifier = Modifier.height(20.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Batal") }
                    Button(onClick = {
                        if (amount.isNotEmpty()) {
                            onConfirm(amount.toDoubleOrNull() ?: 0.0)
                        }
                    }) { Text("Setor") }
                }
            }
        }
    }
}