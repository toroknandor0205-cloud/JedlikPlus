package com.jedlik.plus.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jedlik.plus.auth.GoogleWorkspaceAuth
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
    val context = LocalContext.current
    var error by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        scope.launch {
            loading = true
            try {
                val auth = GoogleWorkspaceAuth.parseResult(result.resultCode, result.data)
                viewModel.login(auth.email, auth.displayName)
                onSuccess()
            } catch (t: Throwable) {
                GoogleWorkspaceAuth.signOut(context)
                error = t.message ?: "Bejelentkezés sikertelen"
            } finally {
                loading = false
            }
        }
    }

    fun startGoogleSignIn() {
        error = null
        val playErr = GoogleWorkspaceAuth.isPlayServicesOk(context)
        if (playErr != null) {
            error = playErr
            return
        }
        loading = true
        GoogleWorkspaceAuth.signOut(context) {
            try {
                launcher.launch(GoogleWorkspaceAuth.signInIntent(context))
            } catch (t: Throwable) {
                error = t.message ?: "Nem indítható a Google bejelentkezés"
                loading = false
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
            .padding(top = 48.dp, bottom = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        JedlikLogo(iconSize = 64.dp, textSize = 28)
        Spacer(Modifier.height(12.dp))
        Text(text = "Jedlik Workspace fiók", color = JedlikSecondaryText, fontSize = 14.sp)
        Spacer(Modifier.height(28.dp))

        LiquidGlassCard(modifier = Modifier.fillMaxWidth(), content = {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Bejelentkezés Google-lal", color = JedlikWhite, fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
                Text(
                    text = "Csak iskolai Google Workspace fiókkal:\n• diák: @students.jedlik.eu\n• tanár: @jedlik.eu",
                    color = JedlikSecondaryText,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center
                )
                if (error != null) {
                    Text(text = error!!, color = JedlikAccent, fontSize = 12.sp, textAlign = TextAlign.Center)
                }
                OutlinedButton(
                    onClick = { startGoogleSignIn() },
                    enabled = !loading,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, JedlikWhite.copy(alpha = 0.35f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = JedlikWhite)
                ) {
                    if (loading) {
                        CircularProgressIndicator(modifier = Modifier.size(22.dp), color = JedlikWhite, strokeWidth = 2.dp)
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Outlined.MailOutline, contentDescription = null, tint = JedlikWhite)
                            Text("Folytatás Google-lal", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                        }
                    }
                }
                Text(
                    text = "A Google fiókválasztó jelenik meg. Más domainű Gmail elutasításra kerül.",
                    color = JedlikSecondaryText.copy(alpha = 0.85f),
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )
            }
        })

        Spacer(Modifier.height(16.dp))
        TextButton(onClick = onSkip) {
            Text("Órarend bejelentkezés nélkül", color = JedlikSecondaryText)
        }
    }
}
