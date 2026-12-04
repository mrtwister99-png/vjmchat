package com.example.ui

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.WebCheck

private val OkGreen = Color(0xFF16A34A)
private val FixRed = Color(0xFFB91C1C)

/** Odpověď i s autorem */
data class WebCheckAnswer(val author: String, val reply: WebCheck.Reply)

/** Dialog zakladatele: název + odkaz */
@Composable
fun WebCheckCreateDialog(onDismiss: () -> Unit, onConfirm: (name: String, url: String) -> Unit) {
    var name by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF0F172A),
        title = { Text("🌐 Kontrola webu", color = Color.White, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                WebCheckField(name, { name = it }, "Název", true)
                WebCheckField(url, { url = it }, "Odkaz", true)
            }
        },
        confirmButton = {
            TextButton(
                enabled = name.isNotBlank() && url.isNotBlank(),
                onClick = { onConfirm(name.trim(), url.trim()) }
            ) { Text("OK") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Zrušit", color = Color(0xFF94A3B8)) } }
    )
}

/** Dialog kontrolora: komentář (u "Špatně" povinný) */
@Composable
fun WebCheckReplyDialog(
    request: WebCheck.Request,
    ok: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (comment: String) -> Unit
) {
    var comment by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF0F172A),
        title = {
            Text(
                if (ok) "✅ Vše OK: ${request.name}" else "❌ Doplnit: ${request.name}",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp
            )
        },
        text = {
            WebCheckField(comment, { comment = it }, if (ok) "Komentář (nepovinný)" else "Co se má doplnit?", false)
        },
        confirmButton = {
            TextButton(enabled = ok || comment.isNotBlank(), onClick = { onConfirm(comment.trim()) }) { Text("Odeslat") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Zrušit", color = Color(0xFF94A3B8)) } }
    )
}

@Composable
private fun WebCheckField(value: String, onChange: (String) -> Unit, label: String, singleLine: Boolean) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label, color = Color.Gray) },
        singleLine = singleLine,
        modifier = Modifier.fillMaxWidth(),
        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White)
    )
}

/** Obsah bubliny se žádostí o kontrolu */
@Composable
fun WebCheckCard(
    request: WebCheck.Request,
    answers: List<WebCheckAnswer>,
    canAnswer: Boolean,
    onAnswer: (ok: Boolean) -> Unit
) {
    val context = LocalContext.current
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("🌐 KONTROLA WEBU", color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp, fontWeight = FontWeight.Bold)
        Text(request.name, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Text(
            request.url,
            color = Color(0xFFBFDBFE),
            fontSize = 13.sp,
            textDecoration = TextDecoration.Underline,
            modifier = Modifier.clickable {
                val raw = request.url
                val full = if (raw.startsWith("http://", true) || raw.startsWith("https://", true)) raw else "https://$raw"
                try {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(full)))
                } catch (_: Exception) {
                    Toast.makeText(context, "Odkaz nejde otevřít", Toast.LENGTH_SHORT).show()
                }
            }
        )
        answers.forEach { answer ->
            val comment = if (answer.reply.comment.isBlank()) "" else "\n${answer.reply.comment}"
            Text(
                "${if (answer.reply.ok) "✅" else "❌"} ${answer.author}: ${if (answer.reply.ok) "vše OK" else "doplnit"}$comment",
                color = Color.White,
                fontSize = 12.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (answer.reply.ok) OkGreen else FixRed)
                    .padding(horizontal = 8.dp, vertical = 5.dp)
            )
        }
        if (canAnswer) {
            Button(
                onClick = { onAnswer(true) },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = OkGreen)
            ) { Text("Zkontrolováno – vše OK", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold) }
            Button(
                onClick = { onAnswer(false) },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = FixRed)
            ) { Text("Špatně – doplnit", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold) }
        }
    }
}
