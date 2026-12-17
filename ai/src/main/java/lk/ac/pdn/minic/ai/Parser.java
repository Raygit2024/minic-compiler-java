package lk.ac.pdn.minic.ai;

import static lk.ac.pdn.minic.ai.SExp.node;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** AI-written recursive-descent parser for MiniC (SPEC.md, section 2): one method per rule. */
public class Parser {

    private static final Set<TokenKind> TYPES = Set.of(TokenKind.INT, TokenKind.BOOL, TokenKind.VOID);

    private final List<Token> tokens;
    private int pos;

    public Parser(List<Token> tokens) {
        this.tokens = tokens;
    }

    // ---- helpers ----

    private Token peek(int ahead) {
        return tokens.get(Math.min(pos + ahead, tokens.size() - 1));
    }

    private boolean check(TokenKind kind) {
        return peek(0).kind() == kind;
    }

    private Token advance() {
        Token tok = peek(0);
        if (tok.kind() != TokenKind.EOF) {
            pos++;
        }
        return tok;
    }

    /** Consumes and returns the next token if it is one of {@code kinds}, else returns null. */
    private Token match(TokenKind... kinds) {
        for (TokenKind kind : kinds) {
            if (check(kind)) {
                return advance();
            }
        }
        return null;
    }

    private Token expect(TokenKind kind) {
        if (!check(kind)) {
            throw error("expected " + kind);
        }
        return advance();
    }

    private MiniCError error(String message) {
        Token tok = peek(0);
        String found = tok.kind() == TokenKind.EOF ? "end of input" : "'" + tok.text() + "'";
        return new MiniCError(tok.line(), message + ", found " + found);
    }

    // ---- program structure ----

    /** program = { function } EOF ; */
    public Object program() {
        List<Object> result = new ArrayList<>(List.of("program"));
        while (!check(TokenKind.EOF)) {
            result.add(function());
        }
        return result;
    }

    /** function = type ID "(" [ params ] ")" block ; */
    private Object function() {
        String type = type();
        String name = expect(TokenKind.ID).text();
        expect(TokenKind.LPAREN);
        Object params = check(TokenKind.RPAREN) ? node("params") : params();
        expect(TokenKind.RPAREN);
        return node("func", type, name, params, block());
    }

    /** params = param { "," param } ; */
    private Object params() {
        List<Object> result = new ArrayList<>(List.of("params"));
        result.add(param());
        while (match(TokenKind.COMMA) != null) {
            result.add(param());
        }
        return result;
    }

    /** param = type ID ; */
    private Object param() {
        String type = type();
        return node("param", type, expect(TokenKind.ID).text());
    }

    /** type = "int" | "bool" | "void" ; */
    private String type() {
        if (!TYPES.contains(peek(0).kind())) {
            throw error("expected a type");
        }
        return advance().text();
    }

    // ---- statements ----

    /** block = "{" { statement } "}" ; */
    private Object block() {
        expect(TokenKind.LBRACE);
        List<Object> result = new ArrayList<>(List.of("block"));
        while (!check(TokenKind.RBRACE) && !check(TokenKind.EOF)) {
            result.add(statement());
        }
        expect(TokenKind.RBRACE);
        return result;
    }

    private Object statement() {
        TokenKind kind = peek(0).kind();
        if (TYPES.contains(kind)) {
            return vardecl();
        }
        switch (kind) {
            case IF:
                return ifStatement();
            case WHILE:
                return whileStatement();
            case RETURN:
                return returnStatement();
            case PRINT:
                return printStatement();
            case LBRACE:
                return block();
            default:
                Object e = expr();
                expect(TokenKind.SEMI);
                return node("expr", e);
        }
    }

    /** vardecl = type ID [ "=" expr ] ";" ; */
    private Object vardecl() {
        String type = type();
        String name = expect(TokenKind.ID).text();
        Object result = match(TokenKind.ASSIGN) != null
                ? node("var", type, name, expr())
                : node("var", type, name);
        expect(TokenKind.SEMI);
        return result;
    }

    /** "if" "(" expr ")" statement [ "else" statement ] ; the else binds to the nearest if. */
    private Object ifStatement() {
        expect(TokenKind.IF);
        expect(TokenKind.LPAREN);
        Object cond = expr();
        expect(TokenKind.RPAREN);
        Object then = statement();
        if (match(TokenKind.ELSE) != null) {
            return node("if", cond, then, statement());
        }
        return node("if", cond, then);
    }

