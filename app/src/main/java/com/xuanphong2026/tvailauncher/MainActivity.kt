package com.xuanphong2026.tvailauncher

import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import com.xuanphong2026.tvailauncher.ui.LauncherScreen
import com.xuanphong2026.tvailauncher.vm.LauncherViewModel
import java.util.Locale

class MainActivity : ComponentActivity() {
    private val vm: LauncherViewModel by viewModels()
    private var tts: TextToSpeech? = null

    private val voice = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        it.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()?.let(vm::ask)
    }

    private fun listen() {
        tts?.stop()
        runCatching {
            voice.launch(Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
                .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                .putExtra(RecognizerIntent.EXTRA_LANGUAGE, "vi-VN"))
        }.onFailure { Toast.makeText(this, "TV chưa hỗ trợ nhập giọng nói", Toast.LENGTH_LONG).show() }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this) { if (it == TextToSpeech.SUCCESS) tts?.language = Locale("vi", "VN") }
        vm.speak = { tts?.speak(it, TextToSpeech.QUEUE_FLUSH, null, "reply") }
        setContent { LauncherScreen(vm, ::listen) }
    }

    override fun onResume() { super.onResume(); vm.loadApps() }
    override fun onDestroy() { vm.speak = {}; tts?.shutdown(); super.onDestroy() }
}
