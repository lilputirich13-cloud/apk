package com.filethrow.app

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private val Night = Color(0xFF080B14)
private val Cyan = Color(0xFF64E8FF)
private val Violet = Color(0xFF9A7BFF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(8,11,20)
        window.navigationBarColor = android.graphics.Color.rgb(8,11,20)
        setContent { FileThrowApp() }
    }
}

@Composable
fun FileThrowApp() {
    val context = LocalContext.current
    var selectedUri by remember { mutableStateOf<Uri?>(null) }
    var selectedName by remember { mutableStateOf("هنوز فایلی انتخاب نشده") }
    var peerName by remember { mutableStateOf("در حال جست‌وجوی دستگاه‌ها…") }
    var status by remember { mutableStateOf("دو گوشی را به یک Wi-Fi وصل کن") }
    var isReady by remember { mutableStateOf(false) }
    var dragging by remember { mutableStateOf(false) }
    var dragOffset by remember { mutableStateOf(Offset.Zero) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        selectedUri = uri
        selectedName = if (uri != null) "فایل انتخاب شد؛ آماده پرتاب" else "انتخاب لغو شد"
    }
    val scope = rememberCoroutineScope()
    val flight = remember { Animatable(0f) }

    Box(
        Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF111A31), Night, Color(0xFF101020))))
    ) {
        Column(
            Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("FILE THROW", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                Text("BETA 0.1", color = Cyan, fontSize = 11.sp)
            }
            Spacer(Modifier.height(38.dp))
            Text("اتصال بین دو جهان", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text("فایل را بگیر. پرتاب کن. دریافت کن.", color = Color(0xFF9DAAC4), fontSize = 13.sp)
            Spacer(Modifier.height(30.dp))
            Surface(
                color = Color(0xFF151E34),
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(9.dp).background(Cyan, CircleShape))
                        Spacer(Modifier.width(9.dp))
                        Text(peerName, color = Color.White, fontSize = 14.sp)
                    }
                    Spacer(Modifier.height(9.dp))
                    Text(status, color = Color(0xFF9DAAC4), fontSize = 12.sp)
                    Spacer(Modifier.height(14.dp))
                    OutlinedButton(onClick = {
                        peerName = "کشف دستگاه‌ها در نسخه بعدی فعال می‌شود"
                        status = "فعلاً رابط و تعامل پرتاب آماده است؛ انتقال شبکه هنوز وصل نشده"
                    }) { Text("جست‌وجوی دوباره", color = Cyan) }
                }
            }
            Spacer(Modifier.weight(1f))
            Box(
                Modifier.size(230.dp).offset { IntOffset(dragOffset.x.roundToInt(), dragOffset.y.roundToInt()) }
                    .shadow(30.dp, RoundedCornerShape(24.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFF293C62), Color(0xFF242044))), RoundedCornerShape(24.dp))
                    .pointerInput(selectedUri) {
                        detectDragGestures(
                            onDragStart = { dragging = true },
                            onDrag = { change, amount -> change.consume(); dragOffset += amount },
                            onDragEnd = {
                                dragging = false
                                if (selectedUri != null && (kotlin.math.abs(dragOffset.x) > 65 || kotlin.math.abs(dragOffset.y) > 65)) {
                                    status = "پرتاب نمایشی انجام شد — انتقال فایل هنوز پیاده‌سازی نشده"
                                    scope.launch {
                                        flight.snapTo(0f)
                                        flight.animateTo(1f, tween(420))
                                        dragOffset = Offset.Zero
                                    }
                                } else dragOffset = Offset.Zero
                            }
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("✦", color = Cyan, fontSize = 46.sp)
                    Spacer(Modifier.height(12.dp))
                    Text(if (selectedUri == null) "FILE OBJECT" else "آماده پرتاب", color = Color.White, fontWeight = FontWeight.Bold)
                    Text(selectedName, color = Color(0xFFB7C4DC), fontSize = 11.sp)
                    Spacer(Modifier.height(8.dp))
                    Text("بکش و رها کن", color = Cyan, fontSize = 11.sp)
                }
            }
            Spacer(Modifier.weight(1f))
            Button(
                onClick = { picker.launch("*/*") },
                modifier = Modifier.fillMaxWidth().height(54.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF283B61)),
                shape = RoundedCornerShape(16.dp)
            ) { Text("انتخاب فایل", color = Color.White, fontWeight = FontWeight.Bold) }
            Spacer(Modifier.height(10.dp))
            Text("انتقال در پس‌زمینه • بدون نمایش نوار آپلود", color = Color(0xFF7F8CA7), fontSize = 11.sp)
        }
    }
}
