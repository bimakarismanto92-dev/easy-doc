#!/usr/bin/env python3
"""Ubah sumber wordcraft-android jadi Easy Doc. Pakai: python3 rebrand/apply.py <folder-sumber>"""
import pathlib, re, shutil, sys

SRC = pathlib.Path(sys.argv[1]).resolve()
HERE = pathlib.Path(__file__).resolve().parent
APP = SRC / 'apps/wordcraft-android/android/app'
MAIN = APP / 'src/main'
PKG = MAIN / 'java/io/github/artcraftandroid/wordcraft'
done = []


def edit(path, pairs, must=True):
    p = pathlib.Path(path)
    s = p.read_text(encoding='utf-8')
    for old, new in pairs:
        if old not in s:
            if must:
                sys.exit(f'GAGAL: teks tidak ditemukan di {p.relative_to(SRC)}: {old[:70]!r}')
            continue
        s = s.replace(old, new)
    p.write_text(s, encoding='utf-8')
    done.append(str(p.relative_to(SRC)))


# 1. nama aplikasi & id paket (terpasang terpisah dari WordCraft/Easy Office)
edit(MAIN / 'res/values/strings.xml', [('>WordCraft<', '>Easy Doc<'), ('>Open in WordCraft<', '>Buka di Easy Doc<')])
edit(APP / 'build.gradle.kts', [('applicationId = "io.github.artcraftandroid.wordcraft"', 'applicationId = "id.easyoffice.doc"')])

# 2. ikon: ubin Easy Doc di atas latar biru muda
icon = SRC / 'assets/app-icon/hicolor/512x512/apps/ai.storyteller.wordcraft.png'
shutil.copyfile(HERE / 'icon-512.png', icon)
done.append(str(icon.relative_to(SRC)))
for f in (MAIN / 'res/values').glob('*.xml'):
    s = f.read_text(encoding='utf-8')
    if 'ic_launcher_background' in s:
        f.write_text(re.sub(r'(<color name="ic_launcher_background">)#[0-9A-Fa-f]+', r'\1#FFD3E1FC', s), encoding='utf-8')
        done.append(str(f.relative_to(SRC)))

# 3. warna: biru WordCraft -> navy Easy Office, sorotan tombol aktif -> emas muda
edit(PKG / 'ui/Theme.kt', [
    ('0xFF3B5BDB', '0xFF14327A'),   # aksen utama
    ('0xFF2B44A8', '0xFF0E2560'),   # aksen gelap
    ('0xFF4C6EF5', '0xFF2F6FE4'),   # aksen terang (poin, panah)
    ('0xFF99A7E1', '0xFF9AA8C9'),   # aksen nonaktif
    ('val PillOn get() = pick(0xFFDADADA,', 'val PillOn get() = pick(0xFFFDF1D3,'),
])

# 4. bahasa Indonesia: semua Text() lewat penerjemah tampilan (kunci di kode tidak diubah)
trdir = PKG / 'ui/tr'
trdir.mkdir(exist_ok=True)
shutil.copyfile(HERE / 'Tr.kt', trdir / 'Tr.kt')
n = 0
for f in PKG.rglob('*.kt'):
    if f.parent == trdir:
        continue
    s = f.read_text(encoding='utf-8')
    t = re.sub(r'^import androidx\.compose\.material3\.Text$', 'import io.github.artcraftandroid.wordcraft.ui.tr.Text', s, flags=re.M)
    if t != s:
        f.write_text(t, encoding='utf-8'); n += 1
if n < 10:
    sys.exit(f'GAGAL: hanya {n} file yang memakai Text, struktur sumber berubah?')
done.append(f'{n} file Kotlin: Text -> penerjemah')
# pesan Toast
edit(PKG / 'ui/AppRoot.kt', [('Toast.makeText(context, it, Toast.LENGTH_LONG)', 'Toast.makeText(context, io.github.artcraftandroid.wordcraft.ui.tr.Tr.t(it), Toast.LENGTH_LONG)')])
# nama di pesan kesalahan
edit(PKG / 'ui/AppViewModel.kt', [('"WordCraft couldn\'t start:', '"Easy Doc gagal dibuka:')], must=False)

