package chess;

import chess.board.Board;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Save / load a game to chess-save.txt. */
final class GameStorage {

    private GameStorage() {
    }

    static final String FILE = "chess-save.txt";

    record Saved(Board board, long whiteMillis, long blackMillis, List<String> history) {
    }

    static void save(Board board, ChessClock clock, List<String> history) throws IOException {
        try (PrintWriter out = new PrintWriter(FILE)) {
            out.println(board.toFEN());
            out.println(clock.white());
            out.println(clock.black());
            out.println(String.join("|", history));
        }
    }

    static Saved load() throws IOException {
        try (BufferedReader r = new BufferedReader(new FileReader(FILE))) {
            Board board = Board.fromFEN(r.readLine());
            long white = Long.parseLong(r.readLine());
            long black = Long.parseLong(r.readLine());

            List<String> history = new ArrayList<>();
            String h = r.readLine();

            if (h != null && !h.isBlank())
                history.addAll(Arrays.asList(h.split("\\|")));

            return new Saved(board, white, black, history);
        }
    }
}
