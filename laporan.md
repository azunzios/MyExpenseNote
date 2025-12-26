# LAPORAN PRAKTIKUM
## Aplikasi My Expense Note

---

## 1. PENDAHULUAN

### 1.1 Tentang Aplikasi
Aplikasi **My Expense Note** adalah aplikasi pencatat keuangan sederhana yang dibuat untuk membantu pengguna mencatat pengeluaran dan pendapatan mereka. Aplikasi ini dibangun menggunakan bahasa pemrograman Kotlin dengan teknologi modern Android.

### 1.2 Tujuan Aplikasi
Aplikasi ini dibuat dengan tujuan:
- Memudahkan pengguna dalam mencatat transaksi keuangan
- Menyimpan data transaksi secara lokal di perangkat
- Menampilkan laporan keuangan yang terorganisir
- Mendukung banyak profil pengguna

---

## 2. TEKNOLOGI YANG DIGUNAKAN

### 2.1 Bahasa Pemrograman
- **Kotlin versi 2.0** - Bahasa pemrograman yang digunakan untuk menulis seluruh kode aplikasi

### 2.2 Library dan Framework Utama

#### a) Jetpack Compose
- **Fungsi**: Digunakan untuk membuat tampilan aplikasi (UI)
- **Penerapan**: Semua halaman aplikasi dibuat menggunakan Compose
- **Contoh penggunaan**:
```kotlin
@Composable
fun MainScreen() {
    Column {
        Text("Selamat Datang")
        Button(onClick = { }) {
            Text("Klik Saya")
        }
    }
}
```

#### b) Room Database
- **Fungsi**: Digunakan untuk menyimpan data di perangkat
- **Penerapan**: Menyimpan data profil dan transaksi
- **File terkait**: 
  - `AppDatabase.kt` - Konfigurasi database
  - `ExpenseDao.kt` - Operasi data transaksi
  - `ProfileDao.kt` - Operasi data profil

**Contoh kode Room Database**:
```kotlin
@Database(
    entities = [Profile::class, Expense::class],
    version = 2
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun profileDao(): ProfileDao
    abstract fun expenseDao(): ExpenseDao
}
```

#### c) ViewModel & StateFlow
- **Fungsi**: Mengelola data dan status aplikasi
- **Penerapan**: File `ExpenseViewModel.kt` mengelola semua data
- **Contoh penggunaan**:
```kotlin
class ExpenseViewModel : AndroidViewModel {
    val expenses: StateFlow<List<Expense>>
    val currentProfile: StateFlow<Profile?>
    
    fun addExpense(title: String, amount: Double) {
        // Menyimpan data ke database
    }
}
```

#### d) Coroutines
- **Fungsi**: Menjalankan operasi database tanpa membuat aplikasi lambat
- **Penerapan**: Semua operasi database menggunakan coroutines
- **Contoh**:
```kotlin
viewModelScope.launch {
    expenseDao.insertExpense(expense)
}
```

#### e) DataStore Preferences
- **Fungsi**: Menyimpan pengaturan sederhana
- **Penerapan**: Menyimpan profil yang sedang aktif

---

## 3. STRUKTUR DATABASE

### 3.1 Tabel Profiles
Tabel ini digunakan untuk menyimpan data profil pengguna.

| Kolom | Tipe Data | Keterangan |
|-------|-----------|------------|
| id | Long | Nomor unik profil (otomatis) |
| name | String | Nama profil |
| isDefault | Boolean | Penanda profil utama |

**Contoh data**:
```
id: 1, name: "Default", isDefault: true
id: 2, name: "Pribadi", isDefault: false
```

### 3.2 Tabel Expenses
Tabel ini digunakan untuk menyimpan data transaksi.

| Kolom | Tipe Data | Keterangan |
|-------|-----------|------------|
| id | Long | Nomor unik transaksi (otomatis) |
| profileId | Long | ID profil pemilik transaksi |
| title | String | Keterangan transaksi |
| amount | Double | Jumlah uang |
| type | String | Jenis: EXPENSE atau INCOME |
| timestamp | Long | Waktu transaksi dibuat |

