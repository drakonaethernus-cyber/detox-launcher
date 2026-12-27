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
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*

val Neon = Color(0xFF39FF6A); val Violet = Color(0xFF8B5CFF); val Cyan = Color(0xFF22D3EE)
val Bg = Color(0xFF050807); val Card = Color(0xFF101613)
val BgBrush = Brush.verticalGradient(listOf(Color(0xFF02120A), Color(0xFF050807), Color(0xFF120826), Color(0xFF02141A)))
@Composable fun NeonBackground(content: @Composable BoxScope.() -> Unit) {
    Box(Modifier.fillMaxSize().background(BgBrush)) {
        Box(Modifier.size(340.dp).offset(x = (-120).dp, y = (-80).dp).background(Brush.radialGradient(listOf(Neon.copy(alpha=.28f), Color.Transparent)), RoundedCornerShape(50)))
        Box(Modifier.size(380.dp).align(Alignment.TopEnd).offset(x = 140.dp, y = 120.dp).background(Brush.radialGradient(listOf(Violet.copy(alpha=.32f), Color.Transparent)), RoundedCornerShape(50)))
        Box(Modifier.size(320.dp).align(Alignment.BottomStart).offset(x = (-100).dp, y = 90.dp).background(Brush.radialGradient(listOf(Cyan.copy(alpha=.22f), Color.Transparent)), RoundedCornerShape(50)))
        content()
    }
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
        setContent { MaterialTheme(colorScheme = darkColorScheme(primary = Neon, background = Bg, surface = Card)) { App() } }
    }
}

class BlockActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val profile = intent.getStringExtra("profile") ?: ""
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(primary = Neon, background = Bg)) {
                var left by remember { mutableStateOf("") }
                LaunchedEffect(Unit) { while (true) {
                    val ms = Store.activeUntil(this@BlockActivity) - System.currentTimeMillis()
                    if (ms <= 0) { finish(); break }
                    left = "%02d:%02d:%02d".format(ms/3600000, ms/60000%60, ms/1000%60); delay(1000)
                } }
                Column(Modifier.fillMaxSize().background(BgBrush).padding(32.dp),
                    verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🔒", fontSize = 56.sp)
                    Text("Detox ativo", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold)
                    Text("Perfil: $profile", color = Cyan, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
                    Text("Falta $left", color = Color.White, fontSize = 22.sp)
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

@Composable fun TopBar(title: String, back: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
        Text("←", color = Neon, fontSize = 28.sp, modifier = Modifier.clickable { back() }.padding(end = 16.dp))
        Text(title, color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
    }
}
@Composable fun Page(title: String, back: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    NeonBackground { Column(Modifier.fillMaxSize()) { TopBar(title, back)
        Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 16.dp), content = content) } }
}
@Composable fun MenuRow(title: String, subtitle: String, onClick: () -> Unit) {
    Card(Modifier.fillMaxWidth().padding(vertical = 6.dp).clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha=.07f)), shape = RoundedCornerShape(20.dp), border = BorderStroke(1.dp, Neon.copy(alpha=.22f))) {
        Column(Modifier.padding(18.dp)) {
            Text(title, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = Color(0xFF9FB3A8), fontSize = 15.sp)
        }
    }
}
@Composable fun ToggleRow(title: String, subtitle: String, key: String, def: Boolean = false) {
    val c = LocalContext.current
    var v by remember { mutableStateOf(Store.getBool(c, key, def)) }
    Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, color = Color.White, fontSize = 18.sp)
            if (subtitle.isNotEmpty()) Text(subtitle, color = Color(0xFF9FB3A8), fontSize = 14.sp)
        }
        Switch(checked = v, onCheckedChange = { v = it; Store.putBool(c, key, it) })
    }
}

// Identidade visual: todo app usa icone de letra colorida (cor fixa derivada do pacote),
// inclusive apps instalados depois. Sem icone real, pra nao quebrar o visual.
val IconPalette = listOf(
    Color(0xFF39FF6A), Color(0xFF22D3EE), Color(0xFF8B5CFF), Color(0xFFFF4D8D),
    Color(0xFFFFB020), Color(0xFFFF5A3C), Color(0xFF3C8BFF), Color(0xFF2EE6A8),
    Color(0xFFE6E63C), Color(0xFFB45CFF)
)
fun iconColor(pkg: String): Color = IconPalette[Math.floorMod(pkg.hashCode(), IconPalette.size)]

