package com.detox.launcher

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*

val Neon = Color(0xFF22E58A); val Violet = Color(0xFF8B6CFF); val Cyan = Color(0xFF22D3EE)
val Pink = Color(0xFFFF5DA2); val Orange = Color(0xFFFF9A3D); val Danger = Color(0xFFFF6B6F)
val Bg = Color(0xFF070B14); val Card = Color(0xFF0E1626); val Card2 = Color(0xFF16223A)
val Ink = Color(0xFFF4F7FF); val Muted = Color(0xFF9AA8C3); val Line = Color(0xFF22314F); val OnAccent = Color(0xFF04150C)
var Sora: FontFamily = FontFamily.SansSerif
fun loadSora(c: Context) {
    try {
        val f = java.io.File(c.cacheDir, "sora.ttf")
        if (!f.exists()) {
            val raw = c.assets.open("sora.ttf.b64").bufferedReader().readText()
            f.writeBytes(android.util.Base64.decode(raw, android.util.Base64.DEFAULT))
        }
        android.graphics.Typeface.createFromFile(f)?.let { Sora = FontFamily(it) }
    } catch (e: Exception) { /* mantem SansSerif */ }
}
fun wallpaperBrush(name: String): Brush = when(name) {
    "noite roxa" -> Brush.linearGradient(0f to Color(0xFF1A0533), .55f to Color(0xFF4C1D95), 1f to Color(0xFF0F172A))
    "oceano" -> Brush.linearGradient(0f to Color(0xFF012A4A), .55f to Color(0xFF01497C), 1f to Color(0xFF0277BD))
    "preto" -> Brush.verticalGradient(listOf(Color(0xFF000000), Color(0xFF111827)))
    "por do sol" -> Brush.linearGradient(0f to Color(0xFF431407), .5f to Color(0xFF9A3412), 1f to Color(0xFF831843))
    else -> Brush.linearGradient(0f to Color(0xFF0A4A34), .55f to Color(0xFF071426), 1f to Color(0xFF34165E))
}
val BgBrush = wallpaperBrush("lago")
@Composable fun NeonBackground(content: @Composable BoxScope.() -> Unit) {
    val c = LocalContext.current
    Box(Modifier.fillMaxSize().background(wallpaperBrush(Store.getStr(c, "theme", "lago")))) { content() }
}

data class AppInfo(val label: String, val pkg: String)

fun installedApps(c: Context): List<AppInfo> {
    val pm = c.packageManager
    val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
    return pm.queryIntentActivities(intent, 0)
        .map { AppInfo(it.loadLabel(pm).toString(), it.activityInfo.packageName) }
        .filter { it.pkg != c.packageName }.distinctBy { it.pkg }.sortedBy { it.label.lowercase() }
}
fun launch(c: Context, pkg: String) {
    c.packageManager.getLaunchIntentForPackage(pkg)?.let {
        it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); c.startActivity(it)
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        loadSora(this)
        setContent { MaterialTheme(colorScheme = darkColorScheme(primary = Neon, onPrimary = OnAccent, background = Bg, surface = Card, onSurface = Ink, outline = Line)) { App() } }
    }
}

class BlockActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        loadSora(this)
        val profile = intent.getStringExtra("profile") ?: ""
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(primary = Neon, onPrimary = OnAccent, background = Bg, surface = Card, onSurface = Ink, outline = Line)) {
                var left by remember { mutableStateOf("") }
                LaunchedEffect(Unit) { while (true) {
                    val ms = Store.activeUntil(this@BlockActivity) - System.currentTimeMillis()
                    if (ms <= 0) { finish(); break }
                    left = "%02d:%02d:%02d".format(ms/3600000, ms/60000%60, ms/1000%60); delay(1000)
                } }
                Column(Modifier.fillMaxSize().background(BgBrush).padding(32.dp),
                    verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Outlined.Lock, null, tint = Danger, modifier = Modifier.size(56.dp))
                    Text("Detox ativo", color = Ink, fontSize = 30.sp, fontWeight = FontWeight.Bold)
                    Text("Perfil: $profile", color = Cyan, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
                    Text("Falta $left", color = Ink, fontSize = 22.sp)
                    Spacer(Modifier.height(24.dp))
                    Button(onClick = { startActivity(Intent(this@BlockActivity, MainActivity::class.java)) }) { Text("Voltar à tela inicial") }
                }
            }
        }
    }
    @Deprecated("Deprecated") override fun onBackPressed() { /* não volta pro app bloqueado */ }
}

