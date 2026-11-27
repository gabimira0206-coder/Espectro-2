package com.proyecto.espectro

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import kotlinx.coroutines.launch
import java.util.Locale

private val Night = Color(0xFF101923)
private val Panel = Color(0xFF172635)
private val Ice = Color(0xFF9FE4FF)
private val Muted = Color(0xFF8CA9BB)

class MainActivity : ComponentActivity(), TextToSpeech.OnInitListener {
    private var tts: TextToSpeech? = null
    private var ttsReady = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)
        setContent { EspectroApp(onSpeak = { speak(it) }) }
    }

    override fun onInit(status: Int) {
        ttsReady = status == TextToSpeech.SUCCESS
        if (ttsReady) {
            val result = tts?.setLanguage(Locale("es", "AR"))
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                tts?.setLanguage(Locale("es", "ES"))
            }
            tts?.setSpeechRate(0.96f)
        }
    }

    private fun speak(text: String) {
        if (ttsReady) tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "espectro_reply")
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EspectroApp(onSpeak: (String) -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val messages = remember {
        mutableStateListOf(
            ChatMessage("assistant", "¡Enlace establecido, Guardián! Soy ESPECTRO. ¿Qué misión tenemos hoy?")
        )
    }
    var input by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var apiKey by remember { mutableStateOf(Prefs.getApiKey(context)) }
    var model by remember { mutableStateOf(Prefs.getModel(context)) }
    var error by remember { mutableStateOf<String?>(null) }

    val speechLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val spoken = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
        if (!spoken.isNullOrBlank()) input = spoken
    }

    fun startListening() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "es-AR")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Te escucho, Guardián")
        }
        try { speechLauncher.launch(intent) }
        catch (_: Exception) { error = "No hay un servicio de reconocimiento de voz disponible en este teléfono." }
    }

    fun send() {
        val text = input.trim()
        if (text.isEmpty() || busy) return
        input = ""
        messages.add(ChatMessage("user", text))
        busy = true
        error = null
        scope.launch {
            try {
                val answer = AiClient.reply(apiKey, model, messages.toList())
                messages.add(ChatMessage("assistant", answer))
            } catch (e: Exception) {
                error = e.message ?: "No pude contactar con mi núcleo."
                messages.add(ChatMessage("assistant", "Estoy teniendo dificultades de comunicación. Revisá la conexión y la configuración de API, Guardián."))
            } finally { busy = false }
        }
    }

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Ice, secondary = Color(0xFF70D5B0),
            background = Night, surface = Panel, onSurface = Color(0xFFE8F6FF)
        )
    ) {
        Scaffold(
            containerColor = Night,
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text("◇  ESPECTRO", color = Ice, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                            Text("COMPAÑERO DE VIAJE · 0.1.0", color = Muted, fontSize = 10.sp)
                        }
                    },
                    actions = {
                        IconButton(onClick = { showSettings = true }) {
                            Icon(Icons.Default.Settings, "Ajustes", tint = Ice)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Panel)
                )
            },
            bottomBar = {
                Column(Modifier.background(Panel).navigationBarsPadding().imePadding().padding(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = input,
                            onValueChange = { input = it },
                            modifier = Modifier.weight(1f),
                            placeholder = { Text("Escribí tu mensaje...", color = Muted) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                            keyboardActions = KeyboardActions(onSend = { send() }),
                            shape = RoundedCornerShape(14.dp)
                        )
                        IconButton(onClick = { startListening() }) {
                            Icon(Icons.Default.Mic, "Hablar", tint = Ice)
                        }
                        IconButton(onClick = { send() }, enabled = !busy) {
                            Icon(Icons.Default.Send, "Enviar", tint = Ice)
                        }
                    }
                    Text("Micrófono y voz usan servicios del dispositivo. La IA requiere Internet y una clave API.",
                        color = Muted, fontSize = 10.sp)
                }
            }
        ) { padding ->
            Column(
                Modifier.fillMaxSize().padding(padding)
                    .background(Brush.verticalGradient(listOf(Night, Color(0xFF132B3D))))
                    .padding(14.dp)
            ) {
                GhostOrb()
                Spacer(Modifier.height(8.dp))
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(messages) { msg ->
                        val user = msg.role == "user"
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = if (user) Arrangement.End else Arrangement.Start) {
                            Surface(
                                color = if (user) Color(0xFF1D5271) else Panel,
                                shape = RoundedCornerShape(16.dp),
                                tonalElevation = 2.dp,
                                modifier = Modifier.widthIn(max = 310.dp)
                            ) {
                                Column(Modifier.padding(12.dp)) {
                                    Text(if (user) "GUARDIÁN" else "ESPECTRO",
                                        color = if (user) Color.White else Ice,
                                        fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    Spacer(Modifier.height(4.dp))
                                    Text(msg.content, color = Color(0xFFE8F6FF))
                                    if (!user) {
                                        TextButton(onClick = { onSpeak(msg.content) }, contentPadding = PaddingValues(0.dp)) {
                                            Icon(Icons.Default.VolumeUp, null, tint = Ice, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Escuchar", color = Ice, fontSize = 12.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    if (busy) item {
                        Text("ESPECTRO está analizando la transmisión…", color = Muted, fontSize = 12.sp)
                    }
                }
                error?.let {
                    Text(it, color = Color(0xFFFFB0A8), fontSize = 12.sp)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Button(onClick = {
                        if (Settings.canDrawOverlays(context)) {
                            ContextCompat.startForegroundService(context, Intent(context, GhostOverlayService::class.java))
                        } else {
                            val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${context.packageName}"))
                            context.startActivity(intent)
                        }
                    }) { Text("Activar burbuja") }
                    Text("Flota sobre otras apps", color = Muted, fontSize = 11.sp)
                }
            }
        }

        if (showSettings) {
            AlertDialog(
                onDismissRequest = { showSettings = false },
                title = { Text("Configuración del núcleo") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Clave de API de OpenAI", fontWeight = FontWeight.Bold)
                        OutlinedTextField(
                            value = apiKey, onValueChange = { apiKey = it },
                            modifier = Modifier.fillMaxWidth(),
                            visualTransformation = PasswordVisualTransformation(),
                            placeholder = { Text("sk-…") },
                            singleLine = true
                        )
                        Text("Modelo", fontWeight = FontWeight.Bold)
                        OutlinedTextField(
                            value = model, onValueChange = { model = it },
                            modifier = Modifier.fillMaxWidth(), singleLine = true
                        )
                        Text("La clave se guarda en las preferencias privadas de esta app. Para una versión pública conviene usar un servidor propio como intermediario; no incluyas claves en un APK distribuido.",
                            color = Muted, fontSize = 11.sp)
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        Prefs.setApiKey(context, apiKey)
                        Prefs.setModel(context, model)
                        showSettings = false
                    }) { Text("Guardar") }
                },
                dismissButton = {
                    TextButton(onClick = { showSettings = false }) { Text("Cancelar") }
                }
            )
        }
    }
}

@Composable
fun GhostOrb() {
    Box(
        Modifier.fillMaxWidth().height(118.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            Modifier.size(104.dp)
                .background(Color(0x332EAEEC), RoundedCornerShape(50))
                .padding(10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text("✧", color = Color(0xFFB9F0FF), fontSize = 76.sp)
        }
    }
}
