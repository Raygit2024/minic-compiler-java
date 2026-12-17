package lk.ac.pdn.minic;

/**
 * One token.
 *
 * @param kind the token kind, e.g. ID, LE, EOF
 * @param text the lexeme, e.g. "count", "&lt;=", "" for EOF
 * @param line the line on which the token starts (from 1)
 */
public record Token(TokenKind kind, String text, int line) {

    /** The form printed by the "tokens" command: "LINE KIND LEXEME". */
    @Override
    public String toString() {
        return (line + " " + kind + " " + text).stripTrailing();
    }
}
