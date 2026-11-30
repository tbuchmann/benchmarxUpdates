package org.benchmarx.java.core;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

import Java.Annotation;
import Java.BodyDeclaration;
import Java.ClassDeclaration;
import Java.ClassOrInterfaceType;
import Java.CompilationUnit;
import Java.EnumConstantDeclaration;
import Java.EnumDeclaration;
import Java.FieldDeclaration;
import Java.InitializerBlock;
import Java.InterfaceDeclaration;
import Java.MethodDeclaration;
import Java.RecordComponent;
import Java.RecordDeclaration;
import Java.SingleVariableDeclaration;
import Java.Type;
import Java.TypeArgument;
import Java.TypeDeclaration;
import Java.TypeParameter;
import Java.VariableDeclarationFragment;
import Java.Visibility;
import Java.WildcardKind;

/**
 * Compares two {@link CompilationUnit}s by rendering them to a canonical
 * string (order-insensitive over declarations via {@link JavaNormaliser})
 * and asserting equality. Statement order inside blocks is preserved.
 */
public class JavaComparator implements BiConsumer<CompilationUnit, CompilationUnit> {

	private final JavaNormaliser normaliser = new JavaNormaliser();

	@Override
	public void accept(CompilationUnit expected, CompilationUnit actual) {
		String expectedStr = toString(expected);
		String actualStr = toString(actual);
		if (!expectedStr.startsWith("CompilationUnit")) {
			throw new IllegalStateException("Expected string to start with 'CompilationUnit' but was: " + expectedStr);
		}
		if (!expectedStr.equals(actualStr)) {
			throw new AssertionError("Expected:\n" + expectedStr + "\nbut was:\n" + actualStr);
		}
	}

	public String toString(CompilationUnit unit) {
		normaliser.normalize(unit);
		StringBuilder sb = new StringBuilder();
		sb.append("CompilationUnit {\n");
		if (unit.getPackageDecl() != null) {
			sb.append("    package ").append(unit.getPackageDecl().getName()).append(";\n");
		}
		for (Java.ImportDeclaration imp : unit.getImports()) {
			sb.append("    import ").append(imp.isIsStatic() ? "static " : "")
					.append(imp.getImportedName()).append(imp.isIsOnDemand() ? ".*" : "").append(";\n");
		}
		for (TypeDeclaration t : unit.getTypeDeclarations()) {
			appendType(sb, t, 1);
		}
		sb.append("}");
		return sb.toString();
	}

	private void appendType(StringBuilder sb, TypeDeclaration t, int indent) {
		ind(sb, indent);
		appendAnnotations(sb, t);
		sb.append(visibility(t.getVisibility()));
		if (t.isIsFinal()) sb.append("final ");
		if (t instanceof ClassDeclaration cd && cd.isIsAbstract()) sb.append("abstract ");
		if (t.isIsStatic()) sb.append("static ");
		appendTypeParams(sb, t);
		if (t instanceof ClassDeclaration c) {
			sb.append("class ").append(t.getName());
			if (c.getSuperclass() != null) sb.append(" extends ").append(typeRef(c.getSuperclass()));
			if (!c.getPermits().isEmpty()) {
				sb.append(" permits ").append(joined(c.getPermits()));
			}
			appendBody(sb, t, indent);
		} else if (t instanceof InterfaceDeclaration i) {
			sb.append(i.isIsAnnotation() ? "@interface " : "interface ").append(t.getName());
			if (!i.getExtendedInterfaces().isEmpty()) {
				sb.append(" extends ").append(joined(i.getExtendedInterfaces()));
			}
			appendBody(sb, t, indent);
		} else if (t instanceof EnumDeclaration e) {
			sb.append("enum ").append(t.getName());
			if (!e.getImplementsInterfaces().isEmpty()) {
				sb.append(" implements ").append(joined(e.getImplementsInterfaces()));
			}
			sb.append(" {");
			List<String> constants = new ArrayList<>();
			for (EnumConstantDeclaration c : e.getConstants()) constants.add(c.getName());
			sb.append(" ").append(String.join(", ", constants));
			if (!t.getBodyDeclarations().isEmpty()) {
				sb.append(";\n");
				for (BodyDeclaration d : t.getBodyDeclarations()) appendMember(sb, d, indent + 1);
				ind(sb, indent);
			} else {
				sb.append(" ");
			}
			sb.append("}\n");
		} else if (t instanceof RecordDeclaration r) {
			sb.append("record ").append(t.getName()).append("(");
			List<String> comps = new ArrayList<>();
			for (RecordComponent rc : r.getRecordComponents()) {
				comps.add(typeRef(rc.getType()) + " " + rc.getName());
			}
			sb.append(String.join(", ", comps)).append(")");
			if (!r.getImplementsInterfaces().isEmpty()) {
				sb.append(" implements ").append(joined(r.getImplementsInterfaces()));
			}
			appendBody(sb, t, indent);
		} else {
			sb.append("type ").append(t.getName());
			appendBody(sb, t, indent);
		}
	}

