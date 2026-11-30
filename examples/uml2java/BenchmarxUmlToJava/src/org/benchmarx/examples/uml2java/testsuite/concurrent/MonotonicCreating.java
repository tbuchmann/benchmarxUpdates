package org.benchmarx.examples.uml2java.testsuite.concurrent;

import java.util.Collection;
import java.util.Map;

import static java.util.Map.entry;

import org.benchmarx.BXTool;
import org.benchmarx.examples.uml2java.testsuite.Decisions;
import org.benchmarx.examples.uml2java.testsuite.UmlExpectation;
import org.benchmarx.examples.uml2java.testsuite.UmlToJavaTestCase;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import Uml.Model;
import Uml.UmlFactory;
import Java.CompilationUnit;
import Java.JavaFactory;
import Java.Visibility;

/**
 * Monotonic concurrent edits: both sides create independently (no
 * overlapping elements). All edits are non-conflicting, so a single
 * consistent postcondition exists per test. Follows the
 * familiestopersons MonotonicCreating pattern.
 */
@ExtendWith(org.benchmarx.examples.uml2java.testsuite.BXToolParameterResolver.class)
public class MonotonicCreating extends UmlToJavaTestCase {

	public MonotonicCreating() {
	}

	public static Collection<BXTool<Model, CompilationUnit, Decisions>> tools() {
		return UmlToJavaTestCase.tools();
	}

	/**
	 * <b>Test</b> for concurrent creation of different classes on both sides
	 * (MC-Disjoint). <br/>
	 * <b>Expect</b>: both classes exist after synchronisation. <br/>
	 * <b>Features</b>: concurrent, add, monotonic
	 */
	@ParameterizedTest @MethodSource("tools")
	public void testConcurrentDisjointClassCreation(BXTool<Model, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		tool.noPrecondition();
		tool.performAndPropagateEdit(
				srcEdit(h -> h.getBuilder().package_("model").klass("Person")
					.attribute("name", () -> h.getBuilder().primitiveType("String")).endClass().done()),
				helperJava.edit(unit -> helperJava.addClassWithAttributes("Company")));
		// expect both classes on both sides
		UmlExpectation u = new UmlExpectation();
		Uml.Package pkg = u.pkg("model");
		Uml.Class umlPerson = u.klass(pkg, "Person");
		u.property(umlPerson, "name", "String", 1, 1, false);
		Uml.Class umlCompany = u.klass(pkg, "Company");
		u.property(umlCompany, "name", "String", 1, 1, false);
		u.property(umlCompany, "value", "Integer", 1, 1, false);
		new org.benchmarx.uml.core.UmlModelComparator().accept(u.build(), tool.getSourceModel());
		expectJava(java -> {
			Java.JavaFactory jf = Java.JavaFactory.eINSTANCE;
			Java.PackageDeclaration pd = jf.createPackageDeclaration();
			pd.setName("model");
			java.setPackageDecl(pd);
			Java.ClassDeclaration javaPerson = jf.createClassDeclaration();
			javaPerson.setName("Person");
			javaPerson.setVisibility(Visibility.PUBLIC);
			java.getTypeDeclarations().add(javaPerson);
			field(jf, javaPerson, "name", "String");
			Java.ClassDeclaration company = jf.createClassDeclaration();
			company.setName("Company");
			company.setVisibility(Visibility.PUBLIC);
			java.getTypeDeclarations().add(company);
			field(jf, company, "name", "String");
			Java.FieldDeclaration value = jf.createFieldDeclaration();
			value.setVisibility(Visibility.PRIVATE);
			Java.PrimitiveType pt = jf.createPrimitiveType();
			pt.setKind(Java.PrimitiveKind.INT);
			value.setType(pt);
			Java.VariableDeclarationFragment vf = jf.createVariableDeclarationFragment();
			vf.setName("value");
			value.getFragments().add(vf);
			company.getBodyDeclarations().add(value);
			Java.MethodDeclaration getValue = jf.createMethodDeclaration();
			getValue.setName("getValue");
			getValue.setVisibility(Visibility.PUBLIC);
			Java.PrimitiveType rt = jf.createPrimitiveType();
			rt.setKind(Java.PrimitiveKind.INT);
			getValue.setReturnType(rt);
			Java.Block gb = jf.createBlock();
			Java.ReturnStatement gr = jf.createReturnStatement();
			Java.NameExpression gn = jf.createNameExpression();
			gn.setIdentifier("value");
			gr.setExpression(gn);
			gb.getStatements().add(gr);
			getValue.setBody(gb);
			company.getBodyDeclarations().add(getValue);
			Java.MethodDeclaration setValue = jf.createMethodDeclaration();
			setValue.setName("setValue");
			setValue.setVisibility(Visibility.PUBLIC);
			setValue.setReturnType(jf.createVoidType());
			Java.SingleVariableDeclaration sp = jf.createSingleVariableDeclaration();
			sp.setName("value");
			Java.PrimitiveType spt = jf.createPrimitiveType();
			spt.setKind(Java.PrimitiveKind.INT);
			sp.setType(spt);
			setValue.getParameters().add(sp);
			setValue.setBody(jf.createBlock());
			company.getBodyDeclarations().add(setValue);
		});
	}

