package com.ailuncher.app

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class AppEntry(val title: String, val packageName: String, val icon: Bitmap)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AiLauncherApp(
                loadApps = { installedApps() },
                launchApp = { packageName ->
                    packageManager.getLaunchIntentForPackage(packageName)?.let(::startActivity)
                },
                systemAction = { action ->
                    val intent = when (action) {
                        "phone" -> Intent(Intent.ACTION_DIAL)
                        "messages" -> Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_MESSAGING)
                        "camera" -> Intent("android.media.action.IMAGE_CAPTURE")
                        else -> null
                    }
                    intent?.let { runCatching { startActivity(it) } }
                }
            )
        }
    }

    private fun installedApps(): List<AppEntry> {
        val launcherIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        return packageManager.queryIntentActivities(launcherIntent, 0)
            .mapNotNull { item ->
                val title = item.loadLabel(packageManager)?.toString() ?: return@mapNotNull null
                AppEntry(title, item.activityInfo.packageName, item.loadIcon(packageManager).toBitmap())
            }
            .distinctBy { it.packageName }
            .sortedBy { it.title.lowercase(Locale.getDefault()) }
    }
}

private fun Drawable.toBitmap(): Bitmap {
    val w = intrinsicWidth.coerceAtLeast(1)
    val h = intrinsicHeight.coerceAtLeast(1)
    return Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888).also {
        val canvas = Canvas(it)
        setBounds(0, 0, canvas.width, canvas.height)
        draw(canvas)
    }
}

