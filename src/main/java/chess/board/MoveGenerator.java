package chess.board;

import java.util.ArrayList;
import java.util.List;

/** Move generation, legality filtering and attack/check detection. */
final class MoveGenerator {

    private MoveGenerator() {
    }

    private static final int[][] KNIGHT = {
            { -2, -1 }, { -2, 1 }, { -1, -2 }, { -1, 2 },
            { 1, -2 }, { 1, 2 }, { 2, -1 }, { 2, 1 }
    };

    private static final int[][] BISHOP = { { -1, -1 }, { -1, 1 }, { 1, -1 }, { 1, 1 } };
    private static final int[][] ROOK = { { -1, 0 }, { 1, 0 }, { 0, -1 }, { 0, 1 } };
    private static final int[][] QUEEN = {
            { -1, -1 }, { -1, 1 }, { 1, -1 }, { 1, 1 },
            { -1, 0 }, { 1, 0 }, { 0, -1 }, { 0, 1 }
    };

    // ================= LEGAL MOVES =================

    static List<Move> legalMoves(Board board) {
        List<Move> out = new ArrayList<>();
        boolean w = board.whiteToMove;

        for (Move m : pseudo(board, w)) {
            Board n = board.copy();
            n.makeRaw(m);

            if (!inCheck(n, w))
                out.add(m);
        }

        return out;
    }

    // ================= PSEUDO-LEGAL MOVES =================

    static List<Move> pseudo(Board board, boolean w) {
        List<Move> out = new ArrayList<>();
        char[][] b = board.b;

        for (int r = 0; r < 8; r++)
            for (int c = 0; c < 8; c++) {
                char p = b[r][c];

                if (p == 0 || Board.white(p) != w)
                    continue;

                switch (Character.toLowerCase(p)) {
                    case 'p' -> pawnMoves(board, out, r, c, w);
                    case 'n' -> {
                        for (int[] v : KNIGHT)
                            addStep(b, out, r, c, r + v[0], c + v[1], w);
                    }
                    case 'k' -> kingMoves(board, out, r, c, w);
                    case 'b' -> slide(b, out, r, c, w, BISHOP);
                    case 'r' -> slide(b, out, r, c, w, ROOK);
                    default -> slide(b, out, r, c, w, QUEEN);
                }
            }

        return out;
    }

    private static void pawnMoves(Board board, List<Move> out, int r, int c, boolean w) {
        char[][] b = board.b;
        int d = w ? -1 : 1;
        int nr = r + d;

        if (Board.inside(nr, c) && b[nr][c] == 0) {
            addPawn(out, r, c, nr, c, w);

            int start = w ? 6 : 1;

            if (r == start && b[r + 2 * d][c] == 0)
                out.add(new Move(r, c, r + 2 * d, c, 'q'));
        }

        for (int dc : new int[] { -1, 1 }) {
            int nc = c + dc;

            if (Board.inside(nr, nc) && Board.enemy(b[nr][nc], w))
                addPawn(out, r, c, nr, nc, w);

            if (nr == board.epRow && nc == board.epCol)
                out.add(new Move(r, c, nr, nc, 'q'));
        }
    }

