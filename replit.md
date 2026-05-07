# Tebak Kode Morse

Game Java Swing edukasi di mana pemain menebak huruf/angka dari kode morse yang ditampilkan.

## Run & Operate

### Game Java
```bash
bash java-game/run.sh
```
Script ini akan compile semua source Java lalu langsung menjalankan game GUI.

### API Server (bawaan workspace)
- `pnpm --filter @workspace/api-server run dev` — run the API server (port 5000)
- `pnpm run typecheck` — full typecheck across all packages
- `pnpm run build` — typecheck + build all packages

## Stack

### Game
- Bahasa  : Java 19 (GraalVM 22.3)
- GUI     : Java Swing (JFrame, JPanel, JButton, JDialog, dll)
- Build   : javac (manual, via run.sh)

### Workspace (bawaan)
- pnpm workspaces, Node.js 24, TypeScript 5.9
- API: Express 5
- DB: PostgreSQL + Drizzle ORM

## Where things live

```
java-game/
├── src/
│   ├── Main.java                  ← Entry point (default package)
│   ├── app/
│   │   └── MainFrame.java         ← JFrame utama + CardLayout navigasi
│   ├── game/
│   │   ├── MorseCode.java         ← Database kode morse A-Z, 0-9
│   │   └── GameEngine.java        ← Logika game: skor, timer, soal acak
│   └── ui/
│       ├── MainMenuPanel.java     ← Halaman Menu Utama
│       ├── GameplayPanel.java     ← Halaman Gameplay (morse + input + timer)
│       ├── ScoreDialog.java       ← Popup hasil akhir game
│       ├── SettingsDialog.java    ← Popup pengaturan (sound, difficulty, tutorial)
│       └── ExitConfirmDialog.java ← Popup konfirmasi keluar
├── bin/                           ← Output kompilasi (.class files)
└── run.sh                         ← Script compile & run
```

## Architecture decisions

- **CardLayout** digunakan di `MainFrame` untuk navigasi tanpa membuka window baru.
- **GameEngine** dipisah dari UI — hanya berisi logika murni (skor, soal, validasi).
- **MorseCode** menyimpan database sebagai `HashMap` dengan reverse lookup.
- **RoundedButton** adalah inner class di `MainMenuPanel` agar dapat di-reuse oleh semua panel lain.
- Semua dialog menggunakan `JDialog` modal agar flow game tidak terganggu.

## Product

Game edukasi satu window yang memiliki:
- Menu utama dengan tombol Main, Pengaturan, Keluar
- Gameplay 15 soal acak dari kode morse A-Z dan 0-9
- Timer countdown per soal (10/20/30 detik sesuai difficulty)
- Sistem skor (+10 benar, -5 salah)
- Feedback visual benar/salah dan animasi
- Popup skor akhir dengan grade bintang
- Popup pengaturan: toggle suara, pilihan difficulty, tabel tutorial morse lengkap

## User preferences

- Bahasa Indonesia untuk UI dan komentar kode
- UI tema gelap modern (dark mode)
- OOP dengan file terpisah per class

## Gotchas

- Java tidak bisa import class dari default package ke named package. Solusi: semua class ada dalam package (`app`, `game`, `ui`), hanya `Main.java` yang di default package.
- Jalankan `bash java-game/run.sh` dari root folder project (bukan dari dalam java-game/).
- Game berjalan sebagai aplikasi desktop GUI — tidak bisa di-preview di browser.
