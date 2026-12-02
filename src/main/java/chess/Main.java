package chess;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Scanner;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;;

public class Main {
    public static void main(String[] args) {
        new ChessGame().run();
    }
}

/**
 * Music player
 */
class Music {

    private String calmPath1 = "src/main/java/chess/audio/calm1.aifc";
    private String calmPath2 = "src/main/java/chess/audio/calm2.aifc";
    private String intensePath1 = "src/main/java/chess/audio/intense1.aifc";
    private String intensePath2 = "src/main/java/chess/audio/intense2.aifc";
    private String mikuPath = "src/main/java/chess/audio/mew_boss.aifc";

    private Clip clip;

    public void Play(String filePath) {
        if (filePath == null) {
            return;
        }

        new Thread(() -> {
            try {
                File file = new File(filePath);
                AudioInputStream audioStream = AudioSystem.getAudioInputStream(file);
                clip = AudioSystem.getClip();
                clip.open(audioStream);
                clip.loop(Clip.LOOP_CONTINUOUSLY);
                clip.start();
            } catch (Exception e) {
                System.err.println("Playback error: " + e.getMessage());
            }
        }).start();
    }

    public void calmPlay1() {
        Play(calmPath1);
    }

    public void calmPlay2() {
        Play(calmPath2);
    }

    public void intensePlay1() {
        Play(intensePath1);
    }

    public void intensePlay2() {
        Play(intensePath2);
    }

    public void mikuPlay() {
        Play(mikuPath);
    }
}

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

class Snapshot {
    final Board board;
    final int historySize;
    final long white, black;

    Snapshot(Board b, int h, long w, long k) {
        board = b;
        historySize = h;
        white = w;
        black = k;
    }
}

class Move {
    final int fr, fc, tr, tc;
    final char promotion;

    Move(int fr, int fc, int tr, int tc, char promotion) {
        this.fr = fr;
        this.fc = fc;
        this.tr = tr;
        this.tc = tc;
        this.promotion = promotion;
    }

    @Override
    public String toString() {
        return "" + (char) ('a' + fc) + (8 - fr)
                + " " + (char) ('a' + tc) + (8 - tr)
                + (promotion == 'q' ? "" : " " + promotion);
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Move m))
            return false;

        return fr == m.fr
                && fc == m.fc
                && tr == m.tr
                && tc == m.tc
                && promotion == m.promotion;
    }

    @Override
    public int hashCode() {
        return Objects.hash(fr, fc, tr, tc, promotion);
    }
}

class Board {
    char[][] b = new char[8][8];

    boolean whiteToMove = true;
    boolean wk = true, wq = true, bk = true, bq = true;

    int epRow = -1, epCol = -1;
    int halfmove = 0, fullmove = 1;

    Map<String, Integer> repetitions = new HashMap<>();

    // ================= ANSI COLORS =================

    private static final String RESET = "\u001B[0m";

    // Warna petak
    private static final String LIGHT_SQUARE = "\u001B[47m";
    private static final String DARK_SQUARE = "\u001B[100m";

    // Warna bidak
    private static final String WHITE_PIECE = "\u001B[94m";
    private static final String BLACK_PIECE = "\u001B[30m";

    Board() {
        setup();
    }

    private Board(boolean empty) {
    }

    Board copy() {
        Board n = new Board(true);

        for (int r = 0; r < 8; r++)
            n.b[r] = b[r].clone();

        n.whiteToMove = whiteToMove;
        n.wk = wk;
        n.wq = wq;
        n.bk = bk;
        n.bq = bq;

        n.epRow = epRow;
        n.epCol = epCol;
        n.halfmove = halfmove;
        n.fullmove = fullmove;

        n.repetitions = new HashMap<>(repetitions);

        return n;
    }

    void setup() {
        String x = "rnbqkbnr";

        for (int c = 0; c < 8; c++) {
            b[0][c] = x.charAt(c);
            b[1][c] = 'p';
            b[6][c] = 'P';
            b[7][c] = Character.toUpperCase(x.charAt(c));
        }

        repetitions.put(positionKey(), 1);
    }

    static boolean white(char p) {
        return Character.isUpperCase(p);
    }

    static boolean enemy(char p, boolean w) {
        return p != 0 && white(p) != w;
    }

    static boolean inside(int r, int c) {
        return r >= 0 && r < 8 && c >= 0 && c < 8;
    }

    // ================= COLORED CHESS BOARD =================

