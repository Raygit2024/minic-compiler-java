package lk.ac.pdn.minic;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** Command line: java -jar minic.jar (tokens|parse) FILE (SPEC.md, section 3). */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        System.exit(run(args));
    }

    static int run(String[] args) {
        if (args.length != 2 || !(args[0].equals("tokens") || args[0].equals("parse"))) {
            System.err.println("usage: java -jar minic.jar (tokens|parse) FILE");
            return 2;
        }
        String src;
        try {
            src = Files.readString(Path.of(args[1]), StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.err.println("cannot read " + args[1] + ": " + e.getMessage());
            return 2;
        }
        try {
            List<Token> tokens = new Lexer(src).tokenize();
            if (args[0].equals("tokens")) {
                for (Token t : tokens) {
                    System.out.println(t);
                }
            } else {
                System.out.println(SExp.print(new Parser(tokens).program()));
            }
        } catch (MiniCError e) {
            System.out.println(e.getMessage());
            return 1;
        }
        return 0;
    }
}
