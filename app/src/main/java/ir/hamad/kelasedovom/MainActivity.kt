
package ir.hamad.kelasedovom

import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.media.MediaPlayer
import android.os.Bundle
import android.os.ParcelFileDescriptor
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

data class SchoolBook(
    val title: String,
    val emoji: String,
    val color: Color,
    val keyword: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ClassDovomApp()
        }
    }
}

@Composable
fun ClassDovomApp() {
    val context = LocalContext.current

    val books = listOf(
        SchoolBook("فارسی", "📖", Color(0xFFFFD6A5), "فارسی"),
        SchoolBook("نگارش فارسی", "✏️", Color(0xFFFFC8DD), "نگارش"),
        SchoolBook("ریاضی", "🔢", Color(0xFFA0C4FF), "ریاضی"),
        SchoolBook("علوم تجربی", "🔬", Color(0xFFCAFFBF), "علوم"),
        SchoolBook("قرآن", "📗", Color(0xFFBDB2FF), "قرآن"),
        SchoolBook("هدیه‌های آسمان", "🌈", Color(0xFFFFF1A8), "هدیه")
    )

    var selectedBook by remember { mutableStateOf<SchoolBook?>(null) }
    var section by remember { mutableStateOf("خانه") }
    var musicOn by remember { mutableStateOf(false) }
    var player by remember { mutableStateOf<MediaPlayer?>(null) }

    fun stopMusic() {
        try {
            player?.let {
                if (it.isPlaying) it.stop()
                it.release()
            }
        } catch (_: Exception) {
        }
        player = null
        musicOn = false
    }

    fun toggleMusic() {
        if (musicOn) {
            stopMusic()
        } else {
            try {
                val mp = MediaPlayer.create(
                    context,
                    R.raw.background_music
                )
                if (mp != null) {
                    mp.isLooping = true
                    mp.start()
                    player = mp
                    musicOn = true
                }
            } catch (_: Exception) {
                musicOn = false
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            stopMusic()
        }
    }

    MaterialTheme {
        Scaffold(
            containerColor = Color(0xFFFFFAF0),
            bottomBar = {
                NavigationBar(
                    containerColor = Color(0xFFFFE8C8)
                ) {
                    listOf(
                        "خانه",
                        "کتاب‌ها",
                        "جزوه و نکات",
                        "آزمون",
                        "کارنامه"
                    ).forEach { item ->
                        NavigationBarItem(
                            selected = section == item,
                            onClick = {
                                section = item
                                if (item == "کتاب‌ها") stopMusic()
                            },
                            icon = {
                                Text(
                                    when (item) {
                                        "خانه" -> "🏠"
                                        "کتاب‌ها" -> "📚"
                                        "جزوه و نکات" -> "📝"
                                        "آزمون" -> "🎯"
                                        else -> "🏆"
                                    },
                                    fontSize = 19.sp
                                )
                            },
                            label = {
                                Text(item, fontSize = 10.sp)
                            }
                        )
                    }
                }
            }
        ) { padding ->

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "🌟 کلاس دوم 🌟",
                        fontSize = 27.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF345B70)
                    )

                    Spacer(Modifier.weight(1f))

                    IconButton(
                        onClick = { toggleMusic() },
                        modifier = Modifier
                            .size(46.dp)
                            .background(
                                Color(0xFFFFD166),
                                RoundedCornerShape(50)
                            )
                    ) {
                        Text(
                            if (musicOn) "🔊" else "🔇",
                            fontSize = 22.sp
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                when (section) {
                    "خانه" -> {
                        Text(
                            "سلام قهرمان کوچک! 😊",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text("امروز دوست داری چه چیزی یاد بگیری؟")

                        Spacer(Modifier.height(14.dp))

                        LazyColumn(
                            verticalArrangement =
                                Arrangement.spacedBy(12.dp)
                        ) {
                            items(books.size) { index ->
                                val book = books[index]
                                BookCard(book) {
                                    selectedBook = book
                                    section = "کتاب‌ها"
                                    stopMusic()
                                }
                            }
                        }
                    }

                    "کتاب‌ها" -> {
                        if (selectedBook == null) {
                            Text(
                                "یکی از کتاب‌ها را انتخاب کن:",
                                fontSize = 20.sp
                            )

                            Spacer(Modifier.height(12.dp))

                            LazyColumn(
                                verticalArrangement =
                                    Arrangement.spacedBy(10.dp)
                            ) {
                                items(books.size) { index ->
                                    BookCard(books[index]) {
                                        selectedBook = books[index]
                                    }
                                }
                            }
                        } else {
                            Row(
                                verticalAlignment =
                                    Alignment.CenterVertically
                            ) {
                                Button(
                                    onClick = {
                                        selectedBook = null
                                    }
                                ) {
                                    Text("بازگشت به کتاب‌ها")
                                }

                                Spacer(Modifier.width(8.dp))

                                Text(
                                    selectedBook!!.title,
                                    fontSize = 19.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Spacer(Modifier.height(8.dp))

                            PdfBookReader(selectedBook!!)
                        }
                    }

                    "جزوه و نکات" -> {
                        InfoPanel(
                            "📝 جزوه و نکات",
                            "در این بخش، جزوه هر درس، نکات مهم و کلمات مهم املایی قرار می‌گیرد."
                        )
                    }

                    "آزمون" -> {
                        InfoPanel(
                            "🎯 آزمون‌های فصل‌به‌فصل",
                            "ساختار آزمون در این نسخه آماده می‌شود. برای هر فصل باید ۵ سؤال چهارگزینه‌ای واقعی از محتوای همان فصل وارد شود."
                        )
                    }

                    "کارنامه" -> {
                        InfoPanel(
                            "🏆 کارنامه یادگیری",
                            "پس از تکمیل آزمون‌ها، نتیجه هر درس و نقاط قوت و ضعف دانش‌آموز در این بخش نمایش داده می‌شود."
                        )
                    }
                }

                Spacer(Modifier.weight(1f))

                Text(
                    "تهیه و گردآوری: حامد گلستانی\nتمامی حقوق این مجموعه محفوظ است",
                    fontSize = 11.sp,
                    color = Color.Gray,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }
        }
    }
}

@Composable
fun BookCard(book: SchoolBook, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = book.color
        ),
        elevation = CardDefaults.cardElevation(3.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(book.emoji, fontSize = 34.sp)

            Spacer(Modifier.width(16.dp))

            Text(
                book.title,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF263238)
            )

            Spacer(Modifier.weight(1f))

            Text("باز کردن ←", fontSize = 13.sp)
        }
    }
}

@Composable
fun InfoPanel(title: String, message: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFE1F5FE)
        ),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(Modifier.padding(20.dp)) {
            Text(
                title,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(12.dp))
            Text(
                message,
                fontSize = 16.sp,
                lineHeight = 27.sp
            )
        }
    }
}