    void print() {
        String RESET = "\u001B[0m";
        String LIGHT = "\u001B[47m";
        String DARK = "\u001B[100m";

        String WHITE_PIECE = "\u001B[94m";
        String BLACK_PIECE = "\u001B[30m";

        System.out.println();
        System.out.println("       CHESS MASTER");
        System.out.println("    a   b   c   d   e   f   g   h");

        for (int r = 0; r < 8; r++) {
            System.out.println(r == 0
                    ? "  ┌" + "───┬".repeat(7) + "───┐"
                    : "  ├" + "───┼".repeat(7) + "───┤");
            System.out.print((8 - r) + " │");

            for (int c = 0; c < 8; c++) {
                char p = b[r][c];

                // Warna seluruh petak
                String bg = (r + c) % 2 == 0 ? LIGHT : DARK;

                String piece = switch (p) {
                    case 'K' -> "\u265A";
                    case 'Q' -> "\u265B";
                    case 'R' -> "\u265C";
                    case 'B' -> "\u265D";
                    case 'N' -> "\u265E";
                    case 'P' -> "\u265F";
                    case 'k' -> "\u265A";
                    case 'q' -> "\u265B";
                    case 'r' -> "\u265C";
                    case 'b' -> "\u265D";
                    case 'n' -> "\u265E";
                    case 'p' -> "\u265F";
                    default -> " ";
                };

                String fg = p == 0
                        ? ""
                        : Character.isUpperCase(p)
                                ? WHITE_PIECE
                                : BLACK_PIECE;

                // Background tetap diwarnai meskipun petak kosong
                System.out.print(bg + fg + " " + piece + " " + RESET + "│");
            }

            System.out.println(" " + (8 - r));
        }

        System.out.println("  └" + "───┴".repeat(7) + "───┘");
        System.out.println("    a   b   c   d   e   f   g   h");
        System.out.println();
    }

    // ================= MOVE GENERATION =================

    List<Move> pseudo(boolean w) {
        List<Move> out = new ArrayList<>();

        for (int r = 0; r < 8; r++)
            for (int c = 0; c < 8; c++) {

                char p = b[r][c];

                if (p == 0 || white(p) != w)
                    continue;

                char t = Character.toLowerCase(p);
                int d = w ? -1 : 1;

                if (t == 'p') {
                    int nr = r + d;

                    if (inside(nr, c) && b[nr][c] == 0) {
                        addPawn(out, r, c, nr, c, w);

                        int start = w ? 6 : 1;

                        if (r == start && b[r + 2 * d][c] == 0)
                            out.add(new Move(r, c, r + 2 * d, c, 'q'));
                    }

                    for (int dc : new int[] { -1, 1 }) {
                        int nc = c + dc;

                        if (inside(nr, nc) && enemy(b[nr][nc], w))
                            addPawn(out, r, c, nr, nc, w);

                        if (nr == epRow && nc == epCol)
                            out.add(new Move(r, c, nr, nc, 'q'));
                    }

                } else if (t == 'n') {
                    int[][] ds = {
                            { -2, -1 }, { -2, 1 },
                            { -1, -2 }, { -1, 2 },
                            { 1, -2 }, { 1, 2 },
                            { 2, -1 }, { 2, 1 }
                    };

                    for (int[] v : ds)
                        addStep(out, r, c, r + v[0], c + v[1], w);

                } else if (t == 'k') {
                    for (int dr = -1; dr <= 1; dr++)
                        for (int dc = -1; dc <= 1; dc++)
                            if (dr != 0 || dc != 0)
                                addStep(out, r, c, r + dr, c + dc, w);

                    // White castling
                    if (w && r == 7 && c == 4 && !inCheck(true)) {
                        if (wk && b[7][5] == 0 && b[7][6] == 0
                                && b[7][7] == 'R'
                                && !attacked(7, 5, false)
                                && !attacked(7, 6, false))
                            out.add(new Move(7, 4, 7, 6, 'q'));

                        if (wq && b[7][1] == 0 && b[7][2] == 0
                                && b[7][3] == 0 && b[7][0] == 'R'
                                && !attacked(7, 3, false)
                                && !attacked(7, 2, false))
                            out.add(new Move(7, 4, 7, 2, 'q'));
                    }

                    // Black castling
                    if (!w && r == 0 && c == 4 && !inCheck(false)) {
                        if (bk && b[0][5] == 0 && b[0][6] == 0
                                && b[0][7] == 'r'
                                && !attacked(0, 5, true)
                                && !attacked(0, 6, true))
                            out.add(new Move(0, 4, 0, 6, 'q'));

                        if (bq && b[0][1] == 0 && b[0][2] == 0
                                && b[0][3] == 0 && b[0][0] == 'r'
                                && !attacked(0, 3, true)
                                && !attacked(0, 2, true))
                            out.add(new Move(0, 4, 0, 2, 'q'));
                    }

                } else {
                    int[][] dirs = t == 'b'
                            ? new int[][] {
                                    { -1, -1 }, { -1, 1 },
                                    { 1, -1 }, { 1, 1 }
                            }
                            : t == 'r'
                                    ? new int[][] {
                                            { -1, 0 }, { 1, 0 },
                                            { 0, -1 }, { 0, 1 }
                                    }
                                    : new int[][] {
                                            { -1, -1 }, { -1, 1 },
                                            { 1, -1 }, { 1, 1 },
                                            { -1, 0 }, { 1, 0 },
                                            { 0, -1 }, { 0, 1 }
                                    };

                    for (int[] v : dirs) {
                        int nr = r + v[0];
                        int nc = c + v[1];

                        while (inside(nr, nc)) {
                            if (b[nr][nc] == 0)
                                out.add(new Move(r, c, nr, nc, 'q'));
                            else {
                                if (enemy(b[nr][nc], w))
                                    out.add(new Move(r, c, nr, nc, 'q'));

                                break;
                            }

                            nr += v[0];
                            nc += v[1];
                        }
                    }
                }
            }

        return out;
    }

