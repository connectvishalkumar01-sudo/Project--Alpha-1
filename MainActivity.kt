package com.projectalpha.app

import android.Manifest
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val Bg = Color(0xFF101318)
private val Panel = Color(0xFF1A2028)
private val Green = Color(0xFF65D6A0)
private val Muted = Color(0xFF9AA6B2)

class MainActivity : ComponentActivity() {
    private val notificationPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        ReminderScheduler.scheduleAll(this)
        setContent { AlphaApp(this) }
    }
}

data class AlphaTask(val id: String, val time: String, val title: String, val detail: String, val category: String)

private val dailyTasks = listOf(
    AlphaTask("wake", "6:30 AM", "Wake up + get ready", "Water, make your bed and get moving.", "ROUTINE"),
    AlphaTask("read", "6:45 AM", "Read for 15 minutes", "Build knowledge and vocabulary.", "MIND"),
    AlphaTask("cfa_am", "7:05 AM", "CFA Level II study", "Focused study session before work.", "CFA"),
    AlphaTask("speak", "8:15 AM", "English speaking practice", "Speak aloud for 10–15 minutes; record yourself twice a week.", "COMMUNICATION"),
    AlphaTask("office", "9:30 AM – 6:30 PM", "Office: own the day", "Take initiative, contribute one useful point and communicate clearly.", "CAREER"),
    AlphaTask("social", "During the day", "One meaningful conversation", "Ask, listen, share and follow up. Avoid turning it into an interview.", "SOCIAL"),
    AlphaTask("gym", "7:00 PM", "Gym / physical activity", "Strength training or a 30-minute walk. Aim for 4 days per week.", "FITNESS"),
    AlphaTask("cfa_pm", "8:30 PM", "CFA revision", "Questions, review or a focused study block.", "CFA"),
    AlphaTask("review", "10:15 PM", "Daily review", "Record one win, one lesson and tomorrow’s priority.", "REFLECTION")
)

private val challenges = listOf(
    "Start one conversation without waiting for someone else.",
    "Contribute one opinion in a group conversation.",
    "Tell a short 30–60 second story from your day.",
    "Ask two thoughtful follow-up questions in a conversation.",
    "Make one clear suggestion instead of saying ‘anything is fine’. ",
    "Initiate a small plan and make the details easy for others.",
    "Practise a calm, respectful disagreement."
)

