package lk.ac.pdn.minic;

import static lk.ac.pdn.minic.SExp.node;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class SExpTest {

    @Test
    void printsLeaf() {
        assertEquals("x", SExp.print("x"));
    }

    @Test
    void printsNestedNodes() {
        Object tree = node("func", "int", "f", node("params"),
                node("block", node("return", node("+", "1", node("*", "2", "3")))));
        assertEquals("(func int f (params) (block (return (+ 1 (* 2 3)))))", SExp.print(tree));
    }

    @Test
    void tokenPrintsWithoutTrailingSpaceForEof() {
        assertEquals("3 EOF", new Token(TokenKind.EOF, "", 3).toString());
        assertEquals("1 LE <=", new Token(TokenKind.LE, "<=", 1).toString());
    }
}
