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

print('Easy Doc: perubahan diterapkan ke')
for d in done:
    print('  -', d)
