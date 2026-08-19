package com.example

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private lateinit var queueManager: QueueManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        queueManager = QueueManager(this)

        setContent {
            MyApplicationTheme {
                MainScreen(queueManager)
            }
        }
    }
}

@Composable
fun MainScreen(queueManager: QueueManager) {
    val context = LocalContext.current
    var inputText by remember { mutableStateOf("") }
    var queue by remember { mutableStateOf(queueManager.getQueue()) }
    var overlayGranted by remember { mutableStateOf(Settings.canDrawOverlays(context)) }
    val clipboardManager = LocalClipboardManager.current
    val currentIndex = remember(queue) { queueManager.getCurrentIndex() }

    Scaffold(
        containerColor = BackgroundGray,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(top = 16.dp, bottom = 12.dp, start = 16.dp, end = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(PrimaryBlue),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.List, contentDescription = null, tint = Color.White)
                    }
                    Text("InstaQueue", fontSize = 20.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                }
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(PrimaryLight)
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text("${queue.size} REELS", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = OnPrimaryLight)
                }
            }
        },
        bottomBar = {
            Surface(
                color = SurfaceWhite,
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                shadowElevation = 16.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(modifier = Modifier.navigationBarsPadding().padding(16.dp)) {
                    if (!overlayGranted) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Overlay Permission Required", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
                            Button(
                                onClick = {
                                    val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${context.packageName}"))
                                    context.startActivity(intent)
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                            ) {
                                Text("Grant Permission", fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = { overlayGranted = Settings.canDrawOverlays(context) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Text("Refresh Status")
                            }
                        }
                    } else {
                        Button(
                            onClick = {
                                val intent = Intent(context, FloatingWidgetService::class.java)
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                    context.startForegroundService(intent)
                                } else {
                                    context.startService(intent)
                                }
                                (context as? android.app.Activity)?.moveTaskToBack(true)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .shadow(8.dp, RoundedCornerShape(16.dp), spotColor = PrimaryBlue.copy(alpha = 0.5f)),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color.White.copy(alpha = 0.2f))
                                        .padding(4.dp)
                                ) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                                }
                                Text("START FLOATING CONTROLLER", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Surface(
                color = SurfaceWhite,
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "RAW WHATSAPP LOG",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextSecondary,
                            letterSpacing = 1.sp
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                "PASTE",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = PrimaryBlue,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable { clipboardManager.getText()?.text?.let { inputText = it } }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                            Text(
                                "CLEAR",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextSecondary,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable { inputText = "" }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(SurfaceGray)
                            .border(1.dp, BorderLight, RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    ) {
                        if (inputText.isEmpty()) {
                            Text("Paste links here...", color = TextSecondary.copy(alpha = 0.5f), fontStyle = FontStyle.Italic)
                        }
                        BasicTextField(
                            value = inputText,
                            onValueChange = { inputText = it },
                            modifier = Modifier.fillMaxSize(),
                            textStyle = TextStyle(
                                color = TextSecondary,
                                fontSize = 13.sp,
                                fontFamily = FontFamily.Monospace,
                                fontStyle = FontStyle.Italic,
                                lineHeight = 20.sp
                            )
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = {
                            val parsed = RegexParser.parseInstagramLinks(inputText)
                            if (parsed.isNotEmpty()) {
                                queueManager.saveQueue(parsed)
                                queueManager.saveCurrentIndex(0)
                                queue = parsed
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                    ) {
                        Text("Extract & Load Queue", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }

            Text(
                "QUEUE PREVIEW",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = TextSecondary,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(start = 4.dp)
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 96.dp)
            ) {
                itemsIndexed(queue) { index, item ->
                    val isCurrent = !item.isWatched && (index == 0 || queue.take(index).all { it.isWatched })
                    
                    val borderColor = when {
                        item.isWatched -> PrimaryBlue
                        isCurrent -> Color(0xFFCBD5E1) // slate-300
                        else -> Color(0xFFF1F5F9) // slate-100
                    }
                    val opacity = when {
                        item.isWatched -> 1f
                        isCurrent -> 0.8f
                        else -> 0.5f
                    }

                    Surface(
                        color = SurfaceWhite,
                        shape = RoundedCornerShape(16.dp),
                        shadowElevation = 1.dp,
                        modifier = Modifier.fillMaxWidth().alpha(opacity)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min)
                        ) {
                            Box(modifier = Modifier.width(4.dp).fillMaxHeight().background(borderColor))
                            Row(
                                modifier = Modifier
                                    .padding(12.dp)
                                    .fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(SurfaceGray),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("#${index + 1}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextSecondary)
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        item.id,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    val domainText = if (item.id.length > 10) "instagram.com/reel/..." else "instagram.com/p/..."
                                    Text(
                                        domainText,
                                        fontSize = 11.sp,
                                        color = TextSecondary
                                    )
                                }
                                if (item.isWatched) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(WatchedBg)
                                            .padding(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text("WATCHED", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = WatchedText)
                                    }
                                } else if (isCurrent) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(PrimaryLight)
                                            .padding(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text("NEXT", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue, letterSpacing = 0.5.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
