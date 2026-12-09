package chess;

import chess.board.Board;
import chess.board.Move;

import java.io.IOException;
import java.time.Clock;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

/**
 * Game flow and console input only. Rules, SAN, clock and storage live
 * elsewhere.
 */
class ChessGame {
    private final Scanner in = new Scanner(System.in);
    private Board board = new Board();
    private final List<String> history = new ArrayList<>();
    private final Deque<Snapshot> undo = new ArrayDeque<>();

    private LiveDisplay display;
    private String message = "";

    private boolean humanWhite = true;
    private String playerName = "Player";
    private String computerName = "Komputer";
    private int difficulty = 3;
    private ChessClock clock = new ChessClock(10 * 60_000L);

    void run() {
        System.out.println(
                "------------------------------------\n"
                        + "            Setup\n"
                        + "------------------------------------");

        String name = playerName = askName();
        humanWhite = askHumanWhite();
        difficulty = askDifficulty();
        clockChoice(askClock());
        startMusic(askMusic());

        computerName = "Komputer (" + levelName(difficulty) + ")";

        System.out.println("\nHalo, " + name
                + "! Masukkan langkah dengan notasi catur seperti e4, Nf3, Bc4.\n"
                + "Ketik help untuk perintah.\n");

        display = new LiveDisplay(clock,
                whiteName(), blackName());
        clock.start();
        display.start();

        while (true) {
            boolean whiteTurn = board.whiteToMove;
            boolean humanTurn = whiteTurn == humanWhite;

            if (!humanTurn)
                message = "Komputer sedang berpikir...";

            display.render(board, history, message);
            message = "";

            String status = board.status();

            if (!status.equals("PLAYING")) {
                display.stop();
                System.out.println("HASIL: " + status
                        .replace("WHITE", whiteName())
                        .replace("BLACK", blackName()));
                break;
            }

            if (clock.expired(whiteTurn)) {
                display.stop();
                System.out.println("Waktu habis. "
                        + (whiteTurn ? blackName() : whiteName())
                        + " menang!");
                break;
            }

            if (humanTurn) {
                display.prompt("Langkah (mis. e4, Nf3, Bc4): ");
                String command = in.nextLine().trim();

                // Time may have run out while waiting for input.
                if (clock.expired(whiteTurn))
                    continue;

                if (handleCommand(command))
                    continue;

                Move move = SanNotation.parse(command, board);

                if (move == null) {
                    message = "Langkah tidak valid. Coba lagi.";
                    continue;
                }

                play(move, whiteTurn);

            } else {
                Move move = new ChessAI(difficulty).bestMove(board);

                if (move == null) {
                    display.stop();
                    break;
                }

                String notation = play(move, whiteTurn);

                message = "Komputer memainkan: " + notation;
            }

            clock.tick(whiteTurn);
        }

        System.out.println("\nRiwayat langkah:");
        history.forEach(System.out::println);
    }

    // ================= PLAYER NAMES =================

    private String whiteName() {
        return humanWhite ? playerName : computerName;
    }

    private String blackName() {
        return humanWhite ? computerName : playerName;
    }

    private static String levelName(int level) {
        return level == 1 ? "Easy" : level == 2 ? "Medium" : "Hard";
    }

    // ================= SETUP PROMPTS =================

    private int askClock() {
        System.out.println("Pilih Mode: \n" + 
        "1. Rapid (10 Menit)\n" +
        "2. Blitz (3 menit)\n" +
        "3. Bullet (1 menit)\n" +
        "4. Particle Accelerator (10 detik)\n" +
        "Pilihan: ");

        try {
            return Math.max(1, Math.min(4, Integer.parseInt(in.nextLine().trim())));
        } catch (Exception ignored) {
            return 4;
        }

    }

    private void clockChoice(int choice) {
        switch (choice) {
            case 1:
                clock = new ChessClock(10 * 60_000L);
                break;
            case 2:
                clock = new ChessClock(3 * 60_000L);
                break;
            case 3:
                clock = new ChessClock(60_000L);
                break;
            case 4:
                clock = new ChessClock(10_000L);
                break;
            default:
                break;
        }


    }

    private String askName() {
        System.out.print("Nama pemain: ");
        String name = in.nextLine().trim();
        return name.isEmpty() ? "Player" : name;
    }

