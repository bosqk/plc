package dev.bskok;

import java.util.Locale;


public record Instruction(String opcode, String type, Object value) {
	public Instruction {
		opcode = opcode.toLowerCase(Locale.ROOT);
	}

	public static Instruction op(String opcode) {
		return new Instruction(opcode, null, null);
	}

	public static Instruction typed(String opcode, String type) {
		return new Instruction(opcode, type, null);
	}

	public static Instruction withValue(String opcode, Object value) {
		return new Instruction(opcode, null, value);
	}

	public static Instruction full(String opcode, String type, Object value) {
		return new Instruction(opcode, type, value);
	}

	public String toLine() {
		StringBuilder sb = new StringBuilder(opcode);
		if (type != null) {
			sb.append(' ').append(type);
		}
		if (value != null) {
			sb.append(' ').append(formatValue(value, "push".equals(opcode) && "S".equals(type)));
		}
		return sb.toString();
	}

	private static String formatValue(Object value, boolean forceStringLiteral) {
		if (value instanceof String s) {
			if (forceStringLiteral) {
				return quote(s);
			}
			return s;
		}
		return String.valueOf(value);
	}

	public static String quote(String s) {
		return '"' + s
			.replace("\\", "\\\\")
			.replace("\"", "\\\"")
			.replace("\n", "\\n")
			.replace("\r", "\\r")
			.replace("\t", "\\t") + '"';
	}

	public static String unquote(String quoted) {
		if (quoted.length() >= 2 && quoted.charAt(0) == '"' && quoted.charAt(quoted.length() - 1) == '"') {
			quoted = quoted.substring(1, quoted.length() - 1);
		}

		StringBuilder out = new StringBuilder();
		for (int i = 0; i < quoted.length(); i++) {
			char c = quoted.charAt(i);
			if (c == '\\' && i + 1 < quoted.length()) {
				char next = quoted.charAt(++i);
				switch (next) {
					case 'n' -> out.append('\n');
					case 'r' -> out.append('\r');
					case 't' -> out.append('\t');
					case '\\' -> out.append('\\');
					case '"' -> out.append('"');
					default -> {
						out.append('\\');
						out.append(next);
					}
				}
			} else {
				out.append(c);
			}
		}
		return out.toString();
	}
}
