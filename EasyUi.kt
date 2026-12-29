package io.github.artcraftandroid.wordcraft.ui.easy

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.artcraftandroid.wordcraft.R
import io.github.artcraftandroid.wordcraft.core.DocumentInfo
import io.github.artcraftandroid.wordcraft.ui.AppViewModel
import io.github.artcraftandroid.wordcraft.ui.LucideIcons
import io.github.artcraftandroid.wordcraft.ui.WordColors
import io.github.artcraftandroid.wordcraft.ui.editor.DocumentViewport
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay
import org.json.JSONObject

/* Easy Doc: halaman depan dan tampilan tablet (pita, panel judul, bar status). */

val Poppins = FontFamily(
    Font(R.font.poppins_regular, FontWeight.Normal),
    Font(R.font.poppins_medium, FontWeight.Medium),
    Font(R.font.poppins_semibold, FontWeight.SemiBold),
    Font(R.font.poppins_bold, FontWeight.Bold),
)

fun poppinsTypography(): Typography {
    val t = Typography()
    fun TextStyle.p() = copy(fontFamily = Poppins)
    return t.copy(
        headlineSmall = t.headlineSmall.p(), titleLarge = t.titleLarge.p(), titleMedium = t.titleMedium.p(),
        bodyLarge = t.bodyLarge.p(), bodyMedium = t.bodyMedium.p(), bodySmall = t.bodySmall.p(),
        labelLarge = t.labelLarge.p(), labelMedium = t.labelMedium.p(), labelSmall = t.labelSmall.p(),
    )
}

private val Navy = Color(0xFF14327A)
private val Gold = Color(0xFFF2B233)
private val GoldInk = Color(0xFF3A2900)

private val navyText get() = if (WordColors.dark) Color.White else Navy
private val selected get() = if (WordColors.dark) Color(0xFF3A3220) else Color(0xFFFDF1D3)
private val selectedInk get() = if (WordColors.dark) Gold else Navy
private val soft get() = if (WordColors.dark) Color(0xFF20242C) else Color(0xFFFAFBFD)
private val line get() = if (WordColors.dark) Color(0xFF2E333D) else Color(0xFFE3E7EF)
private val muted get() = if (WordColors.dark) Color(0xFF9AA2B4) else Color(0xFF69708A)

@Composable
fun isTablet(): Boolean = LocalConfiguration.current.smallestScreenWidthDp >= 600

@Composable
private fun IconBtn(icon: ImageVector, label: String, on: Boolean = false, enabled: Boolean = true, onClick: () -> Unit) {
    Box(
        Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(if (on) selected else Color.Transparent).clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = label, tint = if (!enabled) WordColors.Disabled else if (on) selectedInk else WordColors.OnBar, modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun ThemeButton(vm: AppViewModel) =
    IconBtn(LucideIcons.SunMoon, if (WordColors.dark) "Tampilan terang" else "Tampilan gelap") { vm.chooseTheme(if (WordColors.dark) "light" else "dark") }

/** Baris teks tombol pita: ikon (opsional) dan tulisan. */
@Composable
private fun Tool(label: String, icon: ImageVector? = null, on: Boolean = false, enabled: Boolean = true, onClick: () -> Unit) {
    Row(
        Modifier.height(40.dp).clip(RoundedCornerShape(9.dp)).background(if (on) selected else Color.Transparent).clickable(enabled = enabled, onClick = onClick).padding(horizontal = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val tint = if (!enabled) WordColors.Disabled else if (on) selectedInk else WordColors.OnBar
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(19.dp))
            Spacer(Modifier.width(6.dp))
        }
        Text(label, color = tint, fontSize = 13.sp, maxLines = 1)
    }
}

/** Huruf B I U S. */
@Composable
private fun Letter(ch: String, on: Boolean, weight: FontWeight = FontWeight.Normal, italic: Boolean = false, deco: TextDecoration? = null, onClick: () -> Unit) {
    Box(
        Modifier.size(40.dp).clip(RoundedCornerShape(9.dp)).background(if (on) selected else Color.Transparent).clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            ch, color = if (on) selectedInk else WordColors.OnBar, fontSize = 18.sp, fontFamily = FontFamily.Serif,
            fontWeight = weight, fontStyle = if (italic) FontStyle.Italic else FontStyle.Normal, textDecoration = deco,
        )
    }
}

@Composable
private fun Divider1() = Box(Modifier.padding(horizontal = 6.dp).size(1.dp, 26.dp).background(line))

