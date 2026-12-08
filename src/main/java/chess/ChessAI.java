package chess;

import java.util.List;

import chess.board.Board;
import chess.board.Move;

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
