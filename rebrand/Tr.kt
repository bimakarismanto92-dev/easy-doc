package io.github.artcraftandroid.wordcraft.ui.tr

import androidx.compose.material3.LocalTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit

/**
 * Easy Doc: terjemahan tampilan ke bahasa Indonesia.
 * Hanya teks yang DITAMPILKAN yang diterjemahkan; nama/kunci di dalam kode tetap bahasa Inggris,
 * jadi logika aplikasi tidak berubah. Teks yang tidak ada di daftar tampil apa adanya.
 */
object Tr {
    private val M: Map<String, String> = hashMapOf(
        "A WordCraft template" to "Templat Easy Doc", "About" to "Tentang", "Above Chart" to "Di atas bagan",
        "Accent 1" to "Aksen 1", "Accent 2" to "Aksen 2", "Accent 3" to "Aksen 3", "Accent 4" to "Aksen 4", "Accent 5" to "Aksen 5", "Accent 6" to "Aksen 6",
        "Accept All Changes" to "Terima semua perubahan", "Accept and Move to Next" to "Terima lalu ke berikutnya", "Accept" to "Terima",
        "Add Bullet" to "Tambah poin", "Add Shape After" to "Tambah bentuk sesudah", "Add Shape Below" to "Tambah bentuk di bawah", "Add Shape" to "Tambah bentuk",
        "Add Space After Paragraph" to "Tambah spasi setelah paragraf", "Add Space Before Paragraph" to "Tambah spasi sebelum paragraf",
        "Add to Dictionary" to "Tambahkan ke kamus", "Add to Home screen" to "Tambahkan ke layar utama", "Address" to "Alamat",
        "Align Bottom" to "Rata bawah", "Align Left" to "Rata kiri", "Align Middle" to "Rata tengah", "Align Right" to "Rata kanan", "Align Top" to "Rata atas",
        "Alignment" to "Perataan", "All Fonts" to "Semua huruf", "All Markup" to "Semua tanda", "All issues" to "Semua masalah", "Alt Text" to "Teks alternatif",
        "An empty page" to "Halaman kosong", "Area" to "Area", "Arrange" to "Atur", "Arrow" to "Panah", "Author" to "Penulis",
        "Auto-Detected Headings" to "Judul terdeteksi otomatis", "AutoFit Contents" to "Sesuaikan dengan isi", "AutoFit Window" to "Sesuaikan dengan halaman", "AutoFit" to "Sesuaikan otomatis",
        "AutoSave" to "Simpan otomatis", "Automatic" to "Otomatis", "Automatically save files" to "Simpan file secara otomatis",
        "Back to where you were" to "Kembali ke posisi terakhir", "Banded Columns" to "Kolom berselang", "Banded Rows" to "Baris berselang", "Bar" to "Batang",
        "Basic List" to "Daftar dasar", "Basic Shapes" to "Bentuk dasar", "Behind Text" to "Di belakang teks", "Below" to "Di bawah", "Black" to "Hitam",
        "Blank Page" to "Halaman kosong", "Blank document" to "Dokumen kosong", "Blue" to "Biru", "Bold" to "Tebal", "Bottom" to "Bawah",
        "Box and Whisker" to "Kotak dan garis", "Breaks" to "Pemisah", "Bring Forward" to "Bawa maju", "Bring in Front of Text" to "Bawa ke depan teks", "Bring to Front" to "Bawa ke paling depan",
        "Browse" to "Telusuri", "Bullets" to "Poin", "Camera" to "Kamera", "Cancel" to "Batal", "Capitalize Each Word" to "Huruf Kapital Tiap Kata", "Center" to "Tengah",
        "Centered Overlay" to "Tumpang di tengah", "Change Case" to "Ubah huruf besar/kecil", "Characters (no spaces)" to "Karakter (tanpa spasi)", "Characters (with spaces)" to "Karakter (dengan spasi)",
        "Chart Title" to "Judul bagan", "Chart" to "Bagan", "Check Document" to "Periksa dokumen", "Check Mark" to "Tanda centang", "Choose an item" to "Pilih salah satu",
        "Clear Formatting" to "Hapus format", "Close Header & Footer" to "Tutup header & footer", "Close the comment pane" to "Tutup panel komentar", "Close" to "Tutup",
        "Collapse more options" to "Ciutkan pilihan", "Color" to "Warna", "Colorful" to "Berwarna", "Colors" to "Warna", "Column" to "Kolom", "Columns" to "Kolom",
        "Comment" to "Komentar", "Comments Pane" to "Panel komentar", "Comments" to "Komentar", "Continuous" to "Bersambung", "Copy" to "Salin",
        "Crop Graphic" to "Pangkas grafik", "Crop Picture" to "Pangkas gambar", "Crop Position" to "Posisi pangkasan", "Curved Connector" to "Penghubung lengkung",
        "Custom Margins" to "Margin khusus", "Custom Margins..." to "Margin khusus…", "Cut" to "Potong", "Cycle" to "Siklus", "Dark" to "Gelap", "Data Labels" to "Label data",
        "Decrease Indent" to "Kurangi inden", "Default View" to "Tampilan bawaan", "Default" to "Bawaan", "Delete All Comments in Document" to "Hapus semua komentar",
        "Delete Columns" to "Hapus kolom", "Delete Comment" to "Hapus komentar", "Delete Rows" to "Hapus baris", "Delete Table" to "Hapus tabel", "Delete thread" to "Hapus utas", "Delete" to "Hapus",
        "Demote" to "Turunkan level", "Dictation" to "Dikte", "Different First Page" to "Halaman pertama berbeda", "Different Odd & Even Pages" to "Halaman ganjil & genap berbeda",
        "Display Preferences" to "Preferensi tampilan", "Display for Review" to "Tampilan tinjauan", "Distribute Columns" to "Ratakan lebar kolom", "Distribute Rows" to "Ratakan tinggi baris", "Distribute" to "Ratakan",
        "Document Info" to "Info dokumen", "Document" to "Dokumen", "Documents on this phone and in your file apps" to "Dokumen di perangkat ini dan di aplikasi file",
        "Documents you open show here." to "Dokumen yang pernah dibuka muncul di sini.", "Don't Save" to "Jangan simpan", "Done" to "Selesai", "Down" to "Bawah", "Downloads" to "Unduhan",
        "Drag handle" to "Pegangan geser", "Draw with Pen" to "Gambar dengan pena", "Draw with Touch" to "Gambar dengan sentuhan", "Draw" to "Gambar", "Earlier" to "Sebelumnya",
        "Edit Footer" to "Sunting footer", "Edit Header" to "Sunting header", "Edit Link" to "Sunting tautan", "Edit Text" to "Sunting teks", "Edit" to "Sunting",
        "Elbow Connector" to "Penghubung siku", "Elements" to "Elemen", "Endnote" to "Catatan akhir", "Equation" to "Persamaan", "Even Page" to "Halaman genap",
        "Fast" to "Cepat", "Fill" to "Isian", "Find settings" to "Pengaturan cari", "Find" to "Cari", "Find..." to "Cari…", "First Column" to "Kolom pertama", "First Line" to "Baris pertama",
        "Fixed Column Width" to "Lebar kolom tetap", "Flow" to "Alur", "Font Color" to "Warna huruf", "Font Size" to "Ukuran huruf", "Font" to "Huruf", "Footer" to "Footer", "Footnote" to "Catatan kaki",
        "Four Diamonds" to "Empat wajik", "Funnel" to "Corong", "General" to "Umum", "Go to Endnote" to "Ke catatan akhir", "Go to Footnote" to "Ke catatan kaki",
        "Grammar" to "Tata bahasa", "Graphics Effects" to "Efek grafik", "Graphics" to "Grafik", "Green" to "Hijau", "HOME" to "BERANDA", "Hanging" to "Gantung",
        "Header & Footer" to "Header & footer", "Header Row" to "Baris judul", "Header" to "Header", "Headings" to "Judul", "Height" to "Tinggi",
        "Hide All Proofing Marks" to "Sembunyikan semua tanda ejaan", "Hide Proofing Marks in Selected Text" to "Sembunyikan tanda ejaan di teks terpilih", "Hierarchy" to "Hierarki",
        "Highlight" to "Stabilo", "Highlighter" to "Stabilo", "History" to "Riwayat", "Hollow Circle" to "Lingkaran kosong", "Home" to "Beranda", "Horizontal" to "Mendatar",
        "Ignore All" to "Abaikan semua", "In Front of Text" to "Di depan teks", "In Line with Text" to "Sebaris dengan teks", "Include Page Count" to "Sertakan jumlah halaman",
        "Include textboxes, footnotes and endnotes" to "Termasuk kotak teks, catatan kaki, dan catatan akhir", "Increase Indent" to "Tambah inden", "Ink Color" to "Warna tinta",
        "Ink Editor" to "Penyunting tinta", "Ink Thickness" to "Tebal tinta", "Inner" to "Dalam", "Insert Column Left" to "Sisip kolom kiri", "Insert Column Right" to "Sisip kolom kanan",
        "Insert Link..." to "Sisipkan tautan…", "Insert Row Above" to "Sisip baris di atas", "Insert Row Below" to "Sisip baris di bawah", "Insert Rows and Columns" to "Sisip baris dan kolom",
        "Insert Table" to "Sisipkan tabel", "Insert" to "Sisipkan", "Inside" to "Dalam", "Italic" to "Miring", "Justify" to "Rata kiri-kanan", "Keywords" to "Kata kunci",
        "Landscape" to "Mendatar (lanskap)", "Language" to "Bahasa", "Last Column" to "Kolom terakhir", "Layout" to "Tata Letak", "Left" to "Kiri",
        "Left-to-Right Text Direction" to "Arah teks kiri ke kanan", "Left-to-Right" to "Kiri ke kanan", "Legend" to "Legenda", "Light" to "Terang",
        "Line Spacing" to "Spasi baris", "Line Spacing:" to "Spasi baris:", "Line" to "Garis", "Linear" to "Linear", "Lines" to "Garis", "Link" to "Tautan",
        "Maps" to "Peta", "Margins" to "Margin", "Mark as decorative" to "Tandai sebagai hiasan", "Mark text as:" to "Tandai teks sebagai:", "Match Case" to "Cocokkan huruf besar/kecil",
        "Match Word" to "Cocokkan kata utuh", "Matrix" to "Matriks", "Merge Cells" to "Gabung sel", "Middle" to "Tengah", "Mirrored" to "Cermin", "Mobile View" to "Tampilan HP",
        "Moderate" to "Sedang", "Monochromatic" to "Satu warna", "More Colors" to "Warna lain", "More Formatting" to "Format lainnya", "More Options" to "Pilihan lain",
        "More thread actions" to "Tindakan utas lainnya", "Narrow" to "Sempit", "New Comment" to "Komentar baru", "New blank document" to "Dokumen kosong baru", "New comment" to "Komentar baru", "New" to "Baru",
        "Next Change" to "Perubahan berikutnya", "Next Comment" to "Komentar berikutnya", "Next Page" to "Halaman berikutnya", "Next comment" to "Komentar berikutnya",
        "No Color" to "Tanpa warna", "No Fill" to "Tanpa isian", "No Markup" to "Tanpa tanda", "No Reflection" to "Tanpa pantulan", "No Shadow" to "Tanpa bayangan",
        "No app on this phone can do that." to "Tidak ada aplikasi di perangkat ini yang bisa melakukannya.", "No comments yet. Select some text and add one." to "Belum ada komentar. Pilih teks lalu tambahkan komentar.",
        "No items available." to "Tidak ada item.", "No results" to "Tidak ditemukan", "None" to "Tidak ada", "Number Format" to "Format nomor", "Number Format:" to "Format nomor:",
        "Numbering" to "Penomoran", "Odd Page" to "Halaman ganjil", "Off" to "Mati", "On" to "Nyala", "One Page" to "Satu halaman", "One" to "Satu",
        "Open Link" to "Buka tautan", "Open a document" to "Buka dokumen", "Open" to "Buka", "Options" to "Pilihan", "Orientation" to "Orientasi", "Original" to "Asli",
        "Other" to "Lainnya", "Outer" to "Luar", "Outline" to "Garis tepi", "Outside" to "Luar", "Oval" to "Oval", "Page Breaks" to "Pemisah halaman", "Page Number" to "Nomor halaman",
        "Page Width" to "Lebar halaman", "Page" to "Halaman", "Pages" to "Halaman", "Paragraph Formatting" to "Format paragraf", "Paste" to "Tempel", "Pen" to "Pena",
        "Perspective" to "Perspektif", "Photos" to "Foto", "Picture Effects" to "Efek gambar", "Picture Position" to "Posisi gambar", "Picture" to "Gambar", "Pictures" to "Gambar",
        "Pie" to "Pai", "Portrait" to "Tegak (potret)", "Post comment" to "Kirim komentar", "Post reply" to "Kirim balasan", "Post" to "Kirim", "Presets" to "Prasetel",
        "Previous Change" to "Perubahan sebelumnya", "Previous Comment" to "Komentar sebelumnya", "Previous comment" to "Komentar sebelumnya", "Print Layout" to "Tata letak cetak",
        "Print View" to "Tampilan cetak", "Print" to "Cetak", "Process" to "Proses", "Professional" to "Profesional", "Promote" to "Naikkan level",
        "Proofing and Language" to "Ejaan dan bahasa", "Proofing" to "Ejaan", "Pyramid" to "Piramida", "Radial" to "Radial", "Read Aloud" to "Bacakan",
        "Reading Speed" to "Kecepatan baca", "Recent Shapes" to "Bentuk terakhir", "Recent Styles" to "Gaya terakhir", "Recent" to "Terbaru", "Recently Used" to "Baru dipakai",
        "Rectangle" to "Persegi panjang", "Red" to "Merah", "Redo" to "Ulangi", "Reflection Variations" to "Variasi pantulan", "Reflection" to "Pantulan",
        "Reject All Changes" to "Tolak semua perubahan", "Reject and Move to Next" to "Tolak lalu ke berikutnya", "Reject" to "Tolak", "Remove Footer" to "Hapus footer",
        "Remove Header" to "Hapus header", "Remove Link" to "Hapus tautan", "Remove Page Numbers" to "Hapus nomor halaman", "Remove Space After Paragraph" to "Hapus spasi setelah paragraf",
        "Remove Space Before Paragraph" to "Hapus spasi sebelum paragraf", "Remove from list" to "Hapus dari daftar", "Reopen thread" to "Buka lagi utas", "Repeat Header Rows" to "Ulangi baris judul",
        "Replace All" to "Ganti semua", "Replace" to "Ganti", "Replace..." to "Ganti…", "Replaced 1 item." to "1 item diganti.", "Reply" to "Balas", "Report" to "Laporan",
        "Reset" to "Atur ulang", "Resolve Comment" to "Selesaikan komentar", "Resolve thread" to "Selesaikan utas", "Resolve" to "Selesaikan", "Resume" to "Riwayat hidup",
        "Review" to "Tinjau", "Right Arrow" to "Panah kanan", "Right" to "Kanan", "Right-to-Left Text Direction" to "Arah teks kanan ke kiri", "Right-to-Left" to "Kanan ke kiri",
        "Rounded" to "Membulat", "Rows" to "Baris", "Sample" to "Contoh", "Save As" to "Simpan sebagai", "Save changes?" to "Simpan perubahan?", "Save" to "Simpan",
        "Scan Document" to "Pindai dokumen", "Search for a command" to "Cari perintah", "Section Breaks" to "Pemisah bagian", "Send Backward" to "Kirim mundur",
        "Send Behind Text" to "Kirim ke belakang teks", "Send to Back" to "Kirim ke paling belakang", "Sentence case." to "Huruf awal kalimat.", "Settings" to "Setelan",
        "Shading" to "Arsiran", "Shadow" to "Bayangan", "Shape Styles" to "Gaya bentuk", "Shape" to "Bentuk", "Shapes" to "Bentuk", "Share as PDF" to "Bagikan sebagai PDF", "Share" to "Bagikan",
        "Show Commands" to "Tampilkan perintah", "Show Word Count" to "Tampilkan jumlah kata", "Show" to "Tampilkan", "Simple Markup" to "Tanda sederhana", "Size" to "Ukuran",
        "Slow" to "Lambat", "Snipped" to "Terpotong", "Solid Circle" to "Lingkaran penuh", "Solid Square" to "Kotak penuh", "Something went wrong." to "Terjadi kesalahan.",
        "Sounds Like (English)" to "Bunyi mirip (Inggris)", "Space" to "Spasi", "Special Indent" to "Inden khusus", "Speech isn't available on this phone." to "Suara tidak tersedia di perangkat ini.",
        "Spelling" to "Ejaan", "Split Cells..." to "Pisah sel…", "Square" to "Persegi", "Standard Colors" to "Warna standar", "Start WordCraft in Mobile View" to "Buka Easy Doc dalam Tampilan HP",
        "Start writing" to "Mulai menulis", "Strikethrough" to "Coret", "Stroke Eraser" to "Penghapus goresan", "Style Options" to "Pilihan gaya", "Style" to "Gaya", "Styles" to "Gaya",
        "Subject" to "Subjek", "Subscript" to "Subskrip", "Suggested" to "Disarankan", "Sunburst" to "Sunburst", "Superscript" to "Superskrip",
        "Switch to Dark Background" to "Ganti ke latar gelap", "Switch to Light Background" to "Ganti ke latar terang", "System Default" to "Ikuti sistem",
        "Table Styles" to "Gaya tabel", "Table" to "Tabel", "Tell me" to "Cari perintah", "Text Box" to "Kotak teks", "Text Encoding" to "Pengodean teks",
        "Text Rotation" to "Putar teks", "Text Wrapping" to "Pembungkusan teks", "Text to display" to "Teks yang ditampilkan", "Text" to "Teks",
        "That document can't be opened any more." to "Dokumen itu tidak bisa dibuka lagi.", "The document can't be read." to "Dokumen tidak bisa dibaca.",
        "The document can't be saved there." to "Dokumen tidak bisa disimpan di sana.", "The picture can't be read." to "Gambar tidak bisa dibaca.",
        "Theme Colors" to "Warna tema", "Theme Fonts" to "Huruf tema", "Theme Styles" to "Gaya tema", "Theme" to "Tema", "There's nothing to read." to "Tidak ada yang bisa dibacakan.",
        "Thickness" to "Ketebalan", "This device" to "Perangkat ini", "This document is protected with a password." to "Dokumen ini dilindungi kata sandi.",
        "This home screen doesn't take shortcuts." to "Layar utama ini tidak mendukung pintasan.", "This week" to "Minggu ini", "Three" to "Tiga", "Through" to "Menembus",
        "Tight" to "Rapat", "Title" to "Judul", "Today" to "Hari ini", "Top and Bottom" to "Atas dan bawah", "Top" to "Atas", "Total Row" to "Baris total",
        "Track Changes" to "Lacak perubahan", "Treemap" to "Peta pohon", "Two" to "Dua", "Type" to "Jenis", "UPPERCASE" to "HURUF BESAR", "Underline" to "Garis bawah",
        "Undo" to "Urungkan", "Up" to "Atas", "Update" to "Perbarui", "Upper" to "Atas", "View" to "Tampilan", "Voice" to "Suara", "Waterfall" to "Air terjun",
        "Wide" to "Lebar", "Width" to "Lebar", "Word Count" to "Jumlah kata", "WordCraft isn't allowed to do that." to "Easy Doc tidak diizinkan melakukannya.",
        "WordCraft" to "Easy Doc", "Words" to "Kata", "Wrap Text" to "Bungkus teks", "X Y (Scatter)" to "X Y (sebar)", "Yesterday" to "Kemarin",
        "Zoom In" to "Perbesar", "Zoom Out" to "Perkecil", "Letter" to "Surat", "Open material" to "Buka bahan"
    )

