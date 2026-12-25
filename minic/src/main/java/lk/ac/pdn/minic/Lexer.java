package lk.ac.pdn.minic;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

/**
 * TH1, part 1: the lexer (SPEC.md, section 1).
 *
 * <p>Written by hand. Remember the two rules: maximal munch, then keyword priority.
 */
public class Lexer {

    private final String src;
    private int current = 0;
    private int line = 1;
    private final List<Token> tokens = new ArrayList<>();
    private static final Map<String, TokenKind> keywords = new HashMap<>();

    // Initialize the keywords map with the keywords and their corresponding TokenKind values
    static {
        keywords.put("int", TokenKind.INT);
        keywords.put("bool", TokenKind.BOOL);
        keywords.put("void", TokenKind.VOID);
        keywords.put("if", TokenKind.IF);
        keywords.put("else", TokenKind.ELSE);
        keywords.put("while", TokenKind.WHILE);
        keywords.put("return", TokenKind.RETURN);
        keywords.put("print", TokenKind.PRINT);
        keywords.put("true", TokenKind.TRUE);
        keywords.put("false", TokenKind.FALSE);
    }

    public Lexer(String src) {
        this.src = src;
    }

    private boolean isAtEnd() {
        return current >= src.length();
    }

    private char advance(){
        return src.charAt(current++);
    }

    private char peek() {
        if (isAtEnd()){
            return '\0';
        }
        return src.charAt(current);
    }

    private boolean match(char expected) {
        if (peek() != expected){
            return false;
        }
        current++;
        return true;
    }

    private void addToken(TokenKind kind, String lexeme) {
        tokens.add(new Token(kind, lexeme, line));
    }

    private boolean isDigit(char c) {
        return c >= '0' && c <= '9';
    }

    private void number() {
        int start = current - 1;
        while (isDigit(peek())){
            advance();
        }
        String numberLexeme = src.substring(start, current);
        addToken(TokenKind.NUM, numberLexeme);
    }

    private boolean isAlpha(char c) {
        return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || c == '_';
    }

    private boolean isAlphaNumeric(char c) {
        return isAlpha(c) || isDigit(c);
    }

    private void identifier() {
        int start = current - 1;
        while (isAlphaNumeric(peek())){
            advance();
        }
        String identifierLexeme = src.substring(start, current);
        TokenKind kind = keywords.getOrDefault(identifierLexeme, TokenKind.ID);
        addToken(kind, identifierLexeme);
    }

    private char peekNext() {
        if (current + 1 >= src.length()){
            return '\0';
        }
        return src.charAt(current + 1);
    }

    /**
     * Returns the tokens of the source, ending with an EOF token.
     *
     * @throws MiniCError on the first lexical error
     */
    public List<Token> tokenize() {
        // TODO: your lexer here
        while(!isAtEnd()){
            char c = advance();
            // System.out.println("Current char: " + c);
            switch(c){
                case ' ':
                case '\t':
                case '\r':
                    break;
                case '\n':
                    line++;
                    break;
                case '+':
                    addToken(TokenKind.PLUS, "+");
                    break;
                case '-':
                    addToken(TokenKind.MINUS, "-");
                    break;
                case '*':
                    addToken(TokenKind.STAR, "*");
                    break;
                case '%':
                    addToken(TokenKind.PERCENT, "%");
                    break;
                case '(':
                    addToken(TokenKind.LPAREN, "(");
                    break;
                case ')':
                    addToken(TokenKind.RPAREN, ")");
                    break;
                case '{':
                    addToken(TokenKind.LBRACE, "{");
                    break;
                case '}':
                    addToken(TokenKind.RBRACE, "}");
                    break;
                case ';':
                    addToken(TokenKind.SEMI, ";");
                    break;
                case ',':
                    addToken(TokenKind.COMMA, ",");
                    break;
                case '>':
                    if (match('=')){
                        addToken(TokenKind.GE, ">=");
                    } else {
                        addToken(TokenKind.GT, ">");
                    }
                    break;
                case '<':
                    if (match('=')){
                        addToken(TokenKind.LE, "<=");
                    } else {
                        addToken(TokenKind.LT, "<");
                    }
                    break;
                case '=':
                    if (match('=')){
                        addToken(TokenKind.EQ, "==");
                    } else {
                        addToken(TokenKind.ASSIGN, "=");
                    }
                    break;
                case '!':
                    if (match('=')){
                        addToken(TokenKind.NE, "!=");
                    } else {
                        addToken(TokenKind.NOT, "!");
                    }
                    break;
                case '&':
                    if (match('&')){
                        addToken(TokenKind.AND, "&&");
                    } else {
                        throw new MiniCError(line, "Unexpected character: " + c);
                    }
                    break;
                case '|':
                    if (match('|')){
                        addToken(TokenKind.OR, "||");
                    } else {
                        throw new MiniCError(line, "Unexpected character: " + c);
                    }
                    break;
                case '/':
                    if (match('/')){
                        while (peek() != '\n' && !isAtEnd()){
                            advance();
                        }
                    }
                    else if (match('*')){
                        int startLine = line;
                        while (!(peek() == '*' && peekNext() == '/') && !isAtEnd()){
                            if (peek() == '\n'){
                                line++;
                            }
                            advance();
                        }
                        if (isAtEnd()){
                            throw new MiniCError(startLine, "Unterminated block comment");
                        }
                        advance(); // consume '*'
                        advance(); // consume '/'
                    }
                    
                    else {
                        addToken(TokenKind.SLASH, "/");
                    }
                    break;
                default:
                    if(isDigit(c)){
                        number();
                        break;
                    }
                    if(isAlpha(c)){
                        identifier();
                        break;
                    }
                    throw new MiniCError(line, "Unexpected character: " + c);
            }
        }

        addToken(TokenKind.EOF, "");

        return tokens;
        // throw new MiniCError(1, "lexer not written yet");
    }
}