private fun todayKey(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
private fun prefs(context: Context) = context.getSharedPreferences("alpha_records", Context.MODE_PRIVATE)

@Composable
fun AlphaApp(context: Context) {
    var selectedTab by remember { mutableStateOf("Today") }
    var refresh by remember { mutableIntStateOf(0) }
    val p = prefs(context)
    val currentRefresh = refresh
    val key = todayKey()
    val checked = dailyTasks.count { p.getBoolean("$key-${it.id}", false) }
    val challengeIndex = Calendar.getInstance().get(Calendar.DAY_OF_YEAR) % challenges.size
    MaterialTheme(colorScheme = darkColorScheme(primary = Green, background = Bg, surface = Panel, onBackground = Color.White, onSurface = Color.White)) {
        Scaffold(containerColor = Bg, bottomBar = {
            NavigationBar(containerColor = Panel, contentColor = Color.White) {
                listOf("Today", "Schedule", "Growth", "Insights").forEach { tab ->
                    NavigationBarItem(selected = selectedTab == tab, onClick = { selectedTab = tab }, icon = { Text(when(tab){"Today"->"◈";"Schedule"->"▦";"Growth"->"✦";else->"↗"}, fontSize=18.sp) }, label = { Text(tab) }, colors = NavigationBarItemDefaults.colors(selectedIconColor=Green, selectedTextColor=Green, indicatorColor=Color(0xFF263A34), unselectedTextColor=Muted))
                }
            }
        }) { pad ->
            LazyColumn(Modifier.fillMaxSize().padding(pad).padding(horizontal=18.dp), verticalArrangement=Arrangement.spacedBy(14.dp), contentPadding=PaddingValues(top=22.dp, bottom=24.dp)) {
                item {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text("PROJECT ALPHA", color=Green, fontSize=12.sp, fontWeight=FontWeight.Bold, letterSpacing=2.sp)
                            Text("Build your edge.", color=Color.White, fontSize=27.sp, fontWeight=FontWeight.Bold)
                            Text(SimpleDateFormat("EEEE, dd MMMM", Locale.ENGLISH).format(Date()), color=Muted, fontSize=13.sp)
                        }
                        Box(Modifier.size(44.dp).background(Panel, RoundedCornerShape(15.dp)), contentAlignment=Alignment.Center) { Text("A", color=Green, fontSize=22.sp, fontWeight=FontWeight.Bold) }
                    }
                }
                when (selectedTab) {
                    "Today" -> {
                        item { AlphaCard {
                            Text("TODAY’S EXECUTION", color=Muted, fontSize=11.sp, fontWeight=FontWeight.Bold, letterSpacing=1.4.sp)
                            Row(verticalAlignment=Alignment.Bottom) { Text("$checked", color=Green, fontSize=36.sp, fontWeight=FontWeight.Bold); Text(" / ${dailyTasks.size} tasks completed", color=Muted, modifier=Modifier.padding(start=8.dp, bottom=7.dp)) }
                            LinearProgressIndicator(progress={checked.toFloat()/dailyTasks.size}, modifier=Modifier.fillMaxWidth().height(8.dp), color=Green, trackColor=Color(0xFF303943))
                            Text("Consistency beats intensity. Show up today.", color=Muted, fontSize=12.sp)
                        } }
                        item { AlphaCard {
                            Text("TODAY’S PERSONALITY CHALLENGE", color=Green, fontSize=11.sp, fontWeight=FontWeight.Bold, letterSpacing=1.sp)
                            Text(challenges[challengeIndex], color=Color.White, fontSize=17.sp, fontWeight=FontWeight.SemiBold)
                            Text("Complete it in a real conversation today, then tick it below.", color=Muted, fontSize=12.sp)
                            val ck = p.getBoolean("$key-challenge", false)
                            Row(verticalAlignment=Alignment.CenterVertically, modifier=Modifier.clickable { p.edit().putBoolean("$key-challenge", !ck).apply(); refresh++ }) {
                                Checkbox(checked=ck, onCheckedChange={p.edit().putBoolean("$key-challenge", it).apply(); refresh++}, colors=CheckboxDefaults.colors(checkedColor=Green))
                                Text(if(ck) "Challenge completed" else "Mark challenge complete", color=Color.White)
                            }
                        } }
                        item { Text("DAILY TASKS", color=Muted, fontSize=11.sp, fontWeight=FontWeight.Bold, letterSpacing=1.4.sp) }
                        items(dailyTasks.size) { index ->
                            val task = dailyTasks[index]
                            val isDone = p.getBoolean("$key-${task.id}", false)
                            AlphaCard {
                                Row(verticalAlignment=Alignment.CenterVertically) {
                                    Checkbox(checked=isDone, onCheckedChange={p.edit().putBoolean("$key-${task.id}", it).apply(); refresh++}, colors=CheckboxDefaults.colors(checkedColor=Green))
                                    Column(Modifier.weight(1f)) {
                                        Text(task.time, color=Green, fontSize=11.sp, fontWeight=FontWeight.Bold)
                                        Text(task.title, color=if(isDone) Muted else Color.White, fontWeight=FontWeight.SemiBold, fontSize=15.sp)
                                        Text(task.detail, color=Muted, fontSize=12.sp)
                                    }
                                    Text(task.category, color=Muted, fontSize=9.sp, fontWeight=FontWeight.Bold)
                                }
                            }
                        }
                    }
                    "Schedule" -> {
                        item { AlphaCard { Text("YOUR DEFAULT WEEKDAY", color=Green, fontSize=12.sp, fontWeight=FontWeight.Bold); Text("Built around your 9:30 AM–6:30 PM office hours and CFA priority.", color=Muted, fontSize=13.sp) } }
                        items(dailyTasks.size) { i -> val t=dailyTasks[i]; AlphaCard { Text(t.time, color=Green, fontSize=12.sp, fontWeight=FontWeight.Bold); Text(t.title, color=Color.White, fontSize=16.sp, fontWeight=FontWeight.SemiBold); Text(t.detail, color=Muted, fontSize=12.sp) } }
                        item { Text("Edit your preferred wake-up, gym and CFA timings in the project settings before building your personal APK.", color=Muted, fontSize=12.sp) }
                    }
                    "Growth" -> {
                        item { AlphaCard { Text("YOUR FOUR GROWTH PILLARS", color=Green, fontWeight=FontWeight.Bold); Text("Communication · Social confidence · Discipline · Influence", color=Color.White, fontSize=17.sp) } }
                        item { Text("WEEKLY CHALLENGE BANK", color=Muted, fontSize=11.sp, fontWeight=FontWeight.Bold) }
                        items(challenges.size) { i -> AlphaCard { Text("CHALLENGE ${i+1}", color=Green, fontSize=10.sp, fontWeight=FontWeight.Bold); Text(challenges[i], color=Color.White, fontSize=14.sp) } }
                    }
                    else -> {
                        val days = (0..6).map { offset -> Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -offset) } }
                        val history = days.map { d -> val date=SimpleDateFormat("yyyy-MM-dd", Locale.US).format(d.time); dailyTasks.count { p.getBoolean("$date-${it.id}", false) } }
                        item { AlphaCard { Text("LAST 7 DAYS", color=Green, fontWeight=FontWeight.Bold); Text("${history.sum()} / ${dailyTasks.size*7} task completions", color=Color.White, fontSize=25.sp, fontWeight=FontWeight.Bold); Text("Daily completion average: ${history.sum()*100/(dailyTasks.size*7)}%", color=Muted, fontSize=13.sp) } }
                        items(days.size) { i -> AlphaCard { val date=SimpleDateFormat("EEE, dd MMM", Locale.ENGLISH).format(days[i].time); Row(Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.SpaceBetween) { Text(date, color=Color.White); Text("${history[i]} / ${dailyTasks.size}", color=Green, fontWeight=FontWeight.Bold) }; LinearProgressIndicator(progress={history[i].toFloat()/dailyTasks.size}, modifier=Modifier.fillMaxWidth().padding(top=8.dp).height(6.dp), color=Green, trackColor=Color(0xFF303943)) } }
                        item { Text("Your records are stored locally on this phone. Clearing app data or uninstalling may erase them.", color=Muted, fontSize=12.sp) }
                    }
                }
                item { Text("Small actions. Repeated daily. Compounding results.", color=Muted, fontSize=11.sp, modifier=Modifier.fillMaxWidth().padding(top=8.dp), textAlign=androidx.compose.ui.text.style.TextAlign.Center) }
            }
        }
    }
}

