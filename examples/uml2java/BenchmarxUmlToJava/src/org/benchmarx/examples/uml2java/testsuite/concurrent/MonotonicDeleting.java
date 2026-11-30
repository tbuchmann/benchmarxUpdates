package org.benchmarx.examples.uml2java.testsuite.concurrent;

import java.util.Collection;

import org.benchmarx.BXTool;
import org.benchmarx.examples.uml2java.testsuite.Decisions;
import org.benchmarx.examples.uml2java.testsuite.UmlExpectation;
import org.benchmarx.examples.uml2java.testsuite.UmlToJavaTestCase;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import Uml.Model;
import Java.CompilationUnit;
import Java.Visibility;

/**
 * Monotonic concurrent deletions: one side deletes while the other is idle
 * or edits an unrelated element. Follows the familiestopersons
 * MonotonicDeleting pattern.
 */
@ExtendWith(org.benchmarx.examples.uml2java.testsuite.BXToolParameterResolver.class)
public class MonotonicDeleting extends UmlToJavaTestCase {

	public MonotonicDeleting() {
	}

	public static Collection<BXTool<Model, CompilationUnit, Decisions>> tools() {
		return UmlToJavaTestCase.tools();
	}

	private void seedTwoClasses() {
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.getBuilder()
			.package_("model")
				.klass("Person").attribute("name", () -> h.getBuilder().primitiveType("String")).endClass()
				.klass("Company").attribute("name", () -> h.getBuilder().primitiveType("String")).endClass()
			.done()));
	}

	/**
	 * <b>Test</b> for concurrent source deletion while target is idle
	 * (MD-FwdDelete). <br/>
	 * <b>Expect</b>: the deleted class disappears from both sides. <br/>
	 * <b>Features</b>: concurrent, del, fwd-dominant
	 */
	@ParameterizedTest @MethodSource("tools")
	public void testConcurrentSourceDeleteTargetIdle(BXTool<Model, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		seedTwoClasses();
		tool.performAndPropagateEdit(
				srcEdit(h -> h.deleteClass("Company")),
				helperJava.edit(u -> helperJava.idleDelta()));
		// expect only Person on both sides
		UmlExpectation u = new UmlExpectation();
		Uml.Package pkg = u.pkg("model");
		Uml.Class person = u.klass(pkg, "Person");
		u.property(person, "name", "String", 1, 1, false);
		new org.benchmarx.uml.core.UmlModelComparator().accept(u.build(), tool.getSourceModel());
		expectOnlyPerson();
	}

	/**
	 * <b>Test</b> for concurrent target deletion while source is idle
	 * (MD-BwdDelete). <br/>
	 * <b>Expect</b>: the deleted class disappears from both sides. <br/>
	 * <b>Features</b>: concurrent, del, bwd-dominant
	 */
	@ParameterizedTest @MethodSource("tools")
	public void testConcurrentTargetDeleteSourceIdle(BXTool<Model, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		seedTwoClasses();
		tool.performAndPropagateTargetEdit(helperJava.edit(unit ->
			helperJava.deleteClass("Company")));
		// expect only Person on both sides
		UmlExpectation u = new UmlExpectation();
		Uml.Package pkg = u.pkg("model");
		Uml.Class person = u.klass(pkg, "Person");
		u.property(person, "name", "String", 1, 1, false);
		new org.benchmarx.uml.core.UmlModelComparator().accept(u.build(), tool.getSourceModel());
		expectOnlyPerson();
	}

	/**
	 * <b>Test</b> for concurrent deletion of one class while the other side
	 * edits an unrelated class (MD-DelOther). <br/>
	 * <b>Expect</b>: the deleted class disappears; the unrelated edit is
	 * preserved. <br/>
	 * <b>Features</b>: concurrent, del, non-conflicting
	 */
	@ParameterizedTest @MethodSource("tools")
	public void testConcurrentDeleteUnrelatedEdit(BXTool<Model, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		seedTwoClasses();
		tool.performAndPropagateEdit(
				srcEdit(h -> h.deleteClass("Company")),
				helperJava.edit(unit -> helperJava.renameType("Person", "Employee")));
		// expect: Person renamed on both sides (unrelated edit preserved), Company gone
		UmlExpectation u = new UmlExpectation();
		Uml.Package pkg = u.pkg("model");
		Uml.Class employee = u.klass(pkg, "Employee");
		u.property(employee, "name", "String", 1, 1, false);
		new org.benchmarx.uml.core.UmlModelComparator().accept(u.build(), tool.getSourceModel());
		expectOnlyClass("Employee");
	}

	// ------------------------------------------------------------------
	// expected-model helpers
	// ------------------------------------------------------------------

	private void expectOnlyPerson() {
		Java.JavaFactory jf = Java.JavaFactory.eINSTANCE;
		CompilationUnit expected = jf.createCompilationUnit();
		Java.PackageDeclaration pd = jf.createPackageDeclaration();
		pd.setName("model");
		expected.setPackageDecl(pd);
		Java.ClassDeclaration c = jf.createClassDeclaration();
		c.setName("Person");
		c.setVisibility(Visibility.PUBLIC);
		expected.getTypeDeclarations().add(c);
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
		new org.benchmarx.java.core.JavaComparator().accept(expected, tool.getTargetModel());
	}

	private void expectOnlyClass(String className) {
		Java.JavaFactory jf = Java.JavaFactory.eINSTANCE;
		CompilationUnit expected = jf.createCompilationUnit();
		Java.PackageDeclaration pd = jf.createPackageDeclaration();
		pd.setName("model");
		expected.setPackageDecl(pd);
		Java.ClassDeclaration c = jf.createClassDeclaration();
		c.setName(className);
		c.setVisibility(Visibility.PUBLIC);
		expected.getTypeDeclarations().add(c);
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
		new org.benchmarx.java.core.JavaComparator().accept(expected, tool.getTargetModel());
	}
}
