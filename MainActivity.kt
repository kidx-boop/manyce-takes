package com.manyce.takes

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Ink = Color(0xFF10111A)
private val Panel = Color(0xFF1B1D2A)
private val Purple = Color(0xFF9B7BFF)
private val Muted = Color(0xFFAAAABD)

data class StudioTool(val title: String, val subtitle: String, val icon: ImageVector)
private val tools = listOf(
    StudioTool("Text to video", "Turn a prompt into a video", Icons.Default.Movie),
    StudioTool("AI images", "Create images from words", Icons.Default.Image),
    StudioTool("Voiceovers", "Give your video a voice", Icons.Default.RecordVoiceOver),
    StudioTool("Music & SFX", "Add sound and atmosphere", Icons.Default.MusicNote),
    StudioTool("Video editor", "Trim, arrange and polish", Icons.Default.Edit),
    StudioTool("Social templates", "Start with a ready-made style", Icons.Default.Dashboard),
    StudioTool("AI avatars", "Create presenter-style videos", Icons.Default.Face),
    StudioTool("Auto captions", "Generate subtitles for clips", Icons.Default.ClosedCaption)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ManyceTakesApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManyceTakesApp() {
    var page by remember { mutableStateOf("welcome") }
    var selectedTool by remember { mutableStateOf<StudioTool?>(null) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var displayName by remember { mutableStateOf("") }
    var isSignUp by remember { mutableStateOf(true) }
    var mode by remember { mutableStateOf("Free") }
    var prompt by remember { mutableStateOf("") }
    var showInfo by remember { mutableStateOf(false) }

    MaterialTheme(colorScheme = darkColorScheme(
        background = Ink, surface = Panel, primary = Purple,
        onBackground = Color.White, onSurface = Color.White
    )) {
        Scaffold(
            containerColor = Ink,
            topBar = {
                if (page == "home" || page == "tool" || page == "projects" || page == "settings") {
                    TopAppBar(
                        title = {
                            Column {
                                Text("MANYCE TAKES", fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                                Text("Your AI video studio", color = Muted, fontSize = 12.sp)
                            }
                        },
                        actions = { IconButton(onClick = { page = "settings" }) { Icon(Icons.Default.Person, null, tint = Purple) } },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = Ink)
                    )
                }
            },
            bottomBar = {
                if (page == "home" || page == "projects" || page == "settings") {
                    NavigationBar(containerColor = Panel) {
                        NavigationBarItem(page == "home", { page = "home" }, icon = { Icon(Icons.Default.Home, null) }, label = { Text("Home") })
                        NavigationBarItem(page == "projects", { page = "projects" }, icon = { Icon(Icons.Default.Folder, null) }, label = { Text("Projects") })
                        NavigationBarItem(page == "settings", { page = "settings" }, icon = { Icon(Icons.Default.Settings, null) }, label = { Text("Account") })
                    }
                }
            }
        ) { padding ->
            when (page) {
                "welcome" -> WelcomeScreen(
                    Modifier.padding(padding),
                    onSignUp = { isSignUp = true; page = "auth" },
                    onSignIn = { isSignUp = false; page = "auth" }
                )
                "auth" -> AuthScreen(
                    Modifier.padding(padding), isSignUp, email, password, displayName,
                    onEmail = { email = it }, onPassword = { password = it },
                    onName = { displayName = it },
                    onSwitch = { isSignUp = !isSignUp },
                    onContinue = { page = "mode" },
                    onBack = { page = "welcome" }
                )
                "mode" -> ModeScreen(Modifier.padding(padding), mode, { mode = it }, { page = "home" })
                "home" -> HomeScreen(
                    Modifier.padding(padding), mode,
                    onTool = { selectedTool = it; prompt = ""; page = "tool" },
                    onProjects = { page = "projects" }
                )
                "tool" -> ToolScreen(
                    Modifier.padding(padding), selectedTool ?: tools[0], mode, prompt,
                    { prompt = it }, { page = "home" }, { showInfo = true }
                )
                "projects" -> SimplePage(Modifier.padding(padding), "My projects", "Your saved videos and drafts will appear here after cloud storage is connected.", Icons.Default.Folder)
                else -> SimplePage(Modifier.padding(padding), "Account & settings", "Account screens are prepared. Connect Firebase Authentication to enable real registration, login, password reset and account security.", Icons.Default.AccountCircle)
            }
            if (showInfo) {
                AlertDialog(
                    onDismissRequest = { showInfo = false },
                    title = { Text("AI service connection required") },
                    text = { Text("The workspace UI is ready. Real AI generation needs a secure backend connected to media providers. Provider keys and credit checks must stay on the server.") },
                    confirmButton = { TextButton(onClick = { showInfo = false }) { Text("OK") } },
                    containerColor = Panel
                )
            }
        }
    }
}

@Composable
fun WelcomeScreen(modifier: Modifier, onSignUp: () -> Unit, onSignIn: () -> Unit) {
    Column(modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center) {
        Box(Modifier.size(76.dp).background(Panel, RoundedCornerShape(24.dp)), contentAlignment = Alignment.Center) {
            Icon(Icons.Default.MovieFilter, null, tint = Purple, modifier = Modifier.size(42.dp))
        }
        Spacer(Modifier.height(26.dp))
        Text("MANYCE TAKES", color = Purple, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
        Text("Make your next\nbig idea.", fontSize = 38.sp, lineHeight = 43.sp, fontWeight = FontWeight.ExtraBold)
        Spacer(Modifier.height(12.dp))
        Text("Create AI videos, images, voiceovers and social content from one studio.", color = Muted, fontSize = 16.sp)
        Spacer(Modifier.height(34.dp))
        Button(onClick = onSignUp, modifier = Modifier.fillMaxWidth().height(52.dp), colors = ButtonDefaults.buttonColors(containerColor = Purple)) { Text("Create account") }
        OutlinedButton(onClick = onSignIn, modifier = Modifier.fillMaxWidth().height(52.dp)) { Text("I already have an account") }
        Spacer(Modifier.height(16.dp))
        Text("Free and Premium creation options", color = Muted, fontSize = 12.sp)
    }
}

@Composable
fun AuthScreen(
    modifier: Modifier, signUp: Boolean, email: String, password: String, displayName: String,
    onEmail: (String) -> Unit, onPassword: (String) -> Unit, onName: (String) -> Unit,
    onSwitch: () -> Unit, onContinue: () -> Unit, onBack: () -> Unit
) {
    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(22.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        TextButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null); Text(" Back") }
        Text(if (signUp) "Create your account" else "Welcome back", fontSize = 29.sp, fontWeight = FontWeight.Bold)
        Text("Join Manyce Takes and keep your creative projects together.", color = Muted)
        if (signUp) OutlinedTextField(displayName, onName, modifier = Modifier.fillMaxWidth(), label = { Text("Display name") }, singleLine = true)
        OutlinedTextField(email, onEmail, modifier = Modifier.fillMaxWidth(), label = { Text("Email address") }, singleLine = true)
        OutlinedTextField(password, onPassword, modifier = Modifier.fillMaxWidth(), label = { Text("Password") }, singleLine = true, visualTransformation = PasswordVisualTransformation())
        Button(
            onClick = onContinue,
            enabled = email.contains("@") && password.length >= 6 && (!signUp || displayName.isNotBlank()),
            modifier = Modifier.fillMaxWidth().height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Purple)
        ) { Text(if (signUp) "Create account" else "Sign in") }
        TextButton(onClick = onSwitch, modifier = Modifier.align(Alignment.CenterHorizontally)) {
            Text(if (signUp) "Already registered? Sign in" else "New to Manyce Takes? Create account")
        }
        Text("Demo flow only: connect Firebase Authentication before publishing to handle real accounts securely.", color = Muted, fontSize = 12.sp)
    }
}

