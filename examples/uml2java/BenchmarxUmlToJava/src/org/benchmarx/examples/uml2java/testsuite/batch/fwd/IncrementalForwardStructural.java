package org.benchmarx.examples.uml2java.testsuite.batch.fwd;

import java.util.Collection;

import org.benchmarx.BXTool;
import org.benchmarx.examples.uml2java.testsuite.Decisions;
import org.benchmarx.examples.uml2java.testsuite.UmlToJavaTestCase;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import Uml.Model;
import Java.CompilationUnit;
import Java.Visibility;

/**
 * Incremental forward tests for inheritance, enumerations, interfaces and
 * operations — the structural features previously only covered in batch.
 * Expected Java models are hand-written.
 */
@ExtendWith(org.benchmarx.examples.uml2java.testsuite.BXToolParameterResolver.class)
public class IncrementalForwardStructural extends UmlToJavaTestCase {

	public IncrementalForwardStructural() {
	}

	public static Collection<BXTool<Model, CompilationUnit, Decisions>> tools() {
		return UmlToJavaTestCase.tools();
	}

	private java.util.function.Supplier<Uml.PrimitiveType> STRING(
			org.benchmarx.examples.uml2java.testsuite.UmlHelper h) {
		return () -> h.getBuilder().primitiveType("String");
	}