@Composable fun LetterIcon(label: String, pkg: String, size: Int, font: Int) {
    val col = iconColor(pkg)
    val shape = RoundedCornerShape((size/3).dp)
    Box(Modifier.size(size.dp).shadow(14.dp, shape, ambientColor = col, spotColor = col)
        .background(Brush.linearGradient(listOf(col.copy(alpha=.95f), col.copy(alpha=.45f), Violet.copy(alpha=.65f))), shape)
        .border(1.dp, Color.White.copy(alpha=.45f), shape),
        contentAlignment = Alignment.Center) {
        Text(label.take(1).uppercase(), color = Color.White, fontSize = font.sp, fontWeight = FontWeight.ExtraBold)
    }
}


fun dockApps(c: Context, apps: List<AppInfo>): List<AppInfo> {
    val pm = c.packageManager
    fun resolve(intent: Intent): AppInfo? {
        val pkg = pm.resolveActivity(intent, 0)?.activityInfo?.packageName ?: return null
        return apps.firstOrNull { it.pkg == pkg }
    }
    val picks = listOfNotNull(
        resolve(Intent(Intent.ACTION_DIAL)),
        resolve(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_MESSAGING)),
        resolve(Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE))
    ).distinctBy { it.pkg }
    // Completa com favoritos comuns se algum nao resolver
    val extra = apps.filter { it.pkg !in picks.map { p -> p.pkg } &&
        listOf("whatsapp","chrome","camera","telefone","phone","mensagens","messages")
            .any { k -> it.label.lowercase().contains(k) || it.pkg.contains(k) } }
    return (picks + extra).distinctBy { it.pkg }.take(3)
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
    val showNames = Store.getBool(c, "show_names", true)
    val visible = apps.filter { active == null || allowed.contains(it.pkg) }
    val dock = remember(visible) { dockApps(c, visible) }
    val rest = visible.filter { it.pkg !in dock.map { d -> d.pkg } }
    val perPage = cols * 5
    val pages = rest.chunked(perPage)
    val pageCount = 1 + pages.size
    val pager = rememberPagerState(pageCount = { pageCount })

    @Composable fun AppCell(app: AppInfo) {
        Column(horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.clickable { launch(c, app.pkg) }.padding(vertical = 4.dp)) {
            LetterIcon(app.label, app.pkg, 60, 26)
            if (showNames) Text(app.label, color = Color.White, fontSize = 13.sp, maxLines = 1)
        }
    }

    NeonBackground { Column(Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 16.dp)) {
        if (query.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(query, { query = it }, placeholder = { Text("Buscar app") },
                modifier = Modifier.fillMaxWidth().shadow(10.dp, RoundedCornerShape(24.dp), ambientColor = Neon, spotColor = Cyan),
                shape = RoundedCornerShape(24.dp), singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = Color.White.copy(alpha=.10f), unfocusedContainerColor = Color.White.copy(alpha=.07f), focusedBorderColor = Neon, unfocusedBorderColor = Cyan.copy(alpha=.45f), focusedTextColor = Color.White, unfocusedTextColor = Color.White))
            Spacer(Modifier.height(16.dp))
            val results = visible.filter { it.label.contains(query, ignoreCase = true) }
            LazyVerticalGrid(GridCells.Fixed(cols), Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)) {
                items(results) { app -> AppCell(app) }
            }
        } else {
            HorizontalPager(state = pager, modifier = Modifier.weight(1f)) { page ->
                if (page == 0) {
                    // Tela inicial limpa, igual a simulacao: relogio, data e busca.
                    Column(Modifier.fillMaxSize().padding(top = 48.dp)) {
                        if (Store.getBool(c, "show_clock", true)) {
                            Text(SimpleDateFormat("HH:mm", Locale.getDefault()).format(now),
                                style = TextStyle(brush = Brush.horizontalGradient(listOf(Color.White, Neon, Cyan)), fontSize = 80.sp, fontWeight = FontWeight.ExtraBold))
                            Text(SimpleDateFormat("EEEE, d 'de' MMMM", Locale("pt", "BR")).format(now),
                                color = Cyan, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Spacer(Modifier.height(28.dp))
                        if (Store.getBool(c, "show_search", true)) {
                            OutlinedTextField(query, { query = it }, placeholder = { Text("Buscar app") },
                                modifier = Modifier.fillMaxWidth().shadow(10.dp, RoundedCornerShape(24.dp), ambientColor = Neon, spotColor = Cyan),
                shape = RoundedCornerShape(24.dp), singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = Color.White.copy(alpha=.10f), unfocusedContainerColor = Color.White.copy(alpha=.07f), focusedBorderColor = Neon, unfocusedBorderColor = Cyan.copy(alpha=.45f), focusedTextColor = Color.White, unfocusedTextColor = Color.White))
                        }
                        Spacer(Modifier.weight(1f))
                        Text("Deslize para o lado para ver os apps →",
                            color = Color(0xFF9FB3A8), fontSize = 15.sp,
                            modifier = Modifier.align(Alignment.CenterHorizontally))
                        Spacer(Modifier.height(16.dp))
                    }
                } else {
                    val pageApps = pages.getOrElse(page - 1) { emptyList() }
                    LazyVerticalGrid(GridCells.Fixed(cols), Modifier.fillMaxSize().padding(top = 24.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(18.dp),
                        userScrollEnabled = false) {
                        items(pageApps) { app -> AppCell(app) }
                    }
                }
            }
            // Pontinhos das paginas
            Row(Modifier.fillMaxWidth().padding(vertical = 10.dp),
                horizontalArrangement = Arrangement.Center) {
                repeat(pageCount) { i ->
                    Box(Modifier.padding(horizontal = 4.dp).size(if (i == pager.currentPage) 10.dp else 7.dp)
                        .background(if (i == pager.currentPage) Neon else Color(0xFF3A4A42), RoundedCornerShape(50)))
                }
            }
        }
        // Dock de verdade: Telefone, Mensagens, Camera + Ajustes do launcher
        if (Store.getBool(c, "show_dock", true)) {
            Row(Modifier.fillMaxWidth().shadow(16.dp, RoundedCornerShape(30.dp), ambientColor = Violet, spotColor = Neon).background(Color.White.copy(alpha=.09f), RoundedCornerShape(30.dp)).border(1.dp, Color.White.copy(alpha=.22f), RoundedCornerShape(30.dp)).padding(14.dp),
                horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                dock.forEach { app ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.clickable { launch(c, app.pkg) }) {
                        LetterIcon(app.label, app.pkg, 56, 24)
                        if (showNames) Text(app.label, color = Color.White, fontSize = 12.sp, maxLines = 1)
                    }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.clickable { openSettings() }) {
                    Box(Modifier.size(56.dp).shadow(14.dp, RoundedCornerShape(19.dp), ambientColor = Violet, spotColor = Violet).background(Brush.linearGradient(listOf(Violet, Cyan)), RoundedCornerShape(19.dp)).border(1.dp, Color.White.copy(alpha=.45f), RoundedCornerShape(19.dp)),
                        contentAlignment = Alignment.Center) {
                        Text("⚙", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                    }
                    if (showNames) Text("Ajustes", color = Color.White, fontSize = 12.sp)
                }
            }
        }
    } }
}

