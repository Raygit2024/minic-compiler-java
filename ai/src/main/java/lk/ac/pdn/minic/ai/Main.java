package lk.ac.pdn.minic.ai;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** Command line: java -jar minic-ai.jar (tokens|parse) FILE. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        if (args.length != 2 || !(args[0].equals("tokens") || args[0].equals("parse"))) {
            System.err.println("usage: java -jar minic-ai.jar (tokens|parse) FILE");
            System.exit(2);
        }
        String src;
        try {
            src = Files.readString(Path.of(args[1]), StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.err.println("cannot read " + args[1] + ": " + e.getMessage());
            System.exit(2);
            return;
        }
        try {
            List<Token> tokens = new Lexer(src).tokenize();
            if (args[0].equals("tokens")) {
                tokens.forEach(System.out::println);
            } else {
                throw new MiniCError(tokens.get(0).line(), "AI parser not written yet");
            }
        } catch (MiniCError e) {
            System.out.println(e.getMessage());
            System.exit(1);
        }
    }
}
