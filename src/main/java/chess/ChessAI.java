package chess;

import java.util.List;

import chess.board.Board;
import chess.board.Move;

class ChessAI {
    private static final int INF = 1_000_000;
    private static final int MAX_DEPTH = 40;

    // Human-like pacing: obvious moves are played almost instantly, hard
    // positions get a random "thinking" time. Range (ms) depends on level.
    private static final long EASY_MOVE_MILLIS = 200;
    private static final int OBVIOUS_MARGIN = 300; // centipawns
    private final long minThink;
    private final long maxThink;
    private long deadline;

    private static class TimeUp extends RuntimeException {
        TimeUp() {
            super(null, null, false, false);
        }
    }

    ChessAI(int level) {
        minThink = level == 1 ? 1_000 : level == 2 ? 2_000 : 3_000;
        maxThink = level == 1 ? 3_000 : level == 2 ? 5_000 : 7_000;
    }

    Move bestMove(Board b) {
        List<Move> moves = b.legalMoves();

        if (moves.isEmpty())
            return null;

        long budget = isObvious(b, moves)
                ? EASY_MOVE_MILLIS
                : minThink + (long) (Math.random() * (maxThink - minThink));

        deadline = System.currentTimeMillis() + budget;

        Move best = ordered(b, moves).get(0);

        // Iterative deepening within the time budget; keep the best move
        // from the last fully completed depth.
        for (int depth = 1; depth <= MAX_DEPTH; depth++) {
            try {
                best = searchRoot(b, moves, depth, best);
            } catch (TimeUp e) {
                break;
            }
        }

        return best;
    }

    // An "easy" move: only one legal move, or one move clearly beats all
    // others (wins material, delivers mate) in a shallow search.
    private boolean isObvious(Board b, List<Move> moves) {
        if (moves.size() == 1)
            return true;

        boolean white = b.whiteToMove;
        int best = white ? -INF : INF;
        int second = best;

        deadline = Long.MAX_VALUE;

        for (Move m : moves) {
            Board n = b.copy();
            n.make(m);
            int sc = minimax(n, 1, -INF, INF);

            if (!white)
                sc = -sc;

            if (sc > best) {
                second = best;
                best = sc;
            } else if (sc > second) {
                second = sc;
            }
        }

        return best - second >= OBVIOUS_MARGIN;
    }

    private Move searchRoot(Board b, List<Move> moves, int depth, Move previousBest) {
        // Try the previous iteration's best move first.
        moves.remove(previousBest);
        moves.add(0, previousBest);

        Move best = moves.get(0);
        int alpha = -INF;
        int beta = INF;

        boolean maximizing = b.whiteToMove;
        int bestScore = maximizing ? -INF : INF;

        for (Move m : moves) {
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
        if (System.currentTimeMillis() >= deadline)
            throw new TimeUp();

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