# 5. v0.3: halaman depan, pita tablet, panel judul, bar status, huruf Poppins, templat naskah
import os
ui = PKG / 'ui'
(ui / 'easy').mkdir(exist_ok=True)
shutil.copyfile(HERE / 'EasyUi.kt', ui / 'easy/EasyUi.kt')   # disalin setelah penerjemah: teksnya sudah Indonesia
(MAIN / 'res/font').mkdir(parents=True, exist_ok=True)
for w in ('Regular', 'Medium', 'SemiBold', 'Bold'):
    shutil.copyfile(HERE / f'fonts/Poppins-{w}.ttf', MAIN / f'res/font/poppins_{w.lower()}.ttf')
for folder, files in (('docfonts', ['fonts/Poppins-Regular.ttf', 'fonts/Poppins-Bold.ttf']),
                      ('licences', ['fonts/OFL-Poppins.txt']),
                      ('easy', [f'templates/{n}.docx' for n in ('nota', 'surat', 'laporan')])):
    (MAIN / 'assets' / folder).mkdir(parents=True, exist_ok=True)
    for f in files:
        shutil.copyfile(HERE / f, MAIN / 'assets' / folder / pathlib.Path(f).name)


def one(path, old, new):
    p = pathlib.Path(path)
    s = p.read_text(encoding='utf-8')
    if s.count(old) != 1:
        sys.exit(f'GAGAL: {p.name}: diharapkan 1 kali, ada {s.count(old)}: {old[:80]!r}')
    p.write_text(s.replace(old, new), encoding='utf-8')


E = 'io.github.artcraftandroid.wordcraft.ui.easy'
one(ui / 'AppRoot.kt', 'Screen.Start -> StartScreen(vm, onOpen)', f'Screen.Start -> {E}.EasyHome(vm, onOpen)')
one(ui / 'Theme.kt', '    MaterialTheme(\n', f'    MaterialTheme(\n        typography = {E}.poppinsTypography(),\n')
one(ui / 'Theme.kt', 'copy(letterSpacing = androidx.compose.ui.unit.TextUnit.Unspecified)',
    f'copy(letterSpacing = androidx.compose.ui.unit.TextUnit.Unspecified, fontFamily = {E}.Poppins)')

vm = ui / 'AppViewModel.kt'
one(vm, 'private fun loadLists()', 'fun loadLists()')
one(vm, 'viewMode = if (edit || !startInMobileView)',
    'viewMode = if (edit || !startInMobileView || getApplication<Application>().resources.configuration.smallestScreenWidthDp >= 600)')
one(vm, '        pagesDark = io.github.artcraftandroid.wordcraft.ui.WordColors.dark\n        editing = edit\n',
    '        pagesDark = io.github.artcraftandroid.wordcraft.ui.WordColors.dark\n'
    '        // cek ejaan mati: kamus bawaan hanya bahasa Inggris\n'
    '        e.command { runCatching { execute("review.proofing", JSONObject().put("value", false).toString()) } }\n'
    '        editing = edit\n')
one(vm, '    fun newDocument(template: String) = withEngine { e ->', """    /** Easy Doc: siap mengetik tanpa memunculkan papan ketik. */
    fun easyEdit() {
        editing = true
    }

    /** Easy Doc: buka palet perintah pada tab [tab], halaman [panel]. */
    fun easyPalette(tab: String?, panel: String?) {
        editing = true
        openPalette()
        if (tab != null) showTab(tab)
        panels = listOfNotNull(panel)
        if (fonts.isEmpty()) loadLists()
    }

    /** Easy Doc: dokumen baru dari templat di assets/easy. */
    fun easyTemplate(key: String, title: String) = withEngine { e ->
        val app = getApplication<Application>()
        val file = withContext(Dispatchers.IO) {
            java.io.File(app.cacheDir, "$title.docx").also { out ->
                app.assets.open("easy/$key.docx").use { input -> out.outputStream().use { input.copyTo(it) } }
            }
        }
        e.command { open(file.absolutePath, null) }
        started(e, OpenDocument(title, null, false), edit = true)
    }

    fun newDocument(template: String) = withEngine { e ->""")

ed = ui / 'editor/EditorScreen.kt'
one(ed, '    val density = LocalDensity.current.density\n    val viewport',
    f'    val density = LocalDensity.current.density\n    val tablet = {E}.isTablet()\n    var navOn by remember {{ mutableStateOf(true) }}\n    val rulerContext = androidx.compose.ui.platform.LocalContext.current\n    val rulerPrefs = remember {{ rulerContext.getSharedPreferences("easydoc", android.content.Context.MODE_PRIVATE) }}\n    var rulerOn by remember {{ mutableStateOf(rulerPrefs.getBoolean("ruler", true)) }}\n    val viewport')