@Composable fun App() {
    val c = LocalContext.current
    var screen by remember { mutableStateOf("home") }
    var profileEdit by remember { mutableStateOf<String?>(null) }
    when {
        profileEdit != null -> ProfileEditor(profileEdit!!) { profileEdit = null }
        screen == "home" -> Home { screen = "settings" }
        screen == "settings" -> SettingsMenu(
            back = { screen = "home" },
            open = { screen = it })
        screen == "start" -> StartDetox { screen = "settings" }
        screen == "profiles" -> Profiles(back = { screen = "settings" }, edit = { profileEdit = it })
        screen == "strict" -> StrictSettings { screen = "settings" }
        screen == "appearance" -> Appearance { screen = "settings" }
        screen == "behavior" -> Behavior { screen = "settings" }
        screen == "gestures" -> Gestures { screen = "settings" }
        screen == "help" -> Help { screen = "settings" }
    }
}

@Composable fun TopBar(title: String, back: () -> Unit, icon: ImageVector = Icons.Outlined.Settings, iconColor: Color = Cyan, backLabel: String = "Tela inicial", subtitle: String = "") {
    Column(Modifier.fillMaxWidth()) {
        Row(Modifier.background(Card, RoundedCornerShape(50)).clickable { back() }.padding(start = 12.dp, end = 20.dp, top = 10.dp, bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.ArrowBack, null, tint = Ink, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(6.dp)); Text(backLabel, color = Ink, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, fontFamily = Sora)
        }
        Spacer(Modifier.height(20.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = iconColor, modifier = Modifier.size(36.dp)); Spacer(Modifier.width(12.dp))
            Text(title, color = Ink, fontSize = 36.sp, fontWeight = FontWeight.ExtraBold, fontFamily = Sora, lineHeight = 40.sp)
        }
        if (subtitle.isNotEmpty()) { Spacer(Modifier.height(8.dp)); Text(subtitle, color = Muted, fontSize = 18.sp) }
        Spacer(Modifier.height(24.dp))
    }
}
@Composable fun Page(title: String, back: () -> Unit, icon: ImageVector = Icons.Outlined.Settings, iconColor: Color = Cyan, subtitle: String = "", content: @Composable ColumnScope.() -> Unit) {
    Box(Modifier.fillMaxSize().background(Bg)) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 64.dp)) {
            TopBar(title, back, icon, iconColor, "Configurações", subtitle); content()
        }
    }
}
@Composable fun SectionTitle(text: String) {
    Text(text.uppercase(), color = Muted, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, fontFamily = Sora, letterSpacing = 1.sp)
    Spacer(Modifier.height(10.dp))
}
@Composable fun MenuCard(content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxWidth().background(Card, RoundedCornerShape(24.dp)), content = content)
}
@Composable fun MenuRow(title: String, subtitle: String, icon: ImageVector = Icons.Outlined.GridView, iconBg: Color = Cyan, iconTint: Color = OnAccent, divider: Boolean = false, onClick: () -> Unit) {
    Column {
        if (divider) Box(Modifier.fillMaxWidth().height(1.dp).background(Line))
        Row(Modifier.fillMaxWidth().clickable { onClick() }.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(48.dp).background(iconBg, RoundedCornerShape(16.dp)), contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = iconTint, modifier = Modifier.size(26.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, color = Ink, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, fontFamily = Sora)
                Text(subtitle, color = Muted, fontSize = 16.sp)
            }
            Icon(Icons.Outlined.ChevronRight, null, tint = Muted, modifier = Modifier.size(26.dp))
        }
    }
}
@Composable fun ToggleRow(title: String, subtitle: String, key: String, def: Boolean = false, icon: ImageVector = Icons.Outlined.Tune, danger: Boolean = false) {
    val c = LocalContext.current
    var v by remember { mutableStateOf(Store.getBool(c, key, def)) }
    Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(44.dp).background(if (v) Cyan else Card2, RoundedCornerShape(16.dp)), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = if (v) OnAccent else Muted, modifier = Modifier.size(24.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = Ink, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, fontFamily = Sora)
            if (subtitle.isNotEmpty()) Text(subtitle, color = Muted, fontSize = 16.sp)
        }
        Switch(checked = v, onCheckedChange = { v = it; Store.putBool(c, key, it) },
            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = if (danger) Danger else Neon, uncheckedThumbColor = Muted, uncheckedTrackColor = Card2, uncheckedBorderColor = Card2))
    }
}
@Composable fun OptionCard(content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxWidth().background(Card, RoundedCornerShape(24.dp)).padding(20.dp), content = content)
}
@Composable fun SimField(value: String, onValue: (String) -> Unit, label: String, modifier: Modifier = Modifier, enabled: Boolean = true) {
    OutlinedTextField(value, onValue, label = { Text(label) }, modifier = modifier.fillMaxWidth(), enabled = enabled, singleLine = true,
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = Card2, unfocusedContainerColor = Card2, disabledContainerColor = Card2, focusedBorderColor = Cyan, unfocusedBorderColor = Line, focusedTextColor = Ink, unfocusedTextColor = Ink, focusedLabelColor = Cyan, unfocusedLabelColor = Muted))
}

