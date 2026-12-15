# DompetGW

Aplikasi desktop pencatatan keuangan personal sederhana berbasis **Java Swing** dan **MySQL**, dengan dukungan pratinjau serta cetak laporan menggunakan **JasperReports**.

## Fitur Utama

- **Manajemen Dompet**: Kelola akun penyimpanan dana (tunai, rekening bank, e-wallet) beserta pemantauan saldo secara otomatis.
- **Manajemen Kategori**: Pengelompokan pos keuangan berdasarkan tipe **Pemasukan** dan **Pengeluaran**.
- **Pencatatan Transaksi**: Pencatatan pemasukan dan pengeluaran harian yang otomatis menambah atau memotong saldo dompet secara transaksional (`commit` & `rollback`).
- **Cetak Laporan**: Tampilkan laporan data Dompet, Kategori, dan riwayat Transaksi melalui **JasperViewer**.
- **Pengecekan Koneksi**: Status koneksi database ditampilkan di halaman utama (`Koneksi database gagal!` bila tidak terhubung).
- **Tampilan Modern**: Menggunakan Look & Feel **FlatLaf**.

---

## Struktur Proyek

```text
DompetGW/
├── .github/workflows/build.yml   # CI/CD build otomatis Windows (.msi) & Linux (.tar.gz)
├── database/dbdompetgw.sql       # Skema dan data awal database MySQL
├── src/main/java/
│   ├── dompetgw/                 # Kode sumber Java Swing, Model, dan DAO
│   └── Laporan/                  # Template laporan JasperReports (.jrxml) & aset gambar
└── pom.xml                       # Konfigurasi Maven & dependency
```

## Prasyarat & Environment

### Jika menjalankan installer / app-image (Windows `.msi` / Linux `.tar.gz`)
- **Database Server**: MySQL atau MariaDB yang berjalan di port `3306` (bisa menggunakan XAMPP, LAMPP, Laragon, atau MySQL Server native).
- **Java Runtime tidak perlu diinstal terpisah**, karena JRE sudah dibundel di dalam paket aplikasi.

### Jika menjalankan atau mem-build dari source code
- **JDK**: Java Development Kit 21 atau lebih baru (dikembangkan dengan JDK 27).
  > Jika menggunakan JDK 21, sesuaikan `<maven.compiler.release>` di `pom.xml` menjadi `21`.
- **Build Tool**: Apache Maven 3.8+ atau Apache NetBeans.
- **Database Server**: MySQL / MariaDB.

---

## Cara Instalasi & Setup Database

### 1. Siapkan Database MySQL

1. Jalankan layanan **MySQL** di komputer Anda (misalnya melalui XAMPP Control Panel, atau `/opt/lampp/lampp start` di Linux).
2. Buka **phpMyAdmin** (`http://localhost/phpmyadmin`), pilih tab **Import**, unggah file `database/dbdompetgw.sql`, lalu klik **Go**.

   Atau via terminal:

   ```bash
   mysql -u root < database/dbdompetgw.sql
   ```

3. Pastikan database bernama **`DompetGW`** beserta tabel di dalamnya (`dompet`, `kategori`, `transaksi`) sudah terbentuk.

### 2. Jalankan Aplikasi

#### Windows
1. Unduh artefak build Windows (`.msi`) dari tab **Releases** (atau **Actions**) pada repositori ini.
2. Jalankan installer `DompetGW-1.0.0.msi` dan ikuti petunjuk instalasi.

#### Linux (App-Image)
1. Unduh arsip Linux (`DompetGW-Linux-x64.tar.gz`) dari tab **Releases** / **Actions**.
2. Ekstrak dan jalankan:

   ```bash
   tar -xzvf DompetGW-Linux-x64.tar.gz
   ./DompetGW/bin/DompetGW
   ```

#### Dari Source Code (NetBeans / Maven)
1. Clone repositori ini.
2. Buka proyek di **Apache NetBeans**.
3. Pastikan database sudah siap, lalu klik **Run** pada `dompetgw.MainFrame`.

   Atau lewat terminal:

   ```bash
   mvn clean package
   java -cp "target/DompetGW-1.0-SNAPSHOT.jar:target/lib/*" dompetgw.MainFrame
   ```

---

## Build & Packaging dari Source Code

### Linux (`app-image`)

Di Arch Linux, `jpackage --type deb` tidak didukung langsung, sehingga digunakan `app-image`.

```bash
mvn clean package

cp target/DompetGW-1.0-SNAPSHOT.jar target/lib/
mkdir -p target/lib/Laporan
cp src/main/java/Laporan/report*.jrxml target/lib/Laporan/
cp src/main/java/Laporan/{waves.jpg,wood.jpg} target/lib/Laporan/

rm -rf installer
jpackage --type app-image \
  --name DompetGW \
  --input target/lib \
  --main-jar DompetGW-1.0-SNAPSHOT.jar \
  --main-class dompetgw.MainFrame \
  --dest installer
```

Hasil: `installer/DompetGW/bin/DompetGW`.

### Windows (`msi`)

`jpackage` tidak bisa cross-compile dari Linux ke Windows. Build `.msi` dilakukan di Windows atau melalui **GitHub Actions** (`windows-latest`) dengan **WiX Toolset** terpasang.

```powershell
jpackage --type msi `
  --name DompetGW `
  --input target\lib `
  --main-jar DompetGW-1.0-SNAPSHOT.jar `
  --main-class dompetgw.MainFrame `
  --win-menu `
  --win-shortcut `
  --dest installer
```

---

## Keterbatasan & Kekurangan Saat Ini

Sebelum menjalankan aplikasi, perhatikan beberapa keterbatasan teknis berikut:

- **Konfigurasi Database Masih Hardcoded**: Pengaturan koneksi di `src/main/java/dompetgw/KoneksiDB.java` masih tertanam langsung di dalam kode dengan kredensial default:

  | Parameter | Default |
  |---|---|
  | Host | `localhost:3306` |
  | Nama Database | `DompetGW` (case-sensitive di Linux) |
  | Username | `root` |
  | Password | `""` (kosong) |

  Jika MySQL di komputer Anda menggunakan password atau port berbeda, aplikasi akan menampilkan peringatan **"Koneksi database gagal!"** dan kode `KoneksiDB.java` harus diubah lalu di-build ulang.

- **Bergantung pada MySQL Eksternal**: Aplikasi tidak menggunakan database embedded (seperti SQLite), sehingga server MySQL/MariaDB wajib dijalankan secara terpisah sebelum membuka aplikasi.

- **Belum Ada Fitur Backup/Restore di UI**: Pencadangan data masih dilakukan secara manual melalui phpMyAdmin atau `mysqldump`.

- **Dukungan Window Manager Wayland (Linux)**: Jika jendela aplikasi tampak kosong/putih di lingkungan Wayland/Sway, jalankan dengan variabel environment `_JAVA_AWT_WM_NONREPARENTING=1`:

  ```bash
  # Untuk hasil app-image
  _JAVA_AWT_WM_NONREPARENTING=1 ./DompetGW/bin/DompetGW

  # Untuk jalankan dari source code
  _JAVA_AWT_WM_NONREPARENTING=1 java -cp "target/DompetGW-1.0-SNAPSHOT.jar:target/lib/*" dompetgw.MainFrame
  ```