one(ed, '            vm.editing -> vm.stopEditing()\n', '            vm.editing && !tablet -> vm.stopEditing()\n')
one(ed, '    // the thread the Comments pane shows is marked on the pages\n', """    // tablet: langsung siap mengetik, halaman selebar layar
    LaunchedEffect(info.documentId, vm.editing) { if (tablet && !vm.editing) vm.easyEdit() }
    LaunchedEffect(viewport) {
        if (tablet) {
            kotlinx.coroutines.delay(300)
            viewport.fitWidth()
        }
    }

    // the thread the Comments pane shows is marked on the pages
""")
one(ed, 'val toolbarOn = vm.editing && ', 'val toolbarOn = !tablet && vm.editing && ')
one(ed, '                if (!vm.editing && !vm.findSettingsOpen && !vm.commentsOpen) {\n',
    f'                if (tablet && !vm.findSettingsOpen && !vm.commentsOpen) {{\n'
    f'                    {E}.EasyRibbon(vm, info, title, compact = landscape && imeBottom > 0, navOn = navOn, onNav = {{ navOn = !navOn }}, rulerOn = rulerOn, onRuler = {{ rulerOn = !rulerOn; rulerPrefs.edit().putBoolean("ruler", rulerOn).apply() }})\n'
    '                }\n'
    '                if (!tablet && !vm.editing && !vm.findSettingsOpen && !vm.commentsOpen) {\n')
one(ed, 'AnimatedVisibility(visible = vm.editing && !vm.paletteOpen', 'AnimatedVisibility(visible = !tablet && vm.editing && !vm.paletteOpen')
one(ed, '                Box(\n                    Modifier.weight(1f).fillMaxWidth().onSizeChanged {\n',
    f'                if (tablet && rulerOn && !mobile && !commentScreen) {E}.EasyRuler(vm, viewport, startInset = if (navOn) 220.dp else 0.dp)\n'
    '                Row(Modifier.weight(1f).fillMaxWidth()) {\n'
    f'                if (tablet && navOn && !commentScreen) {E}.EasyHeadings(vm, info, onClose = {{ navOn = false }})\n'
    '                Box(\n                    Modifier.weight(1f).fillMaxHeight().onSizeChanged {\n')
one(ed, '                if (vm.reading) {\n                    if (vm.audioSettingsOpen)',
    '                }\n                if (vm.reading) {\n                    if (vm.audioSettingsOpen)')
one(ed, 'if (!vm.editing && !vm.findOpen && !vm.reading && !vm.commentsOpen && !vm.headingsOpen && !vm.checkOpen) {\n                        ViewPill(',
    'if (!tablet && !vm.editing && !vm.findOpen && !vm.reading && !vm.commentsOpen && !vm.headingsOpen && !vm.checkOpen) {\n                        ViewPill(')
one(ed, '            }\n            // writing a reply or a new comment:',
    '                if (tablet && !commentScreen && imeBottom == 0 && !vm.paletteOpen) {\n'
    f'                    {E}.EasyStatus(\n'
    '                        vm, info,\n'
    '                        pageOf = { viewport.visiblePages().firstOrNull() ?: 0 },\n'
    '                        zoomOf = { (viewport.scale / (density * 160f / 72f) * 100f).toInt() },\n'
    '                    )\n'
    '                }\n'
    '            }\n            // writing a reply or a new comment:')
one(ed, 'import androidx.compose.foundation.layout.fillMaxSize\n',
    'import androidx.compose.foundation.layout.fillMaxHeight\nimport androidx.compose.foundation.layout.fillMaxSize\n')

# versi: ditulis ke GITHUB_ENV supaya file workflow tidak perlu diubah
VERSI, KODE = '0.3.2-beta', '30201'
if os.environ.get('GITHUB_ENV'):
    with open(os.environ['GITHUB_ENV'], 'a') as f:
        f.write(f'VERSION={VERSI}\nVERSION_CODE={KODE}\n')
done.append(f'tampilan v0.3 ({VERSI})')

print('Easy Doc: perubahan diterapkan ke')
for d in done:
    print('  -', d)
