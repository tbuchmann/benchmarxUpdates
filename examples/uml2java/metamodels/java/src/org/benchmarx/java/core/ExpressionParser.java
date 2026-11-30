package org.benchmarx.java.core;

import Java.JavaFactory;
import Java.NameExpression;
import Java.StringLiteral;
import Java.Expression;

/**
 * Minimal expression parser for builder convenience: turns a small
 * expression syntax into AST nodes. Supports:
 * <ul>
 *   <li>identifiers: {@code x}, {@code this.name}</li>
 *   <li>string literals: {@code "text"}</li>
 *   <li>number literals: {@code 42}, {@code 3.14}</li>
 *   <li>boolean/null literals: {@code true}, {@code false}, {@code null}</li>
 *   <li>field access: {@code target.field}</li>
 *   <li>method calls: {@code target.method(a, b)} or {@code method(a)}</li>
 * </ul>
 * Anything else throws {@link IllegalArgumentException}.
 */
final class ExpressionParser {

	private ExpressionParser() {}

	static Expression parse(JavaFactory f, String src) {
		String s = src.trim();
		if (s.isEmpty()) throw new IllegalArgumentException("Empty expression");
		if ("true".equals(s) || "false".equals(s)) {
			Java.BooleanLiteral b = f.createBooleanLiteral();
			b.setValue(Boolean.parseBoolean(s));
			return b;
		}
		if ("null".equals(s)) return f.createNullLiteral();
		if (s.startsWith("\"")) {
			if (!s.endsWith("\"") || s.length() < 2) throw new IllegalArgumentException("Unterminated string: " + s);
			StringLiteral lit = f.createStringLiteral();
			lit.setValue(s.substring(1, s.length() - 1));
			return lit;
		}
		if (Character.isDigit(s.charAt(0)) || (s.charAt(0) == '-' && s.length() > 1 && Character.isDigit(s.charAt(1)))) {
			Java.NumberLiteral n = f.createNumberLiteral();
			n.setToken(s);
			return n;
		}
		if (isIdentifierStart(s.charAt(0))) {
			// method call?
			int paren = s.indexOf('(');
			if (paren > 0 && s.endsWith(")")) {
				String targetPart = s.substring(0, paren).trim();
				String argsPart = s.substring(paren + 1, s.length() - 1).trim();
				Java.MethodCall call = f.createMethodCall();
				int dot = targetPart.lastIndexOf('.');
				if (dot >= 0) {
					String target = targetPart.substring(0, dot).trim();
					call.setTarget(parse(f, target));
					call.setMethodName(targetPart.substring(dot + 1).trim());
				} else {
					call.setMethodName(targetPart);
				}
				if (!argsPart.isEmpty()) {
					for (String arg : splitArgs(argsPart)) {
						call.getArguments().add(parse(f, arg));
					}
				}
				return call;
			}
			// identifier or qualified field access
			Java.NameExpression name = f.createNameExpression();
			name.setIdentifier(s);
			return name;
		}
		throw new IllegalArgumentException("Unsupported expression: " + src);
	}

	private static java.util.List<String> splitArgs(String args) {
		java.util.List<String> out = new java.util.ArrayList<>();
		int depth = 0;
		StringBuilder cur = new StringBuilder();
		for (char c : args.toCharArray()) {
			if (c == '(' || c == '[') depth++;
			else if (c == ')' || c == ']') depth--;
			if (c == ',' && depth == 0) {
				out.add(cur.toString().trim());
				cur.setLength(0);
			} else {
				cur.append(c);
			}
		}
		if (!cur.isEmpty()) out.add(cur.toString().trim());
		return out;
	}

	private static boolean isIdentifierStart(char c) {
		return Character.isJavaIdentifierStart(c);
	}
}
