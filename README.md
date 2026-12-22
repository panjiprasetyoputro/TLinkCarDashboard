# T-Link Car Dashboard (Android Auto Coolwalk Style)

Aplikasi Android native (**Kotlin + Jetpack Compose**) bergaya **Android Auto Coolwalk** yang dirancang khusus untuk digunakan melalui **T-Link screen mirroring** di headunit mobil Toyota.

## Fitur Utama

### 1. Konfigurasi Layar & Anti-Overheat AMOLED
- **Sensor Landscape & Immersive Fullscreen**: Selalu berjalan mendatar (`sensorLandscape`) dengan status bar & navigation bar tersembunyi.
- **Keep Screen On**: Menggunakan `FLAG_KEEP_SCREEN_ON` agar layar HP tidak mati saat T-Link aktif.
- **Tombol Fake Screen Off / Dimmer (Side Rail kiri)**:
  - **Ketuk**: Mengaktifkan mode redup (`screenBrightness = 0.01f`).
  - **Tekan Tahan (Long Press)**: Beralih mode default antara:
    - **Fake Screen Off (`OLED`)**: Overlay hitam pekat `#000000` penuh (termasuk area cutout/notch & system bars) agar piksel AMOLED benar-benar mati.
    - **Dimmer Saja (`DIM`)**: Hanya menurunkan kecerahan layar HP ke `0.01f` tanpa overlay hitam sehingga tampilan headunit Toyota tetap terang saat mode *screen mirroring*.
  - **Mekanisme Keluar Aman**: **Double Tap** atau **Long Press (2 detik)** di sembarang area layar hitam untuk kembali (dengan cincin progres visual saat menahan).
  - **Anti Burn-in Clock**: Toggle opsional jam digital kecil redup di overlay hitam yang berpindah posisi setiap 60 detik.
- **Dukungan `DisplayManager` / `Presentation` API**:
  - Jika T-Link mengekspos headunit sebagai layar sekunder (*external display*), UI dashboard otomatis tampil di layar headunit sementara layar fisik HP menampilkan overlay hitam `#000000`.

### 2. Antarmuka Coolwalk 3 Kolom (Dark Theme)
- **Side Rail (~84dp)**: Jam digital besar, indikator baterai & sinyal, pintasan cepat (Google Maps, Waze, Musik, Telepon), tombol Fake Screen Off/Dimmer, Home, dan App Drawer.
- **Panel Kiri (~60%) - Navigasi**: Peta gelap bergaya Coolwalk + toggle **Peta Live (WebView OpenStreetMap)** serta tombol cepat **Rumah**, **Kantor**, dan **Cari Tujuan** (dapat dikonfigurasi di Pengaturan).
- **Panel Kanan Atas - Media Controller**: Integrasi `NotificationListenerService` + `MediaSessionManager` untuk membaca judul lagu, artis, album art, serta kontrol *Previous / Play-Pause / Next* (Spotify, YouTube Music, dll.).
- **Panel Kanan Bawah - Speedometer & Komunikasi**: Speedometer GPS digital (`km/jam`) menggunakan `FusedLocationProviderClient` (dengan fallback `LocationManager`) + tombol besar **WhatsApp** dan **Telepon**.

### 3. App Drawer & Tombol Floating Home
- **App Drawer (Grid 5 Kolom)**: Membaca seluruh aplikasi terinstal (`QUERY_ALL_PACKAGES`) dengan filter kategori (*Semua, Navigasi, Musik, Komunikasi*) dan pencarian.
- **Draggable Floating Home Button**: Overlay kecil (`SYSTEM_ALERT_WINDOW`) yang bisa digeser dan tetap tampil di atas aplikasi pihak ketiga (Google Maps/Waze/Spotify) agar mudah kembali ke dashboard saat memakai T-Link.

## Struktur Proyek (MVVM)
- `MainActivity.kt` — Immersive fullscreen, orientasi landscape, kontrol brightness, dan `DisplayManager`/`Presentation`.
- `viewmodel/DashboardViewModel.kt` — Pengelolaan state UI, GPS, media, baterai/sinyal, izin, dan pengaturan.
- `service/MediaNotificationListenerService.kt` — Listener `MediaSession` aktif.
- `service/FloatingHomeService.kt` — Tombol floating draggable untuk kembali ke dashboard.
- `service/CarDisplayPresentation.kt` — Dukungan UI Compose pada layar sekunder.
- `ui/screens/` — `DashboardScreen.kt`, `AppDrawerScreen.kt`.
- `ui/components/` — `SideRail.kt`, `NavigationCard.kt`, `MediaPlayerCard.kt`, `SpeedAndShortcutsCard.kt`, `FakeScreenOffOverlay.kt`, `SettingsAndPermissionsDialogs.kt`.
- `util/` — `AppLauncherHelper.kt`, `DeviceStatusMonitor.kt`, `PermissionHelper.kt`, `SpeedMonitor.kt`.

## Build APK Debug
```bash
./gradlew assembleDebug
```
Output APK debug tersedia di:
`app/build/outputs/apk/debug/app-debug.apk`