@Composable
private fun AiLauncherApp(
    loadApps: () -> List<AppEntry>,
    launchApp: (String) -> Unit,
    systemAction: (String) -> Unit
) {
    var apps by remember { mutableStateOf(emptyList<AppEntry>()) }
    var screen by remember { mutableStateOf("home") }
    var search by remember { mutableStateOf("") }
    var isDark by remember { mutableStateOf(true) }
    var accentIndex by remember { mutableIntStateOf(0) }
    var columns by remember { mutableIntStateOf(4) }
    var showClock by remember { mutableStateOf(true) }
    var showWeather by remember { mutableStateOf(true) }
    var compactLabels by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { apps = loadApps() }

    val accents = listOf(Color(0xFF9B6BFF), Color(0xFF20C9E8), Color(0xFFFFA94D), Color(0xFFFF5E9D))
    val accent = accents[accentIndex]
    val background = if (isDark) Color(0xFF090B18) else Color(0xFFF1F2FA)
    val foreground = if (isDark) Color.White else Color(0xFF17182A)
    val muted = if (isDark) Color(0xFFB7B9D0) else Color(0xFF666981)
    val filtered = apps.filter { it.title.contains(search, true) }

    MaterialTheme(colorScheme = if (isDark) darkColorScheme(primary = accent) else lightColorScheme(primary = accent)) {
        Box(
            Modifier.fillMaxSize()
                .background(Brush.verticalGradient(listOf(background, if (isDark) Color(0xFF17122E) else Color(0xFFE0E4FF), background)))
                .pointerInput(screen) {
                    detectHorizontalDragGestures(onHorizontalDrag = { _, drag ->
                        if (kotlin.math.abs(drag) > 18) {
                            if (drag < 0 && screen == "home") screen = "apps"
                            if (drag > 0 && screen == "apps") screen = "home"
                        }
                    })
                }
        ) {
            Box(Modifier.align(Alignment.TopEnd).size(240.dp).offset(80.dp, (-70).dp)
                .background(accent.copy(alpha = .25f), CircleShape).blur(75.dp))
            Box(Modifier.align(Alignment.BottomStart).size(220.dp).offset((-80).dp, 70.dp)
                .background(Color(0x5530B7E8), CircleShape).blur(75.dp))

            Column(
                Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Ai luncher", color = foreground, fontWeight = FontWeight.Black, fontSize = 19.sp)
                        Text("SMART • BEAUTIFUL • FAST", color = muted, fontSize = 9.sp, letterSpacing = 1.5.sp)
                    }
                    IconButton(onClick = { screen = "settings" }) {
                        Icon(Icons.Default.Settings, "الإعدادات", tint = foreground)
                    }
                    IconButton(onClick = { isDark = !isDark }) {
                        Icon(if (isDark) Icons.Default.LightMode else Icons.Default.DarkMode, "تبديل المظهر", tint = foreground)
                    }
                }

                when (screen) {
                    "settings" -> SettingsScreen(
                        foreground, muted, accent, isDark, { isDark = it },
                        accentIndex, { accentIndex = it }, columns, { columns = it },
                        showClock, { showClock = it }, showWeather, { showWeather = it },
                        compactLabels, { compactLabels = it }, onBack = { screen = "home" }
                    )
                    "apps" -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("كل التطبيقات", color = foreground, fontSize = 23.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            TextButton(onClick = { screen = "home" }) { Text("الرئيسية") }
                        }
                        OutlinedTextField(
                            value = search, onValueChange = { search = it },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text("ابحث عن تطبيق...") },
                            leadingIcon = { Icon(Icons.Default.Search, null) },
                            singleLine = true, shape = RoundedCornerShape(18.dp)
                        )
                        Spacer(Modifier.height(12.dp))
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(columns),
                            contentPadding = PaddingValues(bottom = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            items(filtered, key = { it.packageName }) { app ->
                                AppIcon(app, foreground, compactLabels) { launchApp(app.packageName) }
                            }
                        }
                    }
                    else -> {
                        if (showClock) {
                            Spacer(Modifier.height(20.dp))
                            Text(SimpleDateFormat("EEEE، d MMMM", Locale("ar")).format(Date()), color = muted, fontSize = 14.sp)
                            Text(SimpleDateFormat("hh:mm", Locale.getDefault()).format(Date()),
                                color = foreground, fontSize = 62.sp, fontWeight = FontWeight.ExtraLight)
                        }
                        Spacer(Modifier.height(18.dp))
                        if (showWeather) {
                            GlassPanel(Modifier.fillMaxWidth()) {
                                Row(Modifier.padding(17.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text("الطقس • عمّان", color = muted, fontSize = 12.sp)
                                        Text("أجواء جميلة", color = foreground, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                                        Text("اربط مزود طقس لعرض البيانات المباشرة", color = muted, fontSize = 10.sp)
                                    }
                                    Icon(Icons.Default.WbSunny, null, tint = Color(0xFFFFC857), modifier = Modifier.size(38.dp))
                                    Text("24°", color = foreground, fontSize = 31.sp)
                                }
                            }
                        }
                        Spacer(Modifier.height(20.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("تطبيقات مختارة", color = foreground, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            TextButton(onClick = { screen = "apps"; search = "" }) { Text("عرض الكل") }
                        }
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(columns),
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(18.dp)
                        ) {
                            items(apps.take(8), key = { it.packageName }) { app ->
                                AppIcon(app, foreground, compactLabels) { launchApp(app.packageName) }
                            }
                        }
                        GlassPanel(Modifier.fillMaxWidth()) {
                            Row(Modifier.fillMaxWidth().padding(vertical = 12.dp, horizontal = 8.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly) {
                                DockItem(Icons.Default.Phone, "الهاتف", Color(0xFF37D69A)) { systemAction("phone") }
                                DockItem(Icons.Default.Message, "الرسائل", Color(0xFF54B7FF)) { systemAction("messages") }
                                DockItem(Icons.Default.GridView, "التطبيقات", accent) { screen = "apps"; search = "" }
                                DockItem(Icons.Default.CameraAlt, "الكاميرا", Color(0xFFFFB45C)) { systemAction("camera") }
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Text("اسحب لليسار لفتح التطبيقات", color = muted, fontSize = 10.sp,
                            modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsScreen(
    fg: Color, muted: Color, accent: Color,
    dark: Boolean, setDark: (Boolean) -> Unit,
    accentIndex: Int, setAccent: (Int) -> Unit,
    columns: Int, setColumns: (Int) -> Unit,
    clock: Boolean, setClock: (Boolean) -> Unit,
    weather: Boolean, setWeather: (Boolean) -> Unit,
    compact: Boolean, setCompact: (Boolean) -> Unit,
    onBack: () -> Unit
) {
    Column(Modifier.fillMaxSize()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("الإعدادات والتخصيص", color = fg, fontSize = 22.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            TextButton(onClick = onBack) { Text("رجوع") }
        }
        androidx.compose.foundation.lazy.LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            item {
                GlassPanel(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Text("المظهر والثيمات", color = fg, fontWeight = FontWeight.Bold)
                        SettingSwitch("الوضع الداكن", "تبديل ألوان الواجهة", dark, setDark, fg, muted)
                        Spacer(Modifier.height(8.dp))
                        Text("لون الواجهة", color = muted, fontSize = 12.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.padding(top = 10.dp)) {
                            listOf(Color(0xFF9B6BFF), Color(0xFF20C9E8), Color(0xFFFFA94D), Color(0xFFFF5E9D)).forEachIndexed { i, color ->
                                Box(Modifier.size(34.dp).clip(CircleShape).background(color)
                                    .border(if (i == accentIndex) 3.dp else 0.dp, Color.White, CircleShape)
                                    .clickable { setAccent(i) })
                            }
                        }
                    }
                }
            }
            item {
                GlassPanel(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Text("الشاشة الرئيسية", color = fg, fontWeight = FontWeight.Bold)
                        SettingSwitch("إظهار الساعة", "الساعة والتاريخ", clock, setClock, fg, muted)
                        SettingSwitch("إظهار بطاقة الطقس", "بطاقة الطقس التجريبية", weather, setWeather, fg, muted)
                        SettingSwitch("أسماء مختصرة", "إخفاء أسماء التطبيقات الطويلة", compact, setCompact, fg, muted)
                        Spacer(Modifier.height(8.dp))
                        Text("عدد أعمدة التطبيقات", color = muted, fontSize = 12.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(3, 4, 5).forEach { count ->
                                FilterChip(selected = columns == count, onClick = { setColumns(count) },
                                    label = { Text("$count") })
                            }
                        }
                    }
                }
            }
            item {
                GlassPanel(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Text("الخصوصية والأداء", color = fg, fontWeight = FontWeight.Bold)
                        Text("لا يجمع هذا الإصدار بيانات شخصية ولا يرسل معلومات إلى خادم خارجي.",
                            color = muted, fontSize = 12.sp)
                        Text("لا توجد صلاحيات إضافية مطلوبة للميزات الحالية.",
                            color = muted, fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp))
                    }
                }
            }
            item {
                GlassPanel(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Text("حول التطبيق", color = fg, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text("Ai luncher", color = accent, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                        Text("الإصدار 2.0.0", color = muted, fontSize = 12.sp)
                        HorizontalDivider(Modifier.padding(vertical = 12.dp), color = Color.White.copy(alpha = .15f))
                        Text("المطور", color = muted, fontSize = 12.sp)
                        Text("khader abo salha", color = fg, fontWeight = FontWeight.SemiBold)
                        Text("البريد الإلكتروني", color = muted, fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
                        Text("mankhader@gmail.com", color = fg)
                        Text("واجهة تجريبية قابلة للتطوير والنشر بعد الاختبار.",
                            color = muted, fontSize = 11.sp, modifier = Modifier.padding(top = 10.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingSwitch(title: String, subtitle: String, checked: Boolean, onChange: (Boolean) -> Unit, fg: Color, muted: Color) {
    Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, color = fg, fontSize = 14.sp)
            Text(subtitle, color = muted, fontSize = 10.sp)
        }
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
private fun GlassPanel(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Box(
        modifier.shadow(16.dp, RoundedCornerShape(24.dp))
            .clip(RoundedCornerShape(24.dp))
            .background(Brush.linearGradient(listOf(Color(0x443F4B82), Color(0x221A1D38), Color(0x554F3B83))))
            .border(1.dp, Brush.linearGradient(listOf(Color(0x88FFFFFF), Color(0x224EBAFF))), RoundedCornerShape(24.dp))
    ) { content() }
}

@Composable
private fun AppIcon(app: AppEntry, foreground: Color, compact: Boolean, onClick: () -> Unit) {
    Column(Modifier.fillMaxWidth().clickable(onClick = onClick), horizontalAlignment = Alignment.CenterHorizontally) {
        Image(app.icon.asImageBitmap(), app.title,
            Modifier.size(54.dp).shadow(12.dp, RoundedCornerShape(17.dp)).clip(RoundedCornerShape(17.dp)))
        if (!compact) {
            Spacer(Modifier.height(6.dp))
            Text(app.title, color = foreground, fontSize = 10.sp, maxLines = 1, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun DockItem(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, tint: Color, onClick: () -> Unit) {
    Column(Modifier.clickable(onClick = onClick), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(47.dp).shadow(9.dp, RoundedCornerShape(16.dp))
            .background(Brush.linearGradient(listOf(tint.copy(alpha = .35f), Color(0x33252A50))), RoundedCornerShape(16.dp))
            .border(1.dp, tint.copy(alpha = .55f), RoundedCornerShape(16.dp)), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = tint, modifier = Modifier.size(23.dp))
        }
        Spacer(Modifier.height(4.dp))
        Text(title, color = Color(0xFFBFC2D8), fontSize = 9.sp)
    }
}
