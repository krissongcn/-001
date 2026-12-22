package com.kris.cameraframe

import android.content.ContentValues
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.os.Bundle
import android.provider.MediaStore
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.graphics.Color as ComposeColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class BrandOption(val name: String, val logoRes: Int? = null, val logoDarkRes: Int? = null)

private val brands = listOf(
    BrandOption("Nikon", R.drawable.logo_nikon),
    BrandOption("Canon", R.drawable.logo_canon),
    BrandOption("SONY", R.drawable.logo_sony, R.drawable.logo_sony_dark),
    BrandOption("FUJIFILM", R.drawable.logo_fujifilm, R.drawable.logo_fujifilm_dark),
    BrandOption("Leica", R.drawable.logo_leica),
    BrandOption("Panasonic", R.drawable.logo_panasonic, R.drawable.logo_panasonic_dark),
    BrandOption("LUMIX", R.drawable.logo_lumix, R.drawable.logo_lumix_dark),
    BrandOption("Olympus", R.drawable.logo_olympus, R.drawable.logo_olympus_dark),
    BrandOption("OM SYSTEM"),
    BrandOption("Hasselblad", R.drawable.logo_hasselblad, R.drawable.logo_hasselblad_dark),
    BrandOption("RICOH", R.drawable.logo_ricoh),
    BrandOption("PENTAX", R.drawable.logo_pentax),
    BrandOption("DJI", R.drawable.logo_dji, R.drawable.logo_dji_dark),
    BrandOption("XMAGE", R.drawable.logo_xmage, R.drawable.logo_xmage_dark),
    BrandOption("Apple", R.drawable.logo_apple),
    BrandOption("自定义文字"),
    BrandOption("不显示")
)
private val frameColors = listOf("白色" to Color.WHITE, "黑色" to Color.BLACK, "暖灰" to Color.rgb(235, 231, 222), "香槟金" to Color.rgb(194, 164, 111))

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        App.instance = applicationContext
        setContent { MaterialTheme(colorScheme = lightColorScheme(primary = ComposeColor(0xFF242424))) { EditorScreen() } }
    }
}

