# MiniC translator (TH1: lexer and parser)

CO5040 / CO521 Compilers, 2026/27. Java 17, built with Maven.
The language is defined in [docs/SPEC.md](docs/SPEC.md); the task in [docs/BRIEF.md](docs/BRIEF.md).

## Build

Needs JDK 17 or later, Maven 3.8 or later, and Python 3.9 or later for the test harness.

```
mvn package
```

This builds `minic/target/minic.jar`.

## Run

```
java -jar minic/target/minic.jar tokens FILE.mc
java -jar minic/target/minic.jar parse  FILE.mc
```

## Test

```
python tests/run_tests.py --cmd "java -jar minic/target/minic.jar" tests/cases tests/mine
```

Always pass `--cmd`: on Windows the harness's default command breaks on backslashes in the Python path.

## Layout

| Path | What |
| --- | --- |
| `minic/` | By-hand lexer and parser (Part B) |
| `tests/cases/` | The 8 sample cases from the starter kit |
| `tests/mine/` | My test cases (Part A) |
| `tests/run_tests.py` | The course test harness, unchanged |
| `docs/` | Brief and specification |

## Workflow

One issue per task, one branch per issue (`feat/5-lexer`), a pull request that says `Closes #5`,
squash-merged once CI is green.
