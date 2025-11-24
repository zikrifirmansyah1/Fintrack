package com.example.fintrack

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight

// --- IMPORT IKON ---
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.List
import androidx.compose.material.icons.outlined.PieChart
import androidx.compose.material.icons.outlined.Savings

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FinTrackApp() {
    // --- STATE MANAGEMENT ---
    // Default screen dimulai dari "login"
    var currentScreen by remember { mutableStateOf("login") }

    // Mock Data Init
    val transactions = remember { mutableStateListOf<Transaction>() }
    val budgets = remember {
        mutableStateListOf(
            Budget("Makanan", 1500000.0),
            Budget("Transportasi", 800000.0),
            Budget("Hiburan", 500000.0),
            Budget("Belanja", 1000000.0),
            Budget("Tagihan", 2000000.0)
        )
    }
    val savings = remember { mutableStateListOf<SavingGoal>() }

    // --- CALCULATIONS ---
    val totalIncome = transactions.filter { it.type == "income" }.sumOf { it.amount }
    val totalExpense = transactions.filter { it.type == "expense" }.sumOf { it.amount }
    val balance = totalIncome - totalExpense

    // --- LOGIC PERPINDAHAN SCREEN UTAMA ---

    // 1. Jika screen Login atau Forgot Password -> Tampilkan Full Screen (Tanpa Bottom Bar)
    if (currentScreen == "login" || currentScreen == "forgot_password") {
        Surface(modifier = Modifier.fillMaxSize(), color = Color.White) {
            when (currentScreen) {
                "login" -> LoginScreen(
                    onLoginSuccess = { currentScreen = "dashboard" }, // Pindah ke Dashboard
                    onForgotPassword = { currentScreen = "forgot_password" } // Ke Lupa Password
                )
                "forgot_password" -> ForgotPasswordScreen(
                    onNavigateBack = { currentScreen = "login" } // Kembali ke Login
                )
            }
        }
    } else {
        // 2. Jika screen Dashboard/Transaksi/Laporan -> Tampilkan Scaffold dengan Bottom Bar
        Scaffold(
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("FinTrack MVP", fontWeight = FontWeight.Bold, color = Color(0xFF1E3A8A))
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = Color.White
                    )
                )
            },
            bottomBar = {
                NavigationBar(containerColor = Color.White) {
                    NavigationBarItem(
                        icon = { Icon(Icons.Outlined.Home, contentDescription = "Home") },
                        label = { Text("Home") },
                        selected = currentScreen == "dashboard",
                        onClick = { currentScreen = "dashboard" }
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Outlined.List, contentDescription = "Transaksi") },
                        label = { Text("Transaksi") },
                        selected = currentScreen == "transactions",
                        onClick = { currentScreen = "transactions" }
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Outlined.Savings, contentDescription = "Tabungan") },
                        label = { Text("Tabungan") },
                        selected = currentScreen == "savings",
                        onClick = { currentScreen = "savings" }
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Outlined.PieChart, contentDescription = "Laporan") },
                        label = { Text("Laporan") },
                        selected = currentScreen == "reports",
                        onClick = { currentScreen = "reports" }
                    )
                }
            },
            floatingActionButton = {
                if (currentScreen != "add_transaction") {
                    FloatingActionButton(
                        onClick = { currentScreen = "add_transaction" },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = Color.White
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = "Add")
                    }
                }
            }
        ) { paddingValues ->
            Box(modifier = Modifier.padding(paddingValues).fillMaxSize().background(Color(0xFFF9FAFB))) {
                when (currentScreen) {
                    "dashboard" -> DashboardScreen(
                        balance = balance,
                        income = totalIncome,
                        expense = totalExpense,
                        transactions = transactions,
                        budgets = budgets,
                        onSeeAll = { currentScreen = "transactions" },
                        // Callback Edit Budget
                        onUpdateBudget = { category, newLimit ->
                            val index = budgets.indexOfFirst { it.category == category }
                            if (index != -1) {
                                budgets[index] = budgets[index].copy(limit = newLimit)
                            }
                        }
                    )
                    "transactions" -> TransactionListScreen(transactions) { id -> transactions.removeIf { it.id == id } }
                    "reports" -> ReportScreen(totalIncome, totalExpense, transactions, budgets)
                    "add_transaction" -> AddTransactionScreen(
                        onSave = { tx ->
                            transactions.add(0, tx)
                            currentScreen = "dashboard"
                        },
                        onCancel = { currentScreen = "dashboard" }
                    )
                    "savings" -> SavingsScreen(
                        savings = savings,
                        onAddGoal = { name, target ->
                            savings.add(SavingGoal(name = name, target = target, current = 0.0))
                        },
                        onDeposit = { id, amount ->
                            val index = savings.indexOfFirst { it.id == id }
                            if (index != -1) {
                                val goal = savings[index]
                                savings[index] = goal.copy(current = goal.current + amount)
                            }
                        },
                        // Callback Hapus Tabungan
                        onDelete = { id ->
                            savings.removeIf { it.id == id }
                        }
                    )
                }
            }
        }
    }
}