/** Kotak pilihan dengan daftar turun. */
@Composable
private fun Picker(label: String, width: Dp, options: List<Pair<String, () -> Unit>>, onOpen: () -> Unit = {}) {
    var open by remember { mutableStateOf(false) }
    Box(Modifier.padding(horizontal = 2.dp)) {
        Row(
            Modifier.height(38.dp).width(width).clip(RoundedCornerShape(9.dp)).border(1.dp, line, RoundedCornerShape(9.dp)).background(WordColors.Surface)
                .clickable { onOpen(); open = true }.padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(label, color = WordColors.OnSurface, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
            Icon(LucideIcons.ChevronDown, contentDescription = null, tint = muted, modifier = Modifier.size(16.dp))
        }
        DropdownMenu(open, onDismissRequest = { open = false }, modifier = Modifier.background(WordColors.Surface)) {
            for ((text, action) in options) {
                DropdownMenuItem(text = { Text(text, fontSize = 14.sp) }, onClick = { open = false; action() })
            }
        }
    }
}

@Composable
private fun MenuTool(label: String, icon: ImageVector?, options: List<Pair<String, () -> Unit>>) {
    var open by remember { mutableStateOf(false) }
    Box {
        Tool(label, icon) { open = true }
        DropdownMenu(open, onDismissRequest = { open = false }, modifier = Modifier.background(WordColors.Surface)) {
            for ((text, action) in options) {
                DropdownMenuItem(text = { Text(text, fontSize = 14.sp) }, onClick = { open = false; action() })
            }
        }
    }
}

@Composable
private fun TableTool(vm: AppViewModel) {
    var menu by remember { mutableStateOf(false) }
    var custom by remember { mutableStateOf(false) }
    var rows by remember { mutableStateOf("3") }
    var cols by remember { mutableStateOf("3") }
    Box {
        Tool("Tabel", LucideIcons.Table) { menu = true }
        DropdownMenu(menu, onDismissRequest = { menu = false }, modifier = Modifier.background(WordColors.Surface)) {
            for ((r, c) in listOf(2 to 2, 3 to 3, 3 to 4, 5 to 4, 8 to 5)) {
                DropdownMenuItem(text = { Text("$r baris × $c kolom", fontSize = 14.sp) }, onClick = { menu = false; vm.insertTable(r, c) })
            }
            DropdownMenuItem(text = { Text("Atur sendiri…", fontSize = 14.sp, fontWeight = FontWeight.SemiBold) }, onClick = { menu = false; custom = true })
        }
    }
    if (custom) {
        val r = rows.toIntOrNull()?.takeIf { it in 1..50 }
        val c = cols.toIntOrNull()?.takeIf { it in 1..20 }
        AlertDialog(
            onDismissRequest = { custom = false },
            title = { Text("Sisipkan Tabel", fontSize = 18.sp, fontWeight = FontWeight.SemiBold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    CountField("Baris (1–50)", rows, 50) { rows = it }
                    CountField("Kolom (1–20)", cols, 20) { cols = it }
                }
            },
            dismissButton = { TextButton(onClick = { custom = false }) { Text("Batal") } },
            confirmButton = {
                TextButton(enabled = r != null && c != null, onClick = {
                    if (r != null && c != null) {
                        custom = false
                        vm.insertTable(r, c)
                    }
                }) { Text("Sisipkan") }
            },
        )
    }
}

@Composable
private fun CountField(label: String, value: String, max: Int, onChange: (String) -> Unit) {
    val n = value.toIntOrNull() ?: 0
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(label, fontSize = 14.sp, modifier = Modifier.width(110.dp))
        TextButton(onClick = { onChange((n - 1).coerceIn(1, max).toString()) }) { Text("−", fontSize = 22.sp) }
        BasicTextField(
            value = value,
            onValueChange = { v -> onChange(v.filter { it.isDigit() }.take(2)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            textStyle = TextStyle(color = WordColors.OnSurface, fontSize = 17.sp, textAlign = TextAlign.Center),
            cursorBrush = SolidColor(WordColors.OnSurface),
            modifier = Modifier.width(56.dp).border(1.dp, WordColors.OnSurface.copy(alpha = 0.25f), RoundedCornerShape(8.dp)).padding(vertical = 8.dp),
        )
        TextButton(onClick = { onChange((n + 1).coerceIn(1, max).toString()) }) { Text("+", fontSize = 22.sp) }
    }
}

private fun obj(key: String, value: Any): String = JSONObject().put(key, value).toString()

/* ---------- Halaman depan ---------- */

private fun whenText(time: Long): String {
    val start = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
    }.timeInMillis
    return when {
        time >= start -> "Hari ini"
        time >= start - 86_400_000L -> "Kemarin"
        else -> SimpleDateFormat("d MMMM yyyy", Locale("id", "ID")).format(Date(time))
    }
}

@Composable
fun EasyHome(vm: AppViewModel, onOpen: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("easydoc", android.content.Context.MODE_PRIVATE) }
    var name by remember { mutableStateOf(prefs.getString("name", "") ?: "") }
    var naming by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var byName by remember { mutableStateOf(false) }
    val ready = vm.engine != null
    val tablet = isTablet()
    LaunchedEffect(Unit) { vm.loadRecent() }

    Column(Modifier.fillMaxSize().background(WordColors.Surface).statusBarsPadding().navigationBarsPadding()) {
        Box(Modifier.fillMaxWidth().height(3.dp).background(Navy))
        Row(Modifier.fillMaxWidth().padding(horizontal = if (tablet) 24.dp else 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Image(painterResource(R.drawable.ic_launcher_tile), contentDescription = null, modifier = Modifier.size(32.dp).clip(RoundedCornerShape(8.dp)))
            if (tablet) {
                Spacer(Modifier.width(12.dp))
                Text("Easy Doc", color = navyText, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.weight(1f))
            } else {
                Spacer(Modifier.width(10.dp))
            }
            Row(
                (if (tablet) Modifier.width(300.dp) else Modifier.weight(1f)).height(42.dp).clip(RoundedCornerShape(10.dp)).border(1.dp, line, RoundedCornerShape(10.dp)).background(soft).padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(LucideIcons.Search, contentDescription = null, tint = muted, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(8.dp))
                Box(Modifier.weight(1f)) {
                    if (query.isEmpty()) Text("Cari dokumen", color = muted, fontSize = 14.sp)
                    BasicTextField(
                        value = query, onValueChange = { query = it }, singleLine = true,
                        textStyle = TextStyle(color = WordColors.OnSurface, fontSize = 14.sp, fontFamily = Poppins),
                        cursorBrush = SolidColor(WordColors.Accent), modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            IconBtn(LucideIcons.FolderOpen, "Buka file", onClick = onOpen)
            ThemeButton(vm)
            Spacer(Modifier.width(6.dp))
            Row(
                Modifier.height(42.dp).clip(RoundedCornerShape(10.dp)).background(Gold).clickable(enabled = ready) { vm.newDocument("blank") }.padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(LucideIcons.FilePlus2, contentDescription = null, tint = GoldInk, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text("Buat", color = GoldInk, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(line))

        val now = System.currentTimeMillis()
        val today = vm.recent.count { whenText(it.opened) == "Hari ini" }
        val files = vm.recent.filter { query.isBlank() || it.name.contains(query, ignoreCase = true) }
            .let { list -> if (byName) list.sortedBy { it.name.lowercase() } else list.sortedByDescending { it.opened } }

        LazyColumn(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
            item {
                Column(Modifier.widthIn(max = 980.dp).fillMaxWidth().padding(horizontal = 16.dp, vertical = 16.dp)) {
                    val hour = Calendar.getInstance().apply { timeInMillis = now }.get(Calendar.HOUR_OF_DAY)
                    val greet = if (hour < 11) "Selamat pagi" else if (hour < 15) "Selamat siang" else if (hour < 18) "Selamat sore" else "Selamat malam"
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(if (WordColors.dark) Color(0xFF1F3161) else Navy).clickable { naming = true }.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(Modifier.size(8.dp).clip(RoundedCornerShape(4.dp)).background(Gold))
                        Spacer(Modifier.width(10.dp))
                        Text(
                            (if (name.isBlank()) "$greet. Ketuk untuk isi nama." else "$greet, $name.") + if (today > 0) "  $today dokumen dibuka hari ini." else "",
                            color = Color.White, fontSize = 13.sp,
                        )
                    }
                    Spacer(Modifier.height(20.dp))
                    Text("Buat baru", color = WordColors.OnSurface, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(12.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        for ((label, key) in listOf("Kosong" to "blank", "Nota Dinas" to "nota", "Surat Dinas" to "surat", "Laporan" to "laporan")) {
                            val create = { if (key == "blank") vm.newDocument("blank") else vm.easyTemplate(key, label) }
                            Column(Modifier.weight(1f).widthIn(max = 150.dp).clickable(enabled = ready, onClick = create), horizontalAlignment = Alignment.CenterHorizontally) {
                                TemplateCard(key == "blank", if (tablet) 160.dp else 100.dp)
                                Spacer(Modifier.height(8.dp))
                                Text(label, color = WordColors.OnSurface, fontSize = 12.sp, maxLines = 1)
                            }
                        }
                    }
                    Spacer(Modifier.height(20.dp))
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text("Dibuka", color = WordColors.OnSurface, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                        Text(
                            if (byName) "Nama A–Z" else "Terbaru", color = muted, fontSize = 13.sp,
                            modifier = Modifier.clip(RoundedCornerShape(9.dp)).border(1.dp, line, RoundedCornerShape(9.dp)).clickable { byName = !byName }.padding(horizontal = 10.dp, vertical = 6.dp),
                        )
                    }
                }
            }
            if (files.isEmpty()) item {
                Text(
                    if (query.isBlank()) "Belum ada dokumen. Buat baru, atau buka file lewat ikon folder." else "Tidak ada dokumen dengan nama itu.",
                    color = muted, fontSize = 13.sp, modifier = Modifier.padding(24.dp),
                )
            }
            items(files, key = { it.uri }) { r ->
                var menu by remember { mutableStateOf(false) }
                Column(Modifier.widthIn(max = 980.dp).fillMaxWidth().padding(horizontal = 16.dp)) {
                    Row(Modifier.fillMaxWidth().height(62.dp).clickable { vm.openRecent(r) }, verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(38.dp).clip(RoundedCornerShape(9.dp)).background(if (WordColors.dark) Color(0xFF28304A) else Color(0xFFD3E1FC)), contentAlignment = Alignment.Center) {
                            Icon(LucideIcons.FileText, contentDescription = null, tint = if (WordColors.dark) Color(0xFFC9D6FA) else Navy, modifier = Modifier.size(20.dp))
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(r.name.substringBeforeLast('.', r.name), color = WordColors.OnSurface, fontSize = 14.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(whenText(r.opened) + " · " + r.place, color = muted, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Box {
                            IconBtn(LucideIcons.EllipsisVertical, "Lainnya") { menu = true }
                            DropdownMenu(menu, onDismissRequest = { menu = false }) {
                                DropdownMenuItem(text = { Text("Pasang di layar utama") }, onClick = { menu = false; vm.pinToHome(r) })
                                DropdownMenuItem(text = { Text("Hapus dari daftar") }, onClick = { menu = false; vm.removeRecent(r.uri) })
                            }
                        }
                    }
                    Box(Modifier.fillMaxWidth().height(1.dp).background(line))
                }
            }
        }
    }
    if (naming) {
        var typed by remember { mutableStateOf(name) }
        AlertDialog(
            onDismissRequest = { naming = false },
            title = { Text("Nama panggilan") },
            text = {
                BasicTextField(
                    value = typed, onValueChange = { typed = it }, singleLine = true,
                    textStyle = TextStyle(color = WordColors.OnSurface, fontSize = 18.sp, fontFamily = Poppins), cursorBrush = SolidColor(WordColors.Accent),
                    modifier = Modifier.fillMaxWidth().border(1.dp, line, RoundedCornerShape(8.dp)).padding(12.dp),
                )
            },
            confirmButton = { TextButton(onClick = { name = typed.trim(); prefs.edit().putString("name", name).apply(); naming = false }) { Text("Simpan") } },
            dismissButton = { TextButton(onClick = { naming = false }) { Text("Batal") } },
            containerColor = WordColors.Surface, titleContentColor = WordColors.OnSurface, textContentColor = WordColors.OnSurface,
        )
    }
}

@Composable
private fun TemplateCard(blank: Boolean, height: Dp) {
    Column(
        Modifier.fillMaxWidth().height(height).clip(RoundedCornerShape(10.dp)).background(if (WordColors.dark) Color(0xFF1E222A) else Color.White).border(1.dp, line, RoundedCornerShape(10.dp)).padding(12.dp),
        horizontalAlignment = if (blank) Alignment.CenterHorizontally else Alignment.Start,
        verticalArrangement = if (blank) Arrangement.Center else Arrangement.spacedBy(7.dp),
    ) {
        if (blank) {
            Text("+", color = Color(0xFF2F6FE4), fontSize = 32.sp)
        } else {
            Box(Modifier.fillMaxWidth(0.6f).height(5.dp).align(Alignment.CenterHorizontally).background(if (WordColors.dark) Color(0xFF8FA8E8) else Navy))
            for (w in listOf(0.55f, 1f, 1f, 1f, 0.55f)) Box(Modifier.fillMaxWidth(w).height(4.dp).background(if (WordColors.dark) Color(0xFF3A4150) else Color(0xFFD5DBE8)))
        }
    }
}

/* ---------- Editor tablet ---------- */

/** Bar atas, tab pita, dan baris tombol. */
@Composable
fun EasyRibbon(vm: AppViewModel, info: DocumentInfo, title: String, compact: Boolean, navOn: Boolean, onNav: () -> Unit, rulerOn: Boolean, onRuler: () -> Unit) {
    var tab by remember { mutableStateOf("Beranda") }
    val f = vm.format
    val inTable = f?.inTable == true
    if (tab == "Tabel" && !inTable) tab = "Beranda"

    Column(Modifier.fillMaxWidth().background(WordColors.Surface)) {
        Box(Modifier.fillMaxWidth().height(3.dp).background(Navy))
        if (!compact) {
            Row(Modifier.fillMaxWidth().height(46.dp).padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                IconBtn(LucideIcons.ArrowLeft, "Kembali ke halaman depan", onClick = vm::close)
                Spacer(Modifier.width(6.dp))
                Image(painterResource(R.drawable.ic_launcher_tile), contentDescription = null, modifier = Modifier.size(28.dp).clip(RoundedCornerShape(7.dp)))
                Spacer(Modifier.width(10.dp))
                Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                    Text(title, color = WordColors.OnSurface, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                    Spacer(Modifier.width(8.dp))
                    Text(if (info.dirty) "· Belum disimpan" else "· Tersimpan", color = muted, fontSize = 12.sp, maxLines = 1)
                }
                ThemeButton(vm)
                IconBtn(LucideIcons.Search, "Cari", onClick = vm::openFind)
                IconBtn(LucideIcons.Save, "Simpan", onClick = vm::save)
                IconBtn(LucideIcons.Share2, "Bagikan") { vm.share(false) }
                IconBtn(LucideIcons.EllipsisVertical, "Lainnya") { vm.overflowOpen = true }
            }
        }
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 8.dp), verticalAlignment = Alignment.Bottom) {
            val tabs = listOf("File", "Beranda", "Sisipkan", "Tata Letak", "Tinjau", "Tampilan") + if (inTable) listOf("Tabel") else emptyList()
            for (t in tabs) {
                val on = t == tab
                Column(Modifier.clickable { tab = t }.padding(horizontal = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        t, fontSize = 14.sp, fontWeight = if (on) FontWeight.SemiBold else FontWeight.Medium,
                        color = if (t == "Tabel") Color(0xFF1E9E5A) else if (on) navyText else muted,
                        modifier = Modifier.padding(top = 8.dp, bottom = 6.dp),
                    )
                    Box(Modifier.size(28.dp, 3.dp).background(if (on) Gold else Color.Transparent))
                }
            }
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(line))
        Row(
            Modifier.fillMaxWidth().height(52.dp).background(soft).horizontalScroll(rememberScrollState()).padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            when (tab) {
                "File" -> {
                    Tool("Baru", LucideIcons.FilePlus2) { vm.close() }
                    Tool("Simpan", LucideIcons.Save) { vm.save() }
                    Tool("Simpan sebagai", LucideIcons.FileDown) { vm.saveAs() }
                    Divider1()
                    Tool("Bagikan Word", LucideIcons.Share2) { vm.share(false) }
                    Tool("Bagikan PDF", LucideIcons.FileText) { vm.share(true) }
                    Divider1()
                    Tool("Cetak & lainnya", LucideIcons.Printer) { vm.overflowOpen = true }
                }
                "Beranda" -> HomeTools(vm, info)
                "Sisipkan" -> {
                    TableTool(vm)
                    Tool("Gambar", LucideIcons.Image) { vm.pictureRequests.trySend("pick") }
                    Tool("Kamera", LucideIcons.Camera) { vm.pictureRequests.trySend("camera") }
                    Tool("Bentuk", LucideIcons.Shapes) { vm.easyPalette("Insert", "shapes") }
                    Divider1()
                    Tool("Tautan", LucideIcons.Link) { vm.linkPane = true }
                    Tool("Komentar", LucideIcons.MessageSquarePlus) { vm.openComments(write = true) }
                    Divider1()
                    Tool("Header & footer", LucideIcons.PanelTop) { vm.command("insert.editHeader") }
                    Tool("Nomor halaman", LucideIcons.Hash) { vm.easyPalette("Insert", "pageNumber") }
                    Tool("Pemisah halaman", LucideIcons.SeparatorHorizontal) { vm.command("insert.pageBreak") }
                    Tool("Catatan kaki", LucideIcons.Superscript) { vm.command("references.footnote") }
                    Tool("Kotak teks", LucideIcons.TextCursorInput) { vm.command("insert.textBox") }
                    Tool("Persamaan", LucideIcons.Sigma) { vm.command("insert.equation") }
                }
                "Tata Letak" -> {
                    Tool("Margin", LucideIcons.SquareDashed) { vm.easyPalette("Layout", "margins") }
                    Tool("Orientasi", LucideIcons.RotateCcwSquare) { vm.easyPalette("Layout", "orientation") }
                    Tool("Ukuran kertas", LucideIcons.File) { vm.easyPalette("Layout", "paperSize") }
                    Tool("Kolom", LucideIcons.Columns2) { vm.easyPalette("Layout", "columns") }
                    Tool("Pemisah", LucideIcons.SeparatorHorizontal) { vm.easyPalette("Layout", "breaks") }
                }
                "Tinjau" -> {
                    Tool("Lacak perubahan", LucideIcons.FilePenLine, on = vm.review?.trackChanges == true) { vm.command("review.trackChanges") }
                    Tool("Terima", LucideIcons.Check) { vm.command("review.accept") }
                    Tool("Tolak", LucideIcons.X) { vm.command("review.reject") }
                    Divider1()
                    Tool("Komentar", LucideIcons.MessageSquare) { vm.openComments() }
                    Tool("Jumlah kata", LucideIcons.FileDigit) { vm.easyPalette("Review", "wordCount") }
                    Tool("Bahasa & ejaan", LucideIcons.SpellCheck) { vm.easyPalette("Review", "proofing") }
                    Tool("Bacakan", LucideIcons.Play) { vm.startReadAloud() }
                }
                "Tampilan" -> {
                    Tool("Tampilan cetak", LucideIcons.FileText, on = vm.viewMode == io.github.artcraftandroid.wordcraft.ui.ViewMode.Print) {
                        if (vm.viewMode != io.github.artcraftandroid.wordcraft.ui.ViewMode.Print) vm.toggleMobileView()
                    }
                    Tool("Tampilan HP", LucideIcons.Smartphone, on = vm.viewMode == io.github.artcraftandroid.wordcraft.ui.ViewMode.Mobile) {
                        if (vm.viewMode != io.github.artcraftandroid.wordcraft.ui.ViewMode.Mobile) vm.toggleMobileView()
                    }
                    Divider1()
                    Tool("Panel judul", LucideIcons.ListTree, on = navOn, onClick = onNav)
                    Tool("Penggaris", null, on = rulerOn, onClick = onRuler)
                    Divider1()
                    Tool("Perbesar", LucideIcons.ZoomIn) { vm.zoom("in") }
                    Tool("Perkecil", LucideIcons.ZoomOut) { vm.zoom("out") }
                    Tool("Satu halaman", LucideIcons.File) { vm.zoom("onePage") }
                    Tool("Selebar halaman", LucideIcons.ArrowLeftRight) { vm.zoom("pageWidth") }
                    Divider1()
                    Tool(if (WordColors.dark) "Tampilan terang" else "Tampilan gelap", LucideIcons.SunMoon) { vm.chooseTheme(if (WordColors.dark) "light" else "dark") }
                }
                "Tabel" -> {
                    for ((label, id) in listOf(
                        "Baris atas" to "table.insertRowAbove", "Baris bawah" to "table.insertRowBelow",
                        "Kolom kiri" to "table.insertColumnLeft", "Kolom kanan" to "table.insertColumnRight",
                        "Gabung sel" to "table.merge", "Hapus baris" to "table.deleteRow",
                        "Hapus kolom" to "table.deleteColumn", "Hapus tabel" to "table.deleteTable",
                    )) Tool(label) { vm.command(id) }
                    Divider1()
                    Tool("Semua alat tabel", LucideIcons.Table) { vm.easyPalette(null, null) }
                }
            }
            if (f?.`object` != null) {
                Divider1()
                Tool("Atur objek", LucideIcons.Settings) { vm.easyPalette(null, null) }
            }
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(line))
    }
}

@Composable
private fun HomeTools(vm: AppViewModel, info: DocumentInfo) {
    val f = vm.format
    // urungkan dan ulangi di awal pita, bukan di bar atas
    IconBtn(LucideIcons.Undo2, "Urungkan", enabled = info.canUndo, onClick = vm::undo)
    IconBtn(LucideIcons.Redo2, "Ulangi", enabled = info.canRedo, onClick = vm::redo)
    Divider1()
    Picker(f?.styleName ?: "Normal", 120.dp, vm.styleLooks.filter { !it.character }.map { look -> look.name to { vm.command("para.style", obj("style", look.id)) } }, onOpen = vm::loadStyleLooks)
    Picker(f?.font ?: "Huruf", 176.dp, vm.fonts.map { family -> family to { vm.command("format.font", obj("name", family)) } }, onOpen = vm::loadLists)
    Picker(
        f?.size?.let { if (it % 1f == 0f) it.toInt().toString() else it.toString() } ?: "–", 72.dp,
        listOf(8, 9, 10, 11, 12, 14, 16, 18, 20, 24, 28, 36, 48, 72).map { s -> "$s" to { vm.command("format.size", obj("size", s)) } },
    )
    Divider1()
    Letter("B", f?.bold == true, weight = FontWeight.Bold) { vm.command("format.bold") }
    Letter("I", f?.italic == true, italic = true) { vm.command("format.italic") }
    Letter("U", f?.underline == true, deco = TextDecoration.Underline) { vm.command("format.underline") }
    Letter("S", f?.strikethrough == true, deco = TextDecoration.LineThrough) { vm.command("format.strikethrough") }
    MenuTool("Warna", LucideIcons.Palette, listOf(
        "Otomatis" to "auto", "Hitam" to "000000", "Merah" to "C00000", "Biru" to "2F6FE4", "Biru tua" to "14327A",
        "Hijau" to "1E9E5A", "Emas" to "B8860B", "Ungu" to "7B3FA0", "Abu-abu" to "6B7385",
    ).map { (label, hex) -> label to { vm.applyFontColor(hex) } })
    MenuTool("Stabilo", LucideIcons.Highlighter, listOf(
        "Kuning" to ("yellow" to "FFFF00"), "Hijau" to ("green" to "00FF00"), "Biru muda" to ("cyan" to "00FFFF"),
        "Merah muda" to ("magenta" to "FF00FF"), "Hapus stabilo" to ("none" to "FFFFFF"),
    ).map { (label, c) -> label to { vm.applyHighlight(c.first, c.second) } })
    IconBtn(LucideIcons.RemoveFormatting, "Hapus format") { vm.command("format.clear") }
    Divider1()
    IconBtn(LucideIcons.List, "Poin", on = f?.bullets == true) { vm.command("para.bullets") }
    IconBtn(LucideIcons.ListOrdered, "Penomoran", on = f?.numbering == true) { vm.command("para.numbering") }
    IconBtn(LucideIcons.ListIndentDecrease, "Kurangi indentasi") { vm.command("para.outdent") }
    IconBtn(LucideIcons.ListIndentIncrease, "Tambah indentasi") { vm.command("para.indent") }
    Divider1()
    IconBtn(LucideIcons.AlignLeft, "Rata kiri", on = f?.align == "left") { vm.command("para.alignLeft") }
    IconBtn(LucideIcons.AlignCenter, "Rata tengah", on = f?.align == "center") { vm.command("para.alignCenter") }
    IconBtn(LucideIcons.AlignRight, "Rata kanan", on = f?.align == "right") { vm.command("para.alignRight") }
    IconBtn(LucideIcons.AlignJustify, "Rata kanan-kiri", on = f?.align == "justify") { vm.command("para.justify") }
    Picker(
        "Spasi ${f?.lineSpacing ?: ""}", 120.dp,
        listOf(1.0, 1.15, 1.5, 2.0).map { v -> "$v" to { vm.command("para.lineSpacing", obj("value", v)) } },
    )
    Divider1()
    Tool("Lainnya", LucideIcons.Ellipsis) { vm.easyPalette("Home", null) }
}

/** Panel judul di kiri. */
@Composable
fun EasyHeadings(vm: AppViewModel, info: DocumentInfo, onClose: () -> Unit) {
    var headings by remember { mutableStateOf<List<Triple<Int, Int, String>>>(emptyList()) }
    var chosen by remember { mutableIntStateOf(-1) }
    LaunchedEffect(info.documentId, info.revision, vm.autoHeadings) {
        delay(600)
        vm.query("navigation.headings", JSONObject().put("detect", vm.autoHeadings).toString()) { out ->
            val arr = out?.optJSONArray("headings")
            headings = if (arr == null) emptyList() else (0 until arr.length()).map { i ->
                val h = arr.getJSONObject(i)
                Triple(h.optInt("block"), h.optInt("level", 1), h.optString("text"))
            }
        }
    }
    Row(Modifier.width(220.dp).fillMaxHeight().background(WordColors.Surface)) {
        Column(Modifier.weight(1f).fillMaxHeight()) {
            Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("JUDUL", color = muted, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                IconBtn(LucideIcons.X, "Tutup panel", onClick = onClose)
            }
            val top = headings.minOfOrNull { it.second } ?: 1
            LazyColumn(Modifier.fillMaxSize()) {
                items(headings) { (block, level, text) ->
                    Text(
                        text, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis,
                        color = if (block == chosen) selectedInk else if (level > top) muted else WordColors.OnSurface,
                        modifier = Modifier.fillMaxWidth().background(if (block == chosen) selected else Color.Transparent)
                            .clickable {
                                chosen = block
                                vm.command("caret.set", JSONObject().put("pos", JSONObject().put("block", block).put("off", 0)).toString())
                            }
                            .padding(start = (16 + 14 * (level - top).coerceAtLeast(0)).dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
                    )
                }
                if (headings.isEmpty()) item {
                    Text("Pakai gaya Judul (Heading) agar daftar muncul di sini.", color = muted, fontSize = 12.sp, modifier = Modifier.padding(16.dp))
                }
            }
        }
        Box(Modifier.width(1.dp).fillMaxHeight().background(line))
    }
}

/** Bar status di bawah. */
@Composable
fun EasyStatus(vm: AppViewModel, info: DocumentInfo, pageOf: () -> Int, zoomOf: () -> Int) {
    // dibaca di sini saja, supaya menggulir tidak menggambar ulang seluruh editor
    val page by remember(pageOf) { derivedStateOf(pageOf) }
    val zoomPercent by remember(zoomOf) { derivedStateOf(zoomOf) }
    var words by remember { mutableStateOf<Long?>(null) }
    LaunchedEffect(info.documentId, info.revision) {
        delay(800)
        vm.query("review.wordCount", JSONObject().put("includeTextBoxes", vm.countWithBoxes).toString()) { words = it?.optLong("words") }
    }
    val print = vm.viewMode == io.github.artcraftandroid.wordcraft.ui.ViewMode.Print
    Column(Modifier.fillMaxWidth().background(WordColors.Surface)) {
        Box(Modifier.fillMaxWidth().height(1.dp).background(line))
        Row(Modifier.fillMaxWidth().height(36.dp).padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(if (print) "Halaman ${page + 1} dari ${info.pages.size}" else "Tampilan HP", color = muted, fontSize = 12.sp)
            Spacer(Modifier.width(18.dp))
            Text(words?.let { "$it kata" } ?: "", color = muted, fontSize = 12.sp)
            Spacer(Modifier.weight(1f))
            Row(Modifier.clip(RoundedCornerShape(20.dp)).border(1.dp, line, RoundedCornerShape(20.dp))) {
                for ((label, isPrint) in listOf("HP" to false, "Cetak" to true)) {
                    val on = print == isPrint
                    Text(
                        label, fontSize = 12.sp, color = if (on) Color.White else muted,
                        modifier = Modifier.background(if (on) Navy else Color.Transparent).clickable { if (!on) vm.toggleMobileView() }.padding(horizontal = 14.dp, vertical = 4.dp),
                    )
                }
            }
            if (print) {
                Spacer(Modifier.width(12.dp))
                IconBtn(LucideIcons.Minus, "Perkecil") { vm.zoom("out") }
                Text("$zoomPercent%", color = muted, fontSize = 12.sp)
                IconBtn(LucideIcons.Plus, "Perbesar") { vm.zoom("in") }
            }
        }
    }
}

/* ---------- Penggaris ---------- */

/** Skala sentimeter di atas kertas; nol di margin kiri, daerah margin diarsir. */
@Composable
fun EasyRuler(vm: AppViewModel, viewport: DocumentViewport, startInset: Dp) {
    val setup = vm.pageSetup ?: return
    val measurer = rememberTextMeasurer()
    val paper = WordColors.Surface
    val ink = WordColors.OnSurface
    val shade = ink.copy(alpha = 0.14f)
    val style = TextStyle(color = ink.copy(alpha = 0.7f), fontSize = 9.sp)
    Canvas(Modifier.fillMaxWidth().height(24.dp).background(paper).clipToBounds()) {
        val s = viewport.scale
        if (s <= 0f) return@Canvas
        val inset = startInset.toPx()
        val page = viewport.pageRect(viewport.visiblePages().firstOrNull() ?: 0)
        if (page.width <= 0f) return@Canvas
        val left = inset + page.left
        val right = left + page.width
        val zero = left + setup.marginLeft * s
        val textEnd = right - setup.marginRight * s
        val top = 3.dp.toPx()
        val h = size.height - 2 * top
        val quarter = 72f / 2.54f / 4f * s
        clipRect(left = inset) {
            drawRect(shade, Offset(left, top), Size((zero - left).coerceAtLeast(0f), h))
            drawRect(shade, Offset(textEnd, top), Size((right - textEnd).coerceAtLeast(0f), h))
            drawRect(ink.copy(alpha = 0.25f), Offset(left, top + h), Size(page.width, 1.dp.toPx()))
            var k = -((zero - left) / quarter).toInt()
            while (zero + k * quarter <= right) {
                val x = zero + k * quarter
                if (k % 4 == 0) {
                    if (k != 0) {
                        val label = measurer.measure(kotlin.math.abs(k / 4).toString(), style)
                        drawText(label, topLeft = Offset(x - label.size.width / 2f, (size.height - label.size.height) / 2f))
                    }
                } else {
                    val len = if (k % 2 == 0) 7.dp.toPx() else 4.dp.toPx()
                    drawRect(ink.copy(alpha = 0.45f), Offset(x, (size.height - len) / 2f), Size(1.dp.toPx(), len))
                }
                k++
            }
            drawRect(Navy, Offset(zero - 1.dp.toPx(), top), Size(2.dp.toPx(), h))
            drawRect(Navy, Offset(textEnd - 1.dp.toPx(), top), Size(2.dp.toPx(), h))
        }
    }
}