@Composable
fun ModeScreen(modifier: Modifier, mode: String, onMode: (String) -> Unit, onContinue: () -> Unit) {
    Column(modifier.fillMaxSize().padding(22.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Choose your studio mode", fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Text("You can change this later. Premium features may require paid credits.", color = Muted)
        listOf("Free", "Premium").forEach { option ->
            Card(
                modifier = Modifier.fillMaxWidth().clickable { onMode(option) },
                colors = CardDefaults.cardColors(containerColor = if (mode == option) Color(0xFF30264D) else Panel),
                shape = RoundedCornerShape(18.dp)
            ) {
                Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(if (option == "Free") Icons.Default.StarOutline else Icons.Default.WorkspacePremium, null, tint = Purple, modifier = Modifier.size(30.dp))
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text("$option mode", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text(if (option == "Free") "Try available free tools and starter credits" else "Access higher quality services and premium credits", color = Muted, fontSize = 12.sp)
                    }
                    RadioButton(selected = mode == option, onClick = { onMode(option) })
                }
            }
        }
        Spacer(Modifier.weight(1f))
        Button(onClick = onContinue, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Purple)) { Text("Enter studio") }
    }
}

@Composable
fun HomeScreen(modifier: Modifier, mode: String, onTool: (StudioTool) -> Unit, onProjects: () -> Unit) {
    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp), verticalArrangement = Arrangement.spacedBy(17.dp)) {
        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(24.dp)) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("YOUR CREATIVE STUDIO", color = Purple, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                    Spacer(Modifier.weight(1f))
                    AssistChip(onClick = {}, label = { Text("$mode mode") })
                }
                Text("Your ideas.\nYour next take.", fontSize = 32.sp, lineHeight = 37.sp, fontWeight = FontWeight.ExtraBold)
                Text("Make videos, visuals and stories with AI tools in one place.", color = Muted)
                Button(onClick = { onTool(tools[0]) }, colors = ButtonDefaults.buttonColors(containerColor = Purple)) {
                    Icon(Icons.Default.Add, null); Spacer(Modifier.width(7.dp)); Text("Create a video")
                }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Creative tools", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            Text("8 tools", color = Muted, fontSize = 12.sp)
        }
        LazyVerticalGrid(columns = GridCells.Fixed(2), modifier = Modifier.height(510.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(tools) { tool ->
                Card(Modifier.fillMaxWidth().height(148.dp).clickable { onTool(tool) }, colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                        Icon(tool.icon, null, tint = Purple, modifier = Modifier.size(27.dp))
                        Text(tool.title, fontWeight = FontWeight.Bold)
                        Text(tool.subtitle, color = Muted, fontSize = 11.sp)
                    }
                }
            }
        }
        TextButton(onClick = onProjects) { Text("View my projects") }
    }
}

