package chess;

/** Per-player time bookkeeping. Safe to read from the display thread. */
class ChessClock {
    private volatile long white;
    private volatile long black;
    private volatile long turnStarted;

    ChessClock(long millisEach) {
        white = millisEach;
        black = millisEach;
        start();
    }

    /** Restart the running turn timer (after load/undo/game start). */
    void start() {
        turnStarted = System.currentTimeMillis();
    }

    private long elapsed() {
        return System.currentTimeMillis() - turnStarted;
    }

    /** Charge elapsed time to the side that just moved. */
    void tick(boolean wasWhite) {
        long e = elapsed();

        if (wasWhite)
            white -= e;
        else
            black -= e;

        start();
    }

    void set(long whiteMillis, long blackMillis) {
        white = whiteMillis;
        black = blackMillis;
        start();
    }

    long white() { return white; }
    long black() { return black; }

    /** Remaining time right now, counting the turn in progress for the side to move. */
    long liveWhite(boolean whiteToMove) { return white - (whiteToMove ? elapsed() : 0); }
    long liveBlack(boolean whiteToMove) { return black - (whiteToMove ? 0 : elapsed()); }

    /** True when the side to move has run out of time. */
    boolean expired(boolean whiteToMove) {
        return (whiteToMove ? liveWhite(true) : liveBlack(false)) <= 0;
    }

    static String fmt(long ms) {
        long m = Math.max(0, ms);
        return String.format("%02d:%02d", m / 60000, (m / 1000) % 60);
    }
}
