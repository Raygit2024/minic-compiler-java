package lk.ac.pdn.minic.ai;

/** One token: its kind, its lexeme ("" for EOF) and the line it starts on. */
public record Token(TokenKind kind, String text, int line) {

    @Override
    public String toString() {
        return (line + " " + kind + " " + text).stripTrailing();
    }
}
