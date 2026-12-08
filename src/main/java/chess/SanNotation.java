package chess;

import java.util.List;

import chess.board.Board;
import chess.board.Move;

/** Converts between Move objects and SAN text (e4, Nf3, O-O, exd5, e8=Q). */
final class SanNotation {

    private SanNotation() {
    }

    // ================= PARSER =================

    static Move parse(String text, Board b) {
        String input = normalize(text);

        for (Move m : b.legalMoves())
            if (normalize(toSAN(b, m)).equals(input))
                return m;

        return null;
    }

    private static String normalize(String text) {
        return text.trim()
                .replace('0', 'O')
                .replaceAll("[+#?!]+$", "")
                .replaceAll("\\s+", "");
    }

    // ================= GENERATOR =================

    static String toSAN(Board b, Move m) {
        char piece = b.b[m.fr][m.fc];
        char type = Character.toLowerCase(piece);

        boolean capture = b.b[m.tr][m.tc] != 0
                || (type == 'p' && m.tc != m.fc);

        // Castling
        if (type == 'k' && Math.abs(m.tc - m.fc) == 2)
            return (m.tc == 6 ? "O-O" : "O-O-O") + checkSuffix(b, m);

        StringBuilder san = new StringBuilder();

        if (type != 'p') {
            san.append(Character.toUpperCase(type));
            san.append(disambiguation(b, m, type));
        } else if (capture) {
            san.append((char) ('a' + m.fc));
        }

        if (capture)
            san.append('x');

        san.append((char) ('a' + m.tc));
        san.append(8 - m.tr);

        // Promotion
        if (type == 'p' && m.tr == (Board.white(piece) ? 0 : 7))
            san.append('=').append(Character.toUpperCase(m.promotion));

        san.append(checkSuffix(b, m));

        return san.toString();
    }

    /** File/rank prefix when two identical pieces can reach the same square. */
    private static String disambiguation(Board b, Move m, char type) {
        boolean sameFile = false;
        boolean sameRank = false;
        boolean ambiguous = false;

        for (Move other : b.legalMoves()) {
            if (other.equals(m))
                continue;

            char otherPiece = b.b[other.fr][other.fc];

            if (Character.toLowerCase(otherPiece) == type
                    && other.tr == m.tr
                    && other.tc == m.tc) {

                ambiguous = true;

                if (other.fc == m.fc)
                    sameFile = true;

                if (other.fr == m.fr)
                    sameRank = true;
            }
        }

        if (!ambiguous)
            return "";

        if (!sameFile)
            return "" + (char) ('a' + m.fc);

        if (!sameRank)
            return "" + (8 - m.fr);

        return "" + (char) ('a' + m.fc) + (8 - m.fr);
    }

    /** "+" for check, "#" for checkmate, "" otherwise. */
    private static String checkSuffix(Board b, Move m) {
        Board next = b.copy();
        next.make(m);

        if (!next.inCheck(next.whiteToMove))
            return "";

        return next.legalMoves().isEmpty() ? "#" : "+";
    }
}