**Contoh data**:
```
id: 1, profileId: 1, title: "Beli makan", 
amount: 25000, type: "EXPENSE", timestamp: 1702598400000
```

---

## 4. FITUR-FITUR APLIKASI

### 4.1 Halaman Utama (MainActivity)

#### Komponen yang ditampilkan:
1. **Header Bar**
   - Tombol "Laporan" untuk melihat semua transaksi
   - Nama profil yang sedang aktif
   - Tombol pengaturan

2. **Formulir Input**
   - Pilihan tipe transaksi (Pengeluaran/Pendapatan)
   - Input keterangan transaksi
   - Input nominal uang

3. **Preview Nota**
   - Menampilkan pratinjau transaksi sebelum disimpan
   - Tampilan seperti kertas nota fisik
   - Warna berbeda untuk pengeluaran (merah) dan pendapatan (hijau)

4. **Tombol Geser (Slide to Record)**
   - Tombol yang harus digeser untuk menyimpan data
   - Memberikan getaran (haptic feedback) saat digeser

**Contoh kode komponen utama**:
```kotlin
@Composable
fun MainScreen() {
    var title by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    
    Column {
        // Input keterangan
        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Keterangan") }
        )
        
        // Input nominal
        OutlinedTextField(
            value = amount,
            onValueChange = { amount = it },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            )
        )
        
        // Tombol simpan
        SlideToRecord(
            onSlideComplete = {
                viewModel.addExpense(title, amount.toDouble())
            }
        )
    }
}
```

### 4.2 Halaman Laporan (ReportActivity)

#### Fitur yang tersedia:
1. **Filter Bulan**
   - Pengguna bisa memilih bulan dan tahun
   - Data yang ditampilkan sesuai bulan yang dipilih

2. **Informasi Ringkasan**
   - Menampilkan nama profil
   - Menampilkan nilai NET (Pendapatan - Pengeluaran)

3. **Daftar Transaksi**
   - Semua transaksi ditampilkan dalam bentuk list
   - Setiap transaksi menampilkan tanggal, keterangan, dan nominal
   - Warna berbeda untuk pengeluaran dan pendapatan

4. **Export ke CSV**
   - Tombol untuk mengekspor data ke file CSV
   - File bisa dibagikan ke aplikasi lain

**Contoh kode filter bulan**:
```kotlin
val filteredExpenses = expenses.filter { expense ->
    val cal = Calendar.getInstance()
    cal.timeInMillis = expense.timestamp
    cal.get(Calendar.MONTH) == selectedMonth
}
```

### 4.3 Halaman Pengaturan (SettingsActivity)

#### Fungsi yang tersedia:
1. **Tambah Profil Baru**
   - Pengguna bisa membuat profil baru
   - Bisa mengatur sebagai profil default

2. **Edit Profil**
   - Mengubah nama profil
   - Mengubah status default

3. **Hapus Profil**
   - Menghapus profil yang tidak digunakan
   - Profil default tidak bisa dihapus (dilindungi)

---

## 5. KOMPONEN KHUSUS

### 5.1 SlideToRecord Component
Komponen ini adalah tombol geser yang digunakan untuk menyimpan transaksi.

**Cara kerja**:
1. Pengguna menggeser tombol dari kiri ke kanan
2. Saat digeser, tombol memberikan getaran kecil
3. Jika digeser sampai ujung, data akan disimpan
4. Jika tidak sampai ujung, tombol akan kembali ke posisi awal

**Kode sederhana**:
```kotlin
@Composable
fun SlideToRecord(onSlideComplete: () -> Unit) {
    var offsetX by remember { mutableFloatStateOf(0f) }
    
    Box(
        modifier = Modifier
            .pointerInput(Unit) {
                detectHorizontalDragGestures { _, dragAmount ->
                    offsetX += dragAmount
                    if (offsetX >= maxOffset) {
                        onSlideComplete()
                        offsetX = 0f
                    }
                }
            }
    ) {
        // Tampilan tombol geser
    }
}
```

