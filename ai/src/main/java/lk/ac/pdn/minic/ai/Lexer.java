package lk.ac.pdn.minic.ai;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** AI-written MiniC lexer (SPEC.md, section 1): maximal munch, then keyword priority. */
public class Lexer {

    private static final Map<String, TokenKind> KEYWORDS = Map.of(
            "int", TokenKind.INT, "bool", TokenKind.BOOL, "void", TokenKind.VOID,
            "if", TokenKind.IF, "else", TokenKind.ELSE, "while", TokenKind.WHILE,
            "return", TokenKind.RETURN, "print", TokenKind.PRINT,
            "true", TokenKind.TRUE, "false", TokenKind.FALSE);

    private static final Map<String, TokenKind> TWO_CHAR = Map.of(
            "<=", TokenKind.LE, ">=", TokenKind.GE, "==", TokenKind.EQ,
            "!=", TokenKind.NE, "&&", TokenKind.AND, "||", TokenKind.OR);

    private static final Map<Character, TokenKind> ONE_CHAR = Map.ofEntries(
            Map.entry('+', TokenKind.PLUS), Map.entry('-', TokenKind.MINUS),
            Map.entry('*', TokenKind.STAR), Map.entry('/', TokenKind.SLASH),
            Map.entry('%', TokenKind.PERCENT), Map.entry('<', TokenKind.LT),
            Map.entry('>', TokenKind.GT), Map.entry('=', TokenKind.ASSIGN),
            Map.entry('!', TokenKind.NOT), Map.entry('(', TokenKind.LPAREN),
            Map.entry(')', TokenKind.RPAREN), Map.entry('{', TokenKind.LBRACE),
            Map.entry('}', TokenKind.RBRACE), Map.entry(';', TokenKind.SEMI),
            Map.entry(',', TokenKind.COMMA));

    private final String src;
    private int pos;
    private int line = 1;

    public Lexer(String src) {
        this.src = src;
    }

    public List<Token> tokenize() {
        List<Token> tokens = new ArrayList<>();
        while (pos < src.length()) {
            char c = src.charAt(pos);
            if (c == '\n') {
                line++;
                pos++;
            } else if (c == ' ' || c == '\t' || c == '\r') {
                pos++;
            } else if (src.startsWith("//", pos)) {
                skipLineComment();
            } else if (src.startsWith("/*", pos)) {
                skipBlockComment();
            } else if (isIdentStart(c)) {
                tokens.add(identifierOrKeyword());
            } else if (isDigit(c)) {
                tokens.add(number());
            } else if (pos + 2 <= src.length() && TWO_CHAR.containsKey(src.substring(pos, pos + 2))) {
                String op = src.substring(pos, pos + 2);
                tokens.add(new Token(TWO_CHAR.get(op), op, line));
                pos += 2;
            } else if (ONE_CHAR.containsKey(c)) {
                tokens.add(new Token(ONE_CHAR.get(c), String.valueOf(c), line));
                pos++;
            } else {
                throw new MiniCError(line, "unexpected character '" + c + "'");
            }
        }
        tokens.add(new Token(TokenKind.EOF, "", line));
        return tokens;
    }

    private void skipLineComment() {
        int end = src.indexOf('\n', pos);
        pos = end == -1 ? src.length() : end;
    }

    private void skipBlockComment() {
        int end = src.indexOf("*/", pos + 2);
        if (end == -1) {
            throw new MiniCError(line, "unterminated block comment");
        }
        for (int i = pos; i < end; i++) {
            if (src.charAt(i) == '\n') {
                line++;
            }
        }
        pos = end + 2;
    }

    private Token identifierOrKeyword() {
        int start = pos;
        while (pos < src.length() && isIdentPart(src.charAt(pos))) {
            pos++;
        }
        String word = src.substring(start, pos);
        return new Token(KEYWORDS.getOrDefault(word, TokenKind.ID), word, line);
    }

    private Token number() {
        int start = pos;
        while (pos < src.length() && isDigit(src.charAt(pos))) {
            pos++;
        }
        return new Token(TokenKind.NUM, src.substring(start, pos), line);
    }

    private static boolean isDigit(char c) {
        return c >= '0' && c <= '9';
    }

    private static boolean isIdentStart(char c) {
        return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || c == '_';
    }

    private static boolean isIdentPart(char c) {
        return isIdentStart(c) || isDigit(c);
    }
}
