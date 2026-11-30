package org.benchmarx.examples.uml2java.testsuite;

import Java.Annotation;
import Java.Block;
import Java.ClassDeclaration;
import Java.ClassOrInterfaceType;
import Java.CompilationUnit;
import Java.EnumConstantDeclaration;
import Java.EnumDeclaration;
import Java.FieldDeclaration;
import Java.InterfaceDeclaration;
import Java.MethodDeclaration;
import Java.NameExpression;
import Java.NullLiteral;
import Java.PrimitiveKind;
import Java.PrimitiveType;
import Java.ReturnStatement;
import Java.SingleVariableDeclaration;
import Java.StringLiteral;
import Java.Type;
import Java.TypeArgument;
import Java.VariableDeclarationFragment;
import Java.Visibility;
import Java.VoidType;

/**
 * Builder for hand-written expected Java models, following the canonical
 * property encoding: a private field plus accessor methods carrying the
 * property's visibility. One call per property produces the full member set
 * (field + getter + mutator(s)), so spec changes stay local to this class.
 */
public class JavaExpectation {

	private final CompilationUnit unit;
	private final java.util.List<ClassDeclaration> classes = new java.util.ArrayList<>();

	public JavaExpectation() {
		unit = Java.JavaFactory.eINSTANCE.createCompilationUnit();
	}

	public JavaExpectation pkg(String name) {
		Java.PackageDeclaration pd = Java.JavaFactory.eINSTANCE.createPackageDeclaration();
		pd.setName(name);
		unit.setPackageDecl(pd);
		return this;
	}

	public ClassDeclaration klass(String name) {
		for (org.eclipse.emf.ecore.EObject t : unit.getTypeDeclarations()) {
			if (t instanceof ClassDeclaration c && name.equals(c.getName())) {
				return c;
			}
		}
		ClassDeclaration c = Java.JavaFactory.eINSTANCE.createClassDeclaration();
		c.setName(name);
		c.setVisibility(Visibility.PUBLIC);
		unit.getTypeDeclarations().add(c);
		classes.add(c);
		return c;
	}

	public InterfaceDeclaration iface(String name) {
		InterfaceDeclaration i = Java.JavaFactory.eINSTANCE.createInterfaceDeclaration();
		i.setName(name);
		i.setVisibility(Visibility.PUBLIC);
		unit.getTypeDeclarations().add(i);
		return i;
	}

	public EnumDeclaration enumeration(String name, String... literals) {
		EnumDeclaration e = Java.JavaFactory.eINSTANCE.createEnumDeclaration();
		e.setName(name);
		e.setVisibility(Visibility.PUBLIC);
		for (String lit : literals) {
			EnumConstantDeclaration cd = Java.JavaFactory.eINSTANCE.createEnumConstantDeclaration();
			cd.setName(lit);
			e.getConstants().add(cd);
		}
		unit.getTypeDeclarations().add(e);
		return e;
	}

	// ------------------------------------------------------------------
	// property encodings
	// ------------------------------------------------------------------

	/** Writable single-valued property: private field + getter + setter. */
	public JavaExpectation property(ClassDeclaration c, String name, String typeName) {
		return property(c, name, typeName, Visibility.PUBLIC, false, false, null, 1, 1);
	}

	/** Writable single-valued property with explicit visibility. */
	public JavaExpectation property(ClassDeclaration c, String name, String typeName, Visibility vis) {
		return property(c, name, typeName, vis, false, false, null, 1, 1);
	}

	/** Writable nullable property [0..1]: private @Nullable field + getter + setter. */
	public JavaExpectation propertyNullable(ClassDeclaration c, String name, String typeName) {
		return property(c, name, typeName, Visibility.PUBLIC, false, false, null, 0, 1);
	}

	/** Writable multi-valued property: private List field + getter + add + remove. */
	public JavaExpectation propertyMulti(ClassDeclaration c, String name, String elementTypeName) {
		return property(c, name, elementTypeName, Visibility.PUBLIC, false, false, null, 0, -1);
	}

	/** Read-only property: private final field + getter, no mutator. */
	public JavaExpectation propertyReadonly(ClassDeclaration c, String name, String typeName) {
		return property(c, name, typeName, Visibility.PUBLIC, true, false, null, 1, 1);
	}

