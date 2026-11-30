package org.benchmarx.examples.state2impl.implementations.handwritten;

import Java.Assignment;
import Java.AssignmentOperator;
import Java.BinaryExpression;
import Java.BooleanLiteral;
import Java.Expression;
import Java.InfixOperator;
import Java.JavaFactory;
import Java.MethodCall;
import Java.NameExpression;
import Java.NullLiteral;
import Java.NumberLiteral;
import Java.PrefixOperator;
import Java.StringLiteral;
import Java.UnaryExpression;

/**
 * Parses the opaque guard/action expression strings of the statechart
 * metamodel into Java AST expressions, and renders Java AST expressions back
 * into the canonical string form. This is the "uninterpreted text" bridge:
 * the bx preserves the strings verbatim while synchronising the structure
 * around them.
 *
 * <p>Supported syntax (a small, deterministic subset):
 * <ul>
 *   <li>identifiers and qualified names: {@code x}, {@code this.count}</li>
 *   <li>literals: {@code true}, {@code false}, {@code null}, {@code 42}, {@code 3.14}, {@code "text"}</li>
 *   <li>method calls: {@code log(x)}, {@code System.out.println("...")}</li>
 *   <li>unary: {@code !e}, {@code -e}</li>
 *   <li>binary: {@code == != < > <= >= && || + - * / %}</li>
 *   <li>assignment (actions only): {@code state = X}, {@code count = count + 1}</li>
 *   <li>parentheses</li>
 * </ul>
 */
final class ExprParser {

	private final JavaFactory f;
	private final String src;

	private ExprParser(JavaFactory f, String src) {
		this.f = f;
		this.src = src;
	}

	static Expression parse(JavaFactory f, String src) {
		if (src == null) return null;
		String s = src.trim();
		if (s.isEmpty()) return null;
		Expression e = new ExprParser(f, s).parseExpression(0);
		return e;
	}

	// ------------------------------------------------------------------
	// tokenizer
	// ------------------------------------------------------------------

	private int pos;

	private String peekToken() {
		int save = pos;
		String t = nextToken();
		pos = save;
		return t;
	}

	private String nextToken() {
		while (pos < src.length() && Character.isWhitespace(src.charAt(pos))) pos++;
		if (pos >= src.length()) return "";
		char c = src.charAt(pos);
		if (Character.isJavaIdentifierStart(c)) {
			int start = pos;
			while (pos < src.length() && Character.isJavaIdentifierPart(src.charAt(pos))) pos++;
			return src.substring(start, pos);
		}
		if (Character.isDigit(c)) {
			int start = pos;
			while (pos < src.length() && (Character.isDigit(src.charAt(pos)) || src.charAt(pos) == '.')) pos++;
			return src.substring(start, pos);
		}
		if (c == '"') {
			int start = pos;
			pos++;
			while (pos < src.length() && src.charAt(pos) != '"') pos++;
			if (pos < src.length()) pos++;
			return src.substring(start, pos);
		}
		// two-char operators
		if (pos + 1 < src.length()) {
			String two = src.substring(pos, pos + 2);
			switch (two) {
				case "==", "!=", "<=", ">=", "&&", "||" -> { pos += 2; return two; }
			}
		}
		pos++;
		return String.valueOf(c);
	}

	// ------------------------------------------------------------------
	// recursive descent (precedence climbing)
	// ------------------------------------------------------------------

	private Expression parseExpression(int minPrec) {
		Expression left = parseUnary();
		while (true) {
			String t = peekToken();
			int prec = precedence(t);
			if (prec < 0 || prec < minPrec) break;
			nextToken();
			Expression right = parseExpression(prec + 1);
			if (t.equals("=")) {
				Assignment a = f.createAssignment();
				a.setLeftHandSide(left);
				a.setOperator(AssignmentOperator.ASSIGN);
				a.setRightHandSide(right);
				left = a;
			} else {
				BinaryExpression b = f.createBinaryExpression();
				b.setLeftOperand(left);
				b.setOperator(infix(t));
				b.setRightOperand(right);
				left = b;
			}
		}
		return left;
	}

	private static int precedence(String op) {
		return switch (op) {
			case "=" -> 1;
			case "||" -> 2;
			case "&&" -> 3;
			case "==", "!=" -> 4;
			case "<", ">", "<=", ">=" -> 5;
			case "+", "-" -> 6;
			case "*", "/", "%" -> 7;
			default -> -1;
		};
	}

	private InfixOperator infix(String op) {
		return switch (op) {
			case "||" -> InfixOperator.OR;
			case "&&" -> InfixOperator.AND;
			case "==" -> InfixOperator.EQUALS;
			case "!=" -> InfixOperator.NOT_EQUALS;
			case "<" -> InfixOperator.LESS;
			case ">" -> InfixOperator.GREATER;
			case "<=" -> InfixOperator.LESS_EQUALS;
			case ">=" -> InfixOperator.GREATER_EQUALS;
			case "+" -> InfixOperator.PLUS;
			case "-" -> InfixOperator.MINUS;
			case "*" -> InfixOperator.TIMES;
			case "/" -> InfixOperator.DIVIDE;
			case "%" -> InfixOperator.REMAINDER;
			default -> throw new IllegalArgumentException("Unsupported infix operator: " + op);
		};
	}

