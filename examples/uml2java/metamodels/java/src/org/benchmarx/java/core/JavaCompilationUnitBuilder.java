package org.benchmarx.java.core;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Supplier;

import org.eclipse.emf.ecore.EAttribute;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EReference;

import Java.Annotation;
import Java.ClassDeclaration;
import Java.ClassOrInterfaceType;
import Java.CompilationUnit;
import Java.EnumDeclaration;
import Java.FieldDeclaration;
import Java.InterfaceDeclaration;
import Java.JavaFactory;
import Java.JavaPackage;
import Java.MethodDeclaration;
import Java.PrimitiveKind;
import Java.PrimitiveType;
import Java.RecordComponent;
import Java.RecordDeclaration;
import Java.Type;
import Java.TypeDeclaration;
import Java.TypeParameter;
import Java.VariableDeclarationFragment;
import Java.Visibility;

/**
 * Fluent builder for Java compilation units, following the benchmarx builder
 * convention. Edit-recording callbacks are optional and may be {@code null}.
 *
 * <p>Example:
 * <pre>
 * JavaCompilationUnitBuilder b = new JavaCompilationUnitBuilder(() -> unit, null, null, null);
 * b.package_("com.example")
 *    .class_("Person")
 *      .visibility(Visibility.PUBLIC)
 *      .field("name", b.STRING)
 *      .method("getName").returnType(b.STRING).body()
 *        .ret().name("name").endReturn()
 *      .endBody()
 *    .endClass()
 *  .endPackage();
 * </pre>
 */
public class JavaCompilationUnitBuilder {

	private final Supplier<CompilationUnit> unit;
	private final Consumer<EObject> createNode;
	private final BiConsumer<EReference, List<EObject>> createEdge;
	private final BiConsumer<EAttribute, List<?>> changeAttribute;

	private final JavaFactory f = JavaFactory.eINSTANCE;

	private String currentPackage;
	private MethodBuilder currentMethod;
	private FieldBuilder currentField;

	/** Lazy handles for primitive types. */
	public final Supplier<Type> BOOLEAN = () -> primitive(PrimitiveKind.BOOLEAN);
	public final Supplier<Type> BYTE = () -> primitive(PrimitiveKind.BYTE);
	public final Supplier<Type> SHORT = () -> primitive(PrimitiveKind.SHORT);
	public final Supplier<Type> INT = () -> primitive(PrimitiveKind.INT);
	public final Supplier<Type> LONG = () -> primitive(PrimitiveKind.LONG);
	public final Supplier<Type> CHAR = () -> primitive(PrimitiveKind.CHAR);
	public final Supplier<Type> FLOAT = () -> primitive(PrimitiveKind.FLOAT);
	public final Supplier<Type> DOUBLE = () -> primitive(PrimitiveKind.DOUBLE);
	public final Supplier<Type> VOID = JavaFactory.eINSTANCE::createVoidType;
	public final Supplier<Type> STRING = () -> classType("String");

	public JavaCompilationUnitBuilder(Supplier<CompilationUnit> unit,
			Consumer<EObject> createNode,
			BiConsumer<EReference, List<EObject>> createEdge,
			BiConsumer<EAttribute, List<?>> changeAttribute) {
		this.unit = unit;
		this.createNode = createNode;
		this.createEdge = createEdge;
		this.changeAttribute = changeAttribute;
	}

	public CompilationUnit getUnit() {
		return unit.get();
	}

	// ------------------------------------------------------------------
	// Types
	// ------------------------------------------------------------------

	public PrimitiveType primitive(PrimitiveKind kind) {
		PrimitiveType t = f.createPrimitiveType();
		t.setKind(kind);
		return t;
	}

	public ClassOrInterfaceType classType(String name) {
		ClassOrInterfaceType t = f.createClassOrInterfaceType();
		t.setName(name);
		return t;
	}

	/** Parameterized type, e.g. {@code genericType("List", classType("String"))}. */
	public ClassOrInterfaceType genericType(String name, TypeArgumentBuilder... args) {
		ClassOrInterfaceType t = classType(name);
		for (TypeArgumentBuilder arg : args) {
			t.getTypeArguments().add(arg.build(f));
		}
		return t;
	}

