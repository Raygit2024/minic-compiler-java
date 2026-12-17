package lk.ac.pdn.minic.ai;

/** The token kinds of SPEC.md, section 1. */
public enum TokenKind {
    INT, BOOL, VOID, IF, ELSE, WHILE, RETURN, PRINT, TRUE, FALSE,
    ID, NUM,
    PLUS, MINUS, STAR, SLASH, PERCENT,
    LT, LE, GT, GE, EQ, NE,
    AND, OR, NOT,
    ASSIGN, LPAREN, RPAREN, LBRACE, RBRACE, SEMI, COMMA,
    EOF
}