    void addPawn(List<Move> o, int r, int c, int nr, int nc, boolean w) {
        if (nr == (w ? 0 : 7)) {
            for (char p : new char[] { 'q', 'r', 'b', 'n' })
                o.add(new Move(r, c, nr, nc, p));
        } else {
            o.add(new Move(r, c, nr, nc, 'q'));
        }
    }

    void addStep(List<Move> o, int r, int c, int nr, int nc, boolean w) {
        if (inside(nr, nc)
                && (b[nr][nc] == 0 || enemy(b[nr][nc], w)))
            o.add(new Move(r, c, nr, nc, 'q'));
    }

    List<Move> legalMoves() {
        List<Move> out = new ArrayList<>();
        boolean w = whiteToMove;

        for (Move m : pseudo(w)) {
            Board n = copy();
            n.makeRaw(m);

            if (!n.inCheck(w))
                out.add(m);
        }

        return out;
    }

    // ================= MAKE MOVE =================

    void make(Move m) {
        makeRaw(m);

        String k = positionKey();
        repetitions.merge(k, 1, Integer::sum);
    }

    private void makeRaw(Move m) {
        char p = b[m.fr][m.fc];
        char captured = b[m.tr][m.tc];
        boolean w = white(p);

        if (Character.toLowerCase(p) == 'p' || captured != 0)
            halfmove = 0;
        else
            halfmove++;

        // En passant
        if (Character.toLowerCase(p) == 'p'
                && m.tc == epCol
                && m.tr == epRow
                && captured == 0)
            b[m.tr + (w ? 1 : -1)][m.tc] = 0;

        b[m.tr][m.tc] = p;
        b[m.fr][m.fc] = 0;

        // Pawn promotion
        if (Character.toLowerCase(p) == 'p'
                && m.tr == (w ? 0 : 7))
            b[m.tr][m.tc] = w
                    ? Character.toUpperCase(m.promotion)
                    : m.promotion;

        // White castling
        if (p == 'K') {
            wk = false;
            wq = false;

            if (m.fc == 4 && m.tc == 6) {
                b[7][5] = 'R';
                b[7][7] = 0;
            }

            if (m.fc == 4 && m.tc == 2) {
                b[7][3] = 'R';
                b[7][0] = 0;
            }
        }

        // Black castling
        if (p == 'k') {
            bk = false;
            bq = false;

            if (m.fc == 4 && m.tc == 6) {
                b[0][5] = 'r';
                b[0][7] = 0;
            }

            if (m.fc == 4 && m.tc == 2) {
                b[0][3] = 'r';
                b[0][0] = 0;
            }
        }

        // Castling rights lost when rook moves or is captured
        if (m.fr == 7 && m.fc == 0 || m.tr == 7 && m.tc == 0)
            wq = false;

        if (m.fr == 7 && m.fc == 7 || m.tr == 7 && m.tc == 7)
            wk = false;

        if (m.fr == 0 && m.fc == 0 || m.tr == 0 && m.tc == 0)
            bq = false;

        if (m.fr == 0 && m.fc == 7 || m.tr == 0 && m.tc == 7)
            bk = false;

        // En passant target
        epRow = epCol = -1;

        if (Character.toLowerCase(p) == 'p'
                && Math.abs(m.tr - m.fr) == 2) {
            epRow = (m.fr + m.tr) / 2;
            epCol = m.fc;
        }

        if (!w)
            fullmove++;

        whiteToMove = !whiteToMove;
    }

