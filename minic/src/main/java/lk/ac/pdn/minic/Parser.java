package lk.ac.pdn.minic;

import java.util.List;
import java.util.ArrayList;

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

    private boolean check(TokenKind kind) {
        return peek(0).kind() == kind;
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

    private boolean match(TokenKind kind) {
        if (check(kind)) {
            pos++;
            return true;
        }
        return false;
    }

    private MiniCError error(String message) {
        Token tok = peek(0);
        String found = tok.kind() == TokenKind.EOF ? "end of input" : "'" + tok.text() + "'";
        return new MiniCError(tok.line(), message + ", found " + found);
    }

    private String type(){
        TokenKind kind = peek(0).kind();
        if(kind == TokenKind.INT || kind == TokenKind.BOOL || kind == TokenKind.VOID){
            return expect(kind).text();
        }
        throw error("expected type");
    }

    private Object block(){
        expect(TokenKind.LBRACE);
        List<Object> statements = new ArrayList<>();
        statements.add("block");
        while(!check(TokenKind.RBRACE) && !check(TokenKind.EOF)){
            statements.add(statement());
        }
        expect(TokenKind.RBRACE);
        return statements;
    }

    private Object statement(){
        TokenKind kind = peek(0).kind();

        if(kind == TokenKind.INT || kind == TokenKind.BOOL || kind == TokenKind.VOID){
            return varDecl();
        }
        if(check(TokenKind.LBRACE)){
            return block();
        }
        if(match(TokenKind.RETURN)){
            if(match(TokenKind.SEMI)){
                return SExp.node("return");
            }
            Object value = expression();
            expect(TokenKind.SEMI);
            return SExp.node("return", value);
        }
        if(match(TokenKind.PRINT)){
            expect(TokenKind.LPAREN);
            Object value = expression();
            expect(TokenKind.RPAREN);
            expect(TokenKind.SEMI);
            return SExp.node("print", value);
        }
        if(match(TokenKind.IF)){
            expect(TokenKind.LPAREN);
            Object condition = expression();
            expect(TokenKind.RPAREN);
            Object thenBlock = statement();
            if(match(TokenKind.ELSE)){
                Object elseBlock = statement();
                return SExp.node("if", condition, thenBlock, elseBlock);
            }
            return SExp.node("if", condition, thenBlock);   
        }
        if(match(TokenKind.WHILE)){
            expect(TokenKind.LPAREN);
            Object condition = expression();
            expect(TokenKind.RPAREN);
            Object body = statement();
            return SExp.node("while", condition, body);
        }
        Object value = expression();
        expect(TokenKind.SEMI);
        return SExp.node("expr", value);    
    }

    private Object varDecl(){
        String type = type();
        String name = expect(TokenKind.ID).text();
        if(match(TokenKind.ASSIGN)){
            Object expr = expression();
            expect(TokenKind.SEMI);
            return SExp.node("var", type, name, expr);
        }
        expect(TokenKind.SEMI);
        return SExp.node("var", type, name);
    }

    private Object expression(){
        if(check(TokenKind.ID) && peek(1).kind() == TokenKind.ASSIGN){
            String name = expect(TokenKind.ID).text();
            expect(TokenKind.ASSIGN);
            Object value = expression();
            return SExp.node("=", name, value);
        }
        return or();
    }

    private Object or(){
        Object left = and();
        while(match(TokenKind.OR)){
            Object right = and();
            left = SExp.node("||", left, right);
        }
        return left;
    }

    private Object and(){
        Object left = equality();
        while(match(TokenKind.AND)){
            Object right = equality();
            left = SExp.node("&&", left, right);
        }
        return left;
    }

    private Object equality(){
        Object left = relational();
        while(check(TokenKind.EQ) || check(TokenKind.NE)){
            String op = expect(peek(0).kind()).text();
            left = SExp.node(op, left, relational());
        }
        return left;
    }

    private Object relational(){
        Object left = additive();
        while(check(TokenKind.LT) || check(TokenKind.GT) || check(TokenKind.LE) || check(TokenKind.GE)){
            String op = expect(peek(0).kind()).text();
            left = SExp.node(op, left, additive());
        }
        return left;
    }

    private Object additive(){
        Object left = term();
        while(check(TokenKind.PLUS) || check(TokenKind.MINUS)){
            String op = expect(peek(0).kind()).text();
            left = SExp.node(op, left, term());
        }
        return left;
    }

    private Object term(){
        Object left = unary();
        while(check(TokenKind.STAR) || check(TokenKind.SLASH) || check(TokenKind.PERCENT)){
            String op = expect(peek(0).kind()).text();
            left = SExp.node(op, left, unary());
        }
        return left;
    }

    private Object unary(){
        if(match(TokenKind.NOT)){
            return SExp.node("!", unary());
        }
        if(match(TokenKind.MINUS)){
            return SExp.node("neg", unary());
        }
        return primary();
    }

    private Object primary(){
        TokenKind kind = peek(0).kind();
        if(kind == TokenKind.NUM || kind == TokenKind.TRUE || kind == TokenKind.FALSE){
            return expect(kind).text();
        }
        if(kind == TokenKind.ID){
            String name = expect(TokenKind.ID).text();
            if(match(TokenKind.LPAREN)){
                return call(name);
            }
        return name;  
        }
        if(match(TokenKind.LPAREN)){
            Object inner = expression();
            expect(TokenKind.RPAREN);
            return inner;
        }
        throw error("expected expression");
    }

    private Object call(String name){
        List<Object> args = new ArrayList<>();
        args.add("call");
        args.add(name);
        if(!check(TokenKind.RPAREN)){
            args.add(expression());
            while(match(TokenKind.COMMA)){
                args.add(expression());
            }
        }
        expect(TokenKind.RPAREN);
        return args;
    }

    private Object function(){
        String returnType = type();
        String name = expect(TokenKind.ID).text();
        expect(TokenKind.LPAREN);
        Object params = params();
        expect(TokenKind.RPAREN);
        Object block = block();
        return SExp.node("func", returnType, name, params, block);
    }

    private Object params(){
        List<Object> parameters = new ArrayList<>();
        parameters.add("params");
        if(!check(TokenKind.RPAREN)){
            parameters.add(param());
            while(match(TokenKind.COMMA)){
                parameters.add(param());
            }
        }
        return parameters;
    }

    private Object param(){
        String type = type();
        String name = expect(TokenKind.ID).text();
        return SExp.node("param", type, name);
    }

    /** program = { function } EOF ; */
    public Object program() {
        // TODO: your parser here, one method per rule
        List<Object> programNodes = new ArrayList<>();
        programNodes.add("program");
        while(!check(TokenKind.EOF)){
            programNodes.add(function());
        }
        expect(TokenKind.EOF);
        return programNodes;
    //     throw new MiniCError(peek(0).line(), "parser not written yet");
    }
}
