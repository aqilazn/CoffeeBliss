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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.coffeebliss.app.ui.theme.*
import com.coffeebliss.app.ui.viewmodel.MemberViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(
    memberId: Int,
    viewModel: MemberViewModel,
    onNavigateBack: () -> Unit,
    onProfileUpdated: () -> Unit
) {
    val state by viewModel.detailState.collectAsState()
    val formMessage by viewModel.formMessage.collectAsState()

    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }
    var hasLoadedInitialValue by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(memberId) {
        viewModel.clearMessage()
        viewModel.loadMemberDetail(memberId)
    }

    LaunchedEffect(state.member?.id) {
        val member = state.member
        if (member != null && !hasLoadedInitialValue) {
            name = member.name
            email = member.email
            phone = member.phone
            hasLoadedInitialValue = true
        }
    }

    LaunchedEffect(formMessage) {
        if (formMessage?.contains("berhasil") == true) {
            delay(700)
            viewModel.clearMessage()
            onProfileUpdated()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Edit Profile",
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
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CoffeeBrown)
            ) {
                Row(
                    modifier = Modifier.padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.ManageAccounts,
                        contentDescription = null,
                        tint = CoffeeAccent,
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            "Ubah Data Member",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = CoffeeCream,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            "${member.memberId} - Tier ${member.membershipTier}",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = CoffeeCream.copy(alpha = 0.7f)
                            )
                        )
                    }
                }
            }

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
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Nama Lengkap") },
                        leadingIcon = {
                            Icon(Icons.Default.Person, contentDescription = null, tint = CoffeeBrown)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CoffeeBrown,
                            focusedLabelColor = CoffeeBrown,
                            cursorColor = CoffeeBrown
                        ),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email") },
                        leadingIcon = {
                            Icon(Icons.Default.Email, contentDescription = null, tint = CoffeeBrown)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CoffeeBrown,
                            focusedLabelColor = CoffeeBrown,
                            cursorColor = CoffeeBrown
                        ),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        supportingText = { Text("Email ini dipakai untuk login berikutnya.") },
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("Nomor HP") },
                        leadingIcon = {
                            Icon(Icons.Default.Phone, contentDescription = null, tint = CoffeeBrown)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CoffeeBrown,
                            focusedLabelColor = CoffeeBrown,
                            cursorColor = CoffeeBrown
                        ),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true
                    )
                }
            }

            formMessage?.let { msg ->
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
                    viewModel.updateProfile(member, name, email, phone) {
                        // Navigation is handled after the success message is shown briefly.
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CoffeeBrown)
            ) {
                Icon(Icons.Default.Save, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Simpan Profile", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