@Composable fun SettingsMenu(back: () -> Unit, open: (String) -> Unit) {
    Page("Configurações", back) {
        Text("DETOX", color = Neon, fontWeight = FontWeight.Bold)
        MenuRow("Iniciar detox", "Escolher perfil e duração") { open("start") }
        MenuRow("Perfis", "Apps permitidos, dias e horários") { open("profiles") }
        MenuRow("Modo rigoroso", "Geral, com configurações avançadas") { open("strict") }
        Spacer(Modifier.height(16.dp)); Text("LAUNCHER", color = Neon, fontWeight = FontWeight.Bold)
        MenuRow("Aparência", "Tema, grade, ícones e nomes") { open("appearance") }
        MenuRow("Comportamento", "Busca, dock e modo rápido") { open("behavior") }
        MenuRow("Gestos", "Deslizar e dois toques") { open("gestures") }
        Spacer(Modifier.height(16.dp)); Text("AJUDA", color = Neon, fontWeight = FontWeight.Bold)
        MenuRow("Ativação e permissões", "Tela inicial padrão e super permissões") { open("help") }
    }
}

@Composable fun StartDetox(back: () -> Unit) {
    val c = LocalContext.current
    val profiles = remember { Store.profiles(c) }
    var selected by remember { mutableStateOf(profiles.firstOrNull()?.name ?: "") }
    var minutes by remember { mutableStateOf(30) }
    val active = Store.activeProfile(c)
    Page("Iniciar detox", back) {
        if (active != null) {
            Text("Detox ativo: $active", color = Neon, fontSize = 20.sp)
            if (Store.activeStrict(c)) {
                Text("Modo rigoroso: encerrar exige o ritual de saída.", color = Color.White)
                StrictExit { back() }
            } else {
                Button(onClick = { Store.stopDetox(c); back() }) { Text("Encerrar detox") }
            }
        } else {
            Text("Perfil", color = Color.White, fontSize = 18.sp)
            profiles.forEach { p ->
                Row(Modifier.fillMaxWidth().clickable { selected = p.name }.padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected == p.name, { selected = p.name })
                    Text(p.name, color = Color.White, fontSize = 18.sp)
                }
            }
            Text("Duração", color = Color.White, fontSize = 18.sp)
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
        OutlinedTextField(phrase, { phrase = it }, label = { Text("2 · Digite: $target") }, modifier = Modifier.fillMaxWidth())
        val remaining = ((cooldownEnd - System.currentTimeMillis()) / 1000).coerceAtLeast(0)
        Text("3 · Resfriamento: ${remaining}s", color = Color.White)
        Button(onClick = { Store.stopDetox(c); done() },
            enabled = held && phrase.trim() == target && remaining == 0L && cooldownEnd > 0,
            modifier = Modifier.fillMaxWidth()) { Text("Encerrar mesmo assim") }
    }
}

