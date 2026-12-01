package com.digitalfox.bizfoxerp

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val ChatNavy = Color(0xFF17253B)
private val ChatOrange = Color(0xFFE77B18)

@Composable
fun ChatScreen(api: NativeBizFoxApi, session: NativeSession, role: String, modifier: Modifier = Modifier) {
    val scope = rememberCoroutineScope()
    var conversations by remember { mutableStateOf(listOf<JSONObject>()) }
    var messages by remember { mutableStateOf(listOf<JSONObject>()) }
    var selected by remember { mutableStateOf<JSONObject?>(null) }
    var draft by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    var showNew by remember { mutableStateOf(false) }
    var contacts by remember { mutableStateOf(listOf<Pair<String, JSONObject>>()) }
    var selectedContact by remember { mutableStateOf<Pair<String, JSONObject>?>(null) }
    var subject by remember { mutableStateOf("") }

    fun refreshConversations() {
        scope.launch {
            loading = true
            try { conversations = api.loadChatConversations(session); error = "" }
            catch (e: Exception) { error = e.message ?: "Could not load conversations." }
            loading = false
        }
    }
    LaunchedEffect(session.accessToken) { refreshConversations() }
    LaunchedEffect(selected?.optString("id")) {
        val conversation = selected ?: return@LaunchedEffect
        loading = true
        try { messages = api.loadChatMessages(conversation.getString("id"), session); error = "" }
        catch (e: Exception) { error = e.message ?: "Could not load messages." }
        loading = false
    }

    Column(modifier.fillMaxWidth().height(590.dp).background(Color(0xFFF4F6FA))) {
        if (selected == null) {
            Row(Modifier.fillMaxWidth().background(Color.White).padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Messages", color = ChatNavy, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
                    Text("Private company conversations", color = Color.Gray, style = MaterialTheme.typography.bodySmall)
                }
                IconButton(onClick = { refreshConversations() }) { Icon(Icons.Default.ArrowBack, contentDescription = "Refresh messages", tint = ChatNavy) }
                if (role == "admin") IconButton(onClick = {
                    scope.launch {
                        loading = true
                        try {
                            val employees = api.loadWorkspace(session, "Employees", "admin")
                            val customers = api.loadWorkspace(session, "Customers", "admin")
                            contacts = employees.map { "admin_employee" to it } + customers.map { "admin_customer" to it }
                            selectedContact = null
                            subject = ""
                            showNew = true
                            error = ""
                        } catch (e: Exception) { error = e.message ?: "Could not load contacts." }
                        loading = false
                    }
                }) { Icon(Icons.Default.Add, contentDescription = "New conversation", tint = ChatOrange) }
            }
            if (error.isNotBlank()) Text(error, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(12.dp))
            if (loading && conversations.isEmpty()) LinearProgressIndicator(Modifier.fillMaxWidth(), color = ChatOrange)
            if (conversations.isEmpty() && !loading) {
                Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                    Text(if (role == "admin") "No conversations yet. Use + to start a staff or customer conversation." else "No conversations are available for this account yet.", color = Color.Gray)
                }
            } else {
                LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(conversations, key = { it.optString("id") }) { conversation ->
                        Card(Modifier.fillMaxWidth().clickable { selected = conversation }, colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(14.dp)) {
                            Column(Modifier.padding(15.dp)) {
                                Text(conversation.optString("subject").ifBlank { "General conversation" }, color = ChatNavy, fontWeight = FontWeight.SemiBold)
                                Text(conversation.optString("conversation_type").replace("_", " ").replaceFirstChar { it.uppercase() }, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
                                Text(if (conversation.optString("status") == "open") "Open" else "Closed", color = ChatOrange, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        } else {
            Row(Modifier.fillMaxWidth().background(Color.White).padding(horizontal = 8.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { selected = null; messages = emptyList(); refreshConversations() }) { Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = ChatNavy) }
                Column(Modifier.weight(1f)) {
                    Text(selected?.optString("subject").orEmpty().ifBlank { "Conversation" }, color = ChatNavy, fontWeight = FontWeight.Bold)
                    Text("Secure company chat", color = Color.Gray, style = MaterialTheme.typography.bodySmall)
                }
                IconButton(onClick = {
                    val current = selected ?: return@IconButton
                    scope.launch { try { messages = api.loadChatMessages(current.getString("id"), session) } catch (e: Exception) { error = e.message ?: "Refresh failed." } }
                }) { Icon(Icons.Default.ArrowBack, contentDescription = "Refresh chat", tint = ChatNavy) }
            }
            if (error.isNotBlank()) Text(error, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(horizontal = 12.dp))
            LazyColumn(Modifier.weight(1f).fillMaxWidth(), contentPadding = PaddingValues(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(messages, key = { it.optString("id") }) { message ->
                    val mine = message.optString("sender_id") == session.userId
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = if (mine) Arrangement.End else Arrangement.Start) {
                        Column(Modifier.widthIn(max = 290.dp).background(if (mine) Color(0xFFFFEAD5) else Color.White, RoundedCornerShape(15.dp)).padding(11.dp)) {
                            Text(message.optString("body"), color = ChatNavy)
                            Text(formatChatTime(message.optString("created_at")), color = Color.Gray, style = MaterialTheme.typography.labelSmall, modifier = Modifier.align(Alignment.End))
                        }
                    }
                }
            }
            Row(Modifier.fillMaxWidth().background(Color.White).padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(draft, { draft = it }, modifier = Modifier.weight(1f), placeholder = { Text("Write a message…") }, maxLines = 4)
                IconButton(enabled = draft.isNotBlank() && !loading, onClick = {
                    val text = draft.trim()
                    val current = selected ?: return@IconButton
                    if (text.isBlank()) return@IconButton
                    draft = ""
                    loading = true
                    scope.launch {
                        try {
                            api.sendChatMessage(current.getString("id"), text, session)
                            messages = api.loadChatMessages(current.getString("id"), session)
                            error = ""
                        } catch (e: Exception) { draft = text; error = e.message ?: "Message could not be sent." }
                        loading = false
                    }
                }) { Icon(Icons.Default.Send, contentDescription = "Send message", tint = ChatOrange) }
            }
        }
    }

    if (showNew) {
        AlertDialog(
            onDismissRequest = { showNew = false },
            title = { Text("New conversation") },
            text = {
                Column(Modifier.heightIn(max = 390.dp)) {
                    OutlinedTextField(subject, { subject = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Subject") }, singleLine = true)
                    Spacer(Modifier.height(8.dp))
                    Text("Choose a staff member or customer", color = ChatNavy, fontWeight = FontWeight.SemiBold)
                    LazyColumn(Modifier.weight(1f, fill = false)) {
                        items(contacts) { contact ->
                            val kind = contact.first
                            val record = contact.second
                            val id = if (kind == "admin_employee") record.optString("user_id") else record.optString("id")
                            val label = if (kind == "admin_employee") record.optString("full_name") else record.optString("customer_name")
                            if (id.isNotBlank()) {
                                Row(Modifier.fillMaxWidth().clickable { selectedContact = contact }.padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    RadioButton(selected = selectedContact == contact, onClick = { selectedContact = contact })
                                    Column {
                                        Text(label.ifBlank { "Unnamed contact" }, color = ChatNavy, fontWeight = FontWeight.Medium)
                                        Text(if (kind == "admin_employee") record.optString("employee_code") else record.optString("customer_code"), color = Color.Gray, style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(enabled = selectedContact != null, onClick = {
                    val chosen = selectedContact ?: return@TextButton
                    val kind = chosen.first
                    val record = chosen.second
                    val employeeUser = if (kind == "admin_employee") record.optString("user_id") else null
                    val customerId = if (kind == "admin_customer") record.optString("id") else null
                    loading = true
                    scope.launch {
                        try {
                            val created = api.createChatConversation(kind, customerId, employeeUser, subject, session)
                            showNew = false
                            selected = created
                            conversations = api.loadChatConversations(session)
                            error = ""
                        } catch (e: Exception) { error = e.message ?: "Conversation could not be created." }
                        loading = false
                    }
                }) { Text("Start chat") }
            },
            dismissButton = { TextButton(onClick = { showNew = false }) { Text("Cancel") } }
        )
    }
}

private fun formatChatTime(value: String): String {
    return try {
        DateTimeFormatter.ofPattern("dd MMM, HH:mm").withZone(ZoneId.systemDefault()).format(Instant.parse(value))
    } catch (_: Exception) { "" }
}