@Composable
private fun EditorScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var source by remember { mutableStateOf<Bitmap?>(null) }
    var output by remember { mutableStateOf<Bitmap?>(null) }
    var brand by remember { mutableStateOf("Nikon") }
    var customBrand by remember { mutableStateOf("MY CAMERA") }
    var model by remember { mutableStateOf("Z8") }
    var lens by remember { mutableStateOf("NIKKOR Z 24-70mm f/2.8 S") }
    var settings by remember { mutableStateOf("1/250s   f/2.8   ISO 100") }
    var note by remember { mutableStateOf("SHOT ON") }
    var frameColor by remember { mutableIntStateOf(Color.WHITE) }
    var frameWidth by remember { mutableFloatStateOf(0.12f) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) scope.launch {
            source = withContext(Dispatchers.IO) { context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) } }
            output = null
            message = if (source != null) "照片已载入" else "无法读取这张照片"
        }
    }

    Column(Modifier.fillMaxSize().background(ComposeColor(0xFFF4F4F2)).verticalScroll(rememberScrollState()).padding(16.dp)) {
        Text("CAMERA FRAME", fontSize = 12.sp, letterSpacing = 3.sp, color = ComposeColor.DarkGray)
        Text("张强", fontSize = 27.sp, fontWeight = FontWeight.Bold)
        Text("为照片添加相机品牌边框 · 本地处理 · 高清导出", color = ComposeColor.Gray, fontSize = 13.sp)
        Spacer(Modifier.height(16.dp))
        Button(onClick = { photoPicker.launch(androidx.activity.result.PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) { Text(if (source == null) "选择照片" else "更换照片") }
        Spacer(Modifier.height(12.dp))
        val preview = output ?: source
        if (preview != null) {
            Image(preview.asImageBitmap(), null, Modifier.fillMaxWidth().heightIn(max = 440.dp).background(ComposeColor.White), contentScale = androidx.compose.ui.layout.ContentScale.Fit)
        } else {
            Box(Modifier.fillMaxWidth().height(220.dp).background(ComposeColor(0xFFE5E5E1), RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) { Text("选择一张照片开始制作", color = ComposeColor.Gray) }
        }
        Spacer(Modifier.height(18.dp))
        SectionTitle("01 / 相机品牌")
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            brands.forEach { item ->
                FilterChip(
                    selected = brand == item.name,
                    onClick = { brand = item.name },
                    label = {
                        if (item.logoRes != null) {
                            Image(
                                painter = painterResource(item.logoRes),
                                contentDescription = item.name,
                                modifier = Modifier.height(20.dp).widthIn(max = 88.dp),
                                contentScale = ContentScale.Fit
                            )
                        } else {
                            Text(item.name)
                        }
                    }
                )
            }
        }
        if (brand == "自定义文字") TextField(customBrand, { customBrand = it }, label = { Text("自定义品牌文字") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        Spacer(Modifier.height(12.dp))
        SectionTitle("02 / 相机与镜头信息")
        TextField(model, { model = it }, label = { Text("相机型号") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        Spacer(Modifier.height(8.dp))
        TextField(lens, { lens = it }, label = { Text("镜头名称") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        Spacer(Modifier.height(8.dp))
        TextField(settings, { settings = it }, label = { Text("拍摄参数（快门 / 光圈 / ISO）") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        Spacer(Modifier.height(8.dp))
        TextField(note, { note = it }, label = { Text("边框小标题") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        Spacer(Modifier.height(14.dp))
        SectionTitle("03 / 边框样式")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            frameColors.forEach { (name, color) ->
                FilterChip(selected = frameColor == color, onClick = { frameColor = color }, label = { Text(name) })
            }
        }
        Text("边框宽度：${(frameWidth * 100).toInt()}%", fontSize = 13.sp)
        Slider(value = frameWidth, onValueChange = { frameWidth = it }, valueRange = 0.06f..0.22f)
        Spacer(Modifier.height(12.dp))
        Button(enabled = source != null && !busy, onClick = {
            val input = source ?: return@Button
            busy = true
            scope.launch {
                val option = brands.firstOrNull { it.name == brand }
                val logoRes = if (frameColor == Color.BLACK) option?.logoDarkRes ?: option?.logoRes else option?.logoRes
                val logo = logoRes?.let { BitmapFactory.decodeResource(context.resources, it) }
                output = withContext(Dispatchers.Default) { renderFrame(input, brand, customBrand, model, lens, settings, note, frameColor, frameWidth, logo) }
                busy = false
                message = "预览已生成，可保存到相册"
            }
        }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) { Text(if (busy) "正在生成…" else "生成边框预览") }
        Spacer(Modifier.height(8.dp))
        Button(enabled = output != null && !busy, onClick = {
            val bitmap = output ?: return@Button
            scope.launch {
                val ok = withContext(Dispatchers.IO) { saveBitmap(bitmap) }
                message = if (ok) "已保存到 Pictures/CameraFrame" else "保存失败，请重试"
            }
        }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = ComposeColor(0xFF333333)), shape = RoundedCornerShape(12.dp)) { Text("保存高清照片") }
        if (message.isNotBlank()) Text(message, color = ComposeColor(0xFF38734B), modifier = Modifier.padding(top = 8.dp))
        Spacer(Modifier.height(20.dp))
        Text("提示：品牌 Logo 使用你提供的图片，黑色边框时会自动切换为浅色版本。", fontSize = 11.sp, color = ComposeColor.Gray)
    }
}

@Composable private fun SectionTitle(text: String) { Text(text, fontWeight = FontWeight.Bold, fontSize = 16.sp); Spacer(Modifier.height(8.dp)) }

private fun renderFrame(src: Bitmap, brand: String, custom: String, model: String, lens: String, settings: String, note: String, color: Int, ratio: Float, logo: Bitmap? = null): Bitmap {
    val scale = src.width.coerceAtMost(src.height).toFloat()
    val margin = (scale * ratio).toInt().coerceAtLeast(36)
    val top = (margin * 0.34f).toInt()
    val bottom = (margin * 1.55f).toInt()
    val out = Bitmap.createBitmap(src.width + margin * 2, src.height + top + bottom, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(out)
    canvas.drawColor(color)
    val photoRect = RectF(margin.toFloat(), top.toFloat(), (margin + src.width).toFloat(), (top + src.height).toFloat())
    val imagePaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    canvas.drawBitmap(src, null, photoRect, imagePaint)
    val dark = color == Color.WHITE || color == Color.rgb(235, 231, 222) || color == Color.rgb(194, 164, 111)
    val ink = if (dark) Color.rgb(25, 25, 25) else Color.WHITE
    val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = ink; typeface = android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.BOLD) }
    val pad = margin * 0.42f
    val baseline = top + src.height + margin * 0.48f
    p.textSize = margin * 0.34f
    val brandText = when (brand) { "不显示" -> ""; "自定义文字" -> custom; else -> brand }
    if (logo != null && brand != "不显示" && brand != "自定义文字") {
        var logoHeight = margin * 0.34f
        var logoWidth = logoHeight * logo.width / logo.height
        val maxLogoWidth = margin * 2.4f
        if (logoWidth > maxLogoWidth) {
            logoWidth = maxLogoWidth
            logoHeight = logoWidth * logo.height / logo.width
        }
        val logoRect = RectF(pad, baseline - logoHeight, pad + logoWidth, baseline)
        canvas.drawBitmap(logo, null, logoRect, imagePaint)
    } else if (brandText.isNotBlank()) {
        canvas.drawText(brandText, pad, baseline, p)
    }
    p.textSize = margin * 0.20f
    p.typeface = android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.NORMAL)
    val modelText = model.trim()
    if (modelText.isNotBlank()) canvas.drawText(modelText, pad, baseline + margin * 0.30f, p)
    p.textSize = margin * 0.105f
    canvas.drawText(lens.take(64), pad, baseline + margin * 0.55f, p)
    p.textSize = margin * 0.105f
    val right = settings.take(80)
    p.textAlign = Paint.Align.RIGHT
    canvas.drawText(right, out.width - pad, baseline + margin * 0.30f, p)
    p.textSize = margin * 0.09f
    canvas.drawText(note.uppercase(Locale.getDefault()), out.width - pad, baseline + margin * 0.55f, p)
    p.textAlign = Paint.Align.LEFT
    p.textSize = margin * 0.075f
    p.alpha = 170
    val date = SimpleDateFormat("yyyy.MM.dd", Locale.getDefault()).format(Date())
    canvas.drawText("$date  ·  CAMERA FRAME", pad, out.height - margin * 0.18f, p)
    return out
}

private fun saveBitmap(bitmap: Bitmap): Boolean {
    return try {
        val resolver = App.instance.contentResolver
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, "CameraFrame_${System.currentTimeMillis()}.jpg")
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/CameraFrame")
        }
        val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return false
        resolver.openOutputStream(uri)?.use { bitmap.compress(Bitmap.CompressFormat.JPEG, 96, it) } ?: return false
        true
    } catch (_: Exception) { false }
}

private object App { lateinit var instance: android.content.Context }
