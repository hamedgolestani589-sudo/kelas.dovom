
package ir.hamad.kelasedovom

import android.media.MediaPlayer
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class Book(
    val name: String,
    val emoji: String,
    val color: Color
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ClassDovomApp() }
    }
}

@Composable
fun ClassDovomApp() {
    val context = LocalContext.current
    var musicEnabled by remember { mutableStateOf(false) }
    var player by remember { mutableStateOf<MediaPlayer?>(null) }

    DisposableEffect(Unit) {
        onDispose {
            player?.release()
            player = null
        }
    }

    val books = listOf(
        Book("فارسی", "📖", Color(0xFFFFE0B2)),
        Book("نگارش فارسی", "✏️", Color(0xFFFFCDD2)),
        Book("ریاضی", "🔢", Color(0xFFBBDEFB)),
        Book("علوم تجربی", "🔬", Color(0xFFC8E6C9)),
        Book("آموزش قرآن", "📗", Color(0xFFD1C4E9)),
        Book("هدیه‌های آسمان", "🌈", Color(0xFFFFF0B3))
    )

    var selectedBook by remember { mutableStateOf<Book?>(null) }
    var selectedSection by remember { mutableStateOf("خانه") }

    MaterialTheme {
        Scaffold(
            containerColor = Color(0xFFFFF9F0),
            bottomBar = {
                NavigationBar {
                    listOf("خانه", "متن کتاب", "جزوه", "آزمون", "گزارش")
                        .forEach { section ->
                            NavigationBarItem(
                                selected = selectedSection == section,
                                onClick = { selectedSection = section },
                                icon = {
                                    Text(
                                        when (section) {
                                            "خانه" -> "🏠"
                                            "متن کتاب" -> "📚"
                                            "جزوه" -> "📝"
                                            "آزمون" -> "🎯"
                                            else -> "🏆"
                                        },
                                        fontSize = 19.sp
                                    )
                                },
                                label = { Text(section) }
                            )
                        }
                }
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "🌟 کلاس دوم 🌟",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF455A64)
                    )

                    IconButton(
                        onClick = {
                            if (musicEnabled) {
                                player?.stop()
                                player?.release()
                                player = null
                                musicEnabled = false
                            } else {
                                val newPlayer = MediaPlayer.create(
                                    context,
                                    R.raw.background_music
                                )
                                if (newPlayer != null) {
                                    newPlayer.isLooping = true
                                    newPlayer.start()
                                    player = newPlayer
                                    musicEnabled = true
                                }
                            }
                        },
                        modifier = Modifier.size(40.dp)
                    ) {
                        Text(
                            if (musicEnabled) "🔊" else "🔇",
                            fontSize = 21.sp
                        )
                    }
                }

                Spacer(Modifier.height(18.dp))

                when (selectedSection) {
                    "خانه" -> {
                        Text(
                            "سلام قهرمان کوچک! 😊",
                            fontSize = 21.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text("کتاب مورد علاقه‌ات را انتخاب کن.")
                        Spacer(Modifier.height(12.dp))

                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(books) { book ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            selectedBook = book
                                            selectedSection = "متن کتاب"
                                        },
                                    shape = RoundedCornerShape(18.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = book.color
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier.padding(18.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(book.emoji, fontSize = 30.sp)
                                        Spacer(Modifier.width(14.dp))
                                        Text(
                                            book.name,
                                            fontSize = 19.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }

                    "متن کتاب" -> {
                        Text(
                            selectedBook?.let { "کتاب ${it.name}" }
                                ?: "متن کتاب‌ها",
                            fontSize = 22.sp
                        )
                        Text("نمایش صفحه‌های کتاب در مرحله بعد تکمیل می‌شود.")
                    }

                    "جزوه" -> {
                        Text("📝 جزوه و نکات آموزشی", fontSize = 22.sp)
                        Text("محتوای درس‌ها در مرحله بعد اضافه می‌شود.")
                    }

                    "آزمون" -> {
                        Text("🎯 آزمون‌های آموزشی", fontSize = 22.sp)
                        Text("سؤال‌های هر درس در مرحله بعد اضافه می‌شوند.")
                    }

                    "گزارش" -> {
                        Text("🏆 گزارش یادگیری", fontSize = 22.sp)
                        Text("گزارش نتایج در مرحله بعد تکمیل می‌شود.")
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