### 5.2 NumberKeyboard Component
Komponen keyboard angka bawaan Android yang muncul saat input nominal.

**Penerapan**:
```kotlin
OutlinedTextField(
    value = amount,
    onValueChange = { newValue ->
        if (newValue.all { it.isDigit() }) {
            amount = newValue
        }
    },
    keyboardOptions = KeyboardOptions(
        keyboardType = KeyboardType.Number
    )
)
```

---

## 6. ALUR KERJA APLIKASI

### 6.1 Alur Menyimpan Transaksi
```
1. Pengguna membuka aplikasi
   ↓
2. Pengguna memilih tipe (Pengeluaran/Pendapatan)
   ↓
3. Pengguna mengisi keterangan
   ↓
4. Pengguna mengisi nominal
   ↓
5. Pengguna menggeser tombol "Slide to Record"
   ↓
6. Data disimpan ke database melalui ViewModel
   ↓
7. Formulir dikosongkan otomatis
   ↓
8. Transaksi muncul di daftar
```

### 6.2 Alur Melihat Laporan
```
1. Pengguna klik tombol "Laporan"
   ↓
2. Aplikasi membuka halaman laporan
   ↓
3. Data transaksi bulan ini ditampilkan
   ↓
4. Pengguna bisa memilih bulan lain
   ↓
5. Data difilter sesuai bulan yang dipilih
   ↓
6. Pengguna bisa export ke CSV jika perlu
```

### 6.3 Alur Mengelola Profil
```
1. Pengguna klik tombol pengaturan
   ↓
2. Aplikasi membuka halaman pengaturan
   ↓
3. Pengguna bisa:
   - Tambah profil baru
   - Edit profil yang ada
   - Hapus profil (kecuali default)
   - Set profil sebagai default
   ↓
4. Perubahan langsung tersimpan di database
```

---

## 7. DEPENDENSI LIBRARY

Berikut adalah library yang digunakan beserta versinya:

### 7.1 Core Libraries
```gradle
// Kotlin
implementation("androidx.core:core-ktx:1.12.0")
implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.7.0")

// Jetpack Compose
implementation("androidx.activity:activity-compose:1.8.2")
implementation("androidx.compose.ui:ui:1.6.0")
implementation("androidx.compose.material3:material3:1.2.0")
```

### 7.2 Room Database
```gradle
implementation("androidx.room:room-runtime:2.6.1")
implementation("androidx.room:room-ktx:2.6.1")
ksp("androidx.room:room-compiler:2.6.1")
```
- **room-runtime**: Library utama Room
- **room-ktx**: Ekstensi untuk Kotlin Coroutines
- **room-compiler**: Prosesor untuk generate kode otomatis

### 7.3 ViewModel
```gradle
implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.0")
```
- Digunakan untuk state management

### 7.4 Navigation
```gradle
implementation("androidx.navigation:navigation-compose:2.7.7")
```
- Digunakan untuk navigasi antar halaman

### 7.5 DataStore
```gradle
implementation("androidx.datastore:datastore-preferences:1.1.1")
```
- Digunakan untuk menyimpan preferensi

---

## 8. MIGRASI DATABASE

### 8.1 Versi Database
Aplikasi ini menggunakan database versi 2. Perubahan dari versi 1 ke versi 2 adalah penambahan kolom `type` pada tabel `expenses`.

### 8.2 Kode Migrasi
```kotlin
private val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL(
            "ALTER TABLE expenses ADD COLUMN type TEXT NOT NULL DEFAULT 'EXPENSE'"
        )
    }
}
```

**Penjelasan**:
- Migrasi ini menambahkan kolom baru bernama `type`
- Tipe data kolom adalah TEXT
- Nilai default adalah 'EXPENSE'
- Semua data lama otomatis mendapat nilai 'EXPENSE'