	/** Static writable property: private static field + static getter + static setter. */
	public JavaExpectation propertyStatic(ClassDeclaration c, String name, String typeName) {
		return property(c, name, typeName, Visibility.PUBLIC, false, true, null, 1, 1);
	}

	/** Property with a default value (string literal initializer). */
	public JavaExpectation propertyDefault(ClassDeclaration c, String name, String typeName, String defaultValue) {
		return property(c, name, typeName, Visibility.PUBLIC, false, false, defaultValue, 1, 1);
	}

	/** Property with explicit bounds (lower/upper; -1 = unlimited). */
	public JavaExpectation propertyBounded(ClassDeclaration c, String name, String typeName, int lower, int upper) {
		return property(c, name, typeName, Visibility.PUBLIC, false, false, null, lower, upper);
	}

	/** Derived property: getter only, no field, body returns null. */
	public JavaExpectation propertyDerived(ClassDeclaration c, String name, String typeName) {
		MethodDeclaration getter = getterFor(c, name, refType(typeName), Visibility.PUBLIC, false);
		Block b = Java.JavaFactory.eINSTANCE.createBlock();
		ReturnStatement r = Java.JavaFactory.eINSTANCE.createReturnStatement();
		NullLiteral nl = Java.JavaFactory.eINSTANCE.createNullLiteral();
		r.setExpression(nl);
		b.getStatements().add(r);
		getter.setBody(b);
		c.getBodyDeclarations().add(getter);
		return this;
	}

	/** Full parameterisation of the property encoding. */
	public JavaExpectation property(ClassDeclaration c, String name, String typeName, Visibility vis,
			boolean readonly, boolean isStatic, String defaultValue, int lower, int upper) {
		boolean multi = upper > 1 || upper == -1;
		boolean nullable = !multi && lower == 0;

		FieldDeclaration field = Java.JavaFactory.eINSTANCE.createFieldDeclaration();
		field.setVisibility(Visibility.PRIVATE);
		field.setIsStatic(isStatic);
		field.setIsFinal(readonly);
		field.setType(multi ? listType(elementType(typeName)) : typeOf(typeName));
		if (nullable) {
			field.getAnnotations().add(marker("Nullable"));
		}
		if (multi && lower != 0) {
			field.getAnnotations().add(valueAnnotation("Min", lower));
		}
		if (multi && upper != -1) {
			field.getAnnotations().add(valueAnnotation("Max", upper));
		}
		VariableDeclarationFragment frag = Java.JavaFactory.eINSTANCE.createVariableDeclarationFragment();
		frag.setName(name);
		if (defaultValue != null) {
			StringLiteral lit = Java.JavaFactory.eINSTANCE.createStringLiteral();
			lit.setValue(defaultValue);
			frag.setInitializer(lit);
		}
		field.getFragments().add(frag);
		c.getBodyDeclarations().add(field);

		// getter
		MethodDeclaration getter = getterFor(c, name,
				multi ? listType(typeOf(typeName)) : typeOf(typeName), vis, isStatic);
		c.getBodyDeclarations().add(getter);

		if (readonly) {
			return this;
		}
		if (multi) {
			c.getBodyDeclarations().add(mutator(c, "add" + cap(name), vis, isStatic, singular(name), typeName));
			c.getBodyDeclarations().add(mutator(c, "remove" + cap(name), vis, isStatic, singular(name), typeName));
		} else {
			c.getBodyDeclarations().add(mutator(c, "set" + cap(name), vis, isStatic, name, typeName));
		}
		return this;
	}

	// ------------------------------------------------------------------
	// low-level builders
	// ------------------------------------------------------------------

	private MethodDeclaration getterFor(ClassDeclaration c, String name, Type returnType, Visibility vis, boolean isStatic) {
		MethodDeclaration getter = Java.JavaFactory.eINSTANCE.createMethodDeclaration();
		getter.setName("get" + cap(name));
		getter.setVisibility(vis);
		getter.setIsStatic(isStatic);
		getter.setReturnType(returnType);
		Block gb = Java.JavaFactory.eINSTANCE.createBlock();
		ReturnStatement gr = Java.JavaFactory.eINSTANCE.createReturnStatement();
		NameExpression gn = Java.JavaFactory.eINSTANCE.createNameExpression();
		gn.setIdentifier(name);
		gr.setExpression(gn);
		gb.getStatements().add(gr);
		getter.setBody(gb);
		return getter;
	}

