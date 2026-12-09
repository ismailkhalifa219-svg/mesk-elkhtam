package com.ismail.miskalkhitam

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.*

fun format12h(time24: String): String {
    return try {
        val inFmt = SimpleDateFormat("HH:mm", Locale.ENGLISH)
        val outFmt = SimpleDateFormat("hh:mm", Locale.ENGLISH)
        val date = inFmt.parse(time24) ?: return time24
        val cal = Calendar.getInstance().apply { time = date }
        val suffix = if (cal.get(Calendar.HOUR_OF_DAY) < 12) "ص" else "م"
        "${outFmt.format(date)} $suffix"
    } catch (e: Exception) {
        time24
    }
}

@Composable
fun HabitsSection(
    category: String,
    habitsData: HabitsData,
    arabicFont: FontFamily,
    onUpdateData: (HabitsData) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var editingIndex by remember { mutableStateOf<Int?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxSize()) {
        // بطاقة عداد الإقلاع عن التدخين
        if (category == "smoke") {
            val days = habitsData.smoke_free_hours / 24
            val hours = habitsData.smoke_free_hours % 24
            val savedMoney = String.format(Locale.ENGLISH, "%.1f", (habitsData.smoke_free_hours / 24.0) * 75.0)

            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = CardBg),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "مدة الصمود: $days يوم و $hours ساعة",
                        fontFamily = arabicFont,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = GreenAccent
                    )
                    Text(
                        text = "المبلغ الموفر تقريباً: $savedMoney جنيه",
                        fontFamily = arabicFont,
                        fontSize = 15.sp,
                        color = CyanAccent
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = {
                                onUpdateData(habitsData.copy(smoke_free_hours = 0))
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = RedAccent),
                            modifier = Modifier.weight(0.35f)
                        ) {
                            Text("تصفير", fontFamily = arabicFont, color = HeaderBg, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = {
                                onUpdateData(habitsData.copy(smoke_free_hours = habitsData.smoke_free_hours + 1))
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = GreenAccent),
                            modifier = Modifier.weight(0.65f)
                        ) {
                            Text("+ ساعة نجاح جديدة", fontFamily = arabicFont, color = HeaderBg, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // زر إضافة موعد جديد
        if (category == "workout" || category == "smoke") {
            Button(
                onClick = { showAddDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = PurpleAccent),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text("+ إضافة موعد جديد في هذا القسم", fontFamily = arabicFont, color = HeaderBg, fontWeight = FontWeight.Bold)
            }
        }

        // قائمة المواعيد
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
            itemsIndexed(habitsData.schedules) { index, item ->
                if (item.category == category) {
                    Card(
                        shape = RoundedCornerShape(15.dp),
                        colors = CardDefaults.cardColors(containerColor = CardBg),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp).fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.title,
                                    fontFamily = arabicFont,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (item.active) TextLight else MutedText
                                )
                                Text(
                                    text = "الموعد: ${format12h(item.time)}",
                                    fontFamily = arabicFont,
                                    fontSize = 13.sp,
                                    color = if (item.active) CyanAccent else MutedText
                                )
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Button(
                                    onClick = { editingIndex = index },
                                    colors = ButtonDefaults.buttonColors(containerColor = PurpleAccent),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text("تعديل", fontFamily = arabicFont, fontSize = 12.sp, color = HeaderBg)
                                }

                                if (category != "prayer") {
                                    Button(
                                        onClick = {
                                            val newList = habitsData.schedules.toMutableList().apply { removeAt(index) }
                                            onUpdateData(habitsData.copy(schedules = newList))
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = RedAccent),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Text("حذف", fontFamily = arabicFont, fontSize = 12.sp, color = HeaderBg)
                                    }
                                }

                                Switch(
                                    checked = item.active,
                                    onCheckedChange = { checked ->
                                        val newList = habitsData.schedules.toMutableList()
                                        newList[index] = item.copy(active = checked)
                                        onUpdateData(habitsData.copy(schedules = newList))
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // نافذة إضافة موعد جديد
    if (showAddDialog) {
        var titleInput by remember { mutableStateOf("") }
        var timeInput by remember { mutableStateOf("16:30") }
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            containerColor = CardBg,
            title = { Text("إضافة تنبيه جديد", fontFamily = arabicFont, color = GreenAccent) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = titleInput,
                        onValueChange = { titleInput = it },
                        label = { Text("عنوان التنبيه", fontFamily = arabicFont) },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = timeInput,
                        onValueChange = { timeInput = it },
                        label = { Text("الوقت بصيغة 24 ساعة (مثال 18:30)", fontFamily = arabicFont) },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (timeInput.length == 5 && timeInput.contains(":")) {
                            val newList = habitsData.schedules.toMutableList()
                            newList.add(ScheduleItem(titleInput.ifBlank { "تنبيه جديد" }, timeInput, true, category))
                            onUpdateData(habitsData.copy(schedules = newList))
