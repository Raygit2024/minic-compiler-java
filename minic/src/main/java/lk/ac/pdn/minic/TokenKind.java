package lk.ac.pdn.minic;

/** The token kinds of SPEC.md, section 1. */
public enum TokenKind {
    // keywords
    INT, BOOL, VOID, IF, ELSE, WHILE, RETURN, PRINT, TRUE, FALSE,
    // names and literals
    ID, NUM,
    // arithmetic
    PLUS, MINUS, STAR, SLASH, PERCENT,
    // comparison
    LT, LE, GT, GE, EQ, NE,
    // logical
    AND, OR, NOT,
    // other punctuation
    ASSIGN, LPAREN, RPAREN, LBRACE, RBRACE, SEMI, COMMA,
    // end of input
    EOF
}