	private void appendBody(StringBuilder sb, TypeDeclaration t, int indent) {
		sb.append(" {\n");
		for (BodyDeclaration d : t.getBodyDeclarations()) {
			appendMember(sb, d, indent + 1);
		}
		ind(sb, indent).append("}\n");
	}

	private void appendMember(StringBuilder sb, BodyDeclaration d, int indent) {
		ind(sb, indent);
		appendAnnotations(sb, d);
		if (d instanceof FieldDeclaration f) {
			sb.append(visibility(d.getVisibility()));
			if (f.isIsStatic()) sb.append("static ");
			if (f.isIsFinal()) sb.append("final ");
			sb.append(typeRef(f.getType())).append(" ");
			List<String> frags = new ArrayList<>();
			for (VariableDeclarationFragment v : f.getFragments()) {
				String s = v.getName();
				for (int i = 0; i < v.getExtraArrayDimensions(); i++) s += "[]";
				if (v.getInitializer() != null) s += " = " + expr(v.getInitializer());
				frags.add(s);
			}
			sb.append(String.join(", ", frags)).append(";\n");
		} else if (d instanceof MethodDeclaration m) {
			sb.append(visibility(m.getVisibility()));
			if (m.isIsAbstract()) sb.append("abstract ");
			if (m.isIsStatic()) sb.append("static ");
			if (m.isIsFinal()) sb.append("final ");
			if (m.isIsNative()) sb.append("native ");
			if (m.isIsSynchronized()) sb.append("synchronized ");
			if (m.isIsDefault()) sb.append("default ");
			appendTypeParams(sb, m);
			if (m.getReturnType() != null) sb.append(typeRef(m.getReturnType())).append(" ");
			sb.append(m.getName()).append("(");
			List<String> params = new ArrayList<>();
			for (SingleVariableDeclaration p : m.getParameters()) {
				String s = (p.isIsFinal() ? "final " : "") + typeRef(p.getType()) + " " + p.getName();
				if (p.isIsVarArgs()) s += "...";
				params.add(s);
			}
			sb.append(String.join(", ", params)).append(")");
			if (!m.getThrownExceptions().isEmpty()) {
				sb.append(" throws ").append(joined(m.getThrownExceptions()));
			}
			if (m.getBody() != null) {
				sb.append(" {");
				if (m.getBody().getStatements().isEmpty()) {
					sb.append(" }\n");
				} else {
					sb.append("\n");
					for (Java.Statement st : m.getBody().getStatements()) {
						appendStatement(sb, st, indent + 1);
					}
					ind(sb, indent).append("}\n");
				}
			} else {
				sb.append(";\n");
			}
		} else if (d instanceof InitializerBlock init) {
			sb.append(init.isIsStatic() ? "static " : "").append("/* initializer */ ");
			sb.append("{ ... }\n");
		}
	}

