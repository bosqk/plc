package dev.bskok;

import dev.bskok.antlr.PjpLangLexer;
import dev.bskok.antlr.PjpLangParser;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class Main {
    public static void main(String[] args) throws IOException {
        if (args.length < 1) {
            printUsage();
            return;
        }

        if ("--run".equals(args[0])) {
            if (args.length < 2) {
                printUsage();
                return;
            }
            runBytecode(Path.of(args[1]));
            return;
        }

        compileSource(Path.of(args[0]), args.length >= 2 ? Path.of(args[1]) : null);
    }

    private static void compileSource(Path sourceFile, Path outputInstructions) throws IOException {
        PjpLangLexer lexer = new PjpLangLexer(CharStreams.fromPath(sourceFile));
        CommonTokenStream tokens = new CommonTokenStream(lexer);
        PjpLangParser parser = new PjpLangParser(tokens);

        PjpLangParser.ProgramContext tree = parser.program();
        if (parser.getNumberOfSyntaxErrors() > 0) {
            System.err.println("Syntactic analysis failed. Stop.");
            return;
        }

        TypeChecker typeChecker = new TypeChecker();
        typeChecker.visit(tree);
        if (typeChecker.hasErrors()) {
            System.err.println("Type checking failed:");
            typeChecker.getErrors().forEach(System.err::println);
            return;
        }

        Codegen codegen = new Codegen(typeChecker.getSymbols());
        List<Instruction> program = codegen.generate(tree);
        if (outputInstructions != null) {
            writeProgram(outputInstructions, program);
            System.out.println("Instructions written to " + outputInstructions);
        } else {
            program.forEach(i -> System.out.println(i.toLine()));
        }
    }

    private static void runBytecode(Path instructionFile) throws IOException {
        List<Instruction> program = StackVm.parseProgram(instructionFile);
        StackVm vm = new StackVm(program);
        try (BufferedReader in = new BufferedReader(new InputStreamReader(System.in))) {
            vm.execute(in, System.out);
        }
    }

    private static void writeProgram(Path outFile, List<Instruction> program) throws IOException {
        List<String> lines = program.stream().map(Instruction::toLine).toList();
        Files.write(outFile, lines);
    }

    private static void printUsage() {
        System.out.println("Usage:");
        System.out.println("  java ... dev.bskok.Main <source.pjp> [out.vm]");
        System.out.println("  java ... dev.bskok.Main --run <out.vm>");
    }
}
