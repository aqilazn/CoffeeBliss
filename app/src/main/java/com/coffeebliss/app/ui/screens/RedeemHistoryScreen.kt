package com.coffeebliss.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.coffeebliss.app.ui.theme.*
import com.coffeebliss.app.ui.viewmodel.MemberViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RedeemHistoryScreen(
    memberId: Int,
    viewModel: MemberViewModel,
    onNavigateBack: () -> Unit
) {
    val state by viewModel.detailState.collectAsState()

    LaunchedEffect(memberId) { viewModel.loadMemberDetail(memberId) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Riwayat Redeem", color = CoffeeCream, fontWeight = FontWeight.Bold) },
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
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                state.member?.let { member ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = CoffeeBrown),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.History, contentDescription = null, tint = CoffeeAccent)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(member.name, color = CoffeeCream, fontWeight = FontWeight.Bold)
                                Text("${state.redeemHistory.size} reward ditukar", color = CoffeeAccent)
                            }
                            Text("${member.points} pts", color = CoffeeCream, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }

            if (state.redeemHistory.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(48.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.CardGiftcard, contentDescription = null, tint = CoffeeAccent, modifier = Modifier.size(52.dp))
                        Spacer(Modifier.height(12.dp))
                        Text("Belum ada reward yang ditukar", color = MediumText)
                    }
                }
            } else {
                items(state.redeemHistory, key = { it.id }) { redeem ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier.size(42.dp).clip(CircleShape).background(CoffeeCream),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.CardGiftcard, contentDescription = null, tint = CoffeeBrown)
                            }
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(redeem.rewardName, color = DarkText, fontWeight = FontWeight.Bold)
                                Text(redeem.date, color = LightText, style = MaterialTheme.typography.bodySmall)
                            }
                            Text("-${redeem.pointsUsed} pts", color = ErrorRed, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