// Ícones exatamente como na simulação: quadrado de cor sólida chapada, raio 16dp,
// glifo branco de contorno. Apps fora do catálogo mantêm a letra branca no mesmo
// quadrado, pra qualquer app novo entrar no visual sem quebrar a identidade.
data class IconSpec(val color: Color, val icon: ImageVector?)
fun iconSpec(app: AppInfo): IconSpec {
    val k = (app.label + " " + app.pkg).lowercase()
    fun has(vararg words: String) = words.any { k.contains(it) }
    return when {
        has("whatsapp") -> IconSpec(Color(0xFF1EB85C), Icons.Outlined.ChatBubbleOutline)
        has("instagram") -> IconSpec(Color(0xFFE63D8F), Icons.Outlined.CameraAlt)
        has("tiktok", "tik tok") -> IconSpec(Color(0xFF3A3F5C), Icons.Outlined.MusicNote)
        has("youtube") -> IconSpec(Color(0xFFE62117), Icons.Outlined.PlayArrow)
        has("chrome") -> IconSpec(Color(0xFF2F7DE1), Icons.Outlined.Language)
        has("hyper") -> IconSpec(Color(0xFF6D4AFF), Icons.Outlined.Explore)
        has("telefone", "phone", "dialer") -> IconSpec(Color(0xFF00A86B), Icons.Outlined.Phone)
        has("relógio", "relogio", "clock") -> IconSpec(Color(0xFF5B5BD6), Icons.Outlined.AccessTime)
        has("notas", "notes", "notebook") -> IconSpec(Color(0xFFF2A007), Icons.Outlined.NoteAlt)
        has("música", "musica", "music", "spotify") -> IconSpec(Color(0xFFF2760A), Icons.Outlined.MusicNote)
        has("câmera", "camera") -> IconSpec(Color(0xFF33415E), Icons.Outlined.PhotoCamera)
        has("galeria", "gallery", "fotos", "photos") -> IconSpec(Color(0xFF9B51E0), Icons.Outlined.Image)
        has("e-mail", "email", "gmail", "mail") -> IconSpec(Color(0xFFD93025), Icons.Outlined.MailOutline)
        has("mapas", "maps", "map") -> IconSpec(Color(0xFF0AA67A), Icons.Outlined.Place)
        has("banco", "bank") -> IconSpec(Color(0xFF7C3AED), Icons.Outlined.AccountBalance)
        has("jogos", "games", "game") -> IconSpec(Color(0xFF0EA5B7), Icons.Outlined.SportsEsports)
        has("ajustes", "configurações", "configuracoes", "settings") -> IconSpec(Color(0xFF475569), Icons.Outlined.Settings)
        has("mensagens", "messages", "sms") -> IconSpec(Color(0xFF1EB85C), Icons.Outlined.ChatBubbleOutline)
        else -> IconSpec(iconColor(app.pkg), null)
    }
}
val IconPalette = listOf(
    Color(0xFF22E58A), Color(0xFF22D3EE), Color(0xFF8B6CFF), Color(0xFFFF5DA2),
    Color(0xFFFF9A3D), Color(0xFF2F7DE1), Color(0xFF0AA67A), Color(0xFF7C3AED),
    Color(0xFFE63D8F), Color(0xFF0EA5B7)
)
fun iconColor(pkg: String): Color = IconPalette[Math.floorMod(pkg.hashCode(), IconPalette.size)]

@Composable fun AppIcon(app: AppInfo, size: Int = 52) {
    val spec = iconSpec(app)
    Box(Modifier.size(size.dp).background(spec.color, RoundedCornerShape(16.dp)), contentAlignment = Alignment.Center) {
        if (spec.icon != null) Icon(spec.icon, null, tint = Color.White, modifier = Modifier.size((size * 28 / 52).dp))
        else Text(app.label.take(1).uppercase(), color = Ink, fontSize = (size * 28 / 52).sp, fontWeight = FontWeight.ExtraBold, fontFamily = Sora)
    }
}
@Composable fun SettingsIcon(size: Int = 52) {
    Box(Modifier.size(size.dp).background(Color(0xFF475569), RoundedCornerShape(16.dp)), contentAlignment = Alignment.Center) {
        Icon(Icons.Outlined.Settings, null, tint = Color.White, modifier = Modifier.size((size * 28 / 52).dp))
    }
}

fun dockApps(c: Context, apps: List<AppInfo>): List<AppInfo> {
    fun find(vararg words: String) = apps.firstOrNull { a -> words.any { (a.label + " " + a.pkg).lowercase().contains(it) } }
    val picks = listOfNotNull(
        find("telefone", "phone", "dialer"),
        find("whatsapp"),
        find("câmera", "camera"),
        find("hyper")
    ).distinctBy { it.pkg }
    return if (picks.isNotEmpty()) picks else apps.take(4)
}

