package com.mtproducts.mtvistar.ui

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mtproducts.mtvistar.OrientationMode
import com.mtproducts.mtvistar.audio.EntitySoundEngine
import com.mtproducts.mtvistar.model.GlbValidator
import com.mtproducts.mtvistar.model.NativeAssimpConverter
import java.io.File
import java.io.FileOutputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.zip.ZipInputStream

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
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val soundEngine = remember(context) { EntitySoundEngine(context) }
    DisposableEffect(soundEngine) { onDispose { soundEngine.close() } }
    var selectedTab by remember { mutableStateOf("Home") }
    var status by remember { mutableStateOf("استورد GLB أو FBX أو OBJ أو حزمة ZIP لعرض مجسم ثلاثي الأبعاد.") }
    var selectedFood by remember { mutableStateOf("🍎") }
    val modelPrefs = remember(context) { context.getSharedPreferences("mt_vist_models", Context.MODE_PRIVATE) }
    var modelLocation by remember { mutableStateOf(modelPrefs.getString("last_model_uri", "models/mtvistar_raptor.glb").takeUnless { it == "__none__" }) }
    var showAr by remember { mutableStateOf(false) }
    var shakeToken by remember { mutableStateOf(0) }
    var isImporting by remember { mutableStateOf(false) }

    val modelPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            scope.launch {
                isImporting = true
                status = "جارٍ التحقق من ملف النموذج..."
                val result = withContext(Dispatchers.IO) { importModelToPrivateStorage(context, uri) }
                modelLocation = result.getOrNull()
                modelLocation?.let { modelPrefs.edit().putString("last_model_uri", it).apply() }
                status = result.fold(
                    onSuccess = { "تم استيراد نموذج. اسحب بإصبعك للتدوير واستخدم القرص للتكبير." },
                    onFailure = { "تعذر استيراد النموذج: ${it.message ?: "ملف غير صالح"}" }
                )
                isImporting = false
            }
        }
    }

    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = Navy) {
            BoxWithConstraints(Modifier.fillMaxSize()) {
            val viewportHeight = if (maxWidth > maxHeight) 240.dp else 360.dp
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(Color(0xFF102C5D), Navy, Color(0xFF050B19))))
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("MT-Vist AR", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Black)
                        Text("Explore • Interact • Learn", color = Cyan, fontSize = 12.sp)
                    }
                    Text("✦", color = Gold, fontSize = 28.sp)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("🐾 Animals", "🦖 Dinosaurs", "🧊 Objects").forEach { item ->
                        CategoryPill(item, Modifier.weight(1f))
                    }
                }

                Card(
                    modifier = Modifier.fillMaxWidth().height(viewportHeight),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF091A35))
                ) {
                    Box(Modifier.fillMaxSize()) {
                        if (showAr) {
                            ARViewport(modelLocation = modelLocation, shakeToken = shakeToken, modifier = Modifier.fillMaxSize())
                        } else {
                            SceneViewport(modelLocation = modelLocation, shakeToken = shakeToken, modifier = Modifier.fillMaxSize())
                        }
                        if (modelLocation == null && !showAr) {
                            Column(
                                modifier = Modifier.align(Alignment.Center).padding(18.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text("◇", color = Cyan, fontSize = 48.sp)
                                Text("3D / AR VIEWPORT", color = Color.White, fontWeight = FontWeight.Bold)
                                Text("استورد GLB أو FBX أو OBJ أو ZIP يضم ملفات MTL والخامات", color = Color(0xFFB7C9E8), fontSize = 12.sp)
                                Button(onClick = { modelPicker.launch(arrayOf("*/*")) }, enabled = !isImporting) {
                                    Text(if (isImporting) "جارٍ الاستيراد..." else "استيراد نموذج GLB")
                                }
                            }
                        }
                        Row(
                            modifier = Modifier.align(Alignment.TopEnd).padding(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            FilterChip(selected = !showAr, onClick = { showAr = false }, label = { Text("3D") })
                            FilterChip(selected = showAr, onClick = { showAr = true }, label = { Text("AR") })
                        }
                    }
                }

                Text(status, color = Color(0xFFD9E7FF), fontSize = 12.sp)

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { modelPicker.launch(arrayOf("model/gltf-binary", "application/octet-stream")) },
                        modifier = Modifier.weight(1f),
                        enabled = !isImporting
                    ) { Text("استيراد GLB") }
                    OutlinedButton(
                        onClick = {
                            modelLocation = null
                            modelPrefs.edit().putString("last_model_uri", "__none__").apply()
                            showAr = false
                            status = "تم إلغاء النموذج من المشهد."
                        },
                        modifier = Modifier.weight(1f),
                        enabled = modelLocation != null
                    ) { Text("إزالة النموذج") }
                }

                Text("Screen orientation", color = Color.White, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(OrientationMode.AUTO to "Auto", OrientationMode.LANDSCAPE to "Land", OrientationMode.PORTRAIT to "Port").forEach { (mode, label) ->
                        FilterChip(selected = orientation == mode, onClick = { onOrientationSelected(mode) }, label = { Text(label) })
                    }
                }

                Text("مؤثرات صوتية محلية؛ حركة الفم والهيكل العظمي لم تُفعّل بعد", color = Color(0xFFB7C9E8), fontSize = 11.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("🍓", "🍎", "🐟", "🥕", "🌾", "💧", "🥤").forEach { emoji ->
                        FilterChip(selected = selectedFood == emoji, onClick = { selectedFood = emoji }, label = { Text(emoji) })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Feed", "Drink", "Shake", "Tickle", "Listen").forEach { action ->
                        OutlinedButton(
                            onClick = {
                                val entity = when (selectedFood) {
                                    "🍓" -> "strawberry"
                                    "🍎" -> "apple"
                                    "🐟" -> "fish"
                                    "🥕" -> "carrot"
                                    "🌾" -> "grain"
                                    "💧" -> "water"
                                    else -> "cup"
                                }
                                val played = soundEngine.playEntitySound(entity, action.lowercase())
                                if (action == "Shake") shakeToken += 1
                                status = when {
                                    action == "Shake" && played -> "تم تطبيق اندفاع نيوتن على المجسم وتشغيل الصوت."
                                    action == "Shake" -> "تم تطبيق اندفاع نيوتن؛ المؤثر الصوتي غير جاهز بعد."
                                    played -> "تم تشغيل مؤثر $action محلياً؛ حركة الفم والهيكل العظمي لم تُفعّل بعد."
                                    else -> "المؤثر الصوتي $action غير جاهز بعد؛ أعد المحاولة بعد لحظة."
                                }
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(action, fontSize = 10.sp)
                        }
                    }
                }
            }
            }
        }
    }
}

