
package ir.hamad.kelasedovom

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ClassDovomApp()
        }
    }
}

data class SchoolBook(
    val name: String,
    val emoji: String,
    val color: Color
)

@Composable
fun ClassDovomApp() {
    val books = listOf(
        SchoolBook("فارسی", "📖", Color(0xFFFFE0B2)),
        SchoolBook("نگارش فارسی", "✏️", Color(0xFFFFCDD2)),
        SchoolBook("ریاضی", "🔢", Color(0xFFBBDEFB)),
        SchoolBook("علوم تجربی", "🔬", Color(0xFFC8E6C9)),
        SchoolBook("آموزش قرآن", "📗", Color(0xFFD1C4E9)),
        SchoolBook("هدیه‌های آسمان", "🌈", Color(0xFFFFF0B3))
    )

    var selectedBook by remember { mutableStateOf(books[0]) }
    var selectedPage by remember { mutableStateOf("خانه") }

    MaterialTheme {
        Scaffold(
            containerColor = Color(0xFFFFF9F0),
            bottomBar = {
                NavigationBar(
                    containerColor = Color.White
                ) {
                    listOf("خانه", "متن کتاب", "جزوه", "آزمون", "گزارش")
                        .forEach { page ->
                            NavigationBarItem(
                                selected = selectedPage == page,
                                onClick = { selectedPage = page },
                                icon = {
                                    Text(
                                        when (page) {
                                            "خانه" -> "🏠"
                                            "متن کتاب" -> "📚"
                                            "جزوه" -> "📝"
                                            "آزمون" -> "🎯"
                                            else -> "🏆"
                                        },
                                        fontSize = 20.sp
                                    )
                                },
                                label = { Text(page) }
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
                Text(
                    "🌟 کلاس دوم 🌟",
                    fontSize = 27.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF455A64)
                )

                Spacer(Modifier.height(16.dp))

                when (selectedPage) {
                    "خانه" -> HomePage(
                        books = books,
                        onSelect = {
                            selectedBook = it
                            selectedPage = "متن کتاب"
                        }
                    )

                    "متن کتاب" -> BookPage(selectedBook)

                    "جزوه" -> NotesPage(selectedBook)

                    "آزمون" -> QuizPage(selectedBook)

                    "گزارش" -> ReportPage()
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
fun HomePage(
    books: List<SchoolBook>,
    onSelect: (SchoolBook) -> Unit
) {
    Text(
        "سلام قهرمان کوچک! 😊",
        fontSize = 21.sp,
        fontWeight = FontWeight.Bold
    )

    Text("برای شروع، یکی از کتاب‌ها را انتخاب کن.")

    Spacer(Modifier.height(12.dp))

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(books) { book ->
            BookCard(book) { onSelect(book) }
        }
    }
}

@Composable
fun BookCard(book: SchoolBook, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = book.color
        ),
        shape = RoundedCornerShape(18.dp)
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
            Spacer(Modifier.weight(1f))
            Text("←", fontSize = 23.sp)
        }
    }
}

@Composable
fun BookPage(book: SchoolBook) {
    Text(
        "${book.emoji} کتاب ${book.name}",
        fontSize = 22.sp,
        fontWeight = FontWeight.Bold
    )
    Spacer(Modifier.height(12.dp))
    Text(
        "فهرست درس‌ها",
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold
    )
    Spacer(Modifier.height(8.dp))

    Text(
        "برای نمایش صفحه‌های کتاب، فایل کتاب مربوطه باید به برنامه اضافه شود.",
        fontSize = 16.sp,
        lineHeight = 28.sp
    )
}

@Composable
fun NotesPage(book: SchoolBook) {
    Text(
        "📝 جزوه و نکات ${book.name}",
        fontSize = 21.sp,
        fontWeight = FontWeight.Bold
    )
    Spacer(Modifier.height(16.dp))
    Text(
        "در این بخش خلاصه درس‌ها، نکات آموزشی، واژه‌ها و کلمات املایی قرار می‌گیرند.",
        fontSize = 17.sp,
        lineHeight = 30.sp
    )
}

@Composable
fun QuizPage(book: SchoolBook) {
    var questionNumber by remember { mutableIntStateOf(1) }
    var answer by remember { mutableStateOf("") }

    Text(
        "🎯 آزمون ${book.name}",
        fontSize = 22.sp,
        fontWeight = FontWeight.Bold
    )

    Spacer(Modifier.height(16.dp))

    Text("سؤال $questionNumber از ۵", fontSize = 18.sp)

    Spacer(Modifier.height(12.dp))

    Text(
        "سؤال‌های آموزشی این کتاب پس از افزودن محتوای درس‌ها در این بخش قرار می‌گیرند.",
        fontSize = 17.sp,
        lineHeight = 29.sp
    )

    Spacer(Modifier.height(12.dp))

    listOf("گزینه اول", "گزینه دوم", "گزینه سوم", "گزینه چهارم")
        .forEach { option ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { answer = option }
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = answer == option,
                    onClick = { answer = option }
                )
                Text(option, fontSize = 16.sp)
            }
        }

    Button(
        onClick = {
            if (questionNumber < 5) {
                questionNumber++
                answer = ""
            } else {
                questionNumber = 1
                answer = ""
            }
        },
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(if (questionNumber < 5) "سؤال بعدی" else "شروع دوباره")
    }
}

@Composable
fun ReportPage() {
    Text(
        "🏆 گزارش یادگیری",
        fontSize = 22.sp,
        fontWeight = FontWeight.Bold
    )

    Spacer(Modifier.height(16.dp))

    Text(
        "پس از انجام آزمون‌های درس‌ها، نتیجه و میزان پیشرفت شما در این قسمت نمایش داده می‌شود.",
        fontSize = 17.sp,
        lineHeight = 30.sp
    )
}