    /** "while" "(" expr ")" statement */
    private Object whileStatement() {
        expect(TokenKind.WHILE);
        expect(TokenKind.LPAREN);
        Object cond = expr();
        expect(TokenKind.RPAREN);
        return node("while", cond, statement());
    }

    /** "return" [ expr ] ";" */
    private Object returnStatement() {
        expect(TokenKind.RETURN);
        if (match(TokenKind.SEMI) != null) {
            return node("return");
        }
        Object value = expr();
        expect(TokenKind.SEMI);
        return node("return", value);
    }

    /** "print" "(" expr ")" ";" */
    private Object printStatement() {
        expect(TokenKind.PRINT);
        expect(TokenKind.LPAREN);
        Object value = expr();
        expect(TokenKind.RPAREN);
        expect(TokenKind.SEMI);
        return node("print", value);
    }

    // ---- expressions, lowest precedence first ----

    /** expr = ID "=" expr | or ;  (two tokens of lookahead; right-associative) */
    private Object expr() {
        if (check(TokenKind.ID) && peek(1).kind() == TokenKind.ASSIGN) {
            String name = advance().text();
            advance();
            return node("=", name, expr());
        }
        return or();
    }

    /** or = and { "||" and } ; */
    private Object or() {
        Object left = and();
        Token op;
        while ((op = match(TokenKind.OR)) != null) {
            left = node(op.text(), left, and());
        }
        return left;
    }

    /** and = equality { "&&" equality } ; */
    private Object and() {
        Object left = equality();
        Token op;
        while ((op = match(TokenKind.AND)) != null) {
            left = node(op.text(), left, equality());
        }
        return left;
    }

    /** equality = relational { ( "==" | "!=" ) relational } ; */
    private Object equality() {
        Object left = relational();
        Token op;
        while ((op = match(TokenKind.EQ, TokenKind.NE)) != null) {
            left = node(op.text(), left, relational());
        }
        return left;
    }

    /** relational = additive { ( "<" | "<=" | ">" | ">=" ) additive } ; */
    private Object relational() {
        Object left = additive();
        Token op;
        while ((op = match(TokenKind.LT, TokenKind.LE, TokenKind.GT, TokenKind.GE)) != null) {
            left = node(op.text(), left, additive());
        }
        return left;
    }

    /** additive = term { ( "+" | "-" ) term } ; */
    private Object additive() {
        Object left = term();
        Token op;
        while ((op = match(TokenKind.PLUS, TokenKind.MINUS)) != null) {
            left = node(op.text(), left, term());
        }
        return left;
    }

    /** term = unary { ( "*" | "/" | "%" ) unary } ; */
    private Object term() {
        Object left = unary();
        Token op;
        while ((op = match(TokenKind.STAR, TokenKind.SLASH, TokenKind.PERCENT)) != null) {
            left = node(op.text(), left, unary());
        }
        return left;
    }

    /** unary = ( "-" | "!" ) unary | primary ; */
    private Object unary() {
        if (match(TokenKind.MINUS) != null) {
            return node("neg", unary());
        }
        if (match(TokenKind.NOT) != null) {
            return node("!", unary());
        }
        return primary();
    }

    /** primary = NUM | "true" | "false" | ID | ID "(" [ args ] ")" | "(" expr ")" ; */
    private Object primary() {
        Token tok = match(TokenKind.NUM, TokenKind.TRUE, TokenKind.FALSE);
        if (tok != null) {
            return tok.text();
        }
        if (check(TokenKind.ID)) {
            String name = advance().text();
            if (match(TokenKind.LPAREN) == null) {
                return name;
            }
            List<Object> call = new ArrayList<>(List.of("call", name));
            if (!check(TokenKind.RPAREN)) {
                call.add(expr());
                while (match(TokenKind.COMMA) != null) {
                    call.add(expr());
                }
            }
            expect(TokenKind.RPAREN);
            return call;
        }
        if (match(TokenKind.LPAREN) != null) {
            Object inner = expr();
            expect(TokenKind.RPAREN);
            return inner;
        }
        throw error("expected an expression");
    }
}
