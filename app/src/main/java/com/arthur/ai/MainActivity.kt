
package com.arthur.ai

import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.RecognitionListener
import android.content.Intent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.util.Locale

class MainActivity : ComponentActivity() {

    private var tts: TextToSpeech? = null
    private var recognizer: SpeechRecognizer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        tts = TextToSpeech(this) {
            if (it == TextToSpeech.SUCCESS) {
                tts?.language = Locale("fa", "IR")
            }
        }

        setContent {
            var message by remember { mutableStateOf("سلام، من آرتور هستم") }
            var listening by remember { mutableStateOf(false) }

            fun speak(text: String) {
                message = text
                tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "arthur")
            }

            fun startListening() {
                if (!SpeechRecognizer.isRecognitionAvailable(this)) {
                    speak("تشخیص گفتار در این گوشی در دسترس نیست")
                    return
                }

                recognizer?.destroy()
                recognizer = SpeechRecognizer.createSpeechRecognizer(this)

                recognizer?.setRecognitionListener(object : RecognitionListener {
                    override fun onReadyForSpeech(params: Bundle?) {
                        listening = true
                        message = "گوش می‌دهم..."
                    }

                    override fun onResults(results: Bundle?) {
                        listening = false
                        val words = results?.getStringArrayList(
                            SpeechRecognizer.RESULTS_RECOGNITION
                        )?.firstOrNull().orEmpty()

                        message = words
                        val answer = when {
                            words.contains("سلام") ->
                                "سلام، خوش آمدی"

                            words.contains("اسمت") ->
                                "من آرتور هستم"

                            words.contains("ساعت") ->
                                "برای گفتن ساعت، نسخه بعدی را آماده می‌کنیم"

                            else ->
                                "در حال حاضر این فرمان را نمی‌شناسم"
                        }

                        speak(answer)
                    }

                    override fun onError(error: Int) {
                        listening = false
                        message = "خطا در تشخیص صدا. دوباره امتحان کن."
                    }

                    override fun onBeginningOfSpeech() {}
                    override fun onRmsChanged(rmsdB: Float) {}
                    override fun onBufferReceived(buffer: ByteArray?) {}
                    override fun onEndOfSpeech() {}
                    override fun onPartialResults(partialResults: Bundle?) {}
                    override fun onEvent(eventType: Int, params: Bundle?) {}
                })

                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(
                        RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                        RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                    )
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, "fa-IR")
                }

                recognizer?.startListening(intent)
            }

            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text("ARTHUR AI", style = MaterialTheme.typography.headlineLarge)
                        Spacer(modifier = Modifier.height(30.dp))
                        Text(message)
                        Spacer(modifier = Modifier.height(30.dp))

                        Button(onClick = { startListening() }) {
                            Text(if (listening) "در حال گوش دادن" else "شروع صحبت")
                        }
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        recognizer?.destroy()
        tts?.shutdown()
        super.onDestroy()
    }
}