@OptIn(ExperimentalFoundationApi::class)
@Composable fun Home(openSettings: () -> Unit) {
    val c = LocalContext.current
    val apps = remember { installedApps(c) }
    var query by remember { mutableStateOf("") }
    var now by remember { mutableStateOf(Date()) }
    LaunchedEffect(Unit) { while (true) { now = Date(); delay(1000) } }
    val active = Store.activeProfile(c)
    val allowed = Store.allowedPackages(c)
    val cols = Store.getInt(c, "grid_cols", 4).coerceIn(3, 5)
    val iconSize = Store.getInt(c, "icon_size", 52)
    val showNames = Store.getBool(c, "show_names", true)
    val visible = apps.filter { active == null || allowed.contains(it.pkg) }
    val dock = remember(visible) { dockApps(c, visible) }
    val perPage = cols * 5
    val pages = visible.chunked(perPage).ifEmpty { listOf(emptyList()) }
    val pager = rememberPagerState(pageCount = { pages.size })

    @Composable fun AppCell(app: AppInfo) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.clickable { launch(c, app.pkg) }) {
            AppIcon(app, iconSize)
            if (showNames) Text(app.label, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1)
        }
    }
    @Composable fun SearchBar() {
        Row(Modifier.fillMaxWidth().background(Color.White.copy(alpha = .15f), RoundedCornerShape(50)).padding(horizontal = 16.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.Search, null, tint = Color.White.copy(alpha = .7f), modifier = Modifier.size(20.dp))
            TextField(query, { query = it }, placeholder = { Text("Buscar app", color = Color.White.copy(alpha = .6f), fontSize = 18.sp, fontWeight = FontWeight.SemiBold) },
                modifier = Modifier.weight(1f), singleLine = true,
                textStyle = TextStyle(color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold),
                colors = TextFieldDefaults.colors(focusedContainerColor = Color.Transparent, unfocusedContainerColor = Color.Transparent, focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent, cursorColor = Color.White))
            if (query.isNotEmpty()) Box(Modifier.size(36.dp).background(Color.White.copy(alpha = .15f), RoundedCornerShape(50)).clickable { query = "" }, contentAlignment = Alignment.Center) {
                Icon(Icons.Outlined.Close, null, tint = Color.White, modifier = Modifier.size(18.dp))
            }
        }
    }

    NeonBackground { Column(Modifier.fillMaxSize().padding(start = 20.dp, end = 20.dp, top = 12.dp)) {
        if (Store.getBool(c, "show_clock", true)) {
            Spacer(Modifier.height(12.dp))
            Text(SimpleDateFormat("EEEE, d 'de' MMMM", Locale("pt", "BR")).format(now).replaceFirstChar { it.titlecase(Locale("pt", "BR")) },
                color = Color.White.copy(alpha = .75f), fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Text(SimpleDateFormat("HH:mm", Locale.getDefault()).format(now),
                color = Color.White, fontSize = 48.sp, fontWeight = FontWeight.ExtraBold, fontFamily = Sora, lineHeight = 48.sp)
        }
        if (Store.getBool(c, "show_search", true)) { Spacer(Modifier.height(12.dp)); SearchBar() }
        Spacer(Modifier.height(16.dp))
        if (query.isNotEmpty()) {
            val results = visible.filter { it.label.contains(query, ignoreCase = true) }
            LazyVerticalGrid(GridCells.Fixed(cols), Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(results) { app -> AppCell(app) }
            }
        } else {
            HorizontalPager(state = pager, modifier = Modifier.weight(1f)) { page ->
                val pageApps = pages.getOrElse(page) { emptyList() }
                LazyVerticalGrid(GridCells.Fixed(cols), Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(12.dp),
                    userScrollEnabled = false) {
                    items(pageApps) { app -> AppCell(app) }
                    if (page == pages.lastIndex) item {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.clickable { openSettings() }) {
                            SettingsIcon(iconSize)
                            if (showNames) Text("Ajustes", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                    }
                }
            }
            if (pages.size > 1) Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.Center) {
                repeat(pages.size) { i ->
                    Box(Modifier.padding(horizontal = 4.dp).size(if (i == pager.currentPage) 8.dp else 6.dp)
                        .background(if (i == pager.currentPage) Color.White else Color.White.copy(alpha = .35f), RoundedCornerShape(50)))
                }
            }
        }
        if (Store.getBool(c, "show_dock", true)) {
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth().background(Color.White.copy(alpha = .10f), RoundedCornerShape(28.dp)).padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceAround, verticalAlignment = Alignment.CenterVertically) {
                dock.forEach { app ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.clickable { launch(c, app.pkg) }) {
                        AppIcon(app, iconSize)
                        if (showNames) Text(app.label, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    } }
}

@Composable fun SettingsMenu(back: () -> Unit, open: (String) -> Unit) {
    val c = LocalContext.current
    val active = Store.activeProfile(c)
    Box(Modifier.fillMaxSize().background(Bg)) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 64.dp)) {
            TopBar("Configurações", back, Icons.Outlined.Settings, Cyan, "Tela inicial", "O detox mora aqui dentro, pra tela inicial ficar limpa.")
            SectionTitle("Detox")
            MenuCard {
                MenuRow(if (active != null) "Detox ativo" else "Iniciar detox", if (active != null) "Perfil $active em andamento" else "Escolher perfil e duração", Icons.Outlined.Timer, Neon, OnAccent) { open("start") }
                MenuRow("Perfis de apps permitidos", "Apps, dias e horários dentro do perfil", Icons.Outlined.GridView, Violet, Color.White, true) { open("profiles") }
                MenuRow("Modo rigoroso", "Geral, com configurações avançadas", Icons.Outlined.Whatshot, Danger, Color.White, true) { open("strict") }
            }
            Spacer(Modifier.height(28.dp)); SectionTitle("Launcher")
            MenuCard {
                MenuRow("Aparência", "Papel de parede, grade e ícones", Icons.Outlined.Palette, Cyan, OnAccent) { open("appearance") }
                MenuRow("Tela inicial", "Relógio, busca, nomes e dock", Icons.Outlined.GridView, Cyan, OnAccent, true) { open("behavior") }
                MenuRow("Gestos", "Deslizar e dois toques", Icons.Outlined.PanTool, Cyan, OnAccent, true) { open("gestures") }
                MenuRow("Comportamento", "Esconder bloqueados e modo rápido", Icons.Outlined.Tune, Cyan, OnAccent, true) { open("behavior") }
            }
            Spacer(Modifier.height(28.dp)); SectionTitle("Ajuda")
            MenuCard {
                MenuRow("Ativação e desempenho", "Tela inicial padrão e super permissões", Icons.Outlined.HelpOutline, Card2, Cyan) { open("help") }
            }
            Spacer(Modifier.height(28.dp))
            Text("Detox Launcher", color = Muted, fontSize = 14.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
        }
    }
}

@Composable fun StartDetox(back: () -> Unit) {
    val c = LocalContext.current
    val profiles = remember { Store.profiles(c) }
    var selected by remember { mutableStateOf(profiles.firstOrNull()?.name ?: "") }
    var minutes by remember { mutableStateOf(30) }
    val active = Store.activeProfile(c)
    Page("Iniciar detox", back, Icons.Outlined.Timer, Neon, "Escolha o perfil e por quanto tempo.") {
        if (active != null) {
            Text("Detox ativo: $active", color = Neon, fontSize = 20.sp)
            if (Store.activeStrict(c)) {
                Text("Modo rigoroso: encerrar exige o ritual de saída.", color = Ink)
                StrictExit { back() }
            } else {
                Button(onClick = { Store.stopDetox(c); back() }) { Text("Encerrar detox") }
            }
        } else {
            Text("Perfil", color = Ink, fontSize = 18.sp)
            profiles.forEach { p ->
                Row(Modifier.fillMaxWidth().clickable { selected = p.name }.padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected == p.name, { selected = p.name })
                    Text(p.name, color = Ink, fontSize = 18.sp)
                }
            }
            Text("Duração", color = Ink, fontSize = 18.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(5, 15, 30, 60, 120, 240).forEach { m ->
                    FilterChip(minutes == m, { minutes = m }, label = { Text(if (m < 60) "${m}min" else "${m/60}h") })
                }
            }
            Spacer(Modifier.height(20.dp))
            Button(onClick = {
                val strict = Store.getStr(c, "strict_mode", "choose") == "always" ||
                    (Store.getStr(c, "strict_mode", "choose") == "choose" && Store.getBool(c, "strict_next", false))
                Store.startDetox(c, selected, minutes, strict); back()
            }, Modifier.fillMaxWidth()) { Text("Iniciar") }
        }
    }
}

