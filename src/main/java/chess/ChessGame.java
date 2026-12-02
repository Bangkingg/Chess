package chess;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

class ChessGame {
    private final Scanner in = new Scanner(System.in);
    private Board board = new Board();
    private final List<String> history = new ArrayList<>();
    private final Deque<Snapshot> undo = new ArrayDeque<>();

    private boolean humanWhite = true;
    private int difficulty = 3;
    private int musicSelection = 1;
    private long whiteMillis = 10 * 60_000L;
    private long blackMillis = 10 * 60_000L;
    private long turnStarted;

    void run() {
        System.out.println(
                "====================================\n"
                        + "       CHESS MASTER - JAVA OOP\n"
                        + "====================================");

        System.out.print("Nama pemain: ");
        String name = in.nextLine().trim();

        if (name.isEmpty())
            name = "Player";

        System.out.print("Pilih warna (W=putih / B=hitam) [W]: ");
        humanWhite = !in.nextLine().trim().equalsIgnoreCase("B");

        System.out.print("Level AI (1=Easy, 2=Medium, 3=Hard) [2]: ");

        try {
            difficulty = Math.max(1, Math.min(3,
                    Integer.parseInt(in.nextLine().trim())));
        } catch (Exception ignored) {
            difficulty = 2;
        }

        System.out.println("Mood Musik: ");
        System.out.println("1. Calm 1 (Miles Edgeworth: Ace Attorney Investigation 2 - Mind Chess ~ Opening Move)");
        System.out.println("2. Calm 2 (Phoenix Wright: Ace Attorney - Court Begins)");
        System.out.println("3. Intense 1 (Miles Edgeworth: Ace Attorney Investigation 2 - Mind Chess ~ Endgame)");
        System.out.println("4. Intense 2 (Super Robot Wars V - Sugoshin ~ The Guardian (JAM Project))");
        System.out.println("5. Hatsune Miku (Deltarune - Cutie Mew Mew Magic (Toby Fox & Camellia))");
        System.out.println("6. No music");
        System.out.print("Pilhan: ");

        try {
            musicSelection = Math.max(1, Math.min(6,
                    Integer.parseInt(in.nextLine().trim())));
        } catch (Exception ignored) {
            musicSelection = 6;
        }

        Music music = new Music();
        switch (musicSelection) {
            case 1:
                music.calmPlay1();
                ;
                break;
            case 2:
                music.calmPlay2();
                break;
            case 3:
                music.intensePlay1();
                break;
            case 4:
                music.intensePlay2();
                break;
            case 5:
                music.mikuPlay();
            default:
                break;
        }

        System.out.println("\nHalo, " + name
                + "! Masukkan langkah dengan notasi catur seperti e4, Nf3, Bc4.\n"
                + "Ketik help untuk perintah.\n");

        turnStarted = System.currentTimeMillis();

        while (true) {
            board.print();

            String status = board.status();

            if (!status.equals("PLAYING")) {
                System.out.println("HASIL: " + status);
                break;
            }

            if (whiteMillis <= 0 || blackMillis <= 0) {
                System.out.println("Waktu habis. "
                        + (whiteMillis <= 0 ? "BLACK" : "WHITE")
                        + " menang!");
                break;
            }

            boolean whiteTurn = board.whiteToMove;
            boolean humanTurn = whiteTurn == humanWhite;

            showInfo();

            if (humanTurn) {
                System.out.print("Langkah (mis. e4, Nf3, Bc4): ");
                String command = in.nextLine().trim();

                if (handleCommand(command))
                    continue;

                Move move = parseSAN(command, board);

                if (move == null) {
                    System.out.println("Langkah tidak valid. Coba lagi.\n");
                    continue;
                }

                saveUndo();

                String notation = toSAN(board, move);
                board.make(move);

                history.add((whiteTurn ? "White: " : "Black: ") + notation);

            } else {
                System.out.println("Komputer sedang berpikir...");

                Move move = new ChessAI(difficulty).bestMove(board);

                if (move == null)
                    break;

                saveUndo();

                String notation = toSAN(board, move);
                board.make(move);

                history.add((whiteTurn ? "White: " : "Black: ") + notation);

                System.out.println("Komputer memainkan: " + notation + "\n");
            }

            updateClock(whiteTurn);
        }

        System.out.println("\nRiwayat langkah:");
        history.forEach(System.out::println);
    }

    private void showInfo() {
        System.out.printf(
                "Giliran: %s | Putih %s | Hitam %s | AI depth %d%n",
                board.whiteToMove ? "WHITE" : "BLACK",
                fmt(whiteMillis),
                fmt(blackMillis),
                difficulty);
    }

    private String fmt(long ms) {
        return String.format("%02d:%02d",
                Math.max(0, ms) / 60000,
                (Math.max(0, ms) / 1000) % 60);
    }

    private void updateClock(boolean wasWhite) {
        long elapsed = System.currentTimeMillis() - turnStarted;

        if (wasWhite)
            whiteMillis -= elapsed;
        else
            blackMillis -= elapsed;

        turnStarted = System.currentTimeMillis();
    }

    private void saveUndo() {
        undo.push(new Snapshot(
                board.copy(),
                history.size(),
                whiteMillis,
                blackMillis));
    }

