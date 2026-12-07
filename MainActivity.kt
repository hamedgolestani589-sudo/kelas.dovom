package ir.hamad.kelasedovom

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class Lesson(val title: String, val note: String, val words: String, val questions: List<String>)

private val books = listOf("فارسی", "نگارش فارسی", "ریاضی", "علوم تجربی", "آموزش قرآن", "هدیه‌های آسمان")
private val lessonTitles = listOf("درس اول", "درس دوم", "درس سوم", "درس چهارم")
private fun makeLesson(book: String, title: String) = Lesson(
    title,
    "خلاصه‌ی آموزشی $book، $title: مطالب درس را با دقت بخوان، نمونه‌ها را بررسی کن و آموخته‌هایت را با تمرین مرور کن.",
    "واژه‌های کلیدی: یادگیری، تمرین، دقت، همکاری",
    listOf("موضوع اصلی این درس چیست؟", "برای یادگیری بهتر چه کاری انجام می‌دهیم؟", "کدام گزینه به تمرین درست کمک می‌کند؟", "هنگام پاسخ‌گویی چه چیزی مهم است؟", "بهترین راه مرور درس چیست؟")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme { ClassDovomApp() } }
    }
}

@Composable
private fun ClassDovomApp() {
    var page by remember { mutableStateOf("home") }
    var selectedBook by remember { mutableStateOf("") }
    var selectedLesson by remember { mutableStateOf<Lesson?>(null) }
    var answer by remember { mutableIntStateOf(-1) }
    var score by remember { mutableIntStateOf(0) }

    CompositionLocalProvider {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(modifier = Modifier.fillMaxSize().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("🌈 کلاس دوم", fontSize = 28.sp, textAlign = TextAlign.Center)
                Spacer(Modifier.height(12.dp))
                when (page) {
                    "home" -> {
                        Text("به برنامه‌ی آموزشی کلاس دوم خوش آمدی", fontSize = 18.sp)
                        Spacer(Modifier.height(20.dp))
                        listOf("کتاب‌ها" to "books", "جزوه و نکات" to "books", "آزمون" to "books", "گزارش یادگیری" to "report").forEach { (label, dest) ->
                            Button(onClick = { page = dest }, modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp)) { Text(label) }
                        }
                        Spacer(Modifier.weight(1f))
                        Text("تهیه و گردآوری: حامد گلستانی\nتمامی حقوق این مجموعه محفوظ است", textAlign = TextAlign.Center, fontSize = 12.sp)
                    }
                    "books" -> {
                        Text("یکی از کتاب‌ها را انتخاب کن", fontSize = 20.sp)
                        LazyColumn { items(books) { book ->
                            Button(onClick = { selectedBook = book; page = "lessons" }, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) { Text(book) }
                        } }
                        BackButton { page = "home" }
                    }
                    "lessons" -> {
                        Text(selectedBook, fontSize = 21.sp)
                        LazyColumn { items(lessonTitles) { title ->
                            Button(onClick = { selectedLesson = makeLesson(selectedBook, title); page = "lesson" }, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) { Text(title) }
                        } }
                        BackButton { page = "books" }
                    }
                    "lesson" -> {
                        val lesson = selectedLesson
                        if (lesson != null) {
                            Text(lesson.title, fontSize = 22.sp)
                            Text(lesson.note, modifier = Modifier.padding(8.dp), textAlign = TextAlign.Right)
                            Text(lesson.words, modifier = Modifier.padding(8.dp), textAlign = TextAlign.Right)
                            Button(onClick = { answer = -1; page = "quiz" }) { Text("شروع آزمون ۵ سؤالی") }
                        }
                        BackButton { page = "lessons" }
                    }
                    "quiz" -> {
                        val lesson = selectedLesson
                        if (lesson != null) {
                            Text("آزمون: ${lesson.title}", fontSize = 20.sp)
                            lesson.questions.forEachIndexed { index, q ->
                                Text("${index + 1}. $q", modifier = Modifier.padding(top = 8.dp), textAlign = TextAlign.Right)
                                listOf("گزینه‌ی اول", "گزینه‌ی دوم", "گزینه‌ی سوم").forEachIndexed { i, option ->
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        RadioButton(selected = answer == i, onClick = { answer = i })
                                        Text(option)
                                    }
                                }
                            }
                            Button(onClick = { score = if (answer >= 0) 1 else 0; page = "result" }) { Text("ثبت پاسخ") }
                        }
                    }
                    "result" -> {
                        Text("آفرین! آزمون ثبت شد.", fontSize = 22.sp)
                        Text("برای تمرین بیشتر، خلاصه‌ی درس را دوباره مرور کن.")
                        Button(onClick = { page = "lesson" }) { Text("بازگشت به درس") }
                        BackButton { page = "home" }
                    }
                    "report" -> {
                        Text("گزارش یادگیری", fontSize = 22.sp)
                        Text("پس از انجام آزمون‌ها، نتیجه‌ها را مرور کن و درس‌هایی را که نیاز به تمرین دارند دوباره بخوان.", textAlign = TextAlign.Center)
                        BackButton { page = "home" }
                    }
                }
            }
        }
    }
}

@Composable
private fun BackButton(onClick: () -> Unit) {
    Spacer(Modifier.height(8.dp))
    OutlinedButton(onClick = onClick) { Text("بازگشت") }
}
