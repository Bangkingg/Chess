package chess.board;

import java.util.ArrayList;
import java.util.List;

/** Decides whether the game is still going or ended (mate, draws). */
final class GameStatus {

    private GameStatus() {
    }

    static String of(Board board) {
        List<Move> moves = MoveGenerator.legalMoves(board);

        if (moves.isEmpty())
            return MoveGenerator.inCheck(board, board.whiteToMove)
                    ? (board.whiteToMove
                            ? "CHECKMATE - BLACK MENANG"
                            : "CHECKMATE - WHITE MENANG")
                    : "STALEMATE - DRAW";

        if (board.halfmove >= 100)
            return "DRAW - FIFTY MOVE RULE";

        if (board.repetitions.getOrDefault(board.positionKey(), 0) >= 3)
            return "DRAW - THREEFOLD REPETITION";

        if (insufficientMaterial(board))
            return "DRAW - INSUFFICIENT MATERIAL";

        return "PLAYING";
    }

    static boolean insufficientMaterial(Board board) {
        List<Character> x = new ArrayList<>();

        for (char[] row : board.b)
            for (char p : row)
                if (p != 0 && Character.toLowerCase(p) != 'k')
                    x.add(Character.toLowerCase(p));

        if (x.isEmpty())
            return true;

        return x.size() == 1 && (x.get(0) == 'b' || x.get(0) == 'n');
    }
}