@Composable fun StrictExit(done: () -> Unit) {
    val c = LocalContext.current
    var phrase by remember { mutableStateOf("") }
    var held by remember { mutableStateOf(false) }
    var cooldownEnd by remember { mutableStateOf(0L) }
    var tick by remember { mutableStateOf(0) }
    LaunchedEffect(cooldownEnd) { while (cooldownEnd > System.currentTimeMillis()) { delay(500); tick++ } }
    val target = Store.getStr(c, "strict_phrase", "eu quero sair do detox")
    val coolSec = Store.getInt(c, "strict_cooldown", 60)
    Column {
        Text("Reza braba", color = Violet, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Button(onClick = { held = true; cooldownEnd = System.currentTimeMillis() + coolSec * 1000L },
            enabled = !held) { Text(if (held) "Segurado ✓" else "1 · Segurar e confirmar") }
        SimField(phrase, { phrase = it }, "2 · Digite: $target")
        val remaining = ((cooldownEnd - System.currentTimeMillis()) / 1000).coerceAtLeast(0)
        Text("3 · Resfriamento: ${remaining}s", color = Ink)
        Button(onClick = { Store.stopDetox(c); done() },
            enabled = held && phrase.trim() == target && remaining == 0L && cooldownEnd > 0,
            modifier = Modifier.fillMaxWidth()) { Text("Encerrar mesmo assim") }
    }
}

@Composable fun Profiles(back: () -> Unit, edit: (String) -> Unit) {
    val c = LocalContext.current
    val profiles = remember { Store.profiles(c) }
    var newName by remember { mutableStateOf("") }
    Page("Perfis", back, Icons.Outlined.GridView, Violet, "Apps permitidos, dias e horários dentro de cada perfil.") {
        MenuCard { profiles.forEachIndexed { i, p ->
            MenuRow(p.name, "${p.apps.size} apps · ${p.schedules.joinToString { it.days + " " + it.start }}", Icons.Outlined.GridView, Violet, Color.White, i > 0) { edit(p.name) }
        } }
        Spacer(Modifier.height(12.dp))
        SimField(newName, { newName = it }, "Novo perfil")
        Button(onClick = {
            if (newName.isNotBlank()) { profiles.add(Profile(newName.trim())); Store.saveProfiles(c, profiles); newName = "" }
        }) { Text("Adicionar perfil") }
    }
}

@Composable fun ProfileEditor(name: String, back: () -> Unit) {
    val c = LocalContext.current
    val profiles = remember { Store.profiles(c) }
    val profile = profiles.first { it.name == name }
    val apps = remember { installedApps(c) }
    var query by remember { mutableStateOf("") }
    var refresh by remember { mutableStateOf(0) }
    val locked = Store.activeStrict(c)
    Page(name, back, Icons.Outlined.GridView, Violet) {
        if (locked) Text("🔒 Edições bloqueadas pelo modo rigoroso.", color = Violet, fontSize = 17.sp)
        Text("Apps permitidos", color = Ink, fontWeight = FontWeight.ExtraBold, fontFamily = Sora, fontSize = 18.sp)
        SimField(query, { query = it }, "Buscar app")
        apps.filter { query.isEmpty() || it.label.contains(query, true) }.take(60).forEach { app ->
            Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(app.label, color = Ink, modifier = Modifier.weight(1f), fontSize = 17.sp)
                Switch(checked = profile.apps.contains(app.pkg), enabled = !locked, onCheckedChange = {
                    if (it) profile.apps.add(app.pkg) else profile.apps.remove(app.pkg)
                    Store.saveProfiles(c, profiles); refresh++
                })
            }
        }
        Spacer(Modifier.height(16.dp))
        Text("Dias e horários", color = Ink, fontWeight = FontWeight.ExtraBold, fontFamily = Sora, fontSize = 18.sp)
        profile.schedules.forEachIndexed { i, s ->
            Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("${s.days} · ${s.start} · ${s.durationMin}min", color = Ink, modifier = Modifier.weight(1f))
                Switch(checked = s.enabled, enabled = !locked, onCheckedChange = {
                    profile.schedules[i] = s.copy(enabled = it); Store.saveProfiles(c, profiles); refresh++
                })
            }
        }
        var days by remember { mutableStateOf("Todos os dias") }
        var start by remember { mutableStateOf("08:00") }
        var dur by remember { mutableStateOf("60") }
        SimField(days, { days = it }, "Dias (ex.: Seg Qua Sex)", enabled = !locked)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SimField(start, { start = it }, "Início", Modifier.weight(1f), !locked)
            SimField(dur, { dur = it }, "Minutos", Modifier.weight(1f), !locked)
        }
        Button(onClick = {
            profile.schedules.add(Schedule(days, start, dur.toIntOrNull() ?: 60))
            Store.saveProfiles(c, profiles); refresh++
        }, enabled = !locked) { Text("Adicionar horário") }
        Spacer(Modifier.height(32.dp))
    }
}