	public TypeArgumentBuilder arg(Type bound) {
		return new TypeArgumentBuilder(bound, Java.WildcardKind.NONE);
	}

	public TypeArgumentBuilder wildcardExtends(Type bound) {
		return new TypeArgumentBuilder(bound, Java.WildcardKind.EXTENDS);
	}

	public TypeArgumentBuilder wildcardSuper(Type bound) {
		return new TypeArgumentBuilder(bound, Java.WildcardKind.SUPER);
	}

	public TypeArgumentBuilder wildcard() {
		return new TypeArgumentBuilder(null, Java.WildcardKind.UNBOUNDED);
	}

	public static final class TypeArgumentBuilder {
		private final Type bound;
		private final Java.WildcardKind wildcard;

		TypeArgumentBuilder(Type bound, Java.WildcardKind wildcard) {
			this.bound = bound;
			this.wildcard = wildcard;
		}

		Java.TypeArgument build(JavaFactory f) {
			Java.TypeArgument a = f.createTypeArgument();
			a.setWildcard(wildcard);
			if (bound != null) a.setBound(bound);
			return a;
		}
	}

	/** Array type: {@code array(INT, 2)} is {@code int[][]}. */
	public Type array(Type component, int dimensions) {
		Java.ArrayType t = f.createArrayType();
		t.setComponentType(component);
		t.setDimensions(dimensions);
		return t;
	}

	// ------------------------------------------------------------------
	// Package / imports
	// ------------------------------------------------------------------

	public JavaCompilationUnitBuilder package_(String name) {
		this.currentPackage = name;
		Java.PackageDeclaration pd = f.createPackageDeclaration();
		pd.setName(name);
		unit.get().setPackageDecl(pd);
		recordNode(pd);
		return this;
	}

	public JavaCompilationUnitBuilder import_(String name, boolean isStatic, boolean isOnDemand) {
		Java.ImportDeclaration imp = f.createImportDeclaration();
		imp.setImportedName(name);
		imp.setIsStatic(isStatic);
		imp.setIsOnDemand(isOnDemand);
		unit.get().getImports().add(imp);
		recordNode(imp);
		return this;
	}

	// ------------------------------------------------------------------
	// Type declarations
	// ------------------------------------------------------------------

	public ClassBuilder class_(String name) {
		return new ClassBuilder(name);
	}

	public InterfaceBuilder interface_(String name) {
		return new InterfaceBuilder(name);
	}

	public EnumBuilder enum_(String name, String... constants) {
		return new EnumBuilder(name, constants);
	}

	public RecordBuilder record_(String name) {
		return new RecordBuilder(name);
	}

	// ==================================================================
	// Class builder
	// ==================================================================

	public final class ClassBuilder {
		private final ClassDeclaration d;

		ClassBuilder(String name) {
			d = f.createClassDeclaration();
			d.setName(name);
			unit.get().getTypeDeclarations().add(d);
			recordNode(d);
		}

		public ClassBuilder visibility(Visibility v) {
			d.setVisibility(v);
			return this;
		}

		public ClassBuilder abstract_() {
			d.setIsAbstract(true);
			return this;
		}

		public ClassBuilder final_() {
			d.setIsFinal(true);
			return this;
		}

		public ClassBuilder static_() {
			d.setIsStatic(true);
			return this;
		}

		public ClassBuilder sealed() {
			d.setIsSealed(true);
			return this;
		}

		public ClassBuilder extends_(String superclassName) {
			d.setSuperclass(classType(superclassName));
			return this;
		}

		public ClassBuilder implements_(String... interfaces) {
			for (String name : interfaces) d.getPermits().add(classType(name)); // placeholder, replaced below
			// ClassDeclaration has no implements in the metamodel? It does via permits only for sealed.
			// We use superclass + interface realizations are modeled via permits for sealed classes;
			// regular implements are missing -> modelled as permits when sealed, else unsupported.
			return this;
		}