fun findBookPdf(
    context: android.content.Context,
    book: SchoolBook
): String? {
    val files = context.assets.list("books") ?: return null

    return files.firstOrNull {
        val name = it.lowercase()
        when (book.keyword) {
            "فارسی" ->
                name.contains("فارسی") && !name.contains("نگارش")
            "نگارش" -> name.contains("نگارش")
            "ریاضی" -> name.contains("ریاضی")
            "علوم" -> name.contains("علوم")
            "قرآن" ->
                name.contains("قرآن") || name.contains("quran")
            "هدیه" -> name.contains("هدیه")
            else -> false
        }
    }
}

fun copyPdfToCache(
    context: android.content.Context,
    assetName: String
): File {
    val folder = File(context.cacheDir, "books")
    if (!folder.exists()) folder.mkdirs()

    val output = File(folder, assetName)

    if (!output.exists() || output.length() == 0L) {
        context.assets.open("books/$assetName").use { input ->
            output.outputStream().use { out ->
                input.copyTo(out)
            }
        }
    }

    return output
}

@Composable
fun PdfBookReader(book: SchoolBook) {
    val context = LocalContext.current

    var assetName by remember(book) {
        mutableStateOf<String?>(null)
    }
    var pageCount by remember(book) {
        mutableIntStateOf(0)
    }
    var pageIndex by remember(book) {
        mutableIntStateOf(0)
    }
    var bitmap by remember(book) {
        mutableStateOf<Bitmap?>(null)
    }
    var error by remember(book) {
        mutableStateOf<String?>(null)
    }
    var loading by remember(book) {
        mutableStateOf(true)
    }

    LaunchedEffect(book) {
        loading = true
        error = null

        assetName = withContext(Dispatchers.IO) {
            findBookPdf(context, book)
        }

        if (assetName == null) {
            error = "فایل PDF این کتاب در پوشه books پیدا نشد."
            loading = false
        } else {
            try {
                pageCount = withContext(Dispatchers.IO) {
                    val file = copyPdfToCache(
                        context,
                        assetName!!
                    )

                    val fd = ParcelFileDescriptor.open(
                        file,
                        ParcelFileDescriptor.MODE_READ_ONLY
                    )

                    PdfRenderer(fd).use { renderer ->
                        renderer.pageCount
                    }
                }

                pageIndex = 0
            } catch (e: Exception) {
                error = "باز کردن کتاب ممکن نشد: ${e.message}"
            }

            loading = false
        }
    }

    LaunchedEffect(assetName, pageIndex) {
        val name = assetName ?: return@LaunchedEffect
        if (pageCount <= 0) return@LaunchedEffect

        try {
            bitmap = withContext(Dispatchers.IO) {
                val file = copyPdfToCache(context, name)

                val fd = ParcelFileDescriptor.open(
                    file,
                    ParcelFileDescriptor.MODE_READ_ONLY
                )

                PdfRenderer(fd).use { renderer ->
                    renderer.openPage(pageIndex).use { page ->
                        val width = 1100
                        val height = (
                            width.toFloat() *
                                page.height / page.width
                            ).toInt().coerceAtLeast(1)

                        val image = Bitmap.createBitmap(
                            width,
                            height,
                            Bitmap.Config.ARGB_8888
                        )

                        page.render(
                            image,
                            null,
                            null,
                            PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY
                        )

                        image
                    }
                }
            }
        } catch (e: Exception) {
            error = "نمایش صفحه ممکن نشد."
        }
    }

    if (loading) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(300.dp),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
    } else if (error != null) {
        Text(error!!, color = Color.Red, fontSize = 16.sp)
    } else {
        Text(
            "صفحه ${pageIndex + 1} از $pageCount",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(8.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(420.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            ),
            elevation = CardDefaults.cardElevation(4.dp)
        ) {
            val currentBitmap = bitmap

            if (currentBitmap != null) {
                Image(
                    bitmap = currentBitmap.asImageBitmap(),
                    contentDescription = "صفحه کتاب ${book.title}",
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(5.dp)
                )
            } else {
                Box(
                    Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Button(
                enabled = pageIndex > 0,
                onClick = { pageIndex-- }
            ) {
                Text("صفحه قبلی")
            }

            Button(
                enabled = pageIndex < pageCount - 1,
                onClick = { pageIndex++ }
            ) {
                Text("صفحه بعدی")
            }
        }
    }
}