@Composable fun StrictSettings(back: () -> Unit) {
    val c = LocalContext.current
    var mode by remember { mutableStateOf(Store.getStr(c, "strict_mode", "choose")) }
    var phrase by remember { mutableStateOf(Store.getStr(c, "strict_phrase", "eu quero sair do detox")) }
    Page("Modo rigoroso", back, Icons.Outlined.Whatshot, Danger, "Geral, pra tudo. Só desativa com reza braba.") {
        Text("1 · Quando ele vale", color = Ink, fontWeight = FontWeight.ExtraBold, fontFamily = Sora, fontSize = 18.sp)
        listOf("always" to "Sempre ligado", "choose" to "Escolher ao iniciar", "off" to "Desligado").forEach { (v, label) ->
            Row(Modifier.fillMaxWidth().clickable { mode = v; Store.putStr(c, "strict_mode", v) }.padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically) {
                RadioButton(mode == v, { mode = v; Store.putStr(c, "strict_mode", v) })
                Text(label, color = Ink, fontSize = 17.sp)
            }
        }
        ToggleRow("Rigoroso na próxima sessão", "", "strict_next")
        Text("2 · Ritual de saída", color = Ink, fontWeight = FontWeight.ExtraBold, fontFamily = Sora, fontSize = 18.sp)
        ToggleRow("Segurar o botão", "Etapa 1 da reza braba", "strict_hold", true)
        SimField(phrase, { phrase = it; Store.putStr(c, "strict_phrase", it) }, "Frase pra digitar na mão")
        ToggleRow("Esperar o resfriamento", "60 segundos antes de sair", "strict_cooldown_on", true)
        Text("3 · Travas", color = Ink, fontWeight = FontWeight.ExtraBold, fontFamily = Sora, fontSize = 18.sp)
        ToggleRow("Bloquear edições no detox", "Perfil, dias, horários e apps", "strict_lock_edits", true)
        ToggleRow("Sem saída antes da hora", "Opção extrema", "strict_no_exit")
        Text("4 · Configurações avançadas", color = Ink, fontWeight = FontWeight.ExtraBold, fontFamily = Sora, fontSize = 18.sp)
        Text("Sem todas, o rigoroso não tranca de verdade.", color = Muted)
        AdvRow("Acessibilidade", "Enxerga o app aberto e tampa os bloqueados", "adv_accessibility") {
            c.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        AdvRow("Sobrepor outros apps", "Tela de bloqueio por cima", "adv_overlay") {
            c.startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + c.packageName))) }
        AdvRow("Acesso de uso", "Sabe quanto tempo cada app foi usado", "adv_usage") {
            c.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)) }
        AdvRow("Administrador do dispositivo", "Impede desinstalar fácil", "adv_admin") {
            val dpm = c.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
            c.startActivity(Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN).apply {
                putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, ComponentName(c, AdminReceiver::class.java))
                putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION, "Proteger o modo rigoroso do Detox")
            }) }
        AdvRow("Bateria sem restrição", "Não deixa o sistema matar o detox", "adv_battery") {
            c.startActivity(Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, Uri.parse("package:" + c.packageName))) }
        AdvRow("Bloquear Configurações no detox", "Fecha a brecha de desligar a acessibilidade", "adv_block_settings") {}
        AdvRow("Voltar ao ligar o celular", "Sessão continua depois de reiniciar", "adv_boot") {}
        Spacer(Modifier.height(32.dp))
    }
}
@Composable fun AdvRow(title: String, subtitle: String, key: String, open: () -> Unit) {
    val c = LocalContext.current
    var v by remember { mutableStateOf(Store.getBool(c, key, false)) }
    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f).clickable { open() }) {
            Text(title, color = Ink, fontSize = 17.sp)
            Text(subtitle, color = Muted, fontSize = 13.sp)
        }
        Switch(checked = v, onCheckedChange = { v = it; Store.putBool(c, key, it); if (it) open() })
    }
}

