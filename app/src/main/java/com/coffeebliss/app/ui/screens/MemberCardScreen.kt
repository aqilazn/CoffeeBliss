package com.coffeebliss.app.ui.screens

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.coffeebliss.app.ui.theme.*
import com.coffeebliss.app.ui.viewmodel.MemberViewModel
import com.google.zxing.BarcodeFormat
import com.google.zxing.MultiFormatWriter
import com.google.zxing.common.BitMatrix

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MemberCardScreen(
    memberId: Int,
    viewModel: MemberViewModel,
    onNavigateBack: () -> Unit,
    onAddTransaction: () -> Unit,
    onViewHistory: () -> Unit,
    onRedeemReward: () -> Unit,
    onViewRedeemHistory: () -> Unit,
    onEditProfile: () -> Unit
) {
    val state by viewModel.detailState.collectAsState()

    LaunchedEffect(memberId) {
        viewModel.loadMemberDetail(memberId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Kartu Member",
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = CoffeeCream,
                            fontWeight = FontWeight.Bold
                        )
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.Logout, contentDescription = "Logout", tint = CoffeeCream)
                    }
                },
                actions = {
                    IconButton(onClick = onEditProfile) {
                        Icon(
                            Icons.Default.ManageAccounts,
                            contentDescription = "Edit Profile",
                            tint = CoffeeCream,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = CoffeeBrown)
            )
        },
        containerColor = CoffeeLightCream
    ) { padding ->
        val member = state.member

        if (member == null) {
            Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = CoffeeBrown)
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Digital Membership Card
            DigitalMemberCard(member = member)
            TierProgressCard(member = member)

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ActionButton(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Default.AddShoppingCart,
                    label = "Tambah\nTransaksi",
                    onClick = onAddTransaction,
                    color = CoffeeBrown
                )
                ActionButton(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Default.Receipt,
                    label = "Riwayat\nTransaksi",
                    onClick = onViewHistory,
                    color = CoffeeMedium
                )
                ActionButton(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Default.CardGiftcard,
                    label = "Tukar\nReward",
                    onClick = onRedeemReward,
                    color = CoffeeAccent
                )
            }
            OutlinedButton(
                onClick = onViewRedeemHistory,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = CoffeeBrown)
            ) {
                Icon(Icons.Default.History, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Riwayat Redeem Poin")
            }

            // Recent transactions
            if (state.transactions.isNotEmpty()) {
                Text(
                    "Transaksi Terakhir",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = CoffeeBrown,
                        fontWeight = FontWeight.Bold
                    )
                )
                state.transactions.take(3).forEach { tx ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(1.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(CoffeeCream),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.LocalCafe,
                                    contentDescription = null,
                                    tint = CoffeeBrown,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "Rp ${String.format("%,.0f", tx.amount)}",
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        color = DarkText,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                )
                                Text(
                                    tx.date,
                                    style = MaterialTheme.typography.bodySmall.copy(color = LightText)
                                )
                            }
                            Surface(
                                shape = CircleShape,
                                color = CoffeeCream
                            ) {
                                Text(
                                    "+${tx.pointEarned} pts",
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        color = CoffeeBrown,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
fun TierProgressCard(member: com.coffeebliss.app.data.entity.Member) {
    val nextTarget = when (member.membershipTier) {
        "BRONZE" -> 100
        "SILVER" -> 300
        "GOLD" -> 600
        else -> null
    }
    val previousTarget = when (member.membershipTier) {
        "SILVER" -> 100
        "GOLD" -> 300
        "PLATINUM" -> 600
        else -> 0
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.WorkspacePremium, contentDescription = null, tint = GoldReward)
                Spacer(Modifier.width(8.dp))
                Text(
                    "Tier ${member.membershipTier}",
                    color = CoffeeBrown,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Text("${member.totalPointsEarned} lifetime pts", color = MediumText, fontSize = 12.sp)
            }
            Spacer(Modifier.height(10.dp))
            if (nextTarget == null) {
                LinearProgressIndicator(
                    progress = 1f,
                    modifier = Modifier.fillMaxWidth(),
                    color = GoldReward
                )
                Text("Tier tertinggi telah tercapai", color = MediumText, fontSize = 12.sp)
            } else {
                val progress = (member.totalPointsEarned - previousTarget).toFloat() /
                    (nextTarget - previousTarget).toFloat()
                LinearProgressIndicator(
                    progress = progress.coerceIn(0f, 1f),
                    modifier = Modifier.fillMaxWidth(),
                    color = CoffeeAccent
                )
                Text(
                    "${nextTarget - member.totalPointsEarned} poin lagi menuju tier berikutnya",
                    color = MediumText,
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
fun DigitalMemberCard(member: com.coffeebliss.app.data.entity.Member) {
    val qrBitmap = remember(member.memberId) {
        generateQRCode("COFFEEBLISS:${member.memberId}:${member.name}", 200)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(8.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(CoffeeBrown, Color(0xFF5C3317), CoffeeMedium)
                    )
                )
        ) {
            // Background pattern circles
            Box(
                modifier = Modifier
                    .size(180.dp)
                    .offset(x = (-40).dp, y = (-40).dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.04f))
            )
            Box(
                modifier = Modifier
                    .size(130.dp)
                    .align(Alignment.BottomEnd)
                    .offset(x = 30.dp, y = 30.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.04f))
            )

            Column(modifier = Modifier.padding(24.dp)) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.LocalCafe,
                            contentDescription = null,
                            tint = CoffeeAccent,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            "COFFEE BLISS",
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = CoffeeAccent,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 2.sp
                            )
                        )
                    }
                    Text(
                        "MEMBER CARD",
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = CoffeeCream.copy(alpha = 0.6f),
                            letterSpacing = 1.sp,
                            fontSize = 10.sp
                        )
                    )
                }

                Spacer(Modifier.height(24.dp))

                // Member info + QR
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            member.name.uppercase(),
                            style = MaterialTheme.typography.headlineMedium.copy(
                                color = CoffeeCream,
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp
                            )
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "ID : ${member.memberId}",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = CoffeeAccent,
                                letterSpacing = 1.sp
                            )
                        )
                        Text(
                            "TIER : ${member.membershipTier}",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = CoffeeCream.copy(alpha = 0.8f),
                                letterSpacing = 1.sp
                            )
                        )
                        Text(
                            "TOTAL EARNED : ${member.totalPointsEarned} PTS",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = CoffeeCream.copy(alpha = 0.7f),
                                fontSize = 9.sp,
                                letterSpacing = 0.8.sp
                            )
                        )
                        Spacer(Modifier.height(16.dp))

                        // Points
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                "POINTS",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    color = CoffeeCream.copy(alpha = 0.6f),
                                    letterSpacing = 2.sp,
                                    fontSize = 10.sp
                                )
                            )
                        }
                        Text(
                            member.points.toString(),
                            style = MaterialTheme.typography.displayLarge.copy(
                                color = CoffeeCream,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 40.sp
                            )
                        )
                    }

                    // QR Code
                    qrBitmap?.let { bmp ->
                        Box(
                            modifier = Modifier
                                .size(96.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.White)
                                .padding(6.dp)
                        ) {
                            Image(
                                bitmap = bmp.asImageBitmap(),
                                contentDescription = "QR Code Member",
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ActionButton(
    modifier: Modifier = Modifier,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    color: Color
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = color),
        onClick = onClick,
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = null, tint = CoffeeCream, modifier = Modifier.size(24.dp))
            Spacer(Modifier.height(6.dp))
            Text(
                label,
                style = MaterialTheme.typography.labelLarge.copy(
                    color = CoffeeCream,
                    fontSize = 11.sp
                ),
                maxLines = 2
            )
        }
    }
}

fun generateQRCode(content: String, size: Int): Bitmap? {
    return try {
        val bitMatrix: BitMatrix = MultiFormatWriter().encode(content, BarcodeFormat.QR_CODE, size, size)
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.RGB_565)
        for (x in 0 until size) {
            for (y in 0 until size) {
                bmp.setPixel(x, y, if (bitMatrix[x, y]) android.graphics.Color.BLACK else android.graphics.Color.WHITE)
            }
        }
        bmp
    } catch (e: Exception) {
        null
    }
}
