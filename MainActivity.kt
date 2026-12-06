package ir.hamad.kelasedovom

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ClassDovomApp() }
    }
}

private val navy = Color(0xFF24345A)
private val page = Color(0xFFFFF9EF)

@Composable
fun ClassDovomApp() {
    var selected by remember { mutableStateOf("خانه") }
    val sections = listOf(
        Triple("کتاب", "کتاب‌های پایه دوم و فصل‌های آن‌ها", Icons.Filled.MenuBook),
        Triple("جزوه", "خلاصه و آموزش ساده هر درس", Icons.Filled.Description),
        Triple("نکات", "نکته‌های مهم و واژه‌آموزی", Icons.Filled.Lightbulb),
        Triple("آزمون", "۵ سؤال چهارگزینه‌ای برای هر فصل", Icons.Filled.Quiz)
    )
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Color(0xFF536DFE),
            secondary = Color(0xFFFF9F43),
            background = page,
            surface = Color.White
        )
    ) {
        Scaffold(containerColor = page) { padding ->
            Column(
                modifier = Modifier.fillMaxSize().padding(padding)
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth()
                        .background(Brush.horizontalGradient(listOf(Color(0xFF6C63FF), Color(0xFF39C6C8))))
                        .padding(horizontal = 22.dp, vertical = 26.dp)
                ) {
                    Column {
                        Text("🌈 کلاس دوم", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
                        Spacer(Modifier.height(6.dp))
                        Text("یادگیری با شادی، هر روز یک قدم جلوتر", color = Color.White, fontSize = 15.sp)
                        Text("ویژه دانش‌آموزان پایه دوم دبستان", color = Color.White.copy(alpha = .9f), fontSize = 12.sp)
                    }
                }
                Column(
                    modifier = Modifier.fillMaxSize().padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        if (selected == "خانه") "از کجا شروع کنیم؟" else selected,
                        color = navy, fontSize = 22.sp, fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(14.dp))
                    if (selected == "خانه") {
                        sections.forEachIndexed { index, item ->
                            val colors = listOf(Color(0xFFE9E7FF), Color(0xFFFFE9D5), Color(0xFFE0F6E9), Color(0xFFFFE4EC))
                            Card(
                                onClick = { selected = item.first },
                                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                                shape = RoundedCornerShape(22.dp),
                                colors = CardDefaults.cardColors(containerColor = colors[index])
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(18.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(item.third, contentDescription = null, tint = navy, modifier = Modifier.size(34.dp))
                                    Spacer(Modifier.width(14.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(item.first, color = navy, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                                        Text(item.second, color = navy.copy(alpha = .8f), fontSize = 12.sp)
                                    }
                                    Icon(Icons.Filled.ChevronLeft, contentDescription = null, tint = navy)
                                }
                            }
                        }
                    } else {
                        Card(
                            modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White)
                        ) {
                            Column(Modifier.padding(20.dp)) {
                                Text("این بخش در مرحله بعد تکمیل می‌شود.", color = navy, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(8.dp))
                                Text("ساختار برنامه برای کار کاملاً آفلاین طراحی شده است. محتوای کتاب‌ها، درس‌ها و آزمون‌ها به‌تدریج به خود برنامه اضافه می‌شوند.", color = navy, fontSize = 14.sp, lineHeight = 24.sp)
                                Spacer(Modifier.height(14.dp))
                                OutlinedButton(onClick = { selected = "خانه" }) { Text("بازگشت به صفحه اصلی") }
                            }
                        }
                    }
                    Spacer(Modifier.weight(1f))
                    Text(
                        "تهیه و گردآوری: حامد گلستانی\nتمامی حقوق این مجموعه محفوظ است",
                        color = Color(0xFF68738A), fontSize = 11.sp,
                        textAlign = TextAlign.Center, lineHeight = 18.sp
                    )
                }
            }
        }
    }
}