	/**
	 * <b>Test</b> for concurrent creation on one side while the other is idle
	 * (MC-FwdIdle): source creates two classes, target idle. <br/>
	 * <b>Expect</b>: both classes appear in the Java target. <br/>
	 * <b>Features</b>: concurrent, add, fwd-dominant
	 */
	@ParameterizedTest @MethodSource("tools")
	public void testConcurrentSourceCreateTargetIdle(BXTool<Model, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		tool.noPrecondition();
		tool.performAndPropagateEdit(
				srcEdit(h -> h.getBuilder().package_("model")
					.klass("Person").attribute("name", () -> h.getBuilder().primitiveType("String")).endClass()
					.klass("Company").attribute("name", () -> h.getBuilder().primitiveType("String")).endClass()
					.done()),
				helperJava.edit(u -> helperJava.idleDelta()));
		// expect both classes in Java
		Java.JavaFactory jf = Java.JavaFactory.eINSTANCE;
		CompilationUnit expected = jf.createCompilationUnit();
		Java.PackageDeclaration pd = jf.createPackageDeclaration();
		pd.setName("model");
		expected.setPackageDecl(pd);
		Java.ClassDeclaration person = jf.createClassDeclaration();
		person.setName("Person");
		person.setVisibility(Visibility.PUBLIC);
		expected.getTypeDeclarations().add(person);
		field(jf, person, "name", "String");
		Java.ClassDeclaration company = jf.createClassDeclaration();
		company.setName("Company");
		company.setVisibility(Visibility.PUBLIC);
		expected.getTypeDeclarations().add(company);
		field(jf, company, "name", "String");
		new org.benchmarx.java.core.JavaComparator().accept(expected, tool.getTargetModel());
	}

	private Java.FieldDeclaration field(Java.JavaFactory jf, Java.ClassDeclaration c, String name, String typeName) {
		Java.FieldDeclaration f = jf.createFieldDeclaration();
		f.setVisibility(Visibility.PRIVATE);
		Java.ClassOrInterfaceType t = jf.createClassOrInterfaceType();
		t.setName(typeName);
		f.setType(t);
		Java.VariableDeclarationFragment frag = jf.createVariableDeclarationFragment();
		frag.setName(name);
		f.getFragments().add(frag);
		c.getBodyDeclarations().add(f);
		Java.MethodDeclaration getter = jf.createMethodDeclaration();
		getter.setName("get" + Character.toUpperCase(name.charAt(0)) + name.substring(1));
		getter.setVisibility(Visibility.PUBLIC);
		Java.ClassOrInterfaceType rt = jf.createClassOrInterfaceType();
		rt.setName(typeName);
		getter.setReturnType(rt);
		Java.Block gb = jf.createBlock();
		Java.ReturnStatement gr = jf.createReturnStatement();
		Java.NameExpression gn = jf.createNameExpression();
		gn.setIdentifier(name);
		gr.setExpression(gn);
		gb.getStatements().add(gr);
		getter.setBody(gb);
		c.getBodyDeclarations().add(getter);
		Java.MethodDeclaration setter = jf.createMethodDeclaration();
		setter.setName("set" + Character.toUpperCase(name.charAt(0)) + name.substring(1));
		setter.setVisibility(Visibility.PUBLIC);
		setter.setReturnType(jf.createVoidType());
		Java.SingleVariableDeclaration sp = jf.createSingleVariableDeclaration();
		sp.setName(name);
		Java.ClassOrInterfaceType spt = jf.createClassOrInterfaceType();
		spt.setName(typeName);
		sp.setType(spt);
		setter.getParameters().add(sp);
		setter.setBody(jf.createBlock());
		c.getBodyDeclarations().add(setter);
		return f;
	}

	private void expectJava(java.util.function.Consumer<CompilationUnit> content) {
		Java.JavaFactory jf = Java.JavaFactory.eINSTANCE;
		CompilationUnit expected = jf.createCompilationUnit();
		Java.PackageDeclaration pd = jf.createPackageDeclaration();
		pd.setName("model");
		expected.setPackageDecl(pd);
		content.accept(expected);
		new org.benchmarx.java.core.JavaComparator().accept(expected, tool.getTargetModel());
	}
}
