# MiniC translator

**CO5040 / CO521 Compilers · Take-home 1 · 2026/27 · Java 17**

MiniC is a small C-like language. This project reads a MiniC source file and shows how a compiler understands its structure. You can print the individual tokens or see how they fit together in an abstract syntax tree (AST).

**Progress** — Both the lexer and parser are on `main`. The [verified GitHub Actions run](https://github.com/Raygit2024/minic-compiler-java/actions/runs/51977370891/job/160705844905) passed **43 of 43 checks**.

## How it works

```mermaid
flowchart TD
    Source["MiniC source file (.mc)"] --> Lexer["Lexer · reads characters"]
    Lexer --> Tokens["Token list in memory"]
    Tokens -->|tokens command| List["Print one token per line"]
    Tokens -->|parse command| Parser["Parser · checks grammar"]
    Parser --> Tree["Abstract syntax tree"]
    Tree --> Print["Print the tree as an S-expression"]
```

Both commands start with the same `.mc` file. The **lexer** groups characters into tokens, such as the keyword `return`, the number `2` and the operator `*`. It skips comments and whitespace while keeping track of line numbers.

The **parser** reads the token list directly from memory. It uses recursive descent, which means each grammar rule has a method that can call other rules. It builds a tree that shows which parts of the program belong together. The parentheses in the printed tree show this grouping.

If either stage finds an error, the translator stops and reports the line number.

## Build and try an example

Install JDK 17 or later and Maven 3.8 or later. The test runner also needs Python 3.9 or later. Run all commands from the repository root, where the parent `pom.xml` lives.

```sh
mvn package
```

This builds `minic/target/minic.jar` and the separate AI version in `ai/target/minic-ai.jar`.

The [operator precedence example](tests/mine/parser_operator_precedence.mc) contains a short function.

```c
int main(){
  return 1 + 2*3;
}
```

### 1. See the tokens

```sh
java -jar minic/target/minic.jar tokens tests/mine/parser_operator_precedence.mc
```

Here are the tokens for line 2. Each row shows the line number, token kind and original text.

```text
2 RETURN return
2 NUM 1
2 PLUS +
2 NUM 2
2 STAR *
2 NUM 3
2 SEMI ;
```

### 2. See the syntax tree

```sh
java -jar minic/target/minic.jar parse tests/mine/parser_operator_precedence.mc
```

```text
(program (func int main (params) (block (return (+ 1 (* 2 3))))))
```

Read `(+ 1 (* 2 3))` from the inside out. The parser groups `2 * 3` first because multiplication has higher precedence than addition. That group becomes the right side of `+`. This stage prints the structure of the expression without calculating its value.

## Run the tests

The course test runner compares the translator's output with expected results stored beside each `.mc` input. A `.tokens` file checks the lexer and an `.ast` file checks the parser. Some tests deliberately contain errors to check the reported line number.

**Part B · MiniC translator**

```sh
python tests/run_tests.py --cmd "java -jar minic/target/minic.jar" tests/cases tests/mine -v
```

**Part C · AI-generated version**

```sh
python tests/run_tests.py --cmd "java -jar ai/target/minic-ai.jar" tests/cases tests/mine -v
```

Keep `--cmd` on Windows so the runner uses the correct Java command. The `-v` flag shows each result.

| Test suite | Lexer checks | Parser checks | Total |
| --- | ---: | ---: | ---: |
| [Course examples](tests/cases/) | 5 | 4 | 9 |
| [Project tests](tests/mine/) | 15 | 19 | 34 |
| **Total** | **20** | **23** | **43** |

The eight course examples produce nine checks because one input has both a token test and a parser test.

## Project progress

| Part | Status | What it covers |
| --- | --- | --- |
| A · [Tests](tests/mine/) | Complete | 34 custom checks covering valid programs, edge cases and errors |
| B · [Lexer](minic/src/main/java/lk/ac/pdn/minic/Lexer.java) | Merged | Keywords, identifiers, numbers, operators, comments and line tracking |
| B · [Parser](minic/src/main/java/lk/ac/pdn/minic/Parser.java) | Merged | Functions, blocks, statements, calls, assignments and operator precedence |
| C · [AI version](ai/) | Merged | Separate Java implementation using the same language rules and test runner |
| D · [Comparison](https://github.com/Raygit2024/minic-compiler-java/issues/7) | Open | Compare both versions and explain differences found during testing |

## Development workflow

Start each task with an issue and a separate branch. For example, the parser used `feat/5-parser` for issue #5. Include `Closes #5` in the pull request description to close the issue when the PR merges into `main`.

[GitHub Actions](.github/workflows/ci.yml) builds the project and runs the [course test runner](tests/run_tests.py) on pull requests and pushes to `main`. Check both **Build and unit tests** and **Course test harness** before merging.

See the [language specification](docs/SPEC.md) for the grammar and output format, and the [assignment brief](docs/BRIEF.md) for the requirements of each part.