	/**
	 * <b>Test</b> for adding a generalization incrementally. <br/>
	 * <b>Expect</b>: the subclass gains {@code extends}. <br/>
	 * <b>Features</b>: fwd, incr, add, inheritance
	 */
	@ParameterizedTest @MethodSource("tools")
	public void testAddGeneralization(BXTool<Model, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.getBuilder()
			.package_("model")
				.klass("Animal").attribute("name", STRING(h)).endClass()
				.klass("Dog").endClass()
			.done()));
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.addGeneralization("Dog", "Animal")));
		assertJava(java -> {
			Java.ClassDeclaration animal = klass(java, "Animal");
			nameProperty(animal);
			Java.ClassDeclaration dog = klass(java, "Dog");
			dog.setSuperclass(refType("Animal"));
		});
	}

	/**
	 * <b>Test</b> for adding an interface realization incrementally. <br/>
	 * <b>Expect</b>: the class gains {@code implements} (encoded via permits). <br/>
	 * <b>Features</b>: fwd, incr, add, interface realization
	 */
	@ParameterizedTest @MethodSource("tools")
	public void testAddInterfaceRealization(BXTool<Model, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.getBuilder()
			.package_("model")
				.interface_("Pet").endInterface()
				.klass("Cat").endClass()
			.done()));
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.addInterfaceRealization("Cat", "Pet")));
		assertJava(java -> {
			Java.InterfaceDeclaration pet = interfaceDecl(java, "Pet");
			Java.ClassDeclaration cat = klass(java, "Cat");
			cat.getPermits().add(refType("Pet"));
		});
	}

	/**
	 * <b>Test</b> for adding an enumeration literal incrementally. <br/>
	 * <b>Expect</b>: the enum gains the constant. <br/>
	 * <b>Features</b>: fwd, incr, add, enumeration
	 */
	@ParameterizedTest @MethodSource("tools")
	public void testAddEnumLiteral(BXTool<Model, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.getBuilder()
			.package_("model")
				.enumeration("Color", "RED")
			.done()));
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.addEnumLiteral("Color", "GREEN")));
		assertJava(java -> {
			Java.EnumDeclaration color = enumDecl(java, "Color");
			color.getConstants().add(constant("RED"));
			color.getConstants().add(constant("GREEN"));
		});
	}

	/**
	 * <b>Test</b> for deleting an enumeration literal incrementally. <br/>
	 * <b>Expect</b>: the constant disappears. <br/>
	 * <b>Features</b>: fwd, incr, del, enumeration
	 */
	@ParameterizedTest @MethodSource("tools")
	public void testDeleteEnumLiteral(BXTool<Model, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.getBuilder()
			.package_("model")
				.enumeration("Color", "RED", "GREEN")
			.done()));
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.deleteEnumLiteral("Color", "RED")));
		assertJava(java -> {
			Java.EnumDeclaration color = enumDecl(java, "Color");
			color.getConstants().add(constant("GREEN"));
		});
	}

	/**
	 * <b>Test</b> for deleting an operation incrementally. <br/>
	 * <b>Expect</b>: the method disappears. <br/>
	 * <b>Features</b>: fwd, incr, del, operation
	 */
	@ParameterizedTest @MethodSource("tools")
	public void testDeleteOperation(BXTool<Model, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.getBuilder()
			.package_("model")
				.klass("Person")
					.attribute("name", STRING(h))
					.operation("getName").returnType(STRING(h))
					.operation("describe").returnType(STRING(h))
				.endClass()
			.done()));
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.deleteOperation("Person", "getName")));
		assertJava(java -> {
			Java.ClassDeclaration person = klass(java, "Person");
			nameProperty(person);
			person.getBodyDeclarations().add(method("describe", "String"));
		});
	}

	/**
	 * <b>Test</b> for renaming an operation incrementally. <br/>
	 * <b>Expect</b>: the method is renamed. <br/>
	 * <b>Features</b>: fwd, incr, rename, operation
	 */
	@ParameterizedTest @MethodSource("tools")
	public void testRenameOperation(BXTool<Model, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.getBuilder()
			.package_("model")
				.klass("Person")
					.attribute("name", STRING(h))
					.operation("getName").returnType(STRING(h))
				.endClass()
			.done()));
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.renameOperation("Person", "getName", "fetchName")));
		assertJava(java -> {
			Java.ClassDeclaration person = klass(java, "Person");
			nameProperty(person);
			person.getBodyDeclarations().add(method("fetchName", "String"));
		});
	}

	/**
	 * <b>Test</b> for adding an operation with a parameter incrementally. <br/>
	 * <b>Expect</b>: the method gains the parameter. <br/>
	 * <b>Features</b>: fwd, incr, add, operation+parameter
	 */
	@ParameterizedTest @MethodSource("tools")
	public void testAddOperationWithParameter(BXTool<Model, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.getBuilder()
			.package_("model")
				.klass("Person").attribute("name", STRING(h)).endClass()
			.done()));
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.addOperationWithParam(
				"Person", "greet", "greeting", STRING(h), STRING(h))));
		assertJava(java -> {
			Java.ClassDeclaration person = klass(java, "Person");
			nameProperty(person);
			Java.MethodDeclaration greet = method("greet", "String");
			Java.SingleVariableDeclaration p = param("greeting", "String");
			greet.getParameters().add(p);
			greet.setBody(Java.JavaFactory.eINSTANCE.createBlock());
			person.getBodyDeclarations().add(greet);
		});
	}

	/**
	 * <b>Test</b> for deleting a derived property incrementally. <br/>
	 * <b>Expect</b>: the getter disappears. <br/>
	 * <b>Features</b>: fwd, incr, del, derived property
	 */
	@ParameterizedTest @MethodSource("tools")
	public void testDeleteDerivedProperty(BXTool<Model, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.getBuilder()
			.package_("model")
				.klass("Person")
					.attribute("name", STRING(h))
					.attribute("fullName", STRING(h)).derived()
				.endClass()
			.done()));
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.deleteMember("Person", "fullName")));
		assertJava(java -> {
			Java.ClassDeclaration person = klass(java, "Person");
			nameProperty(person);
		});
	}

	/**
	 * <b>Test</b> for deleting a standalone interface incrementally. <br/>
	 * <b>Expect</b>: the interface declaration disappears. <br/>
	 * <b>Features</b>: fwd, incr, del, interface
	 */
	@ParameterizedTest @MethodSource("tools")
	public void testDeleteInterface(BXTool<Model, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.getBuilder()
			.package_("model")
				.interface_("Pet").endInterface()
				.klass("Person").attribute("name", STRING(h)).endClass()
			.done()));
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.deleteInterface("Pet")));
		assertJava(java -> {
			Java.ClassDeclaration person = klass(java, "Person");
			nameProperty(person);
		});
	}

	/**
	 * <b>Test</b> for deleting a standalone enumeration incrementally. <br/>
	 * <b>Expect</b>: the enum declaration disappears. <br/>
	 * <b>Features</b>: fwd, incr, del, enumeration
	 */
	@ParameterizedTest @MethodSource("tools")
	public void testDeleteEnumeration(BXTool<Model, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.getBuilder()
			.package_("model")
				.enumeration("Color", "RED")
				.klass("Person").attribute("name", STRING(h)).endClass()
			.done()));
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.deleteEnumeration("Color")));
		assertJava(java -> {
			Java.ClassDeclaration person = klass(java, "Person");
			nameProperty(person);
		});
	}

	// ------------------------------------------------------------------
	// expected-model helpers
	// ------------------------------------------------------------------

	private void assertJava(java.util.function.Consumer<CompilationUnit> content) {
		Java.JavaFactory jf = Java.JavaFactory.eINSTANCE;
		CompilationUnit expected = jf.createCompilationUnit();
		Java.PackageDeclaration pd = jf.createPackageDeclaration();
		pd.setName("model");
		expected.setPackageDecl(pd);
		content.accept(expected);
		new org.benchmarx.java.core.JavaComparator().accept(expected, tool.getTargetModel());
	}

	private Java.ClassDeclaration klass(CompilationUnit unit, String name) {
		Java.JavaFactory jf = Java.JavaFactory.eINSTANCE;
		Java.ClassDeclaration c = jf.createClassDeclaration();
		c.setName(name);
		c.setVisibility(Visibility.PUBLIC);
		unit.getTypeDeclarations().add(c);
		return c;
	}

	private Java.InterfaceDeclaration interfaceDecl(CompilationUnit unit, String name) {
		Java.JavaFactory jf = Java.JavaFactory.eINSTANCE;
		Java.InterfaceDeclaration i = jf.createInterfaceDeclaration();
		i.setName(name);
		i.setVisibility(Visibility.PUBLIC);
		unit.getTypeDeclarations().add(i);
		return i;
	}

	private Java.EnumDeclaration enumDecl(CompilationUnit unit, String name) {
		Java.JavaFactory jf = Java.JavaFactory.eINSTANCE;
		Java.EnumDeclaration e = jf.createEnumDeclaration();
		e.setName(name);
		e.setVisibility(Visibility.PUBLIC);
		unit.getTypeDeclarations().add(e);
		return e;
	}

	private Java.EnumConstantDeclaration constant(String name) {
		Java.JavaFactory jf = Java.JavaFactory.eINSTANCE;
		Java.EnumConstantDeclaration c = jf.createEnumConstantDeclaration();
		c.setName(name);
		return c;
	}

	/** Emits the canonical encoding of the 'name : String' property. */
	private void nameProperty(Java.ClassDeclaration c) {
		Java.JavaFactory jf = Java.JavaFactory.eINSTANCE;
		Java.FieldDeclaration f = jf.createFieldDeclaration();
		f.setVisibility(Visibility.PRIVATE);
		Java.ClassOrInterfaceType t = jf.createClassOrInterfaceType();
		t.setName("String");
		f.setType(t);
		Java.VariableDeclarationFragment frag = jf.createVariableDeclarationFragment();
		frag.setName("name");
		f.getFragments().add(frag);
		c.getBodyDeclarations().add(f);
		Java.MethodDeclaration getter = jf.createMethodDeclaration();
		getter.setName("getName");
		getter.setVisibility(Visibility.PUBLIC);
		Java.ClassOrInterfaceType rt = jf.createClassOrInterfaceType();
		rt.setName("String");
		getter.setReturnType(rt);
		Java.Block gb = jf.createBlock();
		Java.ReturnStatement gr = jf.createReturnStatement();
		Java.NameExpression gn = jf.createNameExpression();
		gn.setIdentifier("name");
		gr.setExpression(gn);
		gb.getStatements().add(gr);
		getter.setBody(gb);
		c.getBodyDeclarations().add(getter);
		Java.MethodDeclaration setter = jf.createMethodDeclaration();
		setter.setName("setName");
		setter.setVisibility(Visibility.PUBLIC);
		setter.setReturnType(jf.createVoidType());
		Java.SingleVariableDeclaration sp = jf.createSingleVariableDeclaration();
		sp.setName("name");
		Java.ClassOrInterfaceType spt = jf.createClassOrInterfaceType();
		spt.setName("String");
		sp.setType(spt);
		setter.getParameters().add(sp);
		setter.setBody(jf.createBlock());
		c.getBodyDeclarations().add(setter);
	}

	private Java.MethodDeclaration method(String name, String returnTypeName) {
		Java.JavaFactory jf = Java.JavaFactory.eINSTANCE;
		Java.MethodDeclaration m = jf.createMethodDeclaration();
		m.setName(name);
		m.setVisibility(Visibility.PUBLIC);
		Java.ClassOrInterfaceType rt = jf.createClassOrInterfaceType();
		rt.setName(returnTypeName);
		m.setReturnType(rt);
		m.setBody(jf.createBlock());
		return m;
	}

	private Java.SingleVariableDeclaration param(String name, String typeName) {
		Java.JavaFactory jf = Java.JavaFactory.eINSTANCE;
		Java.SingleVariableDeclaration p = jf.createSingleVariableDeclaration();
		p.setName(name);
		Java.ClassOrInterfaceType t = jf.createClassOrInterfaceType();
		t.setName(typeName);
		p.setType(t);
		return p;
	}

	private Java.ClassOrInterfaceType refType(String name) {
		Java.JavaFactory jf = Java.JavaFactory.eINSTANCE;
		Java.ClassOrInterfaceType t = jf.createClassOrInterfaceType();
		t.setName(name);
		return t;
	}
}
