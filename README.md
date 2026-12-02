# Chess Master – Java Console ♟️

Game catur berbasis **Java 17** dengan mode Player vs Computer (PvE). Project ini dikembangkan menggunakan konsep Object-Oriented Programming (OOP), dengan AI berbasis Minimax dan Alpha-Beta Pruning.

## Fitur

- **Papan Catur 8x8** – Menampilkan seluruh posisi bidak dengan simbol Unicode Chess Pieces.
- **Enam Jenis Bidak** – Pawn, Rook, Knight, Bishop, Queen, dan King.
- **Validasi Langkah** – Memastikan setiap langkah sesuai aturan catur.
- **Notasi SAN (Standard Algebraic Notation)** – Menggunakan notasi seperti `e4`, `Nf3`, `Bc4`, `exd5`, dan `O-O`.
- **Special Moves** – Mendukung Castling, En Passant, dan Pawn Promotion.
- **Deteksi Kondisi Permainan** – Check, Checkmate, dan Stalemate.
- **Draw Detection** – Mendukung aturan 50 langkah, Threefold Repetition, dan Insufficient Material.
- **Artificial Intelligence** – Menggunakan algoritma Minimax dengan Alpha-Beta Pruning.
- **Tingkat Kesulitan AI** – Easy, Medium, dan Hard.
- **Undo** – Membatalkan langkah terakhir.
- **Move History** – Menampilkan riwayat langkah permainan.
- **Game Timer** – Timer sederhana untuk pemain putih dan hitam.
- **Save & Load** – Menyimpan dan memuat permainan menggunakan format FEN.
- **Music Player** – Dengarkan musik dari pilihan yang tersedia sambil bermain.

## Teknologi

- Java 17
- Object-Oriented Programming (OOP)
- Minimax Algorithm
- Alpha-Beta Pruning
- Unicode Chess Symbols
- Maven (opsional)

## Persiapan

Pastikan perangkat sudah memiliki:

- JDK 17 atau lebih baru.
- Maven (jika menggunakan Maven).
- Terminal yang mendukung UTF-8.
- Font yang mendukung simbol Unicode catur agar tampilan bidak terlihat dengan benar.

## Menjalankan Project

Clone repository:

```bash
git clone -b dev https://github.com/USERNAME/ChessMaster.git
cd ChessMaster
```

### Menggunakan Maven

```bash
mvn compile exec:java
```

### Tanpa Maven

Compile:

```bash
javac -encoding UTF-8 -d out src/main/java/chess/Main.java
```

Jalankan:

```bash
java -cp out chess.Main
```

Untuk Windows PowerShell, jika diperlukan pengaturan encoding:

```powershell
chcp 65001
[Console]::OutputEncoding = [System.Text.UTF8Encoding]::new()
java "-Dfile.encoding=UTF-8" -cp out chess.Main
```

## Cara Bermain

1. Masukkan nama pemain.
2. Pilih warna bidak (White atau Black).
3. Pilih tingkat kesulitan AI.
4. Masukkan langkah menggunakan notasi SAN.
5. Bermain melawan komputer hingga permainan selesai.

### Contoh Input Langkah

| Notasi | Keterangan |
|---|---|
| `e4` | Pion bergerak ke e4 |
| `Nf3` | Knight bergerak ke f3 |
| `Bc4` | Bishop bergerak ke c4 |
| `exd5` | Pion menangkap bidak di d5 |
| `O-O` | Castling sisi King |
| `O-O-O` | Castling sisi Queen |
| `e8=Q` | Promosi pion menjadi Queen |

### Perintah Permainan

| Perintah | Fungsi |
|---|---|
| `help` | Menampilkan bantuan |
| `history` | Menampilkan riwayat langkah |
| `undo` | Membatalkan langkah terakhir |
| `save` | Menyimpan permainan |
| `load` | Memuat permainan |
| `resign` | Menyerah |
| `exit` | Keluar dari permainan |

## Tingkat Kesulitan AI

| Level | Tingkat | Kedalaman Pencarian |
|---|---|---|
| 1 | Easy | 1 ply |
| 2 | Medium | 2 ply |
| 3 | Hard | 3 ply |

AI menggunakan Minimax untuk menentukan langkah terbaik berdasarkan evaluasi material dan posisi bidak. Alpha-Beta Pruning digunakan untuk mengurangi jumlah pencarian yang tidak diperlukan.

## Struktur Project

```text
ChessMaster/
├── src/
│   └── main/
│       └── java/
│           └── chess/
│               └── Main.java
├── out/
├── pom.xml
└── README.md
```

## Catatan Pengembangan

Chess Master merupakan project pembelajaran Java OOP yang berfokus pada penerapan logika permainan catur, struktur program berbasis objek, serta algoritma pencarian AI.

Project ini masih merupakan engine pembelajaran, bukan engine catur untuk kompetisi. AI menggunakan evaluasi material dan posisi sederhana dengan kedalaman pencarian 1–3 ply. Level Hard dapat membutuhkan waktu berpikir lebih lama.

Beberapa pengembangan yang dapat dilakukan selanjutnya:

- Menambahkan unit testing menggunakan JUnit.
- Mengimplementasikan Iterative Deepening.
- Menambahkan Transposition Table.
- Mengembangkan evaluasi posisi dan endgame.
- Melakukan pengujian validasi langkah menggunakan Perft.
- Mengembangkan sistem timer dengan pilihan kontrol waktu.

---

**Chess Master – Java OOP Project**  
Developed as a Java programming and Object-Oriented Programming project.
