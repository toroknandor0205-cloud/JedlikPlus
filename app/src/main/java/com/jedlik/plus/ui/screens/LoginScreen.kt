package com.jedlik.plus.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jedlik.plus.data.UserPreferences
import com.jedlik.plus.ui.JedlikViewModel
import com.jedlik.plus.ui.components.JedlikLogo
import com.jedlik.plus.ui.components.LiquidGlassCard
import com.jedlik.plus.ui.theme.JedlikAccent
import com.jedlik.plus.ui.theme.JedlikSecondaryText
import com.jedlik.plus.ui.theme.JedlikWhite
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(
    viewModel: JedlikViewModel,
    onSkip: () -> Unit,
    onSuccess: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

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
            .padding(horizontal = 24.dp)
            .padding(top = 48.dp, bottom = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        JedlikLogo(iconSize = 56.dp, textSize = 28)
        Spacer(Modifier.height(12.dp))
        Text("Google Workspace bejelentkezés", color = JedlikSecondaryText, fontSize = 14.sp)
        Spacer(Modifier.height(28.dp))

        LiquidGlassCard(modifier = Modifier.fillMaxWidth(), content = {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Csak iskolai e-mail", color = JedlikWhite, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                Text(
                    "Engedélyezett: @students.jedlik.eu (diák) és @jedlik.eu (tanár).",
                    color = JedlikSecondaryText,
                    fontSize = 13.sp
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it; error = null },
                    label = { Text("E-mail") },
                    singleLine = true,
                    colors = fieldColors,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Név (opcionális)") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                if (error != null) {
                    Text(text = error!!, color = JedlikAccent, fontSize = 13.sp)
                }
                Button(
                    onClick = {
                        if (!UserPreferences.isAllowedEmail(email)) {
                            error = "Csak @students.jedlik.eu vagy @jedlik.eu cím fogadható el"
                            return@Button
                        }
                        loading = true
                        scope.launch {
                            try {
                                viewModel.login(email, name)
                                onSuccess()
                            } catch (t: Throwable) {
                                error = t.message ?: "Bejelentkezés sikertelen"
                            } finally {
                                loading = false
                            }
                        }
                    },
                    enabled = !loading && email.isNotBlank(),
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = JedlikAccent)
                ) {
                    Text(if (loading) "Belépés..." else "Belépés", color = JedlikWhite, fontWeight = FontWeight.SemiBold)
                }
            }
        })

        Spacer(Modifier.height(16.dp))
        TextButton(onClick = onSkip) {
            Text("Folytatás bejelentkezés nélkül (órarend)", color = JedlikSecondaryText)
        }
        Spacer(Modifier.height(8.dp))
        Text(
            "QR és diák/tanár kód csak bejelentkezés után érhető el. Az órarend offline is megmarad.",
            color = JedlikSecondaryText.copy(alpha = 0.8f),
            fontSize = 12.sp,
            modifier = Modifier.padding(horizontal = 8.dp)
        )
    }
}