	private Expression parseUnary() {
		String t = peekToken();
		if (t.equals("!")) {
			nextToken();
			UnaryExpression u = f.createUnaryExpression();
			u.setOperator(PrefixOperator.NOT);
			u.setOperand(parseUnary());
			return u;
		}
		if (t.equals("-")) {
			nextToken();
			UnaryExpression u = f.createUnaryExpression();
			u.setOperator(PrefixOperator.MINUS);
			u.setOperand(parseUnary());
			return u;
		}
		if (t.equals("(")) {
			nextToken();
			Expression e = parseExpression(0);
			expect(")");
			return parsePostfix(e);
		}
		return parsePostfix(parsePrimary());
	}

	private Expression parsePrimary() {
		String t = nextToken();
		if (t.isEmpty()) throw new IllegalArgumentException("Unexpected end of expression: " + src);
		if (t.equals("true") || t.equals("false")) {
			BooleanLiteral b = f.createBooleanLiteral();
			b.setValue(Boolean.parseBoolean(t));
			return b;
		}
		if (t.equals("null")) return f.createNullLiteral();
		if (t.startsWith("\"")) {
			StringLiteral s = f.createStringLiteral();
			s.setValue(t.length() >= 2 ? t.substring(1, t.length() - 1) : "");
			return s;
		}
		if (Character.isDigit(t.charAt(0))) {
			NumberLiteral n = f.createNumberLiteral();
			n.setToken(t);
			return n;
		}
		if (Character.isJavaIdentifierStart(t.charAt(0))) {
			NameExpression n = f.createNameExpression();
			n.setIdentifier(t);
			return n;
		}
		throw new IllegalArgumentException("Unsupported token '" + t + "' in: " + src);
	}

	/** Handles {@code .name} and {@code (args)} suffixes after a primary. */
	private Expression parsePostfix(Expression base) {
		while (true) {
			String t = peekToken();
			if (t.equals("(")) {
				nextToken();
				MethodCall call = f.createMethodCall();
				if (base instanceof NameExpression n) {
					call.setMethodName(n.getIdentifier());
				} else {
					call.setTarget(base);
					call.setMethodName("apply");
				}
				if (!peekToken().equals(")")) {
					call.getArguments().add(parseExpression(0));
					while (peekToken().equals(",")) {
						nextToken();
						call.getArguments().add(parseExpression(0));
					}
				}
				expect(")");
				base = call;
			} else if (t.equals(".")) {
				nextToken();
				String name = nextToken();
				if (peekToken().equals("(")) {
					// method call on target
					nextToken();
					MethodCall call = f.createMethodCall();
					call.setTarget(base);
					call.setMethodName(name);
					if (!peekToken().equals(")")) {
						call.getArguments().add(parseExpression(0));
						while (peekToken().equals(",")) {
							nextToken();
							call.getArguments().add(parseExpression(0));
						}
					}
					expect(")");
					base = call;
				} else {
					Java.FieldAccess fa = f.createFieldAccess();
					fa.setTarget(base);
					fa.setFieldName(name);
					base = fa;
				}
			} else {
				return base;
			}
		}
	}

	private void expect(String token) {
		String t = nextToken();
		if (!t.equals(token)) throw new IllegalArgumentException("Expected '" + token + "' but got '" + t + "' in: " + src);
	}

	// ------------------------------------------------------------------
	// rendering (Java AST -> canonical string)
	// ------------------------------------------------------------------

	static String render(Expression e) {
		if (e == null) return "";
		if (e instanceof NameExpression n) return n.getIdentifier();
		if (e instanceof BooleanLiteral b) return String.valueOf(b.isValue());
		if (e instanceof NullLiteral) return "null";
		if (e instanceof StringLiteral s) return "\"" + s.getValue() + "\"";
		if (e instanceof NumberLiteral n) return n.getToken();
		if (e instanceof MethodCall mc) {
			StringBuilder sb = new StringBuilder();
			if (mc.getTarget() != null) sb.append(render(mc.getTarget())).append(".");
			sb.append(mc.getMethodName()).append("(");
			for (int i = 0; i < mc.getArguments().size(); i++) {
				if (i > 0) sb.append(", ");
				sb.append(render(mc.getArguments().get(i)));
			}
			sb.append(")");
			return sb.toString();
		}
		if (e instanceof Java.FieldAccess fa) {
			return (fa.getTarget() != null ? render(fa.getTarget()) + "." : "") + fa.getFieldName();
		}
		if (e instanceof UnaryExpression u) {
			return operator(u.getOperator()) + render(u.getOperand());
		}
		if (e instanceof BinaryExpression b) {
			return render(b.getLeftOperand()) + " " + symbol(b.getOperator()) + " " + render(b.getRightOperand());
		}
		if (e instanceof Assignment a) {
			return render(a.getLeftHandSide()) + " = " + render(a.getRightHandSide());
		}
		if (e instanceof Java.ParenthesizedExpression p) {
			return "(" + render(p.getExpression()) + ")";
		}
		throw new IllegalArgumentException("Cannot render expression: " + e.eClass().getName());
	}

	private static String operator(PrefixOperator op) {
		return switch (op) {
			case NOT -> "!";
			case MINUS -> "-";
			case PLUS -> "+";
			case COMPLEMENT -> "~";
			default -> throw new IllegalArgumentException("Unsupported prefix operator: " + op);
		};
	}

	private static String symbol(InfixOperator op) {
		return switch (op) {
			case OR -> "||"; case AND -> "&&";
			case EQUALS -> "=="; case NOT_EQUALS -> "!=";
			case LESS -> "<"; case GREATER -> ">"; case LESS_EQUALS -> "<="; case GREATER_EQUALS -> ">=";
			case PLUS -> "+"; case MINUS -> "-"; case TIMES -> "*"; case DIVIDE -> "/"; case REMAINDER -> "%";
			default -> throw new IllegalArgumentException("Unsupported infix operator: " + op);
		};
	}
}
