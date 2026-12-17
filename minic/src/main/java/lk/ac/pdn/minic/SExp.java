package lk.ac.pdn.minic;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Prints an AST as an S-expression (SPEC.md, section 3.2).
 *
 * <p>A node is a {@code List<?>} whose first element is its label, and a leaf (a number,
 * true/false or a name) is a {@code String}. For example
 * {@code node("return", node("+", "1", "2"))} prints as {@code (return (+ 1 2))}.
 */
public final class SExp {

    private SExp() {
    }

    /** Builds a node from its label and children. */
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
        throw new IllegalArgumentException("cannot print " + node + " as an S-expression");
    }
}
