package chess;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import chess.board.Board;
import chess.board.BoardRenderer;

/**
 * Redraws the screen in place and keeps the clock line ticking from a
 * background thread, without disturbing what the player is typing.
 *
 * Screen layout (rows):
 * 1-20 board (BoardRenderer.HEIGHT lines), move history panel to its right
 * 21 blank
 * 22 live clock line
 * 23+ message lines, then the input prompt
 */
class LiveDisplay {
    private static final int CLOCK_ROW = BoardRenderer.HEIGHT + 2;

    /** Move history panel: column where it starts, and how many moves it shows. */
    private static final int PANEL_COLUMN = 42;
    private static final int HISTORY_LINES = 16;

    private static final Pattern ANSI = Pattern.compile("\u001B\\[[0-9;]*m");

    private static final String CLEAR_SCREEN = "\u001B[H\u001B[J";
    private static final String SAVE_CURSOR = "\u001B7";
    private static final String RESTORE_CURSOR = "\u001B8";
    private static final String CLEAR_LINE = "\u001B[2K";
    private static final String RED = "\u001B[31m";
    private static final String BOLD = "\u001B[1m";
    private static final String DIM = "\u001B[2m";
    private static final String YELLOW = "\u001B[93m";
    private static final String RESET = "\u001B[0m";

    private final Object lock = new Object();
    private final ChessClock clock;
    private final int depth;

    private volatile boolean whiteToMove = true;
    private volatile boolean running = false;
    private String lastClockText = "";

    LiveDisplay(ChessClock clock, int depth) {
        this.clock = clock;
        this.depth = depth;
    }

    /** Starts the background clock refresh. */
    void start() {
        running = true;

        Thread t = new Thread(this::tickLoop, "clock-display");
        t.setDaemon(true);
        t.start();
    }

    /** After this returns, the clock thread never writes to the screen again. */
    void stop() {
        synchronized (lock) {
            running = false;
        }
    }

    /** Full redraw: board + history panel, clock, then optional message lines. */
    void render(Board board, List<String> history, String message) {
        whiteToMove = board.whiteToMove;

        synchronized (lock) {
            String clockText = clockText();
            lastClockText = clockText;

            StringBuilder s = new StringBuilder(CLEAR_SCREEN);
            s.append(withHistoryPanel(BoardRenderer.render(board), history));
            s.append('\n'); // row 21: blank
            s.append(clockText).append('\n'); // row 22: clock

            if (message != null && !message.isEmpty())
                s.append(message).append('\n');

            System.out.print(s);
            System.out.flush();
        }
    }

    void prompt(String text) {
        synchronized (lock) {
            System.out.print(text);
            System.out.flush();
        }
    }

    // ================= HISTORY PANEL =================

    /** Appends the history panel to the right of each board line. */
    private String withHistoryPanel(String boardText, List<String> history) {
        String[] boardLines = boardText.split("\n");
        List<String> panel = historyPanel(history);

        StringBuilder out = new StringBuilder();

        for (int i = 0; i < boardLines.length; i++) {
            String line = boardLines[i];
            int visible = ANSI.matcher(line).replaceAll("").length();

            out.append(line)
                    .append(" ".repeat(Math.max(1, PANEL_COLUMN - visible)))
                    .append(i < panel.size() ? panel.get(i) : "")
                    .append('\n');
        }

        return out.toString();
    }

    /**
     * Header, an optional "n earlier" line, then the last HISTORY_LINES full moves
     * ("1. e4 e5").
     */
    private List<String> historyPanel(List<String> history) {
        List<String> panel = new ArrayList<>();

        int plies = history.size();
        int rows = (plies + 1) / 2; // full moves; the last one may only have White's move
        int from = Math.max(0, rows - HISTORY_LINES);

        panel.add(BOLD + "RIWAYAT LANGKAH" + RESET);
        panel.add(from > 0 ? DIM + "... " + from + " langkah sebelumnya" + RESET : "");

        for (int row = from; row < rows; row++) {
            int whiteIndex = row * 2;
            int blackIndex = whiteIndex + 1;

            String line = String.format("%2d. ", row + 1) + cell(history, whiteIndex, true);

            if (blackIndex < plies)
                line += " " + cell(history, blackIndex, false);

            panel.add(line);
        }

        return panel;
    }

    /**
     * One move without its "White: " / "Black: " prefix; the newest move of the
     * game is yellow.
     */
    private String cell(List<String> history, int index, boolean pad) {
        String entry = history.get(index);
        int colon = entry.indexOf(": ");
        String san = colon >= 0 ? entry.substring(colon + 2) : entry;

        String text = pad ? String.format("%-7s", san) : san; // align Black's column
        boolean newest = index == history.size() - 1;

        return newest ? YELLOW + text + RESET : text;
    }

    // ================= CLOCK LINE =================

    private String clockText() {
        boolean w = whiteToMove;

        String text = String.format("Giliran: %s | %sPutih %s | %sHitam %s | AI depth %d",
                w ? "WHITE" : "BLACK",
                w ? "▶ " : "",
                ChessClock.fmt(clock.liveWhite(w)),
                w ? "" : "▶ ",
                ChessClock.fmt(clock.liveBlack(w)),
                depth);

        if (clock.expired(w))
            text += "  " + RED + "WAKTU HABIS! Tekan Enter." + RESET;

        return text;
    }

    private void tickLoop() {
        while (running) {
            try {
                Thread.sleep(200);
            } catch (InterruptedException e) {
                return;
            }

            synchronized (lock) {
                if (!running)
                    return;

                String text = clockText();

                if (text.equals(lastClockText))
                    continue;

                lastClockText = text;

                // Save the cursor (where the player is typing), rewrite the clock row, put it
                // back.
                System.out.print(SAVE_CURSOR
                        + "\u001B[" + CLOCK_ROW + ";1H"
                        + CLEAR_LINE + text
                        + RESTORE_CURSOR);
                System.out.flush();
            }
        }
    }
}