	private void appendStatement(StringBuilder sb, Java.Statement st, int indent) {
		ind(sb, indent);
		if (st instanceof Java.ReturnStatement r) {
			sb.append("return");
			if (r.getExpression() != null) sb.append(" ").append(expr(r.getExpression()));
			sb.append(";\n");
		} else if (st instanceof Java.ExpressionStatement e) {
			sb.append(expr(e.getExpression())).append(";\n");
		} else if (st instanceof Java.LocalVariableDeclarationStatement lv) {
			if (lv.isIsFinal()) sb.append("final ");
			sb.append(lv.getType() == null ? "var" : typeRef(lv.getType())).append(" ");
			List<String> frags = new ArrayList<>();
			for (VariableDeclarationFragment v : lv.getFragments()) {
				String s = v.getName();
				if (v.getInitializer() != null) s += " = " + expr(v.getInitializer());
				frags.add(s);
			}
			sb.append(String.join(", ", frags)).append(";\n");
		} else if (st instanceof Java.Block b) {
			sb.append("{\n");
			for (Java.Statement s : b.getStatements()) appendStatement(sb, s, indent + 1);
			ind(sb, indent).append("}\n");
		} else if (st instanceof Java.IfStatement i) {
			sb.append("if (").append(expr(i.getCondition())).append(") ");
			appendNestedStatement(sb, i.getThenStatement(), indent);
			if (i.getElseStatement() != null) {
				ind(sb, indent).append("else ");
				appendNestedStatement(sb, i.getElseStatement(), indent);
			}
		} else if (st instanceof Java.SwitchStatement sw) {
			sb.append("switch (").append(expr(sw.getSelector())).append(") {\n");
			for (Java.SwitchCase c : sw.getCases()) {
				ind(sb, indent + 1);
				if (c.isIsDefault() || c.getLabels().isEmpty()) {
					sb.append("default:");
				} else {
					List<String> labels = new ArrayList<>();
					for (Java.Expression l : c.getLabels()) labels.add(expr(l));
					sb.append("case ").append(String.join(", ", labels)).append(":");
				}
				if (c.isIsFallThrough()) sb.append(" /* fall-through */");
				sb.append("\n");
				for (Java.Statement s : c.getBody()) appendStatement(sb, s, indent + 2);
			}
			ind(sb, indent).append("}\n");
		} else if (st instanceof Java.BreakStatement) {
			sb.append("break;\n");
		} else if (st instanceof Java.EmptyStatement) {
			sb.append(";\n");
		} else {
			sb.append("/* unhandled statement: ").append(st.eClass().getName()).append(" */\n");
		}
	}

	private void appendNestedStatement(StringBuilder sb, Java.Statement st, int indent) {
		if (st instanceof Java.Block b) {
			sb.append("{\n");
			for (Java.Statement s : b.getStatements()) appendStatement(sb, s, indent + 1);
			ind(sb, indent).append("}\n");
		} else {
			sb.append("\n");
			appendStatement(sb, st, indent + 1);
		}
	}

	private String expr(Java.Expression e) {
		if (e instanceof Java.NameExpression n) return n.getIdentifier();
		if (e instanceof Java.StringLiteral s) return "\"" + s.getValue() + "\"";
		if (e instanceof Java.NumberLiteral num) return num.getToken();
		if (e instanceof Java.BooleanLiteral b) return String.valueOf(b.isValue());
		if (e instanceof Java.NullLiteral) return "null";
		if (e instanceof Java.MethodCall mc) {
			StringBuilder sb = new StringBuilder();
			if (mc.getTarget() != null) sb.append(expr(mc.getTarget())).append(".");
			sb.append(mc.getMethodName()).append("(");
			List<String> args = new ArrayList<>();
			for (Java.Expression a : mc.getArguments()) args.add(expr(a));
			sb.append(String.join(", ", args)).append(")");
			return sb.toString();
		}
		if (e instanceof Java.FieldAccess fa) {
			return (fa.getTarget() != null ? expr(fa.getTarget()) + "." : "") + fa.getFieldName();
		}
		if (e instanceof Java.Assignment a) {
			return expr(a.getLeftHandSide()) + " " + op(a.getOperator()) + " " + expr(a.getRightHandSide());
		}
		if (e instanceof Java.BinaryExpression b) {
			return expr(b.getLeftOperand()) + " " + infix(b.getOperator()) + " " + expr(b.getRightOperand());
		}
		return "/* unhandled expression: " + e.eClass().getName() + " */";
	}

	private String infix(Java.InfixOperator op) {
		return switch (op) {
			case OR -> "||"; case AND -> "&&"; case BIT_OR -> "|"; case BIT_XOR -> "^"; case BIT_AND -> "&";
			case EQUALS -> "=="; case NOT_EQUALS -> "!="; case LESS -> "<"; case GREATER -> ">";
			case LESS_EQUALS -> "<="; case GREATER_EQUALS -> ">="; case LEFT_SHIFT -> "<<";
			case RIGHT_SHIFT -> ">>"; case UNSIGNED_RIGHT_SHIFT -> ">>>";
			case PLUS -> "+"; case MINUS -> "-"; case TIMES -> "*"; case DIVIDE -> "/"; case REMAINDER -> "%";
		};
	}