@Composable
fun ToolScreen(modifier: Modifier, tool: StudioTool, mode: String, prompt: String, onPrompt: (String) -> Unit, onBack: () -> Unit, onGenerate: () -> Unit) {
    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp), verticalArrangement = Arrangement.spacedBy(15.dp)) {
        TextButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null); Text(" Back to studio") }
        Icon(tool.icon, null, tint = Purple, modifier = Modifier.size(38.dp))
        Text(tool.title, fontSize = 29.sp, fontWeight = FontWeight.ExtraBold)
        Text(tool.subtitle, color = Muted)
        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(20.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(if (tool.title == "Voiceovers") "Your script" else "Describe what you want", fontWeight = FontWeight.Bold)
                OutlinedTextField(prompt, onPrompt, modifier = Modifier.fillMaxWidth(), minLines = 4, placeholder = { Text("Write your idea here...") })
                Text("Selected mode: $mode", color = Muted, fontSize = 12.sp)
                Button(onClick = onGenerate, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Purple)) {
                    Icon(Icons.Default.AutoAwesome, null); Spacer(Modifier.width(8.dp)); Text("Generate")
                }
            }
        }
        Text("Real AI generation, account login and exports activate after backend and provider setup.", color = Muted, fontSize = 12.sp)
    }
}

@Composable
fun SimplePage(modifier: Modifier, title: String, description: String, icon: ImageVector) {
    Column(modifier.fillMaxSize().padding(22.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Icon(icon, null, tint = Purple, modifier = Modifier.size(40.dp))
        Text(title, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Text(description, color = Muted)
    }
}