    private boolean askHumanWhite() {
        System.out.print("Pilih warna (W=putih / B=hitam) [W]: ");
        return !in.nextLine().trim().equalsIgnoreCase("B");
    }

    private int askDifficulty() {
        System.out.print("Level AI (1=Easy, 2=Medium, 3=Hard) [2]: ");

        try {
            return Math.max(1, Math.min(3, Integer.parseInt(in.nextLine().trim())));
        } catch (Exception ignored) {
            return 2;
        }
    }

    private int askMusic() {
        System.out.println("Mood Musik: ");
        System.out.println("1. Calm 1 (Miles Edgeworth: Ace Attorney Investigation 2 - Mind Chess ~ Opening Move)");
        System.out.println("2. Calm 2 (Phoenix Wright: Ace Attorney - Court Begins)");
        System.out.println("3. Intense 1 (Miles Edgeworth: Ace Attorney Investigation 2 - Mind Chess ~ Endgame)");
        System.out.println("4. Intense 2 (Super Robot Wars V - Sugoshin ~ The Guardian (JAM Project))");
        System.out.println("5. Hatsune Miku (Deltarune - Cutie Mew Mew Magic (Toby Fox & Camellia))");
        System.out.println("6. No music");
        System.out.print("Pilhan: ");

        try {
            return Math.max(1, Math.min(6, Integer.parseInt(in.nextLine().trim())));
        } catch (Exception ignored) {
            return 6;
        }
    }

    private void startMusic(int choice) {
        Music music = new Music();

        switch (choice) {
            case 1 -> music.calmPlay1();
            case 2 -> music.calmPlay2();
            case 3 -> music.intensePlay1();
            case 4 -> music.intensePlay2();
            case 5 -> music.mikuPlay();
            default -> {
            }
        }
    }

    // ================= TURN HELPERS =================

    /** Saves undo state, applies the move, records it. Returns its SAN. */
    private String play(Move move, boolean whiteTurn) {
        saveUndo();

        String notation = SanNotation.toSAN(board, move);
        board.make(move);

        history.add((whiteTurn ? "White: " : "Black: ") + notation);

        return notation;
    }

    private void saveUndo() {
        undo.push(new Snapshot(
                board.copy(),
                history.size(),
                clock.white(),
                clock.black()));
    }

    // ================= COMMANDS =================

    private boolean handleCommand(String c) {
        switch (c.toLowerCase(Locale.ROOT)) {

            case "help" -> message = "Perintah: help, history, undo, save, load, resign, exit\n"
                    + "Langkah SAN: e4, Nf3, Bc4, exd5, O-O, e8=Q";

            case "history" ->
                message = "16 langkah terakhir ada di panel kanan. Riwayat lengkap tampil saat game selesai.";

            case "undo" -> {
                if (undo.isEmpty()) {
                    message = "Tidak ada langkah untuk dibatalkan.";
                } else {
                    Snapshot s = undo.pop();

                    board = s.board;

                    while (history.size() > s.historySize)
                        history.remove(history.size() - 1);

                    clock.set(s.white, s.black);

                    message = "Langkah terakhir dibatalkan.";
                }
            }

            case "save" -> {
                try {
                    GameStorage.save(board, clock, history);
                    message = "Game disimpan ke " + GameStorage.FILE;
                } catch (IOException e) {
                    message = "Gagal menyimpan: " + e.getMessage();
                }
            }

            case "load" -> {
                try {
                    GameStorage.Saved s = GameStorage.load();

                    board = s.board();
                    clock.set(s.whiteMillis(), s.blackMillis());

                    history.clear();
                    history.addAll(s.history());
                    undo.clear();

                    message = "Game berhasil dimuat.";
                } catch (Exception e) {
                    message = "Gagal memuat save: " + e.getMessage();
                }
            }

            case "resign" -> {
                display.stop();
                System.out.println(
                        playerName + " menyerah. " + computerName + " menang!");
                System.exit(0);
            }

            case "exit" -> {
                display.stop();
                System.out.println("Terima kasih sudah bermain!");
                System.exit(0);
            }

            default -> {
                return false;
            }
        }

        return true;
    }
}