    // ================= CHECK DETECTION =================

    boolean inCheck(boolean w) {
        int kr = -1;
        int kc = -1;
        char king = w ? 'K' : 'k';

        for (int r = 0; r < 8; r++)
            for (int c = 0; c < 8; c++)
                if (b[r][c] == king) {
                    kr = r;
                    kc = c;
                }

        return kr < 0 || attacked(kr, kc, !w);
    }

    boolean attacked(int r, int c, boolean byWhite) {
        int pawnDir = byWhite ? -1 : 1;
        int pr = r - pawnDir;

        for (int dc : new int[] { -1, 1 })
            if (inside(pr, c + dc)
                    && b[pr][c + dc] == (byWhite ? 'P' : 'p'))
                return true;

        int[][] kn = {
                { -2, -1 }, { -2, 1 },
                { -1, -2 }, { -1, 2 },
                { 1, -2 }, { 1, 2 },
                { 2, -1 }, { 2, 1 }
        };

        for (int[] d : kn)
            if (inside(r + d[0], c + d[1])
                    && b[r + d[0]][c + d[1]] == (byWhite ? 'N' : 'n'))
                return true;

        for (int dr = -1; dr <= 1; dr++)
            for (int dc = -1; dc <= 1; dc++)
                if ((dr != 0 || dc != 0)
                        && inside(r + dr, c + dc)
                        && b[r + dr][c + dc] == (byWhite ? 'K' : 'k'))
                    return true;

        int[][] dirs = {
                { -1, 0 }, { 1, 0 }, { 0, -1 }, { 0, 1 },
                { -1, -1 }, { -1, 1 }, { 1, -1 }, { 1, 1 }
        };

        for (int i = 0; i < 8; i++) {
            int nr = r + dirs[i][0];
            int nc = c + dirs[i][1];

            while (inside(nr, nc)) {
                char p = b[nr][nc];

                if (p != 0) {
                    if (white(p) == byWhite) {
                        char t = Character.toLowerCase(p);

                        if (t == 'q'
                                || (i < 4 && t == 'r')
                                || (i >= 4 && t == 'b'))
                            return true;
                    }

                    break;
                }

                nr += dirs[i][0];
                nc += dirs[i][1];
            }
        }

        return false;
    }

    // ================= GAME STATUS =================

    String status() {
        List<Move> m = legalMoves();

        if (m.isEmpty())
            return inCheck(whiteToMove)
                    ? (whiteToMove
                            ? "CHECKMATE - BLACK MENANG"
                            : "CHECKMATE - WHITE MENANG")
                    : "STALEMATE - DRAW";

        if (halfmove >= 100)
            return "DRAW - FIFTY MOVE RULE";

        if (repetitions.getOrDefault(positionKey(), 0) >= 3)
            return "DRAW - THREEFOLD REPETITION";

        if (insufficient())
            return "DRAW - INSUFFICIENT MATERIAL";

        return "PLAYING";
    }

    boolean insufficient() {
        List<Character> x = new ArrayList<>();

        for (char[] row : b)
            for (char p : row)
                if (p != 0 && Character.toLowerCase(p) != 'k')
                    x.add(Character.toLowerCase(p));

        if (x.isEmpty())
            return true;

        if (x.size() == 1
                && (x.get(0) == 'b' || x.get(0) == 'n'))
            return true;

        return false;
    }

    // ================= FEN =================

    String positionKey() {
        StringBuilder s = new StringBuilder();

        for (char[] row : b)
            s.append(row);

        s.append(whiteToMove)
                .append(wk)
                .append(wq)
                .append(bk)
                .append(bq)
                .append(epRow)
                .append(epCol);

        return s.toString();
    }

    String toFEN() {
        StringBuilder s = new StringBuilder();

        for (int r = 0; r < 8; r++) {
            int empty = 0;

            for (int c = 0; c < 8; c++) {
                if (b[r][c] == 0) {
                    empty++;
                } else {
                    if (empty > 0) {
                        s.append(empty);
                        empty = 0;
                    }

                    s.append(b[r][c]);
                }
            }

            if (empty > 0)
                s.append(empty);

            if (r < 7)
                s.append('/');
        }

        s.append(whiteToMove ? " w " : " b ");

        String cr = (wk ? "K" : "")
                + (wq ? "Q" : "")
                + (bk ? "k" : "")
                + (bq ? "q" : "");

        s.append(cr.isEmpty() ? "-" : cr).append(' ');

        s.append(epRow < 0
                ? "-"
                : "" + (char) ('a' + epCol) + (8 - epRow));

        s.append(' ').append(halfmove).append(' ').append(fullmove);

        return s.toString();
    }