@Composable
private fun CategoryPill(label: String, modifier: Modifier = Modifier) {
    Surface(modifier = modifier, shape = RoundedCornerShape(14.dp), color = Panel) {
        Box(Modifier.padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
            Text(label, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

/** Imports self-contained binary glTF only. External-resource .gltf is rejected explicitly. */
private fun importModelToPrivateStorage(context: Context, uri: Uri): Result<String> = runCatching {
    val metadata = context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)
    val (displayName, declaredSize) = metadata?.use { cursor ->
        if (cursor.moveToFirst()) {
            val name = cursor.getString(0).orEmpty()
            val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
            name to if (sizeIndex >= 0 && !cursor.isNull(sizeIndex)) cursor.getLong(sizeIndex) else -1L
        } else "" to -1L
    } ?: ("" to -1L)
    val extension = displayName.substringAfterLast('.', "").lowercase()
    require(extension == "glb" || extension == "zip" || extension in NativeAssimpConverter.supportedFormats) {
        "الصيغ المدعومة: GLB وFBX وOBJ وDAE وSTL وPLY و3DS، أو ZIP يحوي النموذج ومواده."
    }
    require(declaredSize <= 100L * 1024L * 1024L || declaredSize < 0L) { "حجم النموذج يتجاوز الحد المحلي 100 MB." }
    val targetDir = File(context.filesDir, "models").apply { mkdirs() }
    val stamp = System.currentTimeMillis()
    val target = File(targetDir, "model_$stamp.glb")
    val sourceFile = File(targetDir, "source_$stamp.$extension")
    val staging = File(targetDir, "package_$stamp").apply { mkdirs() }
    try {
        val input = requireNotNull(context.contentResolver.openInputStream(uri)) { "تعذر فتح الملف المحدد." }
        if (extension == "zip") {
            var expanded = 0L
            var modelFiles = 0
            ZipInputStream(input).use { zip ->
                while (true) {
                    val entry = zip.nextEntry ?: break
                    if (!entry.isDirectory) {
                        val destination = File(staging, entry.name)
                        val rootPath = staging.canonicalPath + File.separator
                        require(destination.canonicalPath.startsWith(rootPath)) { "أرشيف ZIP يحتوي مساراً غير آمن." }
                        destination.parentFile?.mkdirs()
                        FileOutputStream(destination).use { output ->
                            val buffer = ByteArray(32 * 1024)
                            while (true) {
                                val count = zip.read(buffer)
                                if (count < 0) break
                                expanded += count
                                require(expanded <= 100L * 1024L * 1024L) { "محتوى ZIP يتجاوز 100 MB بعد فك الضغط." }
                                output.write(buffer, 0, count)
                            }
                        }
                        if (destination.extension.lowercase() in NativeAssimpConverter.supportedFormats) modelFiles++
                    }
                    zip.closeEntry()
                }
            }
            require(modelFiles == 1) { "يجب أن يحتوي ZIP على ملف نموذج رئيسي واحد فقط مع ملفات MTL والخامات التابعة." }
        } else {
            input.use { source ->
                FileOutputStream(sourceFile).use { destination ->
                    val buffer = ByteArray(64 * 1024)
                    var total = 0L
                    while (true) {
                        val count = source.read(buffer)
                        if (count < 0) break
                        total += count
                        require(total <= 100L * 1024L * 1024L) { "حجم النموذج يتجاوز الحد المحلي 100 MB." }
                        destination.write(buffer, 0, count)
                    }
                }
            }
        }

        if (extension == "glb") {
            sourceFile.copyTo(target, overwrite = true)
        } else {
            val inputModel = if (extension == "zip") {
                staging.walkTopDown().filter { it.isFile && it.extension.lowercase() in NativeAssimpConverter.supportedFormats }.single()
            } else sourceFile
            NativeAssimpConverter.convert(inputModel.absolutePath, target.absolutePath)
        }
        GlbValidator.validate(target)
    } catch (error: Throwable) {
        target.delete()
        throw error
    } finally {
        sourceFile.delete()
        staging.deleteRecursively()
    }
    Uri.fromFile(target).toString()
}
