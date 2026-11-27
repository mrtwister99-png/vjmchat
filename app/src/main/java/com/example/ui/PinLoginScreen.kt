package com.example.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.UserEntity

/**
 * Výběr role při prvním spuštění (Michal / Adélka / Tom).
 * Zvolená role se uloží (DataStore přes MainViewModel.loginUser) a po dalším spuštění
 * se rovnou otevře domovská obrazovka - bez PINu.
 */
@Composable
fun PinLoginScreen(
    users: List<UserEntity>,
    onLoginSuccess: (UserEntity) -> Unit
) {
    // id uživatele v databázi -> zobrazené jméno
    val roles = listOf(
        Triple("tata", "Michal", "👨"),
        Triple("kamaradka", "Adélka", "👩"),
        Triple("admin", "Tom", "🧑")
    )
    var chosen by remember { mutableStateOf(false) }

    Scaffold(containerColor = Color(0xFF0B0F19)) { pad ->
        Column(
            modifier = Modifier.fillMaxSize().padding(pad).navigationBarsPadding().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("VJMchat", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Spacer(Modifier.height(8.dp))
            Text(
                "Kdo jsi? Role si zvolíš jen jednou a zůstane.",
                fontSize = 16.sp,
                color = Color(0xFFE2E8F0),
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(32.dp))
            roles.forEach { (id, name, emoji) ->
                val user = users.find { it.id == id }
                Button(
                    onClick = {
                        if (user != null && !chosen) {
                            chosen = true
                            onLoginSuccess(user)
                        }
                    },
                    enabled = user != null && !chosen,
                    modifier = Modifier.fillMaxWidth().height(72.dp).padding(vertical = 6.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF1E293B),
                        disabledContainerColor = Color(0xFF111827)
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("$emoji  $name", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}
