package com.mtproducts.mtvistar.ui

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mtproducts.mtvistar.OrientationMode

private val Navy = Color(0xFF07152F)
private val Panel = Color(0xFF10264B)
private val Cyan = Color(0xFF22D3EE)
private val Violet = Color(0xFF8B5CF6)
private val Gold = Color(0xFFF5B942)

@Composable
fun MTVistApp(
    orientation: OrientationMode,
    onOrientationSelected: (OrientationMode) -> Unit
) {
    var selectedTab by remember { mutableStateOf("Home") }
    var status by remember { mutableStateOf("اختر نموذج GLB لبدء العرض ثلاثي الأبعاد.") }
    var selectedFood by remember { mutableStateOf("🍎") }
    var modelLocation by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current
    val modelPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching { context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            modelLocation = uri.toString()
            status = "تم اختيار ملف النموذج. جارٍ تحميله بواسطة Filament."
        }
    }

    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Navy
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(Color(0xFF102C5D), Navy, Color(0xFF050B19))))
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("MT-Vist AR", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Black)
                        Text("Explore • Interact • Learn", color = Cyan, fontSize = 12.sp)
                    }
                    Text("✦", color = Gold, fontSize = 28.sp)
                }
                Spacer(Modifier.height(18.dp))

                Text("استكشف عالماً ثلاثي الأبعاد", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        "🐾" to "Animals",
                        "🦖" to "Dinosaurs 4D",
                        "🧊" to "3D Objects"
                    ).forEach { (emoji, label) ->
                        CategoryCard(emoji, label, Modifier.weight(1f)) { status = "الفئة: $label — استورد نموذجاً لعرضه." }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        "🚗" to "Vehicles",
                        "🚀" to "Space",
                        "🏠" to "Objects"
                    ).forEach { (emoji, label) ->
                        CategoryCard(emoji, label, Modifier.weight(1f)) { status = "الفئة: $label — استورد نموذجاً لعرضه." }
                    }
                }

                Spacer(Modifier.height(16.dp))
                Card(
                    modifier = Modifier.fillMaxWidth().height(260.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF091A35)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Cyan.copy(alpha = 0.7f))
                ) {
                    Box(Modifier.fillMaxSize()) {
                        SceneViewport(modelLocation = modelLocation, modifier = Modifier.fillMaxSize())
                        if (modelLocation == null) {
                            Column(
                                modifier = Modifier.align(Alignment.Center),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(Icons.Default.ViewInAr, contentDescription = null, tint = Cyan, modifier = Modifier.size(48.dp))
                                Spacer(Modifier.height(6.dp))
                                Text("3D / AR VIEWPORT", color = Color.White, fontWeight = FontWeight.Bold)
                                Text("استورد نموذج GLB / glTF لعرضه فعلياً", color = Color(0xFFB7C9E8), fontSize = 12.sp)
                                Spacer(Modifier.height(8.dp))
                                OutlinedButton(onClick = { modelPicker.launch(arrayOf("*/*")) }) {
                                    Text("استيراد نموذج ثلاثي الأبعاد")
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text(status, color = Color(0xFFD9E7FF), fontSize = 12.sp)

                Spacer(Modifier.height(16.dp))
                Text("تفاعل مباشر", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    listOf("🍓", "🍎", "🐟", "🥕", "🌾", "💧", "🥤").forEach { emoji ->
                        Surface(
                            modifier = Modifier.weight(1f).clickable { selectedFood = emoji },
                            shape = RoundedCornerShape(12.dp),
                            color = if (selectedFood == emoji) Cyan.copy(alpha = 0.24f) else Panel,
                            border = androidx.compose.foundation.BorderStroke(1.dp, if (selectedFood == emoji) Cyan else Color(0xFF31527E))
                        ) {
                            Box(Modifier.padding(vertical = 9.dp), contentAlignment = Alignment.Center) {
                                Text(emoji, fontSize = 20.sp)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Feed" to "🍎", "Drink" to "💧", "Shake" to "↔", "Tickle" to "✋", "Listen" to "♫").forEach { (action, icon) ->
                        Button(
                            onClick = { status = "$action: يلزم نموذج يدعم نقطة رأس/فم حقيقية قبل تشغيل الحركة." },
                            modifier = Modifier.weight(1f),
                            contentPadding = ButtonDefaults.ContentPadding,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF173B70))
                        ) {
                            Text(icon, fontSize = 15.sp)
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))
                Text("اتجاه الشاشة", color = Color.White, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(OrientationMode.AUTO to "Auto", OrientationMode.LANDSCAPE to "Land", OrientationMode.PORTRAIT to "Port").forEach { (mode, label) ->
                        FilterChip(
                            selected = orientation == mode,
                            onClick = { onOrientationSelected(mode) },
                            label = { Text(label) }
                        )
                    }
                }

                Spacer(Modifier.height(18.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().background(Color(0xFF0B1D3A), RoundedCornerShape(18.dp)).padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf("Home", "Gallery", "Camera", "3D", "VR", "4D", "Settings").forEach { tab ->
                        Column(
                            modifier = Modifier.clickable { selectedTab = tab; status = "$tab — واجهة الوظيفة قيد البناء." },
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                when (tab) {
                                    "Home" -> "⌂"
                                    "Gallery" -> "▧"
                                    "Camera" -> "◎"
                                    "3D" -> "◇"
                                    "VR" -> "◉"
                                    "4D" -> "4D"
                                    else -> "⚙"
                                },
                                color = if (selectedTab == tab) Gold else Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(tab, color = if (selectedTab == tab) Gold else Color(0xFFB7C9E8), fontSize = 9.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryCard(
    emoji: String,
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.height(86.dp).clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Panel),
        border = androidx.compose.foundation.BorderStroke(1.dp, Violet.copy(alpha = 0.7f))
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(emoji, fontSize = 25.sp)
            Text(label, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}
