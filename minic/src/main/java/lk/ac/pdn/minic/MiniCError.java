package lk.ac.pdn.minic;

/**
 * A lexical or syntax error at a given line.
 *
 * <p>Throw it as {@code new MiniCError(line, "message")}; {@link Main} prints it as
 * "error: line N: message" and exits with status 1.
 */
public class MiniCError extends RuntimeException {

    private final int line;

    public MiniCError(int line, String message) {
        super("error: line " + line + ": " + message);
        this.line = line;
    }

    public int line() {
        return line;
    }
}