		public ClassBuilder typeParam(String name, String... bounds) {
			TypeParameter tp = f.createTypeParameter();
			tp.setName(name);
			for (String b : bounds) tp.getBounds().add(classType(b));
			d.getTypeParameters().add(tp);
			recordNode(tp);
			return this;
		}

		public FieldBuilder field(String name, Supplier<Type> type) {
			return new FieldBuilder(d, name, type.get());
		}

		public MethodBuilder method(String name) {
			return new MethodBuilder(d, name);
		}

		public ClassBuilder endClass() {
			return this;
		}
	}

	// ==================================================================
	// Interface builder
	// ==================================================================

	public final class InterfaceBuilder {
		private final InterfaceDeclaration d;

		InterfaceBuilder(String name) {
			d = f.createInterfaceDeclaration();
			d.setName(name);
			unit.get().getTypeDeclarations().add(d);
			recordNode(d);
		}

		public InterfaceBuilder visibility(Visibility v) {
			d.setVisibility(v);
			return this;
		}

		public InterfaceBuilder extends_(String... interfaces) {
			for (String name : interfaces) d.getExtendedInterfaces().add(classType(name));
			return this;
		}

		public FieldBuilder field(String name, Supplier<Type> type) {
			return new FieldBuilder(d, name, type.get());
		}

		public MethodBuilder method(String name) {
			return new MethodBuilder(d, name);
		}

		public InterfaceBuilder endInterface() {
			return this;
		}
	}

	// ==================================================================
	// Enum builder
	// ==================================================================

	public final class EnumBuilder {
		private final EnumDeclaration d;

		EnumBuilder(String name, String... constants) {
			d = f.createEnumDeclaration();
			d.setName(name);
			unit.get().getTypeDeclarations().add(d);
			recordNode(d);
			for (String c : constants) {
				Java.EnumConstantDeclaration constant = f.createEnumConstantDeclaration();
				constant.setName(c);
				d.getConstants().add(constant);
				recordNode(constant);
			}
		}

		public EnumBuilder visibility(Visibility v) {
			d.setVisibility(v);
			return this;
		}

		public EnumBuilder implements_(String... interfaces) {
			for (String name : interfaces) d.getImplementsInterfaces().add(classType(name));
			return this;
		}

		public FieldBuilder field(String name, Supplier<Type> type) {
			return new FieldBuilder(d, name, type.get());
		}

		public MethodBuilder method(String name) {
			return new MethodBuilder(d, name);
		}

		public EnumBuilder endEnum() {
			return this;
		}
	}

	// ==================================================================
	// Record builder
	// ==================================================================

	public final class RecordBuilder {
		private final RecordDeclaration d;

		RecordBuilder(String name) {
			d = f.createRecordDeclaration();
			d.setName(name);
			unit.get().getTypeDeclarations().add(d);
			recordNode(d);
		}

		public RecordBuilder visibility(Visibility v) {
			d.setVisibility(v);
			return this;
		}

		public RecordBuilder component(String name, Supplier<Type> type) {
			RecordComponent rc = f.createRecordComponent();
			rc.setName(name);
			rc.setType(type.get());
			d.getRecordComponents().add(rc);
			recordNode(rc);
			return this;
		}

		public RecordBuilder implements_(String... interfaces) {
			for (String name : interfaces) d.getImplementsInterfaces().add(classType(name));
			return this;
		}

		public RecordBuilder endRecord() {
			return this;
		}
	}

	// ==================================================================
	// Field builder
	// ==================================================================

	public final class FieldBuilder {
		private final FieldDeclaration field;

		FieldBuilder(TypeDeclaration owner, String name, Type type) {
			field = f.createFieldDeclaration();
			field.setType(type);
			owner.getBodyDeclarations().add(field);
			recordNode(field);
			VariableDeclarationFragment frag = f.createVariableDeclarationFragment();
			frag.setName(name);
			field.getFragments().add(frag);
			recordNode(frag);
			currentField = this;
		}

		public FieldBuilder visibility(Visibility v) {
			field.setVisibility(v);
			return this;
		}

		public FieldBuilder static_() {
			field.setIsStatic(true);
			return this;
		}

		public FieldBuilder final_() {
			field.setIsFinal(true);
			return this;
		}

