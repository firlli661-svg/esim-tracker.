# eSIM Tracker (Android)

Starter project Android native untuk berbagi lokasi perangkat sendiri secara sadar dan dengan izin.

## Batasan privasi
Nomor eSIM/telepon bukan kunci untuk mengambil alamat atau lokasi seseorang. Aplikasi ini **tidak melacak nomor**. Kolom nomor hanya label/identitas; lokasi berasal dari GPS perangkat yang memberi izin dan baru dibagikan setelah pengguna menekan tombol.

## Build APK lewat GitHub
1. Buat repository baru di GitHub.
2. Upload seluruh isi folder proyek ini ke repository (jangan upload folder zip-nya saja).
3. Buka tab **Actions** dan pilih workflow **Build Android APK**.
4. Klik **Run workflow** (atau push ke branch `main`).
5. Setelah selesai, buka hasil workflow dan unduh artifact **eSIM-Tracker-debug**.
6. Ekstrak ZIP artifact untuk memperoleh `app-debug.apk`.

APK debug cocok untuk uji coba. Untuk distribusi publik, buat APK release yang ditandatangani dengan keystore milik Anda.

## Build lokal
Perlu JDK 17 dan Gradle 8.9, lalu jalankan:
```bash
gradle assembleDebug
```