	private MethodDeclaration mutator(ClassDeclaration c, String methodName, Visibility vis, boolean isStatic,
			String paramName, String paramTypeName) {
		MethodDeclaration m = Java.JavaFactory.eINSTANCE.createMethodDeclaration();
		m.setName(methodName);
		m.setVisibility(vis);
		m.setIsStatic(isStatic);
		VoidType voidT = Java.JavaFactory.eINSTANCE.createVoidType();
		m.setReturnType(voidT);
		SingleVariableDeclaration p = Java.JavaFactory.eINSTANCE.createSingleVariableDeclaration();
		p.setName(paramName);
		p.setType(typeOf(paramTypeName));
		m.getParameters().add(p);
		m.setBody(Java.JavaFactory.eINSTANCE.createBlock());
		return m;
	}

	private String singularOf(String typeName) {
		return typeName;
	}

	private FieldDeclaration bareField(String name, String typeName, boolean isStatic, boolean isFinal) {
		FieldDeclaration f = Java.JavaFactory.eINSTANCE.createFieldDeclaration();
		f.setVisibility(Visibility.PRIVATE);
		f.setIsStatic(isStatic);
		f.setIsFinal(isFinal);
		f.setType(typeOf(typeName));
		VariableDeclarationFragment frag = Java.JavaFactory.eINSTANCE.createVariableDeclarationFragment();
		frag.setName(name);
		f.getFragments().add(frag);
		return f;
	}

	private Type typeOf(String typeName) {
		switch (typeName) {
			case "int": return primitive(PrimitiveKind.INT);
			case "boolean": return primitive(PrimitiveKind.BOOLEAN);
			case "double": return primitive(PrimitiveKind.DOUBLE);
			default: return refType(typeName);
		}
	}

	private Type elementType(String typeName) {
		// for List fields the element type is the declared name itself
		return typeOf(typeName);
	}

	private PrimitiveType primitive(PrimitiveKind kind) {
		PrimitiveType pt = Java.JavaFactory.eINSTANCE.createPrimitiveType();
		pt.setKind(kind);
		return pt;
	}

	private ClassOrInterfaceType refType(String name) {
		ClassOrInterfaceType t = Java.JavaFactory.eINSTANCE.createClassOrInterfaceType();
		t.setName(name);
		return t;
	}

	private ClassOrInterfaceType listType(Type element) {
		ClassOrInterfaceType list = Java.JavaFactory.eINSTANCE.createClassOrInterfaceType();
		list.setName("List");
		TypeArgument arg = Java.JavaFactory.eINSTANCE.createTypeArgument();
		arg.setWildcard(Java.WildcardKind.NONE);
		arg.setBound(element);
		list.getTypeArguments().add(arg);
		return list;
	}

	private Annotation marker(String name) {
		Annotation a = Java.JavaFactory.eINSTANCE.createAnnotation();
		a.setType(refType(name));
		return a;
	}

	private Annotation valueAnnotation(String name, int value) {
		Annotation a = Java.JavaFactory.eINSTANCE.createAnnotation();
		a.setType(refType(name));
		Java.AnnotationValuePair vp = Java.JavaFactory.eINSTANCE.createAnnotationValuePair();
		vp.setName("value");
		Java.NumberLiteral lit = Java.JavaFactory.eINSTANCE.createNumberLiteral();
		lit.setToken(String.valueOf(value));
		vp.setValue(lit);
		a.getValues().add(vp);
		return a;
	}

	private String cap(String s) {
		return Character.toUpperCase(s.charAt(0)) + s.substring(1);
	}

	private String singular(String name) {
		if (name.endsWith("ies")) return name.substring(0, name.length() - 3) + "y";
		if (name.endsWith("ses")) return name.substring(0, name.length() - 2);
		if (name.endsWith("s") && !name.endsWith("ss")) return name.substring(0, name.length() - 1);
		return name;
	}

	// ------------------------------------------------------------------
	// assertion
	// ------------------------------------------------------------------

	public CompilationUnit build() {
		return unit;
	}

	public void assertMatches(CompilationUnit actual) {
		new org.benchmarx.java.core.JavaComparator().accept(unit, actual);
	}
}