    private static void kingMoves(Board board, List<Move> out, int r, int c, boolean w) {
        char[][] b = board.b;

        for (int dr = -1; dr <= 1; dr++)
            for (int dc = -1; dc <= 1; dc++)
                if (dr != 0 || dc != 0)
                    addStep(b, out, r, c, r + dr, c + dc, w);

        // White castling
        if (w && r == 7 && c == 4 && !inCheck(board, true)) {
            if (board.wk && b[7][5] == 0 && b[7][6] == 0
                    && b[7][7] == 'R'
                    && !attacked(board, 7, 5, false)
                    && !attacked(board, 7, 6, false))
                out.add(new Move(7, 4, 7, 6, 'q'));

            if (board.wq && b[7][1] == 0 && b[7][2] == 0
                    && b[7][3] == 0 && b[7][0] == 'R'
                    && !attacked(board, 7, 3, false)
                    && !attacked(board, 7, 2, false))
                out.add(new Move(7, 4, 7, 2, 'q'));
        }

        // Black castling
        if (!w && r == 0 && c == 4 && !inCheck(board, false)) {
            if (board.bk && b[0][5] == 0 && b[0][6] == 0
                    && b[0][7] == 'r'
                    && !attacked(board, 0, 5, true)
                    && !attacked(board, 0, 6, true))
                out.add(new Move(0, 4, 0, 6, 'q'));

            if (board.bq && b[0][1] == 0 && b[0][2] == 0
                    && b[0][3] == 0 && b[0][0] == 'r'
                    && !attacked(board, 0, 3, true)
                    && !attacked(board, 0, 2, true))
                out.add(new Move(0, 4, 0, 2, 'q'));
        }
    }

    private static void slide(char[][] b, List<Move> out, int r, int c, boolean w, int[][] dirs) {
        for (int[] v : dirs) {
            int nr = r + v[0];
            int nc = c + v[1];

            while (Board.inside(nr, nc)) {
                if (b[nr][nc] == 0)
                    out.add(new Move(r, c, nr, nc, 'q'));
                else {
                    if (Board.enemy(b[nr][nc], w))
                        out.add(new Move(r, c, nr, nc, 'q'));
                    break;
                }

                nr += v[0];
                nc += v[1];
            }
        }
    }

    private static void addPawn(List<Move> o, int r, int c, int nr, int nc, boolean w) {
        if (nr == (w ? 0 : 7)) {
            for (char p : new char[] { 'q', 'r', 'b', 'n' })
                o.add(new Move(r, c, nr, nc, p));
        } else {
            o.add(new Move(r, c, nr, nc, 'q'));
        }
    }

    private static void addStep(char[][] b, List<Move> o, int r, int c, int nr, int nc, boolean w) {
        if (Board.inside(nr, nc)
                && (b[nr][nc] == 0 || Board.enemy(b[nr][nc], w)))
            o.add(new Move(r, c, nr, nc, 'q'));
    }

    // ================= CHECK DETECTION =================

    static boolean inCheck(Board board, boolean w) {
        int kr = -1;
        int kc = -1;
        char king = w ? 'K' : 'k';

        for (int r = 0; r < 8; r++)
            for (int c = 0; c < 8; c++)
                if (board.b[r][c] == king) {
                    kr = r;
                    kc = c;
                }

        return kr < 0 || attacked(board, kr, kc, !w);
    }

    static boolean attacked(Board board, int r, int c, boolean byWhite) {
        char[][] b = board.b;

        int pawnDir = byWhite ? -1 : 1;
        int pr = r - pawnDir;

        for (int dc : new int[] { -1, 1 })
            if (Board.inside(pr, c + dc)
                    && b[pr][c + dc] == (byWhite ? 'P' : 'p'))
                return true;

        for (int[] d : KNIGHT)
            if (Board.inside(r + d[0], c + d[1])
                    && b[r + d[0]][c + d[1]] == (byWhite ? 'N' : 'n'))
                return true;

        for (int dr = -1; dr <= 1; dr++)
            for (int dc = -1; dc <= 1; dc++)
                if ((dr != 0 || dc != 0)
                        && Board.inside(r + dr, c + dc)
                        && b[r + dr][c + dc] == (byWhite ? 'K' : 'k'))
                    return true;

        // First 4 = rook directions, last 4 = bishop directions
        int[][] dirs = {
                { -1, 0 }, { 1, 0 }, { 0, -1 }, { 0, 1 },
                { -1, -1 }, { -1, 1 }, { 1, -1 }, { 1, 1 }
        };

        for (int i = 0; i < 8; i++) {
            int nr = r + dirs[i][0];
            int nc = c + dirs[i][1];

            while (Board.inside(nr, nc)) {
                char p = b[nr][nc];

                if (p != 0) {
                    if (Board.white(p) == byWhite) {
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
}
