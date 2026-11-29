# Chess Master – Java Console

Game catur Player vs Computer berbasis Java 17. Versi awal ini sudah mencakup papan 8x8, enam jenis bidak, validasi langkah legal dasar, castling, en passant, promosi pion, check/checkmate/stalemate, aturan draw (50 langkah, pengulangan posisi, material tidak cukup), AI Minimax + Alpha-Beta, undo, riwayat, timer sederhana, dan save/load FEN.

## Menjalankan

Pastikan JDK 17+ dan Maven terpasang.

```bash
mvn compile exec:java
```

Atau tanpa Maven:

```bash
javac -d out src/main/java/chess/Main.java
java -cp out chess.Main
```

## Input

- `e2 e4` — pindah dari e2 ke e4
- `e7 e8 q` — promosi pion menjadi queen (pilihan: q/r/b/n)
- `help`, `history`, `undo`, `save`, `load`, `resign`, `exit`

## Catatan pengembangan

Ini adalah fondasi game yang dapat dimainkan, bukan engine turnamen. AI memakai evaluasi material/posisi sederhana dan kedalaman pencarian 1–3 ply; level Hard dapat berpikir lebih lama. Untuk pengembangan berikutnya, tambahkan JUnit, iterative deepening, transposition table, evaluasi endgame, dan validasi Perft. Deteksi insufficient material pada versi ini masih berupa kasus dasar. Timer adalah timer giliran berbasis waktu proses dan belum memiliki pilihan kontrol waktu.
