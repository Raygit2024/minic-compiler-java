package lk.ac.pdn.minic.ai;

/** A lexical or syntax error, printed as "error: line N: message". */
public class MiniCError extends RuntimeException {

    public MiniCError(int line, String message) {
        super("error: line " + line + ": " + message);
    }
}
