package chess.board;

/** FEN import/export. */
final class Fen {

    private Fen() {
    }

    static String toFEN(Board board) {
        StringBuilder s = new StringBuilder();

        for (int r = 0; r < 8; r++) {
            int empty = 0;

            for (int c = 0; c < 8; c++) {
                if (board.b[r][c] == 0) {
                    empty++;
                } else {
                    if (empty > 0) {
                        s.append(empty);
                        empty = 0;
                    }

                    s.append(board.b[r][c]);
                }
            }

            if (empty > 0)
                s.append(empty);

            if (r < 7)
                s.append('/');
        }

        s.append(board.whiteToMove ? " w " : " b ");

        String cr = (board.wk ? "K" : "")
                + (board.wq ? "Q" : "")
                + (board.bk ? "k" : "")
                + (board.bq ? "q" : "");

        s.append(cr.isEmpty() ? "-" : cr).append(' ');

        s.append(board.epRow < 0
                ? "-"
                : "" + (char) ('a' + board.epCol) + (8 - board.epRow));

        s.append(' ').append(board.halfmove).append(' ').append(board.fullmove);

        return s.toString();
    }

    static Board fromFEN(String fen) {
        String[] p = fen.split(" ");

        Board n = Board.empty();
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
