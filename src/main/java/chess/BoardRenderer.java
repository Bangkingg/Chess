package chess;

/** All visual/style code: ANSI colors, glyphs, grid drawing. No game logic. */
final class BoardRenderer {

    private BoardRenderer() {
    }

    private static final String RESET = "\u001B[0m";

    // Square colors
    private static final String LIGHT_SQUARE = "\u001B[47m";
    private static final String DARK_SQUARE = "\u001B[100m";

    // Piece colors
    private static final String WHITE_PIECE = "\u001B[94m";
    private static final String BLACK_PIECE = "\u001B[30m";

    private static final String FILES = "    a   b   c   d   e   f   g   h";

    static void print(Board board) {
        System.out.println();
        System.out.println("       CHESS MASTER");
        System.out.println(FILES);

        for (int r = 0; r < 8; r++) {
            System.out.println(r == 0
                    ? "  ┌" + "───┬".repeat(7) + "───┐"
                    : "  ├" + "───┼".repeat(7) + "───┤");
            System.out.print((8 - r) + " │");

            for (int c = 0; c < 8; c++) {
                char p = board.b[r][c];
                String bg = (r + c) % 2 == 0 ? LIGHT_SQUARE : DARK_SQUARE;

                System.out.print(bg + pieceColor(p) + " " + glyph(p) + " " + RESET + "│");
            }

            System.out.println(" " + (8 - r));
        }

        System.out.println("  └" + "───┴".repeat(7) + "───┘");
        System.out.println(FILES);
        System.out.println();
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
