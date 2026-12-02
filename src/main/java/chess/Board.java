package chess;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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