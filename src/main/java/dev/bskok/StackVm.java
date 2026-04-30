package dev.bskok;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class StackVm {
    private final List<Instruction> program;
    private final Map<Integer, Integer> labelToPc = new HashMap<>();
    private final Map<String, Object> memory = new HashMap<>();
    private final Deque<Object> stack = new ArrayDeque<>();

    public StackVm(List<Instruction> program) {
        this.program = program;
        indexLabels();
    }

    public static List<Instruction> parseProgram(Path instructionFile) throws IOException {
        try (BufferedReader reader = Files.newBufferedReader(instructionFile)) {
            return parseProgram(reader);
        }
    }

    public static List<Instruction> parseProgram(Reader reader) throws IOException {
        List<Instruction> result = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(reader)) {
            String line;
            int lineNo = 0;
            while ((line = br.readLine()) != null) {
                lineNo++;
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("//")) {
                    continue;
                }
                result.add(parseInstruction(trimmed, lineNo));
            }
        }
        return result;
    }

    public static Instruction parseInstruction(String line, int lineNo) {
        String[] parts = line.split("\\s+", 3);
        String op = parts[0].toLowerCase(Locale.ROOT);

        return switch (op) {
            case "add", "sub", "mul", "div", "uminus", "gt", "lt", "eq", "read" -> {
                requireArgCount(parts, 2, lineNo, op);
                yield Instruction.typed(op, parts[1]);
            }
            case "push" -> {
                requireArgCount(parts, 3, lineNo, op);
                yield Instruction.full(op, parts[1], parsePushValue(parts[1], parts[2], lineNo));
            }
            case "fwrite" -> {
                requireArgCount(parts, 3, lineNo, op);
                // store the id and count together as a single string; executor will split
                yield Instruction.withValue(op, parts[1] + " " + parts[2]);
            }
            case "label", "jmp", "fjmp", "print" -> {
                requireArgCount(parts, 2, lineNo, op);
                yield Instruction.withValue(op, Integer.parseInt(parts[1]));
            }
            case "load", "save" -> {
                requireArgCount(parts, 2, lineNo, op);
                yield Instruction.withValue(op, parts[1]);
            }
            case "mod", "concat", "and", "or", "not", "itof", "pop", "fopen" -> Instruction.op(op);
            default -> throw new IllegalArgumentException("Unknown opcode at line " + lineNo + ": " + op);
        };
    }

    public void execute(BufferedReader input, Appendable output) throws IOException {
        int pc = 0;
        while (pc < program.size()) {
            Instruction inst = program.get(pc);
            String op = inst.opcode();

            switch (op) {
                case "label" -> {
                    pc++;
                }
                case "jmp" -> {
                    int target = asInt(inst.value());
                    pc = labelPc(target);
                }
                case "fjmp" -> {
                    boolean condition = asBoolean(stack.pop());
                    if (!condition) {
                        pc = labelPc(asInt(inst.value()));
                    } else {
                        pc++;
                    }
                }
                case "push" -> {
                    stack.push(inst.value());
                    pc++;
                }
                case "fopen" -> {
                    Object val = stack.pop();
                    if (!(val instanceof String)) {
                        throw new IllegalStateException("fopen expects a STRING filename on stack");
                    }
                    String filename = (String) val;
                    try {
                        BufferedWriter writer = Files.newBufferedWriter(Path.of(filename));
                        stack.push(writer);
                    } catch (IOException e) {
                        throw new IllegalStateException("Failed to open file: " + filename, e);
                    }
                    pc++;
                }
                case "pop" -> {
                    stack.pop();
                    pc++;
                }
                case "load" -> {
                    String id = (String) inst.value();
                    if (!memory.containsKey(id)) {
                        throw new IllegalStateException("Load of undefined variable: " + id);
                    }
                    stack.push(memory.get(id));
                    pc++;
                }
                case "save" -> {
                    memory.put((String) inst.value(), stack.pop());
                    pc++;
                }
                case "itof" -> {
                    stack.push(((Number) stack.pop()).doubleValue());
                    pc++;
                }
                case "add", "sub", "mul", "div" -> {
                    executeArithmetic(op, inst.type());
                    pc++;
                }
                case "mod" -> {
                    int b = asInt(stack.pop());
                    int a = asInt(stack.pop());
                    stack.push(a % b);
                    pc++;
                }
                case "uminus" -> {
                    if ("F".equals(inst.type())) {
                        stack.push(-asDouble(stack.pop()));
                    } else {
                        stack.push(-asInt(stack.pop()));
                    }
                    pc++;
                }
                case "concat" -> {
                    String b = String.valueOf(stack.pop());
                    String a = String.valueOf(stack.pop());
                    stack.push(a + b);
                    pc++;
                }
                case "and" -> {
                    boolean b = asBoolean(stack.pop());
                    boolean a = asBoolean(stack.pop());
                    stack.push(a && b);
                    pc++;
                }
                case "or" -> {
                    boolean b = asBoolean(stack.pop());
                    boolean a = asBoolean(stack.pop());
                    stack.push(a || b);
                    pc++;
                }
                case "not" -> {
                    stack.push(!asBoolean(stack.pop()));
                    pc++;
                }
                case "gt", "lt" -> {
                    executeRelation(op, inst.type());
                    pc++;
                }
                case "eq" -> {
                    executeEq(inst.type());
                    pc++;
                }
                case "read" -> {
                    stack.push(readTypedValue(inst.type(), input));
                    pc++;
                }
                case "print" -> {
                    int count = asInt(inst.value());
                    printTopValues(count, output);
                    pc++;
                }
                case "fwrite" -> {
                    // inst.value() is stored as "<id> <count>"
                    String raw = (String) inst.value();
                    String[] parts = raw.split(" ", 2);
                    String id = parts[0];
                    int count = Integer.parseInt(parts[1]);

                    Object handle = memory.get(id);
                    if (handle == null) {
                        throw new IllegalStateException("File variable not opened: " + id);
                    }
                    if (!(handle instanceof BufferedWriter writer)) {
                        throw new IllegalStateException("Variable '" + id + "' is not a file writer.");
                    }

                    List<Object> values = new ArrayList<>(count);
                    for (int i = 0; i < count; i++) {
                        values.add(stack.pop());
                    }

                    // write values in original order separated by space, then newline
                    try {
                        for (int i = count - 1; i >= 0; i--) {
                            writer.write(String.valueOf(values.get(i)));
                            if (i != 0) writer.write(' ');
                        }
                        writer.newLine();
                        writer.flush();
                    } catch (IOException e) {
                        throw new IllegalStateException("Failed to write to file '" + id + "'", e);
                    }

                    pc++;
                }
                default -> throw new IllegalStateException("Unsupported opcode during execution: " + op);
            }
        }
    }

    private void indexLabels() {
        for (int i = 0; i < program.size(); i++) {
            Instruction inst = program.get(i);
            if ("label".equals(inst.opcode())) {
                labelToPc.put(asInt(inst.value()), i + 1);
            }
        }
    }

    private int labelPc(int label) {
        Integer pc = labelToPc.get(label);
        if (pc == null) {
            throw new IllegalStateException("Unknown label: " + label);
        }
        return pc;
    }

    private void executeArithmetic(String op, String type) {
        if ("F".equals(type)) {
            double b = asDouble(stack.pop());
            double a = asDouble(stack.pop());
            double result = switch (op) {
                case "add" -> a + b;
                case "sub" -> a - b;
                case "mul" -> a * b;
                default -> a / b;
            };
            stack.push(result);
        } else {
            int b = asInt(stack.pop());
            int a = asInt(stack.pop());
            int result = switch (op) {
                case "add" -> a + b;
                case "sub" -> a - b;
                case "mul" -> a * b;
                default -> a / b;
            };
            stack.push(result);
        }
    }

    private void executeRelation(String op, String type) {
        boolean result;
        if ("F".equals(type)) {
            double b = asDouble(stack.pop());
            double a = asDouble(stack.pop());
            result = "gt".equals(op) ? a > b : a < b;
        } else {
            int b = asInt(stack.pop());
            int a = asInt(stack.pop());
            result = "gt".equals(op) ? a > b : a < b;
        }
        stack.push(result);
    }

    private void executeEq(String type) {
        Object b = stack.pop();
        Object a = stack.pop();

        boolean result = switch (type) {
            case "I" -> asInt(a) == asInt(b);
            case "F" -> Double.compare(asDouble(a), asDouble(b)) == 0;
            case "S" -> String.valueOf(a).equals(String.valueOf(b));
            default -> throw new IllegalStateException("Unsupported eq type: " + type);
        };
        stack.push(result);
    }

    private void printTopValues(int count, Appendable output) throws IOException {
        List<Object> values = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            values.add(stack.pop());
        }

        for (int i = count - 1; i >= 0; i--) {
            output.append(String.valueOf(values.get(i)));
            if (i != 0) {
                output.append(' ');
            }
        }
        output.append('\n');
    }

    private static Object parsePushValue(String type, String raw, int lineNo) {
        return switch (type) {
            case "I" -> Integer.parseInt(raw);
            case "F" -> Double.parseDouble(raw);
            case "B" -> Boolean.parseBoolean(raw);
            case "S" -> Instruction.unquote(raw);
            default -> throw new IllegalArgumentException("Unknown PUSH type at line " + lineNo + ": " + type);
        };
    }

    private static void requireArgCount(String[] parts, int expected, int lineNo, String op) {
        if (parts.length < expected) {
            throw new IllegalArgumentException("Invalid syntax at line " + lineNo + " for opcode " + op);
        }
    }

    private static int asInt(Object value) {
        if (value instanceof Integer i) {
            return i;
        }
        if (value instanceof Number n) {
            return n.intValue();
        }
        return Integer.parseInt(String.valueOf(value));
    }

    private static double asDouble(Object value) {
        if (value instanceof Number n) {
            return n.doubleValue();
        }
        return Double.parseDouble(String.valueOf(value));
    }

    private static boolean asBoolean(Object value) {
        if (value instanceof Boolean b) {
            return b;
        }
        return Boolean.parseBoolean(String.valueOf(value));
    }

    private static Object readTypedValue(String type, BufferedReader input) throws IOException {
        String line = input.readLine();
        if (line == null) {
            throw new IllegalStateException("Unexpected end of input while executing read " + type);
        }

        return switch (type) {
            case "I" -> Integer.parseInt(line.strip());
            case "F" -> Double.parseDouble(line.strip());
            case "B" -> Boolean.parseBoolean(line.strip());
            case "S" -> line;
            default -> throw new IllegalStateException("Unsupported read type: " + type);
        };
    }
}

