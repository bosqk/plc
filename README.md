# pjp-interpret

ANTLR-based compiler + stack virtual machine for the PJP language.

## What it does

1. Parses source code (`.pjp`) with ANTLR.
2. Stops immediately if there are syntax errors.
3. Runs type checking and reports all type errors.
4. If typing succeeds, generates stack instructions.
5. Executes instruction files with a stack VM.

## Build

```bash
mvn -q -DskipTests compile
```

## Compile source to VM instructions

```bash
mvn -q -DskipTests exec:java -Dexec.args='program.pjp out.vm'
```

If `out.vm` is omitted, instructions are printed to stdout:

```bash
mvn -q -DskipTests exec:java -Dexec.args='program.pjp'
```

## Run VM instructions

```bash
mvn -q -DskipTests exec:java -Dexec.args='--run out.vm'
```

`read` consumes one input value per line from standard input.

