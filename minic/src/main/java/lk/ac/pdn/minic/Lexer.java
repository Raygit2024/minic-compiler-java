package lk.ac.pdn.minic;

import java.util.List;

/**
 * TH1, part 1: the lexer (SPEC.md, section 1).
 *
 * <p>Written by hand. Remember the two rules: maximal munch, then keyword priority.
 */
public class Lexer {

    private final String src;

    public Lexer(String src) {
        this.src = src;
    }

    /**
     * Returns the tokens of the source, ending with an EOF token.
     *
     * @throws MiniCError on the first lexical error
     */
    public List<Token> tokenize() {
        // TODO: your lexer here
        throw new MiniCError(1, "lexer not written yet");
    }
}
