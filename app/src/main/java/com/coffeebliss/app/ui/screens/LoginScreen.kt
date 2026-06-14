package com.coffeebliss.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.coffeebliss.app.ui.theme.*
import com.coffeebliss.app.ui.viewmodel.MemberViewModel

@Composable
fun LoginScreen(
    viewModel: MemberViewModel,
    onRegister: () -> Unit,
    onLoginSuccess: (Int) -> Unit
) {
    var email by remember { mutableStateOf("") }
    val message by viewModel.formMessage.collectAsState()

    LaunchedEffect(Unit) { viewModel.clearMessage() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(CoffeeBrown, CoffeeMedium))),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = CoffeeLightCream)
        ) {
            Column(
                modifier = Modifier.padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Icon(
                    Icons.Default.LocalCafe,
                    contentDescription = null,
                    tint = CoffeeBrown,
                    modifier = Modifier.size(64.dp)
                )
                Text(
                    "Coffee Bliss",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        color = CoffeeBrown,
                        fontWeight = FontWeight.ExtraBold
                    )
                )
                Text(
                    "Masuk untuk membuka kartu member digital",
                    color = MediumText
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Email member") },
                    leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )
                message?.let {
                    Text(it, color = ErrorRed, fontSize = 13.sp)
                }
                Button(
                    onClick = { viewModel.login(email, onLoginSuccess) },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CoffeeBrown),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Login")
                }
                TextButton(onClick = onRegister) {
                    Text("Belum punya akun? Daftar member", color = CoffeeBrown)
                }
            }
        }
    }
}