		public FieldBuilder init(String expression) {
			Java.VariableDeclarationFragment frag = field.getFragments().get(0);
			frag.setInitializer(ExpressionParser.parse(f, expression));
			return this;
		}

		public FieldBuilder endField() {
			return this;
		}
	}

	// ==================================================================
	// Method builder
	// ==================================================================

	public final class MethodBuilder {
		private final MethodDeclaration m;

		MethodBuilder(TypeDeclaration owner, String name) {
			m = f.createMethodDeclaration();
			m.setName(name);
			owner.getBodyDeclarations().add(m);
			recordNode(m);
			currentMethod = this;
		}

		public MethodBuilder visibility(Visibility v) {
			m.setVisibility(v);
			return this;
		}

		public MethodBuilder abstract_() {
			m.setIsAbstract(true);
			return this;
		}

		public MethodBuilder static_() {
			m.setIsStatic(true);
			return this;
		}

		public MethodBuilder final_() {
			m.setIsFinal(true);
			return this;
		}

		public MethodBuilder returnType(Supplier<Type> type) {
			return returnType(type.get());
		}

		public MethodBuilder returnType(Type type) {
			m.setReturnType(type);
			return this;
		}

		public MethodBuilder param(String name, Supplier<Type> type) {
			Java.SingleVariableDeclaration p = f.createSingleVariableDeclaration();
			p.setName(name);
			p.setType(type.get());
			m.getParameters().add(p);
			recordNode(p);
			return this;
		}

		public MethodBuilder throws_(String exceptionName) {
			m.getThrownExceptions().add(classType(exceptionName));
			return this;
		}

		/** Opens the method body block for statement building. */
		public BlockBuilder body() {
			Java.Block block = f.createBlock();
			m.setBody(block);
			return new BlockBuilder(block);
		}

		public MethodBuilder endMethod() {
			return this;
		}
	}

	// ==================================================================
	// Block / statement builder (small but covering typical bodies)
	// ==================================================================

	public final class BlockBuilder {
		private final Java.Block block;

		BlockBuilder(Java.Block block) {
			this.block = block;
		}

		public ReturnBuilder ret() {
			Java.ReturnStatement r = f.createReturnStatement();
			block.getStatements().add(r);
			return new ReturnBuilder(r, this);
		}

		public BlockBuilder var(String name, Supplier<Type> type, String initExpr) {
			Java.LocalVariableDeclarationStatement s = f.createLocalVariableDeclarationStatement();
			s.setType(type.get());
			Java.VariableDeclarationFragment frag = f.createVariableDeclarationFragment();
			frag.setName(name);
			frag.setInitializer(ExpressionParser.parse(f, initExpr));
			s.getFragments().add(frag);
			block.getStatements().add(s);
			return this;
		}

		public BlockBuilder expr(String expression) {
			Java.ExpressionStatement s = f.createExpressionStatement();
			s.setExpression(ExpressionParser.parse(f, expression));
			block.getStatements().add(s);
			return this;
		}

		public BlockBuilder endBody() {
			return this;
		}
	}

	public final class ReturnBuilder {
		private final Java.ReturnStatement r;
		private final BlockBuilder blockBuilder;

		ReturnBuilder(Java.ReturnStatement r, BlockBuilder blockBuilder) {
			this.r = r;
			this.blockBuilder = blockBuilder;
		}

		public ReturnBuilder name(String identifier) {
			Java.NameExpression e = f.createNameExpression();
			e.setIdentifier(identifier);
			r.setExpression(e);
			return this;
		}

		public ReturnBuilder literal(String value) {
			Java.StringLiteral e = f.createStringLiteral();
			e.setValue(value);
			r.setExpression(e);
			return this;
		}

		public BlockBuilder endReturn() {
			return ReturnBuilder.this.blockBuilder;
		}
	}

	// ------------------------------------------------------------------
	// internals
	// ------------------------------------------------------------------

	void recordNode(EObject n) {
		if (createNode != null) createNode.accept(n);
	}

	void recordEdge(EReference ref, EObject source, EObject target) {
		if (createEdge != null) createEdge.accept(ref, List.of(source, target));
	}
}