@Composable fun Profiles(back: () -> Unit, edit: (String) -> Unit) {
    val c = LocalContext.current
    val profiles = remember { Store.profiles(c) }
    var newName by remember { mutableStateOf("") }
    Page("Perfis", back) {
        profiles.forEach { p ->
            MenuRow(p.name, "${p.apps.size} apps · ${p.schedules.joinToString { it.days + " " + it.start }}") { edit(p.name) }
        }
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(newName, { newName = it }, label = { Text("Novo perfil") }, modifier = Modifier.fillMaxWidth())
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
    Page(name, back) {
        if (locked) Text("🔒 Edições bloqueadas pelo modo rigoroso.", color = Violet, fontSize = 17.sp)
        Text("Apps permitidos", color = Neon, fontWeight = FontWeight.Bold, fontSize = 19.sp)
        OutlinedTextField(query, { query = it }, placeholder = { Text("Buscar app") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        apps.filter { query.isEmpty() || it.label.contains(query, true) }.take(60).forEach { app ->
            Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(app.label, color = Color.White, modifier = Modifier.weight(1f), fontSize = 17.sp)
                Switch(checked = profile.apps.contains(app.pkg), enabled = !locked, onCheckedChange = {
                    if (it) profile.apps.add(app.pkg) else profile.apps.remove(app.pkg)
                    Store.saveProfiles(c, profiles); refresh++
                })
            }
        }
        Spacer(Modifier.height(16.dp))
        Text("Dias e horários", color = Neon, fontWeight = FontWeight.Bold, fontSize = 19.sp)
        profile.schedules.forEachIndexed { i, s ->
            Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("${s.days} · ${s.start} · ${s.durationMin}min", color = Color.White, modifier = Modifier.weight(1f))
                Switch(checked = s.enabled, enabled = !locked, onCheckedChange = {
                    profile.schedules[i] = s.copy(enabled = it); Store.saveProfiles(c, profiles); refresh++
                })
            }
        }
        var days by remember { mutableStateOf("Todos os dias") }
        var start by remember { mutableStateOf("08:00") }
        var dur by remember { mutableStateOf("60") }
        OutlinedTextField(days, { days = it }, label = { Text("Dias (ex.: Seg Qua Sex)") }, modifier = Modifier.fillMaxWidth(), enabled = !locked)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(start, { start = it }, label = { Text("Início") }, modifier = Modifier.weight(1f), enabled = !locked)
            OutlinedTextField(dur, { dur = it }, label = { Text("Minutos") }, modifier = Modifier.weight(1f), enabled = !locked)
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
    Page("Modo rigoroso", back) {
        Text("1 · Quando ele vale", color = Neon, fontWeight = FontWeight.Bold, fontSize = 19.sp)
        listOf("always" to "Sempre ligado", "choose" to "Escolher ao iniciar", "off" to "Desligado").forEach { (v, label) ->
            Row(Modifier.fillMaxWidth().clickable { mode = v; Store.putStr(c, "strict_mode", v) }.padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically) {
                RadioButton(mode == v, { mode = v; Store.putStr(c, "strict_mode", v) })
                Text(label, color = Color.White, fontSize = 17.sp)
            }
        }
        ToggleRow("Rigoroso na próxima sessão", "", "strict_next")
        Text("2 · Ritual de saída", color = Neon, fontWeight = FontWeight.Bold, fontSize = 19.sp)
        ToggleRow("Segurar o botão", "Etapa 1 da reza braba", "strict_hold", true)
        OutlinedTextField(phrase, { phrase = it; Store.putStr(c, "strict_phrase", it) },
            label = { Text("Frase pra digitar na mão") }, modifier = Modifier.fillMaxWidth())
        ToggleRow("Esperar o resfriamento", "60 segundos antes de sair", "strict_cooldown_on", true)
        Text("3 · Travas", color = Neon, fontWeight = FontWeight.Bold, fontSize = 19.sp)
        ToggleRow("Bloquear edições no detox", "Perfil, dias, horários e apps", "strict_lock_edits", true)
        ToggleRow("Sem saída antes da hora", "Opção extrema", "strict_no_exit")
        Text("4 · Configurações avançadas", color = Neon, fontWeight = FontWeight.Bold, fontSize = 19.sp)
        Text("Sem todas, o rigoroso não tranca de verdade.", color = Color(0xFF9FB3A8))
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
            Text(title, color = Color.White, fontSize = 17.sp)
            Text(subtitle, color = Color(0xFF9FB3A8), fontSize = 13.sp)
        }
        Switch(checked = v, onCheckedChange = { v = it; Store.putBool(c, key, it); if (it) open() })
    }
}

@Composable fun Appearance(back: () -> Unit) {
    val c = LocalContext.current
    var cols by remember { mutableStateOf(Store.getInt(c, "grid_cols", 4)) }
    var theme by remember { mutableStateOf(Store.getStr(c, "theme", "verde neon")) }
    Page("Aparência", back) {
        Text("Tema / papel de parede", color = Neon, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("verde neon", "noite roxa", "ciano", "preto").forEach { t ->
                FilterChip(theme == t, { theme = t; Store.putStr(c, "theme", t) }, label = { Text(t) })
            }
        }
        Text("Grade: $cols colunas", color = Color.White, fontSize = 17.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(3, 4, 5).forEach { n -> FilterChip(cols == n, { cols = n; Store.putInt(c, "grid_cols", n) }, label = { Text("$n") }) }
        }
        ToggleRow("Mostrar nomes dos apps", "", "show_names", true)
        ToggleRow("Mostrar relógio", "", "show_clock", true)
    }
}
@Composable fun Behavior(back: () -> Unit) {
    Page("Comportamento", back) {
        ToggleRow("Barra de busca", "Buscar app na tela inicial", "show_search", true)
        ToggleRow("Dock", "Barra fixa embaixo", "show_dock", true)
        ToggleRow("Esconder apps bloqueados", "Durante o detox eles somem", "hide_blocked", true)
        ToggleRow("Modo rápido", "Sem animação pesada", "fast_mode", true)
        ToggleRow("Mostrar todos fora do detox", "", "show_all_outside", true)
    }
}
@Composable fun Gestures(back: () -> Unit) {
    Page("Gestos", back) {
        ToggleRow("Deslizar pra cima", "Abre a gaveta de apps", "gesture_up", true)
        ToggleRow("Deslizar pra baixo", "Abre as notificações", "gesture_down", true)
        ToggleRow("Dois toques", "Bloqueia a tela", "gesture_double_tap")
        ToggleRow("Segurar o fundo", "Abre as configurações do launcher", "gesture_long_press", true)
    }
}
@Composable fun Help(back: () -> Unit) {
    val c = LocalContext.current
    Page("Ativação e permissões", back) {
        Text("1. Defina o Detox como tela inicial padrão nas configurações do Android.", color = Color.White, fontSize = 16.sp)
        Button(onClick = { c.startActivity(Intent(Settings.ACTION_HOME_SETTINGS)) }) { Text("Escolher tela inicial padrão") }
        Spacer(Modifier.height(12.dp))
        Text("2. Ligue a acessibilidade pra tampar os apps bloqueados.", color = Color.White, fontSize = 16.sp)
        Button(onClick = { c.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }) { Text("Abrir acessibilidade") }
        Spacer(Modifier.height(12.dp))
        Text("Desempenho: grade simples e busca instantânea, sem animação pesada no modo rápido.", color = Color(0xFF9FB3A8))
    }
}