    static Board fromFEN(String fen) {
        String[] p = fen.split(" ");

        Board n = new Board(true);
        String[] rows = p[0].split("/");

        for (int r = 0; r < 8; r++) {
            int c = 0;

            for (char x : rows[r].toCharArray())
                if (Character.isDigit(x))
                    c += x - '0';
                else
                    n.b[r][c++] = x;
        }

        n.whiteToMove = p[1].equals("w");

        n.wk = p[2].contains("K");
        n.wq = p[2].contains("Q");
        n.bk = p[2].contains("k");
        n.bq = p[2].contains("q");

        if (!p[3].equals("-")) {
            n.epCol = p[3].charAt(0) - 'a';
            n.epRow = 8 - (p[3].charAt(1) - '0');
        }

        n.halfmove = Integer.parseInt(p[4]);
        n.fullmove = Integer.parseInt(p[5]);

        n.repetitions.put(n.positionKey(), 1);

        return n;
    }
}

// ================= CHESS AI =================

class ChessAI {
    private final int depth;
    private static final int INF = 1_000_000;

    ChessAI(int level) {
        depth = level == 1 ? 1 : level == 2 ? 2 : 3;
    }

    Move bestMove(Board b) {
        List<Move> moves = b.legalMoves();

        if (moves.isEmpty())
            return null;

        Move best = moves.get(0);
        int alpha = -INF;
        int beta = INF;

        boolean maximizing = b.whiteToMove;
        int bestScore = maximizing ? -INF : INF;

        for (Move m : ordered(b, moves)) {
            Board n = b.copy();
            n.make(m);

            int score = minimax(n, depth - 1, alpha, beta);

            if (maximizing ? score > bestScore : score < bestScore) {
                bestScore = score;
                best = m;
            }

            if (maximizing)
                alpha = Math.max(alpha, bestScore);
            else
                beta = Math.min(beta, bestScore);
        }

        return best;
    }

    private int minimax(Board b, int d, int alpha, int beta) {
        String st = b.status();

        if (!st.equals("PLAYING")) {
            if (st.startsWith("CHECKMATE"))
                return b.whiteToMove ? -90000 : 90000;

            return 0;
        }

        if (d == 0)
            return evaluate(b);

        List<Move> moves = ordered(b, b.legalMoves());

        if (b.whiteToMove) {
            int v = -INF;

            for (Move m : moves) {
                Board n = b.copy();
                n.make(m);

                v = Math.max(v, minimax(n, d - 1, alpha, beta));
                alpha = Math.max(alpha, v);

                if (beta <= alpha)
                    break;
            }

            return v;
        } else {
            int v = INF;

            for (Move m : moves) {
                Board n = b.copy();
                n.make(m);

                v = Math.min(v, minimax(n, d - 1, alpha, beta));
                beta = Math.min(beta, v);

                if (beta <= alpha)
                    break;
            }

            return v;
        }
    }

    private int evaluate(Board b) {
        int score = 0;

        for (int r = 0; r < 8; r++)
            for (int c = 0; c < 8; c++) {
                char p = b.b[r][c];

                if (p == 0)
                    continue;

                int v = switch (Character.toLowerCase(p)) {
                    case 'p' -> 100;
                    case 'n' -> 320;
                    case 'b' -> 330;
                    case 'r' -> 500;
                    case 'q' -> 900;
                    default -> 0;
                };

                int center = 7 - (Math.abs(3 - r) + Math.abs(3 - c));
                v += center * 3;

                if (Character.toLowerCase(p) == 'p')
                    v += (Character.isUpperCase(p) ? 6 - r : r - 1) * 5;

                score += Character.isUpperCase(p) ? v : -v;
            }

        return score;
    }

    private List<Move> ordered(Board b, List<Move> moves) {
        moves.sort((x, y) -> Integer.compare(value(b, y), value(b, x)));

        return moves;
    }

    private int value(Board b, Move m) {
        char t = b.b[m.tr][m.tc];

        return (t == 0 ? 0 : switch (Character.toLowerCase(t)) {
            case 'q' -> 90;
            case 'r' -> 50;
            case 'b', 'n' -> 30;
            default -> 10;
        }) + (m.fr >= 0
                && Character.toLowerCase(b.b[m.fr][m.fc]) == 'p'
                && (m.tr == 0 || m.tr == 7) ? 80 : 0);
    }
}