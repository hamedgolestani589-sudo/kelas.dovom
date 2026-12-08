package ir.hamad.kelasedovom

import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.media.MediaPlayer
import android.os.Bundle
import android.os.ParcelFileDescriptor
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.io.File
import java.io.FileOutputStream

private val bookNames = listOf(
    "فارسی", "نگارش فارسی", "ریاضی", "علوم تجربی", "آموزش قرآن", "هدیه‌های آسمان"
)

class MainActivity : ComponentActivity() {
    private var player: MediaPlayer? = null
    private var musicOn = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ClassDovomApp(
            listBooks = { assets.list("books")?.filter { it.endsWith(".pdf", true) } ?: emptyList() },
            copyPdf = { name -> copyAssetToCache(name) },
            toggleMusic = { toggleMusic() },
            musicState = { musicOn }
        ) }
    }

    private fun copyAssetToCache(name: String): File? = try {
        val out = File(cacheDir, name)
        assets.open("books/$name").use { input -> FileOutputStream(out).use { input.copyTo(it) } }
        out
    } catch (_: Exception) { null }

    private fun toggleMusic() {
        if (musicOn) {
            player?.pause()
            musicOn = false
        } else {
            if (player == null) {
                val id = resources.getIdentifier("background_music", "raw", packageName)
                if (id != 0) player = MediaPlayer.create(this, id)?.apply { isLooping = true }
            }
            player?.start()
            musicOn = player?.isPlaying == true
        }
    }

    override fun onDestroy() {
        player?.release()
        player = null
        super.onDestroy()
    }
}

@Composable
private fun ClassDovomApp(
    listBooks: () -> List<String>,
    copyPdf: (String) -> File?,
    toggleMusic: () -> Unit,
    musicState: () -> Boolean
) {
    var page by remember { mutableStateOf("home") }
    var selectedSection by remember { mutableStateOf("کتاب‌ها") }
    var currentMusic by remember { mutableStateOf(false) }
    val pdfs = remember { listBooks() }
    var pdfToShow by remember { mutableStateOf<File?>(null) }
    MaterialTheme(colorScheme = lightColorScheme(
        primary = androidx.compose.ui.graphics.Color(0xFF6750A4),
        secondary = androidx.compose.ui.graphics.Color(0xFF00897B),
        background = androidx.compose.ui.graphics.Color(0xFFFFF8E7)
    )) {
        Scaffold { pad ->
            Column(Modifier.fillMaxSize().padding(pad).padding(16.dp)) {
                Text("🌈 کلاس دوم", fontSize = 28.sp, textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                when (page) {
                    "home" -> {
                        Text("به برنامه‌ی آموزشی کلاس دوم خوش آمدی", modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center, fontSize = 18.sp)
                        Spacer(Modifier.height(20.dp))
                        listOf("متن کتاب", "جزوه و نکات", "آزمون", "گزارش یادگیری").forEach { section ->
                            Button(onClick = { selectedSection = section; page = "section" },
                                modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp)) { Text(section) }
                        }
                        OutlinedButton(onClick = {
                            toggleMusic()
                            currentMusic = !currentMusic
                        }, modifier = Modifier.fillMaxWidth()) {
                            Text(if (currentMusic) "خاموش کردن موسیقی" else "پخش موسیقی بی‌کلام")
                        }
                        Spacer(Modifier.weight(1f))
                        Text("تهیه و گردآوری: حامد گلستانی\nتمامی حقوق این مجموعه محفوظ است",
                            textAlign = TextAlign.Center, fontSize = 12.sp,
                            modifier = Modifier.fillMaxWidth())
                    }
                    "section" -> {
                        Text(selectedSection, fontSize = 22.sp)
                        Spacer(Modifier.height(8.dp))
                        when (selectedSection) {
                            "متن کتاب" -> {
                                Text("برای باز کردن کتاب، آن را انتخاب کن. فایل‌های PDF موجود در مخزن در این فهرست نمایش داده می‌شوند.")
                                LazyColumn(Modifier.weight(1f)) {
                                    items(pdfs) { file ->
                                        Button(onClick = { pdfToShow = copyPdf(file) }, Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                                            Text(file.removeSuffix(".pdf").removeSuffix(".PDF"))
                                        }
                                    }
                                }
                                if (pdfs.isEmpty()) Text("هنوز فایل PDF در بسته‌ی برنامه قرار نگرفته است.")
                            }
                            "جزوه و نکات" -> {
                                Text("بخش جزوه هنوز محتوای درس‌به‌درسِ تأییدشده ندارد. برای جلوگیری از آموزش نادرست، متن نمونه یا ساختگی نمایش داده نمی‌شود.",
                                    modifier = Modifier.verticalScroll(rememberScrollState()))
                            }
                            "آزمون" -> {
                                Text("آزمون‌های اختصاصی هر درس هنوز آماده و بررسی نشده‌اند. این بخش پس از آماده‌شدن سؤال‌های واقعی هر درس تکمیل می‌شود.")
                            }
                            else -> Text("گزارش نتیجه‌ها پس از اضافه‌شدن آزمون‌های درس‌به‌درس فعال می‌شود.")
                        }
                        Spacer(Modifier.height(12.dp))
                        OutlinedButton(onClick = { page = "home" }) { Text("بازگشت") }
                    }
                }
            }
            pdfToShow?.let { file ->
                PdfScreen(file = file, onDismiss = { pdfToShow = null })
            }
        }
    }
}

@Composable
private fun PdfScreen(file: File, onDismiss: () -> Unit) {
    var page by remember { mutableIntStateOf(0) }
    var pageCount by remember { mutableIntStateOf(0) }
    var bitmap by remember { mutableStateOf<Bitmap?>(null) }
    var error by remember { mutableStateOf<String?>(null) }

    fun renderPage(index: Int) {
        try {
            val descriptor = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
            val renderer = PdfRenderer(descriptor)
            pageCount = renderer.pageCount
            val pdfPage = renderer.openPage(index.coerceIn(0, renderer.pageCount - 1))
            val width = 1400
            val height = (width.toFloat() * pdfPage.height / pdfPage.width).toInt()
            val image = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            pdfPage.render(image, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
            pdfPage.close()
            renderer.close()
            descriptor.close()
            bitmap = image
            page = index
        } catch (e: Exception) { error = "باز کردن فایل ممکن نشد: ${e.localizedMessage}" }
    }

    LaunchedEffect(file) { renderPage(0) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(file.name, fontSize = 14.sp) },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                error?.let { Text(it) }
                bitmap?.let { Image(it.asImageBitmap(), null, Modifier.fillMaxWidth().heightIn(max = 420.dp)) }
                Text(if (pageCount > 0) "صفحه ${page + 1} از $pageCount" else "در حال بارگذاری…")
                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    TextButton(onClick = { if (page > 0) renderPage(page - 1) }, enabled = page > 0) { Text("قبلی") }
                    TextButton(onClick = { if (page + 1 < pageCount) renderPage(page + 1) }, enabled = page + 1 < pageCount) { Text("بعدی") }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("بستن") } }
    )
}
