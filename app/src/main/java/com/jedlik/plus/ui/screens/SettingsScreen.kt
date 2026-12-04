package com.jedlik.plus.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jedlik.plus.ui.JedlikViewModel
import com.jedlik.plus.ui.components.LiquidGlassCard
import com.jedlik.plus.ui.theme.JedlikAccent
import com.jedlik.plus.ui.theme.JedlikSecondaryText
import com.jedlik.plus.ui.theme.JedlikWhite

@Composable
fun SettingsScreen(
    viewModel: JedlikViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    var email by remember { mutableStateOf(state.profile.email) }
    var password by remember { mutableStateOf("") }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = JedlikWhite,
        unfocusedTextColor = JedlikWhite,
        focusedBorderColor = JedlikAccent,
        unfocusedBorderColor = JedlikSecondaryText.copy(alpha = 0.4f),
        cursorColor = JedlikAccent,
        focusedLabelColor = JedlikSecondaryText,
        unfocusedLabelColor = JedlikSecondaryText
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 8.dp, bottom = 40.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = "Vissza",
                    tint = JedlikWhite
                )
            }
            Text(
                text = "Beállítások",
                color = JedlikWhite,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.height(20.dp))

        LiquidGlassCard(
            modifier = Modifier.fillMaxWidth(),
            content = {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Jedlik bejelentkezés",
                        color = JedlikWhite,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp
                    )
                    Text(
                        text = "Csak @students.jedlik.eu vagy @jedlik.eu email (Workspace). A diák kód és a QR bejelentkezés után jelenik meg.",
                        color = JedlikSecondaryText,
                        fontSize = 13.sp
                    )

                    if (state.profile.isLoggedIn) {
                        Text(
                            text = "Bejelentkezve: ${state.profile.nameOrEmail()}",
                            color = JedlikWhite,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "Osztály: ${state.profile.studentClass}",
                            color = JedlikSecondaryText,
                            fontSize = 13.sp
                        )
                        Text(
                            text = "Diák kód (OM): ${state.profile.studentCode}",
                            color = JedlikAccent,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Button(
                            onClick = { viewModel.logout() },
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = JedlikAccent)
                        ) {
                            Text("Kijelentkezés", color = JedlikWhite, fontWeight = FontWeight.SemiBold)
                        }
                    } else {
                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = { Text("Iskolai email") },
                            colors = fieldColors,
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = { Text("Jelszó") },
                            colors = fieldColors,
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            modifier = Modifier.fillMaxWidth()
                        )
                        state.loginError?.let {
                            Text(text = it, color = JedlikAccent, fontSize = 13.sp)
                        }
                        Button(
                            onClick = { viewModel.login(email, password) },
                            enabled = !state.isLoggingIn,
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = JedlikAccent)
                        ) {
                            Text(
                                if (state.isLoggingIn) "Bejelentkezés…" else "Bejelentkezés",
                                color = JedlikWhite,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        )

        Spacer(Modifier.height(24.dp))
        Text(
            text = "Jedlik+ v1.1.0 · órarend: jedlikinfo.jedlik.eu",
            color = JedlikSecondaryText.copy(alpha = 0.6f),
            fontSize = 12.sp,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
    }
}

private fun com.jedlik.plus.data.UserProfile.nameOrEmail(): String =
    studentName.ifBlank { email.ifBlank { "Diák" } }
