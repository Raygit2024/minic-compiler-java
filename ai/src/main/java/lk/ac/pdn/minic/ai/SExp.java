package lk.ac.pdn.minic.ai;

import java.util.List;
import java.util.stream.Collectors;

/** Prints an AST of nested lists and string leaves as an S-expression. */
public final class SExp {

    private SExp() {
    }

    public static List<Object> node(Object... parts) {
        return List.of(parts);
    }

    public static String print(Object node) {
        if (node instanceof String leaf) {
            return leaf;
        }
        if (node instanceof List<?> children) {
            return children.stream().map(SExp::print).collect(Collectors.joining(" ", "(", ")"));
        }
        throw new IllegalArgumentException("cannot print " + node);
    }
}
