package lk.ac.pdn.minic;

import java.util.List;

/**
 * TH1, part 2: the parser (SPEC.md, section 2).
 *
 * <p>Recursive descent: one method per grammar rule, choosing what to do by looking at
 * the next token (and, for assignment, the one after it). Written by hand.
 * Build the tree with {@link SExp#node}.
 */
public class Parser {

    private final List<Token> tokens;
    private int pos;

    public Parser(List<Token> tokens) {
        this.tokens = tokens;
    }

    /** The token {@code ahead} places after the current one (EOF at the end). */
    private Token peek(int ahead) {
        return tokens.get(Math.min(pos + ahead, tokens.size() - 1));
    }

    /** Consumes the next token if it is {@code kind}; otherwise throws an error. */
    private Token expect(TokenKind kind) {
        Token tok = peek(0);
        if (tok.kind() != kind) {
            String found = tok.kind() == TokenKind.EOF ? "end of input" : "'" + tok.text() + "'";
            throw new MiniCError(tok.line(), "expected " + kind + ", found " + found);
        }
        pos++;
        return tok;
    }

    /** program = { function } EOF ; */
    public Object program() {
        // TODO: your parser here, one method per rule
        throw new MiniCError(peek(0).line(), "parser not written yet");
    }
}
