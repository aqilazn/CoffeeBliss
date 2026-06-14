package com.coffeebliss.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.coffeebliss.app.ui.theme.*
import com.coffeebliss.app.ui.viewmodel.MemberViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionScreen(
    memberId: Int,
    viewModel: MemberViewModel,
    onNavigateBack: () -> Unit
) {
    var amountText by remember { mutableStateOf("") }
    var successMessage by remember { mutableStateOf<String?>(null) }
    val formMessage by viewModel.formMessage.collectAsState()
    val state by viewModel.detailState.collectAsState()

    LaunchedEffect(memberId) {
        viewModel.loadMemberDetail(memberId)
    }

    val computedPoints = remember(amountText) {
        val amt = amountText.replace(".", "").toDoubleOrNull() ?: 0.0
        (amt / 10000).toInt()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Tambah Transaksi",
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = CoffeeCream,
                            fontWeight = FontWeight.Bold
                        )
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Kembali", tint = CoffeeCream)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = CoffeeBrown)
            )
        },
        containerColor = CoffeeLightCream
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Member info card
            state.member?.let { member ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CoffeeBrown)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Person,
                            contentDescription = null,
                            tint = CoffeeAccent,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                member.name,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = CoffeeCream,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Text(
                                member.memberId,
                                style = MaterialTheme.typography.bodySmall.copy(color = CoffeeAccent)
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                "${member.points}",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    color = CoffeeCream,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            )
                            Text(
                                "poin",
                                style = MaterialTheme.typography.bodySmall.copy(color = CoffeeAccent)
                            )
                        }
                    }
                }
            }

            // Transaction form
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        "Input Transaksi",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = CoffeeBrown,
                            fontWeight = FontWeight.Bold
                        )
                    )

                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { amountText = it.filter { c -> c.isDigit() } },
                        label = { Text("Nominal Pembelian (Rp)") },
                        leadingIcon = {
                            Icon(Icons.Default.AttachMoney, contentDescription = null, tint = CoffeeBrown)
                        },
                        prefix = { Text("Rp ") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CoffeeBrown,
                            focusedLabelColor = CoffeeBrown,
                            cursorColor = CoffeeBrown
                        ),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )

                    // Point preview
                    if (amountText.isNotEmpty() && computedPoints > 0) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = CoffeeCream)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.Star,
                                        contentDescription = null,
                                        tint = GoldReward,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        "Poin yang didapat:",
                                        style = MaterialTheme.typography.bodyMedium.copy(color = CoffeeBrown)
                                    )
                                }
                                Text(
                                    "+$computedPoints poin",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        color = CoffeeBrown,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                )
                            }
                        }
                    }

                    // Formula hint
                    Text(
                        "💡 Rp10.000 = 1 Poin",
                        style = MaterialTheme.typography.bodySmall.copy(color = LightText)
                    )
                }
            }

            // Message
            (formMessage ?: successMessage)?.let { msg ->
                val isError = !msg.contains("berhasil")
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isError) ErrorRed.copy(alpha = 0.1f) else GreenSuccess.copy(alpha = 0.1f)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            if (isError) Icons.Default.Error else Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = if (isError) ErrorRed else GreenSuccess,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            msg,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = if (isError) ErrorRed else GreenSuccess
                            )
                        )
                    }
                }
            }

            Button(
                onClick = {
                    val amount = amountText.toDoubleOrNull() ?: 0.0
                    viewModel.addTransaction(memberId, amount) { pts ->
                        amountText = ""
                        viewModel.clearMessage()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CoffeeBrown),
                enabled = amountText.isNotEmpty() && (amountText.toDoubleOrNull() ?: 0.0) > 0
            ) {
                Icon(Icons.Default.AddShoppingCart, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Simpan Transaksi", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
