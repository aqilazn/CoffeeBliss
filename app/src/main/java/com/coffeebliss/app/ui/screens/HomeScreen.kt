package com.coffeebliss.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.coffeebliss.app.data.entity.Member
import com.coffeebliss.app.ui.theme.*
import com.coffeebliss.app.ui.viewmodel.MemberViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: MemberViewModel,
    onAddMember: () -> Unit,
    onMemberClick: (Int) -> Unit
) {
    val state by viewModel.homeState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.LocalCafe,
                            contentDescription = null,
                            tint = CoffeeCream,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "Coffee Bliss",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                color = CoffeeCream,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = CoffeeBrown
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddMember,
                containerColor = CoffeeAccent,
                contentColor = CoffeeCream
            ) {
                Icon(Icons.Default.PersonAdd, contentDescription = "Tambah Member")
            }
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
            // Stats card
            item {
                StatsCard(memberCount = state.memberCount)
            }

            item {
                Text(
                    "Daftar Member",
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = CoffeeBrown,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                )
            }

            if (state.members.isEmpty()) {
                item {
                    EmptyMemberCard(onAddMember = onAddMember)
                }
            } else {
                items(state.members, key = { it.id }) { member ->
                    MemberListItem(member = member, onClick = { onMemberClick(member.id) })
                }
            }

            item { Spacer(Modifier.height(80.dp)) }
        }
    }
}

@Composable
fun StatsCard(memberCount: Int) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(CoffeeBrown, CoffeeMedium)
                    )
                )
                .padding(20.dp)
        ) {
            Column {
                Text(
                    "Total Member",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = CoffeeCream.copy(alpha = 0.8f)
                    )
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    memberCount.toString(),
                    style = MaterialTheme.typography.displayLarge.copy(
                        color = CoffeeCream,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 48.sp
                    )
                )
                Text(
                    "member terdaftar",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = CoffeeAccent
                    )
                )
            }
            Icon(
                Icons.Default.People,
                contentDescription = null,
                tint = CoffeeCream.copy(alpha = 0.15f),
                modifier = Modifier
                    .size(80.dp)
                    .align(Alignment.CenterEnd)
            )
        }
    }
}

@Composable
fun MemberListItem(member: Member, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Avatar
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(CoffeeCream),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    member.name.first().uppercaseChar().toString(),
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = CoffeeBrown,
                        fontWeight = FontWeight.Bold
                    )
                )
            }

            Spacer(Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    member.name,
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = DarkText,
                        fontWeight = FontWeight.SemiBold
                    )
                )
                Text(
                    member.memberId,
                    style = MaterialTheme.typography.bodySmall.copy(color = LightText)
                )
            }

            // Points badge
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = CoffeeCream
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Star,
                        contentDescription = null,
                        tint = GoldReward,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        "${member.points} pts",
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = CoffeeBrown,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }

            Spacer(Modifier.width(8.dp))
            Icon(
                Icons.Default.ChevronRight,
                contentDescription = null,
                tint = LightText,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun EmptyMemberCard(onAddMember: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(40.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                Icons.Default.PersonAdd,
                contentDescription = null,
                tint = CoffeeAccent,
                modifier = Modifier.size(56.dp)
            )
            Spacer(Modifier.height(16.dp))
            Text(
                "Belum ada member",
                style = MaterialTheme.typography.titleMedium.copy(color = MediumText)
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "Tambahkan member pertama Coffee Bliss!",
                style = MaterialTheme.typography.bodyMedium.copy(color = LightText)
            )
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = onAddMember,
                colors = ButtonDefaults.buttonColors(containerColor = CoffeeBrown)
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("+ Add Member")
            }
        }
    }
}