---

## 9. FITUR TAMBAHAN

### 9.1 Haptic Feedback
Aplikasi memberikan getaran saat pengguna berinteraksi dengan tombol geser.

**Implementasi**:
```kotlin
view.performHapticFeedback(
    HapticFeedbackConstants.VIRTUAL_KEY
)
```

### 9.2 Export CSV
Pengguna bisa mengekspor data transaksi ke format CSV.

**Format file CSV**:
```csv
Tanggal,Waktu,Keterangan,Tipe,Nominal
14/12/2025,10:30,Beli makan,Pengeluaran,25000
14/12/2025,15:00,Gaji,Pendapatan,5000000
```

**Kode export**:
```kotlin
fun exportToCSV(expenses: List<Expense>) {
    FileWriter(file).use { writer ->
        writer.append("Tanggal,Waktu,Keterangan,Tipe,Nominal\n")
        
        expenses.forEach { expense ->
            val date = dateFormat.format(Date(expense.timestamp))
            val time = timeFormat.format(Date(expense.timestamp))
            writer.append("$date,$time,${expense.title},${expense.type},${expense.amount}\n")
        }
    }
}
```

### 9.3 Material Design 3
Aplikasi menggunakan Material Design 3 untuk tampilan yang modern dan konsisten.

**Fitur yang diterapkan**:
- Warna dinamis sesuai tema sistem
- Rounded corners pada komponen
- Elevation dan shadow yang tepat
- Typography yang konsisten

---

## 10. CARA MENGGUNAKAN APLIKASI

### 10.1 Pertama Kali Membuka
1. Aplikasi otomatis membuat profil "Default"
2. Profil ini akan menjadi profil aktif

### 10.2 Mencatat Pengeluaran
1. Pilih "Pengeluaran" pada radio button
2. Isi keterangan (contoh: "Beli makan siang")
3. Isi nominal (contoh: "25000")
4. Geser tombol di bawah sampai ujung
5. Data tersimpan otomatis

### 10.3 Mencatat Pendapatan
1. Pilih "Pendapatan" pada radio button
2. Isi keterangan (contoh: "Gaji bulanan")
3. Isi nominal (contoh: "5000000")
4. Geser tombol di bawah sampai ujung
5. Data tersimpan otomatis

### 10.4 Melihat Laporan
1. Klik tombol "Laporan" di pojok kiri atas
2. Pilih bulan yang ingin dilihat
3. Semua transaksi bulan tersebut akan ditampilkan
4. Nilai NET akan dihitung otomatis

### 10.5 Mengelola Profil
1. Klik tombol pengaturan (ikon gear)
2. Untuk tambah profil: klik tombol "+"
3. Untuk edit profil: klik profil yang ingin diedit
4. Untuk hapus profil: klik tombol hapus pada profil

---

## 11. STRUKTUR FILE PROYEK

```
app/
├── src/main/
│   ├── java/com/example/myexpensenote/
│   │   ├── data/
│   │   │   ├── AppDatabase.kt          (Konfigurasi database)
│   │   │   ├── Expense.kt              (Model data transaksi)
│   │   │   ├── ExpenseDao.kt           (Operasi database transaksi)
│   │   │   ├── Profile.kt              (Model data profil)
│   │   │   └── ProfileDao.kt           (Operasi database profil)
│   │   │
│   │   ├── ui/
│   │   │   ├── components/
│   │   │   │   ├── SlideToRecord.kt    (Komponen tombol geser)
│   │   │   │   └── NumberKeyboard.kt   (Komponen keyboard angka)
│   │   │   └── theme/
│   │   │       ├── Color.kt            (Definisi warna)
│   │   │       ├── Theme.kt            (Tema aplikasi)
│   │   │       └── Type.kt             (Tipografi)
│   │   │
│   │   ├── MainActivity.kt             (Halaman utama)
│   │   ├── ReportActivity.kt           (Halaman laporan)
│   │   ├── SettingsActivity.kt         (Halaman pengaturan)
│   │   └── ExpenseViewModel.kt         (Pengelola data)
│   │
│   ├── res/
│   │   ├── values/
│   │   │   └── strings.xml             (Teks aplikasi)
│   │   └── xml/
│   │       └── provider_paths.xml      (Konfigurasi file provider)
│   │
│   └── AndroidManifest.xml             (Konfigurasi aplikasi)
│
└── build.gradle.kts                    (Dependensi library)
```

