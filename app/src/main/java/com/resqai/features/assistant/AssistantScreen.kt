package com.resqai.features.assistant

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.resqai.domain.model.AssistantLanguage
import com.resqai.features.ResqAppViewModel
import com.resqai.ui.components.ResqCard
import com.resqai.ui.components.StatusPill
import com.resqai.ui.theme.ResqColors
import java.util.Locale

@Composable
fun AssistantScreen(viewModel: ResqAppViewModel) {
    val context = LocalContext.current
    val messages by viewModel.chatMessages.collectAsState()
    val language by viewModel.assistantLanguage.collectAsState()
    val isOnline by viewModel.isOnline.collectAsState()
    val backendHealth by viewModel.backendHealth.collectAsState()

    var input by remember { mutableStateOf("") }
    var ttsReady by remember { mutableStateOf(false) }

    val tts = remember {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context) { status ->
            ttsReady = status == TextToSpeech.SUCCESS
        }
        engine
    }

    DisposableEffect(tts) {
        onDispose {
            tts.stop()
            tts.shutdown()
        }
    }

    val speechLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { res ->
        if (res.resultCode == Activity.RESULT_OK) {
            val spoken = res.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
            if (!spoken.isNullOrBlank()) {
                viewModel.askAssistant(spoken)
            }
        }
    }

    val quickTopics = listOf(
        "Fire", "Flood", "Earthquake", "Medical", "Hostel Evacuation", "Cyclone", "Saved Shelters", "Emergency Contacts 112"
    )

    Column(modifier = Modifier.fillMaxSize()) {
        // Header Mode + India 112 Priority Banner
        Surface(color = ResqColors.NavySurface, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("RESQ ASSIST", style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = if (isOnline && backendHealth != null) {
                                if (backendHealth?.aiConfigured == true) "Online Backend AI Connected" else "Online Backend (Rule Safety Mode)"
                            } else {
                                "Offline Local Safety Knowledge Base"
                            },
                            fontSize = 11.sp,
                            color = ResqColors.CyanAccent
                        )
                    }
                    StatusPill("INDIA SOS: 112", ResqColors.EmergencyRed)
                }

                // Language Chips (English, Telugu, Hindi)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AssistantLanguage.entries.forEach { lang ->
                        FilterChip(
                            selected = language == lang,
                            onClick = { viewModel.setLanguage(lang) },
                            label = { Text(lang.displayName, fontSize = 12.sp) }
                        )
                    }
                }

                // Quick Category Prompts
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    quickTopics.forEach { topic ->
                        AssistChip(
                            onClick = { viewModel.askAssistant(topic) },
                            label = { Text(topic, fontSize = 11.sp) }
                        )
                    }
                }
            }
        }

        // Chat Transcript
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (msg.isUser) Arrangement.End else Arrangement.Start
                ) {
                    ResqCard(
                        modifier = Modifier.fillMaxWidth(0.9f),
                        containerColor = if (msg.isUser) ResqColors.ElectricBlue.copy(alpha = 0.22f) else ResqColors.NavySurface,
                        borderColor = if (msg.isUser) ResqColors.ElectricBlue else ResqColors.NavyBorder
                    ) {
                        if (!msg.isUser) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                StatusPill(msg.modeUsed, ResqColors.CyanAccent)
                                IconButton(
                                    onClick = {
                                        if (ttsReady) {
                                            val locale = when (msg.language) {
                                                AssistantLanguage.ENGLISH -> Locale("en", "IN")
                                                AssistantLanguage.TELUGU -> Locale("te", "IN")
                                                AssistantLanguage.HINDI -> Locale("hi", "IN")
                                            }
                                            tts.language = locale
                                            tts.speak(msg.text, TextToSpeech.QUEUE_FLUSH, null, msg.id)
                                        }
                                    },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(Icons.Default.VolumeUp, contentDescription = "Speak answer", tint = ResqColors.CyanAccent)
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                        }
                        Text(msg.text, style = MaterialTheme.typography.bodyLarge)
                        if (msg.referenceNote != null) {
                            Spacer(Modifier.height(6.dp))
                            Text(msg.referenceNote, fontSize = 11.sp, color = ResqColors.TextMuted)
                        }
                    }
                }
            }
        }

        // Bottom Input + Voice Button
        Surface(color = ResqColors.NavySurface, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(onClick = {
                    val localeTag = when (language) {
                        AssistantLanguage.ENGLISH -> "en-IN"
                        AssistantLanguage.TELUGU -> "te-IN"
                        AssistantLanguage.HINDI -> "hi-IN"
                    }
                    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE, localeTag)
                        putExtra(RecognizerIntent.EXTRA_PROMPT, "Ask RESQ ASSIST...")
                    }
                    runCatching { speechLauncher.launch(intent) }
                }) {
                    Icon(Icons.Default.Mic, contentDescription = "Voice input", tint = ResqColors.CyanAccent)
                }
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    placeholder = { Text("Ask safety question (EN/TE/HI)...") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )
                IconButton(
                    onClick = {
                        viewModel.askAssistant(input)
                        input = ""
                    }
                ) {
                    Icon(Icons.Default.Send, contentDescription = "Send", tint = ResqColors.ElectricBlue)
                }
            }
        }
    }
}