@Composable fun Segmented(options: List<Pair<String, String>>, selected: String, onPick: (String) -> Unit) {
    Row(Modifier.fillMaxWidth().background(Card2, RoundedCornerShape(50)).padding(6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { (value, label) ->
            Box(Modifier.weight(1f).background(if (selected == value) Cyan else Color.Transparent, RoundedCornerShape(50))
                .clickable { onPick(value) }.padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                Text(label, color = if (selected == value) OnAccent else Muted, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, fontFamily = Sora)
            }
        }
    }
}
@Composable fun Appearance(back: () -> Unit) {
    val c = LocalContext.current
    var cols by remember { mutableStateOf(Store.getInt(c, "grid_cols", 4)) }
    var iconSize by remember { mutableStateOf(Store.getInt(c, "icon_size", 52)) }
    var theme by remember { mutableStateOf(Store.getStr(c, "theme", "lago")) }
    val wallpapers = listOf("lago" to "Lago verde", "noite roxa" to "Noite roxa", "oceano" to "Oceano", "preto" to "Preto puro", "por do sol" to "Pôr do sol")
    Page("Aparência", back, Icons.Outlined.Palette, Cyan, "Papel de parede, grade e ícones.") {
        // Prévia miniatura da tela inicial, igual à simulação
        Column(Modifier.fillMaxWidth().border(2.dp, Line, RoundedCornerShape(28.dp)).background(wallpaperBrush(theme), RoundedCornerShape(28.dp)).padding(16.dp)) {
            Text("16:16", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, fontFamily = Sora)
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth().background(Color.White.copy(alpha = .15f), RoundedCornerShape(50)).padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Search, null, tint = Color.White.copy(alpha = .7f), modifier = Modifier.size(14.dp)); Spacer(Modifier.width(6.dp))
                Text("Buscar app", color = Color.White.copy(alpha = .7f), fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.height(12.dp))
            val preview = listOf(AppInfo("WhatsApp", "com.whatsapp"), AppInfo("Instagram", "com.instagram"), AppInfo("YouTube", "com.youtube"), AppInfo("Hyper", "com.hyper.browser"))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                preview.forEach { app -> Column(horizontalAlignment = Alignment.CenterHorizontally) { AppIcon(app, iconSize / 2); Text(app.label, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold) } }
            }
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth().background(Color.White.copy(alpha = .10f), RoundedCornerShape(16.dp)).padding(8.dp), horizontalArrangement = Arrangement.SpaceAround) {
                listOf(AppInfo("Telefone", "phone"), AppInfo("WhatsApp", "com.whatsapp"), AppInfo("Câmera", "camera"), AppInfo("Hyper", "com.hyper.browser")).forEach { AppIcon(it, iconSize / 2) }
            }
        }
        Spacer(Modifier.height(8.dp))
        Text("Prévia da tela inicial. Mudou aqui, já vale lá.", color = Muted, fontSize = 16.sp)
        Spacer(Modifier.height(24.dp))
        OptionCard {
            Text("Papel de parede", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, fontFamily = Sora)
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                wallpapers.forEach { (value, label) ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { theme = value; Store.putStr(c, "theme", value) }) {
                        Box(Modifier.size(64.dp).then(if (theme == value) Modifier.border(3.dp, Cyan, RoundedCornerShape(16.dp)) else Modifier).background(wallpaperBrush(value), RoundedCornerShape(16.dp)))
                        Spacer(Modifier.height(6.dp))
                        Text(label, color = if (theme == value) Cyan else Muted, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(Modifier.height(24.dp)); Box(Modifier.fillMaxWidth().height(1.dp).background(Line)); Spacer(Modifier.height(24.dp))
            Text("Grade", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, fontFamily = Sora)
            Text("Quantas colunas de apps.", color = Muted, fontSize = 16.sp); Spacer(Modifier.height(12.dp))
            Segmented(listOf("3" to "3", "4" to "4", "5" to "5"), cols.toString()) { cols = it.toInt(); Store.putInt(c, "grid_cols", cols) }
            Spacer(Modifier.height(24.dp)); Box(Modifier.fillMaxWidth().height(1.dp).background(Line)); Spacer(Modifier.height(24.dp))
            Text("Tamanho dos ícones", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, fontFamily = Sora); Spacer(Modifier.height(12.dp))
            Segmented(listOf("44" to "Pequeno", "52" to "Médio", "64" to "Grande"), iconSize.toString()) { iconSize = it.toInt(); Store.putInt(c, "icon_size", iconSize) }
            Spacer(Modifier.height(12.dp))
            ToggleRow("Mostrar nomes dos apps", "", "show_names", true, Icons.Outlined.TextFields)
            ToggleRow("Mostrar relógio", "", "show_clock", true, Icons.Outlined.AccessTime)
        }
    }
}
@Composable fun Behavior(back: () -> Unit) {
    Page("Tela inicial", back, Icons.Outlined.GridView, Cyan, "O que aparece na tela inicial.") {
        ToggleRow("Barra de busca", "Buscar app na tela inicial", "show_search", true)
        ToggleRow("Dock", "Barra fixa embaixo", "show_dock", true)
        ToggleRow("Esconder apps bloqueados", "Durante o detox eles somem", "hide_blocked", true)
        ToggleRow("Modo rápido", "Sem animação pesada", "fast_mode", true)
        ToggleRow("Mostrar todos fora do detox", "", "show_all_outside", true)
    }
}
@Composable fun Gestures(back: () -> Unit) {
    Page("Gestos", back, Icons.Outlined.PanTool, Cyan) {
        ToggleRow("Deslizar pra cima", "Abre a gaveta de apps", "gesture_up", true)
        ToggleRow("Deslizar pra baixo", "Abre as notificações", "gesture_down", true)
        ToggleRow("Dois toques", "Bloqueia a tela", "gesture_double_tap")
        ToggleRow("Segurar o fundo", "Abre as configurações do launcher", "gesture_long_press", true)
    }
}
@Composable fun Help(back: () -> Unit) {
    val c = LocalContext.current
    Page("Ativação e desempenho", back, Icons.Outlined.HelpOutline, Neon) {
        Text("1. Defina o Detox como tela inicial padrão nas configurações do Android.", color = Ink, fontSize = 16.sp)
        Button(onClick = { c.startActivity(Intent(Settings.ACTION_HOME_SETTINGS)) }) { Text("Escolher tela inicial padrão") }
        Spacer(Modifier.height(12.dp))
        Text("2. Ligue a acessibilidade pra tampar os apps bloqueados.", color = Ink, fontSize = 16.sp)
        Button(onClick = { c.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }) { Text("Abrir acessibilidade") }
        Spacer(Modifier.height(12.dp))
        Text("Desempenho: grade simples e busca instantânea, sem animação pesada no modo rápido.", color = Muted)
    }
}
