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
 * 1 title, 2 Black's name, then the board (BoardRenderer.HEIGHT lines in
 * total, including the title), White's name below it; move history panel to the
 * right
 * blank row, then message lines and the input prompt
 */
class LiveDisplay {
    /** Extra lines for the two player-name rows (Black above, White below). */
    private static final int NAME_LINES = 2;
 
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
    private static final String BLUE = "\u001B[94m"; // same colour as White's pieces
    private static final String RESET = "\u001B[0m";
 
    private final Object lock = new Object();
    private final ChessClock clock;
    private final String whiteName;
    private final String blackName;
 
    private volatile boolean whiteToMove = true;
    private volatile boolean running = false;
    private String lastClockText = "";
 
    LiveDisplay(ChessClock clock, String whiteName, String blackName) {
        this.clock = clock;
        this.whiteName = whiteName;
        this.blackName = blackName;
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
            lastClockText = clockText();
 
            StringBuilder s = new StringBuilder(CLEAR_SCREEN);
            s.append(withHistoryPanel(withNames(BoardRenderer.render(board)), history));
            s.append('\n'); // blank row
 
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
 
    // ================= PLAYER NAMES + CLOCKS =================
 
    /** Screen rows (1-based) of Black's line (under the title) and White's (under the board). */
    private static final int BLACK_ROW = 2;
    private static final int WHITE_ROW = BoardRenderer.HEIGHT + NAME_LINES;
 
    /** Black's line goes under the title (top), White's under the board (bottom). */
    private String withNames(String boardText) {
        String[] lines = boardText.split("\n");
        StringBuilder out = new StringBuilder();
 
        for (int i = 0; i < lines.length; i++) {
            out.append(lines[i]).append('\n');
 
            if (i == 0)
                out.append(playerLine(false)).append('\n');
        }
 
        out.append(playerLine(true)).append('\n');
 
        return out.toString();
    }
 
    /** "▶ ♔ name | 09:25" - the arrow marks the side to move; the clock is live. */
    private String playerLine(boolean white) {
        boolean w = whiteToMove;
        boolean active = white == w;
 
        String text = String.format("%s%s %s | %s",
                active ? "▶ " : "  ",
                white ? "♔" : "♚",
                white ? whiteName : blackName,
                ChessClock.fmt(white ? clock.liveWhite(w) : clock.liveBlack(w)));
 
        if (active && clock.expired(w))
            text += "  " + RED + "WAKTU HABIS! Tekan Enter." + RESET;
 
        return BOLD + (white ? BLUE : "") + text + RESET;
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
 
    // ================= LIVE CLOCK =================
 
    private String clockText() {
        return playerLine(false) + "\n" + playerLine(true);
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
 
                // Save the cursor (where the player is typing), rewrite both player rows,
                // put it back.
                System.out.print(SAVE_CURSOR
                        + "\u001B[" + BLACK_ROW + ";1H" + CLEAR_LINE + playerLine(false)
                        + "\u001B[" + WHITE_ROW + ";1H" + CLEAR_LINE + playerLine(true)
                        + RESTORE_CURSOR);
                System.out.flush();
            }
        }
    }
}
 