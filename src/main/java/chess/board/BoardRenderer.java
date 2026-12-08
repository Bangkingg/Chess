package chess.board;

/** All visual/style code: ANSI colors, glyphs, grid drawing. No game logic. */
public final class BoardRenderer {

    private BoardRenderer() {
    }

    /** Number of text lines produced by render(). LiveDisplay relies on this. */
    public static final int HEIGHT = 20;

    private static final String RESET = "\u001B[0m";

    // Square colors
    private static final String LIGHT_SQUARE = "\u001B[47m";
    private static final String DARK_SQUARE = "\u001B[100m";

    // Last-move highlight (256-color background)
    private static final String LIGHT_HIGHLIGHT = "\u001B[48;5;229m";
    private static final String DARK_HIGHLIGHT = "\u001B[48;5;178m";

    // Piece colors
    private static final String WHITE_PIECE = "\u001B[94m";
    private static final String BLACK_PIECE = "\u001B[30m";

    private static final String FILES = "    a   b   c   d   e   f   g   h";

    /** One-shot print (kept for Board.print()). */
    static void print(Board board) {
        System.out.println();
        System.out.print(render(board));
        System.out.println();
    }

    /** The board as HEIGHT lines of text, each ending in '\n'. */
    public static String render(Board board) {
        StringBuilder s = new StringBuilder();
        Move last = board.lastMove;

        s.append(" ".repeat(12)).append("CHESS MASTER\n"); // centered over the board frame
        s.append(FILES).append('\n');

        for (int r = 0; r < 8; r++) {
            s.append(r == 0
                    ? "  ┌" + "───┬".repeat(7) + "───┐"
                    : "  ├" + "───┼".repeat(7) + "───┤").append('\n');
            s.append(8 - r).append(" │");

            for (int c = 0; c < 8; c++) {
                char p = board.b[r][c];
                boolean light = (r + c) % 2 == 0;
                boolean highlighted = last != null
                        && ((r == last.fr && c == last.fc)
                                || (r == last.tr && c == last.tc));

                String bg = highlighted
                        ? (light ? LIGHT_HIGHLIGHT : DARK_HIGHLIGHT)
                        : (light ? LIGHT_SQUARE : DARK_SQUARE);

                s.append(bg).append(pieceColor(p))
                        .append(' ').append(glyph(p)).append(' ')
                        .append(RESET).append('│');
            }

            s.append(' ').append(8 - r).append('\n');
        }

        s.append("  └").append("───┴".repeat(7)).append("───┘\n");
        s.append(FILES).append('\n');

        return s.toString();
    }

    private static String pieceColor(char p) {
        if (p == 0)
            return "";
        return Character.isUpperCase(p) ? WHITE_PIECE : BLACK_PIECE;
    }

    private static String glyph(char p) {
        return switch (Character.toLowerCase(p)) {
            case 'k' -> "\u265A";
            case 'q' -> "\u265B";
            case 'r' -> "\u265C";
            case 'b' -> "\u265D";
            case 'n' -> "\u265E";
            case 'p' -> "\u265F";
            default -> " ";
        };
    }
}