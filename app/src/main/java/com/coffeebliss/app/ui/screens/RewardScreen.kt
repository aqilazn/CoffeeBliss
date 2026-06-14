package com.coffeebliss.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.coffeebliss.app.ui.theme.*
import com.coffeebliss.app.ui.viewmodel.MemberViewModel

data class RewardItem(
    val name: String,
    val pointsRequired: Int,
    val emoji: String,
    val description: String
)

val rewardList = listOf(
    RewardItem("Espresso", 50, "☕", "1 cup espresso gratis"),
    RewardItem("Cappuccino", 100, "🥛", "1 cup cappuccino gratis"),
    RewardItem("Latte Gratis", 150, "🍵", "1 cup latte gratis")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RewardScreen(
    memberId: Int,
    viewModel: MemberViewModel,
    onNavigateBack: () -> Unit,
    onViewHistory: () -> Unit
) {
    val state by viewModel.detailState.collectAsState()
    val formMessage by viewModel.formMessage.collectAsState()
    var showDialog by remember { mutableStateOf<RewardItem?>(null) }

    LaunchedEffect(memberId) {
        viewModel.loadMemberDetail(memberId)
    }

    // Confirm dialog
    showDialog?.let { reward ->
        AlertDialog(
            onDismissRequest = { showDialog = null },
            icon = {
                Text(reward.emoji, fontSize = 36.sp)
            },
            title = {
                Text(
                    "Tukar Reward",
                    style = MaterialTheme.typography.titleLarge.copy(color = CoffeeBrown)
                )
            },
            text = {
                Text(
                    "Tukar ${reward.pointsRequired} poin untuk mendapatkan ${reward.name}?",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val member = state.member ?: return@Button
                        viewModel.redeemReward(member, reward.name, reward.pointsRequired) { _ -> }
                        showDialog = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CoffeeBrown)
                ) {
                    Text("Tukar Sekarang")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = null }) {
                    Text("Batal", color = MediumText)
                }
            },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(20.dp)
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Tukar Reward",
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
                actions = {
                    IconButton(onClick = onViewHistory) {
                        Icon(Icons.Default.History, contentDescription = "Riwayat Redeem", tint = CoffeeCream)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = CoffeeBrown)
            )
        },
        containerColor = CoffeeLightCream
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Points header
            item {
                state.member?.let { member ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = CoffeeBrown)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                Icons.Default.Star,
                                contentDescription = null,
                                tint = GoldReward,
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                "Poin Kamu",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = CoffeeCream.copy(alpha = 0.7f)
                                )
                            )
                            Text(
                                "${member.points}",
                                style = MaterialTheme.typography.displayLarge.copy(
                                    color = CoffeeCream,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            )
                        }
                    }
                }
            }

            // Message
            formMessage?.let { msg ->
                item {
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
            }

            item {
                Text(
                    "Pilih Reward",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = CoffeeBrown,
                        fontWeight = FontWeight.Bold
                    )
                )
            }

            items(rewardList) { reward ->
                val canRedeem = (state.member?.points ?: 0) >= reward.pointsRequired
                RewardCard(
                    reward = reward,
                    canRedeem = canRedeem,
                    currentPoints = state.member?.points ?: 0,
                    onRedeem = { showDialog = reward }
                )
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
fun RewardCard(
    reward: RewardItem,
    canRedeem: Boolean,
    currentPoints: Int,
    onRedeem: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (canRedeem) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surface.copy(alpha = 0.7f)
        ),
        elevation = CardDefaults.cardElevation(if (canRedeem) 3.dp else 1.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Emoji icon
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (canRedeem) CoffeeCream else CoffeeCream.copy(alpha = 0.5f)
                )
            ) {
                Text(
                    reward.emoji,
                    modifier = Modifier.padding(12.dp),
                    fontSize = 28.sp
                )
            }

            Spacer(Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    reward.name,
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = if (canRedeem) DarkText else MediumText,
                        fontWeight = FontWeight.Bold
                    )
                )
                Text(
                    reward.description,
                    style = MaterialTheme.typography.bodySmall.copy(color = LightText)
                )
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Star,
                        contentDescription = null,
                        tint = if (canRedeem) GoldReward else LightText,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        "${reward.pointsRequired} poin",
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = if (canRedeem) CoffeeBrown else LightText,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }

            Button(
                onClick = onRedeem,
                enabled = canRedeem,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CoffeeBrown,
                    disabledContainerColor = Color.LightGray
                ),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Text(
                    if (canRedeem) "Redeem" else "Kurang\n${reward.pointsRequired - currentPoints} pts",
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp),
                    maxLines = 2
                )
            }
        }
    }
}
