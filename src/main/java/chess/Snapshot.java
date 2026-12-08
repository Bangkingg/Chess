package chess;

import chess.board.Board;

class Snapshot {
    final Board board;
    final int historySize;
    final long white, black;

    Snapshot(Board b, int h, long w, long k) {
        board = b;
        historySize = h;
        white = w;
        black = k;
    }
}