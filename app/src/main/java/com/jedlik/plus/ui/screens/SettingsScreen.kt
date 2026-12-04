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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jedlik.plus.ui.JedlikViewModel
import com.jedlik.plus.ui.components.LiquidGlassCard
import com.jedlik.plus.ui.theme.JedlikAccent
import com.jedlik.plus.ui.theme.JedlikSecondaryText
import com.jedlik.plus.ui.theme.JedlikWhite
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    viewModel: JedlikViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    var name by remember(state.profile.studentName) { mutableStateOf(state.profile.studentName) }
    var studentClass by remember(state.profile.studentClass) { mutableStateOf(state.profile.studentClass) }
    var code by remember(state.profile.studentCode) { mutableStateOf(state.profile.studentCode) }
    var importText by remember { mutableStateOf("") }
    var exportText by remember { mutableStateOf("") }
    var message by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val clipboard = LocalClipboardManager.current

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

        LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Diák adatok",
                    color = JedlikWhite,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Név") },
                    colors = fieldColors,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = studentClass,
                    onValueChange = { studentClass = it },
                    label = { Text("Osztály") },
                    colors = fieldColors,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = code,
                    onValueChange = { code = it },
                    label = { Text("Jedlik Diák kód") },
                    colors = fieldColors,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = {
                        viewModel.updateProfile(name, studentClass, code)
                        message = "Adatok mentve – a QR azonnal frissül"
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = JedlikAccent)
                ) {
                    Text("Mentés", color = JedlikWhite, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Órarend megosztás",
                    color = JedlikWhite,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp
                )
                Text(
                    text = "Exportáld JSON-ként, majd oszd meg osztálytársaiddal. Ők beilleszthetik az import mezőbe.",
                    color = JedlikSecondaryText,
                    fontSize = 13.sp
                )
                Button(
                    onClick = {
                        scope.launch {
                            exportText = viewModel.exportSchedule()
                            clipboard.setText(AnnotatedString(exportText))
                            message = "Órarend a vágólapra másolva"
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(46.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = JedlikAccent.copy(alpha = 0.85f))
                ) {
                    Text("Exportálás (vágólap)", color = JedlikWhite)
                }

                OutlinedTextField(
                    value = importText,
                    onValueChange = { importText = it },
                    label = { Text("Import JSON") },
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth().height(120.dp),
                    maxLines = 6
                )
                Button(
                    onClick = {
                        if (importText.isNotBlank()) {
                            viewModel.importSchedule(importText)
                            message = "Órarend importálva"
                            importText = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(46.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = JedlikAccent)
                ) {
                    Text("Importálás", color = JedlikWhite, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        if (message != null) {
            Spacer(Modifier.height(16.dp))
            Text(
                text = message!!,
                color = JedlikAccent,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
        }

        Spacer(Modifier.height(24.dp))
        Text(
            text = "Jedlik+ v1.0.0",
            color = JedlikSecondaryText.copy(alpha = 0.6f),
            fontSize = 12.sp,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
    }
}