	private String op(Java.AssignmentOperator op) {
		return switch (op) {
			case ASSIGN -> "="; case PLUS_ASSIGN -> "+="; case MINUS_ASSIGN -> "-="; case TIMES_ASSIGN -> "*=";
			case DIVIDE_ASSIGN -> "/="; case REMAINDER_ASSIGN -> "%="; case AND_ASSIGN -> "&=";
			case OR_ASSIGN -> "|="; case XOR_ASSIGN -> "^="; case LEFT_SHIFT_ASSIGN -> "<<=";
			case RIGHT_SHIFT_ASSIGN -> ">>="; case UNSIGNED_RIGHT_SHIFT_ASSIGN -> ">>>=";
		};
	}

	private void appendAnnotations(StringBuilder sb, Java.AnnotatedElement e) {
		for (Annotation a : e.getAnnotations()) {
			sb.append("@").append(typeRef(a.getType()));
			if (!a.getValues().isEmpty()) {
				List<String> vals = new ArrayList<>();
				for (Java.AnnotationValuePair vp : a.getValues()) {
					vals.add(vp.getName() == null ? expr(vp.getValue())
							: vp.getName() + " = " + expr(vp.getValue()));
				}
				sb.append("(").append(String.join(", ", vals)).append(")");
			}
			sb.append(" ");
		}
	}

	private void appendTypeParams(StringBuilder sb, Object owner) {
		if (owner instanceof TypeDeclaration t && !t.getTypeParameters().isEmpty()) {
			sb.append("<").append(typeParams(t.getTypeParameters())).append("> ");
		} else if (owner instanceof MethodDeclaration m && !m.getTypeParameters().isEmpty()) {
			sb.append("<").append(typeParams(m.getTypeParameters())).append("> ");
		}
	}

	private String typeParams(List<TypeParameter> params) {
		List<String> out = new ArrayList<>();
		for (TypeParameter tp : params) {
			String s = tp.getName();
			if (!tp.getBounds().isEmpty()) s += " extends " + joined(tp.getBounds());
			out.add(s);
		}
		return String.join(", ", out);
	}

	private String typeRef(Type t) {
		if (t instanceof Java.PrimitiveType p) return p.getKind().getLiteral();
		if (t instanceof Java.VoidType) return "void";
		if (t instanceof Java.VarType) return "var";
		if (t instanceof Java.TypeVariable tv) return tv.getName();
		if (t instanceof ClassOrInterfaceType c) {
			StringBuilder sb = new StringBuilder(c.getName());
			if (!c.getTypeArguments().isEmpty()) {
				List<String> args = new ArrayList<>();
				for (TypeArgument a : c.getTypeArguments()) {
					switch (a.getWildcard()) {
						case NONE -> args.add(a.getBound() == null ? "?" : typeRef(a.getBound()));
						case UNBOUNDED -> args.add("?");
						case EXTENDS -> args.add("? extends " + (a.getBound() == null ? "?" : typeRef(a.getBound())));
						case SUPER -> args.add("? super " + (a.getBound() == null ? "?" : typeRef(a.getBound())));
					}
				}
				sb.append("<").append(String.join(", ", args)).append(">");
			}
			return sb.toString();
		}
		if (t instanceof Java.ArrayType arr) {
			String s = typeRef(arr.getComponentType());
			for (int i = 0; i < arr.getDimensions(); i++) s += "[]";
			return s;
		}
		if (t instanceof Java.UnionType u) return String.join(" | ", u.getAlternatives().stream().map(this::typeRef).toList());
		return "?";
	}

	private String joined(List<ClassOrInterfaceType> types) {
		return String.join(", ", types.stream().map(this::typeRef).toList());
	}

	private String visibility(Visibility v) {
		return switch (v) {
			case PUBLIC -> "public ";
			case PRIVATE -> "private ";
			case PROTECTED -> "protected ";
			case PACKAGE -> "";
		};
	}

	private static StringBuilder ind(StringBuilder sb, int n) {
		sb.append("    ".repeat(Math.max(0, n)));
		return sb;
	}
}
