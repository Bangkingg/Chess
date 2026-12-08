package chess.board;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Board STATE and applying moves only.
 * Rendering, move generation, game status and FEN live in their own classes.
 */
public class Board {
    public char[][] b = new char[8][8];

    public boolean whiteToMove = true;
    boolean wk = true, wq = true, bk = true, bq = true;

    int epRow = -1, epCol = -1;
    int halfmove = 0, fullmove = 1;

    /** Last move played with make(); used by the renderer to highlight squares. */
    public Move lastMove = null;

    Map<String, Integer> repetitions = new HashMap<>();

    public Board() {
        setup();
    }

    private Board(boolean empty) {
    }

    /** Empty board with no pieces (used by FEN loading). */
    static Board empty() {
        return new Board(true);
    }

    public Board copy() {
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
        n.lastMove = lastMove;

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

    // ================= HELPERS =================

    public static boolean white(char p) {
        return Character.isUpperCase(p);
    }

    static boolean enemy(char p, boolean w) {
        return p != 0 && white(p) != w;
    }

    static boolean inside(int r, int c) {
        return r >= 0 && r < 8 && c >= 0 && c < 8;
    }

    // ================= MAKE MOVE =================

    public void make(Move m) {
        makeRaw(m);
        lastMove = m;
        repetitions.merge(positionKey(), 1, Integer::sum);
    }

    /** Applies a move without recording repetition (used for legality checks). */
    void makeRaw(Move m) {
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

    // ================= DELEGATES =================
    // Thin wrappers so existing callers (Game, AI, ...) keep compiling.
    // Remove them once callers use the new classes directly.

    public void print() {
        BoardRenderer.print(this);
    }

    public List<Move> legalMoves() {
        return MoveGenerator.legalMoves(this);
    }

    public boolean inCheck(boolean w) {
        return MoveGenerator.inCheck(this, w);
    }

    public String status() {
        return GameStatus.of(this);
    }

    public String toFEN() {
        return Fen.toFEN(this);
    }

    public static Board fromFEN(String fen) {
        return Fen.fromFEN(fen);
    }
}
