package chess.board;

import java.util.Objects;

public class Move {
    public final int fr, fc, tr, tc;
    public final char promotion;

    public Move(int fr, int fc, int tr, int tc, char promotion) {
        this.fr = fr;
        this.fc = fc;
        this.tr = tr;
        this.tc = tc;
        this.promotion = promotion;
    }

    @Override
    public String toString() {
        return "" + (char) ('a' + fc) + (8 - fr)
                + " " + (char) ('a' + tc) + (8 - tr)
                + (promotion == 'q' ? "" : " " + promotion);
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Move m))
            return false;

        return fr == m.fr
                && fc == m.fc
                && tr == m.tr
                && tc == m.tc
                && promotion == m.promotion;
    }

    @Override
    public int hashCode() {
        return Objects.hash(fr, fc, tr, tc, promotion);
    }
}