package com.xuanphong2026.tvailauncher.ui

import com.xuanphong2026.tvailauncher.util.AppLog
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.*
import com.xuanphong2026.tvailauncher.system.DeviceInfo
import com.xuanphong2026.tvailauncher.vm.LauncherViewModel

@Composable
private fun Field(value: String, hidden: Boolean, onChange: (String) -> Unit) = BasicTextField(
    value, onChange, singleLine = true,
    textStyle = TextStyle(color = Color.White, fontSize = 18.sp), cursorBrush = SolidColor(Color.White),
    visualTransformation = if (hidden) PasswordVisualTransformation() else VisualTransformation.None,
    modifier = Modifier.width(420.dp).background(Color(0xCC222222)).padding(12.dp))

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun LauncherScreen(vm: LauncherViewModel, onMic: () -> Unit) {
    var prompt by remember { mutableStateOf("") }
    var key by remember { mutableStateOf("") }
    var log by remember { mutableStateOf("") }
    var setup by remember { mutableStateOf(false) }
    val favorites by vm.prefs.favoritesFlow.collectAsStateWithLifecycle(emptySet<String>())

    DayNightBackground {
        Column(Modifier.fillMaxSize().padding(48.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Header()
            Spacer(Modifier.weight(1f))
            Text3D(vm.reply, 22.sp)
            vm.pendingCommand?.let { Button(onClick = vm::confirmCommand) { Text("Xác nhận chạy: $it") } }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Field(prompt, false) { prompt = it }
                Button(onClick = { vm.ask(prompt) }, enabled = !vm.busy) { Text("Gửi") }
                Button(onClick = onMic) { Text("🎤 Nói") }
                Button(onClick = { vm.clearRam() }) { Text("Dọn RAM") }
                Button(onClick = { setup = !setup }) { Text("Thiết lập") }
            }
            if (setup) Button(onClick = { log = if (log.isEmpty()) AppLog.tail() else "" }) { Text("Xem log") }
            if (setup && log.isNotEmpty()) Text(log, color = Color.White, fontSize = 12.sp, maxLines = 12)
            if (setup) Text3D(DeviceInfo.summary(vm.system.shell.hasPermission()), 16.sp)
            if (setup) Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Field(key, true) { key = it }
                Button(onClick = { if (key.isNotBlank()) { vm.saveKey(key); key = "" } }) { Text("Lưu API Key") }
                Button(onClick = { vm.system.control("OPEN_SETTINGS") }) { Text("Cài đặt") }
                Button(onClick = { vm.system.shell.requestPermission() }) { Text("Shizuku") }
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp), contentPadding = PaddingValues(8.dp)) {
                items(vm.apps.sortedByDescending { it.packageName in favorites }, key = { it.packageName }) { app ->
                    Card(onClick = { vm.system.openApp(app.packageName) }, modifier = Modifier.width(140.dp)) {
                        Column(Modifier.padding(12.dp)) {
                            app.icon?.let { Image(it.toBitmap().asImageBitmap(), app.label, Modifier.size(64.dp)) }
                            Text(app.label, maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}