---

## 12. KESIMPULAN

### 12.1 Ringkasan
Aplikasi My Expense Note adalah aplikasi pencatat keuangan yang:
- Mudah digunakan dengan antarmuka yang sederhana
- Menyimpan data secara lokal menggunakan Room Database
- Mendukung banyak profil pengguna
- Bisa mencatat pengeluaran dan pendapatan
- Menampilkan laporan yang terorganisir per bulan
- Bisa mengekspor data ke format CSV

### 12.2 Teknologi Utama
1. **Kotlin 2.0** - Bahasa pemrograman
2. **Jetpack Compose** - Framework UI modern
3. **Room Database** - Penyimpanan data lokal
4. **ViewModel & StateFlow** - Manajemen state
5. **Coroutines** - Operasi asynchronous

### 12.3 Keunggulan Aplikasi
- Tidak memerlukan koneksi internet
- Data tersimpan aman di perangkat
- Tampilan modern dengan Material Design 3
- Haptic feedback untuk pengalaman yang lebih baik
- Export data untuk backup atau analisis

---

## 13. LAMPIRAN

### 13.1 Contoh Penggunaan Room Database

**Membuat Entity (Model Data)**:
```kotlin
@Entity(tableName = "expenses")
data class Expense(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val profileId: Long,
    val title: String,
    val amount: Double,
    val type: String,
    val timestamp: Long
)
```

**Membuat DAO (Data Access Object)**:
```kotlin
@Dao
interface ExpenseDao {
    @Query("SELECT * FROM expenses WHERE profileId = :profileId")
    fun getExpensesByProfile(profileId: Long): Flow<List<Expense>>
    
    @Insert
    suspend fun insertExpense(expense: Expense)
    
    @Delete
    suspend fun deleteExpense(expense: Expense)
}
```

**Menggunakan Database di ViewModel**:
```kotlin
class ExpenseViewModel : AndroidViewModel {
    private val database = AppDatabase.getDatabase(application)
    private val expenseDao = database.expenseDao()
    
    fun addExpense(title: String, amount: Double, type: String) {
        viewModelScope.launch {
            expenseDao.insertExpense(
                Expense(
                    profileId = currentProfile.id,
                    title = title,
                    amount = amount,
                    type = type
                )
            )
        }
    }
}
```

### 13.2 Contoh Penggunaan StateFlow

**Di ViewModel**:
```kotlin
private val _currentProfile = MutableStateFlow<Profile?>(null)
val currentProfile: StateFlow<Profile?> = _currentProfile.asStateFlow()
```

**Di Composable**:
```kotlin
@Composable
fun MainScreen(viewModel: ExpenseViewModel) {
    val currentProfile by viewModel.currentProfile.collectAsState()
    
    Text(text = "Profil: ${currentProfile?.name ?: "Tidak ada"}")
}
```

### 13.3 Contoh Penggunaan Coroutines

**Operasi Database**:
```kotlin
viewModelScope.launch {
    // Operasi ini berjalan di background thread
    val profile = profileDao.getDefaultProfile()
    
    // Update UI di main thread
    _currentProfile.value = profile
}
```

---

**Dibuat oleh**: Narangga Khoirul Utama
**Tanggal**: 25 Desember 2025  
**Mata Kuliah**: Pemrograman Platform Khusus  (PPK)  
**Semester**: 5
