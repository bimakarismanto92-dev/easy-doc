# Easy Doc (versi native)

Editor dokumen Android milik Easy Office: ringan karena berjalan native, dengan mesin dokumen Wordcraft (Rust).
Dibangun dari [wordcraft-android](https://github.com/bearcraft-studios/wordcraft-android) (lisensi MIT/Apache-2.0)
yang diganti merek: nama **Easy Doc**, ikon, warna navy-emas, dan menu bahasa Indonesia.

## Cara membangun APK
1. Upload semua isi folder ini ke repo GitHub baru (misal `easy-doc`).
2. Tab **Actions** → **Build Easy Doc** → tunggu hijau (±30–45 menit pertama kali; berikutnya lebih cepat).
3. Buka run yang hijau → **Artifacts** → unduh `EasyDoc-…` → ekstrak → pasang `EasyDoc-….apk`.

Easy Doc terpasang terpisah (id `id.easyoffice.doc`), tidak mengganggu Easy Office maupun WordCraft.

## Isi folder
- `rebrand/apply.py`: mengubah sumber asli (nama, id, ikon, warna, bahasa)
- `rebrand/Tr.kt`: daftar terjemahan menu ke bahasa Indonesia
- `rebrand/icon-512.png`: ikon aplikasi
- `keystore/easydoc.p12`: kunci tanda tangan (agar update bisa dipasang di atas versi lama)
- `.github/workflows/build.yml`: resep build di GitHub Actions

Hak cipta mesin dan aplikasi asli tetap milik pembuatnya (lihat LICENSE-MIT / LICENSE-APACHE di sumber asli).