@Composable
private fun AlphaCard(content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(18.dp)).padding(16.dp), verticalArrangement=Arrangement.spacedBy(9.dp), content=content)
}

data class ReminderSpec(val hour: Int, val minute: Int, val title: String, val body: String)

object ReminderScheduler {
    fun scheduleAll(context: Context) {
        val reminders = listOf(
            ReminderSpec(6, 40, "Morning launch", "Check today’s plan and start with intention."),
            ReminderSpec(7, 5, "CFA study block", "Your focused CFA session starts now."),
            ReminderSpec(8, 15, "Communication practice", "Practise speaking clearly for 10–15 minutes."),
            ReminderSpec(9, 25, "Office prep", "Choose one useful contribution for today."),
            ReminderSpec(19, 0, "Movement time", "Gym or physical activity. Keep the promise."),
            ReminderSpec(20, 30, "CFA revision", "Complete your evening CFA study block."),
            ReminderSpec(22, 15, "Daily review", "Tick your tasks and set tomorrow’s priority.")
        )
        reminders.forEachIndexed { index, item ->
            val hour = item.hour; val minute = item.minute; val title = item.title; val body = item.body
            val intent = Intent(context, ReminderReceiver::class.java).putExtra("title", title).putExtra("body", body).putExtra("id", index)
            val pi = PendingIntent.getBroadcast(context, index+100, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            val cal = Calendar.getInstance().apply { set(Calendar.HOUR_OF_DAY, hour); set(Calendar.MINUTE, minute); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0); if (timeInMillis <= System.currentTimeMillis()) add(Calendar.DAY_OF_YEAR, 1) }
            val alarm = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            if (Build.VERSION.SDK_INT >= 31 && !alarm.canScheduleExactAlarms()) alarm.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, cal.timeInMillis, pi)
            else alarm.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, cal.timeInMillis, pi)
        }
    }
}