    private boolean handleCommand(String c) {
        switch (c.toLowerCase(Locale.ROOT)) {

            case "help" -> System.out.println(
                    "Perintah: help, history, undo, save, load, resign, exit\n"
                            + "Langkah SAN: e4, Nf3, Bc4, exd5, O-O, e8=Q");

            case "history" -> {
                if (history.isEmpty())
                    System.out.println("Belum ada langkah.");
                else
                    history.forEach(System.out::println);
            }

            case "undo" -> {
                if (undo.isEmpty()) {
                    System.out.println("Tidak ada langkah untuk dibatalkan.");
                } else {
                    Snapshot s = undo.pop();

                    board = s.board;

                    while (history.size() > s.historySize)
                        history.remove(history.size() - 1);

                    whiteMillis = s.white;
                    blackMillis = s.black;
                    turnStarted = System.currentTimeMillis();

                    System.out.println("Langkah terakhir dibatalkan.");
                }
            }

            case "save" -> {
                try {
                    try (PrintWriter out = new PrintWriter("chess-save.txt")) {
                        out.println(board.toFEN());
                        out.println(whiteMillis);
                        out.println(blackMillis);
                        out.println(String.join("|", history));
                    }

                    System.out.println("Game disimpan ke chess-save.txt");

                } catch (IOException e) {
                    System.out.println("Gagal menyimpan: " + e.getMessage());
                }
            }

            case "load" -> {
                try (BufferedReader r = new BufferedReader(
                        new FileReader("chess-save.txt"))) {

                    board = Board.fromFEN(r.readLine());
                    whiteMillis = Long.parseLong(r.readLine());
                    blackMillis = Long.parseLong(r.readLine());

                    history.clear();

                    String h = r.readLine();

                    if (h != null && !h.isBlank())
                        history.addAll(Arrays.asList(h.split("\\|")));

                    undo.clear();
                    turnStarted = System.currentTimeMillis();

                    System.out.println("Game berhasil dimuat.");

                } catch (Exception e) {
                    System.out.println("Gagal memuat save: " + e.getMessage());
                }
            }

            case "resign" -> {
                System.out.println(
                        (humanWhite ? "WHITE" : "BLACK")
                                + " menyerah. Komputer menang!");
                System.exit(0);
            }

            case "exit" -> {
                System.out.println("Terima kasih sudah bermain!");
                System.exit(0);
            }

            default -> {
                return false;
            }
        }

        return true;
    }

    // ================= PARSER SAN =================

    private Move parseSAN(String text, Board b) {
        String input = normalizeSAN(text);

        List<Move> legal = b.legalMoves();

        for (Move m : legal) {
            String san = toSAN(b, m);

            if (normalizeSAN(san).equals(input))
                return m;
        }

        return null;
    }

    private String normalizeSAN(String text) {
        return text.trim()
                .replace('0', 'O')
                .replaceAll("[+#?!]+$", "")
                .replaceAll("\\s+", "");
    }

    // ================= GENERATOR SAN =================

    private String toSAN(Board b, Move m) {
        char piece = b.b[m.fr][m.fc];
        char type = Character.toLowerCase(piece);

        boolean capture = b.b[m.tr][m.tc] != 0
                || (type == 'p' && m.tc != m.fc);

        // Castling
        if (type == 'k' && Math.abs(m.tc - m.fc) == 2) {
            String castle = m.tc == 6 ? "O-O" : "O-O-O";

            Board next = b.copy();
            next.make(m);

            if (next.inCheck(next.whiteToMove)) {
                if (next.legalMoves().isEmpty())
                    castle += "#";
                else
                    castle += "+";
            }

            return castle;
        }

        StringBuilder san = new StringBuilder();

        // Huruf bidak (pion tidak menggunakan huruf)
        if (type != 'p') {
            san.append(switch (type) {
                case 'n' -> 'N';
                case 'b' -> 'B';
                case 'r' -> 'R';
                case 'q' -> 'Q';
                case 'k' -> 'K';
                default -> '?';
            });

            // Disambiguasi bidak sejenis
            List<Move> legal = b.legalMoves();

            boolean sameFile = false;
            boolean sameRank = false;
            boolean ambiguous = false;

            for (Move other : legal) {
                if (other.equals(m))
                    continue;

                char otherPiece = b.b[other.fr][other.fc];

                if (Character.toLowerCase(otherPiece) == type
                        && other.tr == m.tr
                        && other.tc == m.tc) {

                    ambiguous = true;

                    if (other.fc == m.fc)
                        sameFile = true;

                    if (other.fr == m.fr)
                        sameRank = true;
                }
            }

            if (ambiguous) {
                if (!sameFile) {
                    san.append((char) ('a' + m.fc));
                } else if (!sameRank) {
                    san.append(8 - m.fr);
                } else {
                    san.append((char) ('a' + m.fc));
                    san.append(8 - m.fr);
                }
            }

        } else if (capture) {
            san.append((char) ('a' + m.fc));
        }

        // Menangkap
        if (capture)
            san.append('x');

        // Petak tujuan
        san.append((char) ('a' + m.tc));
        san.append(8 - m.tr);

        // Promosi
        if (type == 'p' && m.tr == (Board.white(piece) ? 0 : 7)) {
            san.append('=');
            san.append(Character.toUpperCase(m.promotion));
        }

        // Check atau checkmate
        Board next = b.copy();
        next.make(m);

        if (next.inCheck(next.whiteToMove)) {
            if (next.legalMoves().isEmpty())
                san.append('#');
            else
                san.append('+');
        }

        return san.toString();
    }
}