    /** Terjemahkan teks tampilan; ganti juga nama "WordCraft" di kalimat yang tidak ada di daftar. */
    fun t(s: String): String = M[s] ?: if (s.contains("WordCraft")) s.replace("WordCraft", "Easy Doc") else s
}

@Composable
fun Text(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    fontSize: TextUnit = TextUnit.Unspecified,
    fontStyle: FontStyle? = null,
    fontWeight: FontWeight? = null,
    fontFamily: FontFamily? = null,
    letterSpacing: TextUnit = TextUnit.Unspecified,
    textDecoration: TextDecoration? = null,
    textAlign: TextAlign? = null,
    lineHeight: TextUnit = TextUnit.Unspecified,
    overflow: TextOverflow = TextOverflow.Clip,
    softWrap: Boolean = true,
    maxLines: Int = Int.MAX_VALUE,
    minLines: Int = 1,
    onTextLayout: ((TextLayoutResult) -> Unit)? = null,
    style: TextStyle = LocalTextStyle.current,
) = androidx.compose.material3.Text(
    text = Tr.t(text), modifier = modifier, color = color, fontSize = fontSize, fontStyle = fontStyle, fontWeight = fontWeight,
    fontFamily = fontFamily, letterSpacing = letterSpacing, textDecoration = textDecoration, textAlign = textAlign, lineHeight = lineHeight,
    overflow = overflow, softWrap = softWrap, maxLines = maxLines, minLines = minLines, onTextLayout = onTextLayout, style = style,
)

@Composable
fun Text(
    text: AnnotatedString,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    fontSize: TextUnit = TextUnit.Unspecified,
    fontStyle: FontStyle? = null,
    fontWeight: FontWeight? = null,
    fontFamily: FontFamily? = null,
    letterSpacing: TextUnit = TextUnit.Unspecified,
    textDecoration: TextDecoration? = null,
    textAlign: TextAlign? = null,
    lineHeight: TextUnit = TextUnit.Unspecified,
    overflow: TextOverflow = TextOverflow.Clip,
    softWrap: Boolean = true,
    maxLines: Int = Int.MAX_VALUE,
    minLines: Int = 1,
    onTextLayout: (TextLayoutResult) -> Unit = {},
    style: TextStyle = LocalTextStyle.current,
) = androidx.compose.material3.Text(
    text = text, modifier = modifier, color = color, fontSize = fontSize, fontStyle = fontStyle, fontWeight = fontWeight,
    fontFamily = fontFamily, letterSpacing = letterSpacing, textDecoration = textDecoration, textAlign = textAlign, lineHeight = lineHeight,
    overflow = overflow, softWrap = softWrap, maxLines = maxLines, minLines = minLines, onTextLayout = onTextLayout, style = style,
)
