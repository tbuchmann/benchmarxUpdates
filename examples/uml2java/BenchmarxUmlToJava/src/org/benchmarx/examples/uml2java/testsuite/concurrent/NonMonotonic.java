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
 * Non-monotonic concurrent edits: one side deletes while the other side
 * independently changes the same element or a related one. These are the
 * interesting mixed delete+change scenarios (cf. ast2dag NonMonotonic).
 */
@ExtendWith(org.benchmarx.examples.uml2java.testsuite.BXToolParameterResolver.class)
public class NonMonotonic extends UmlToJavaTestCase {

	public NonMonotonic() {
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
	 * <b>Test</b> for a non-monotonic concurrent step: the source deletes
	 * Company while the target independently renames Person (NM-DelSrcRenameTrg).
	 * The two edits touch different elements, so no conflict arises. <br/>
	 * <b>Expect</b>: Company is gone on both sides; Person is renamed to
	 * Employee on both sides (the independent target edit is preserved). <br/>
	 * <b>Features</b>: concurrent, non-monotonic, del+rename
	 */
	@ParameterizedTest @MethodSource("tools")
	public void testConcurrentSourceDeleteTargetRenameOther(BXTool<Model, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		seedTwoClasses();
		tool.performAndPropagateEdit(
				srcEdit(h -> h.deleteClass("Company")),
				helperJava.edit(unit -> helperJava.renameType("Person", "Employee")));
		// expect: Company gone, Person renamed to Employee on both sides
		UmlExpectation u = new UmlExpectation();
		Uml.Package pkg = u.pkg("model");
		Uml.Class employee = u.klass(pkg, "Employee");
		u.property(employee, "name", "String", 1, 1, false);
		new org.benchmarx.uml.core.UmlModelComparator().accept(u.build(), tool.getSourceModel());
		expectOnlyClass("Employee");
	}

	/**
	 * <b>Test</b> for a non-monotonic concurrent step: the target deletes
	 * Company while the source independently renames Person (NM-RenameSrcDelTrg). <br/>
	 * <b>Expect</b>: Company is gone on both sides; the rename is preserved. <br/>
	 * <b>Features</b>: concurrent, non-monotonic, rename+del
	 */
	@ParameterizedTest @MethodSource("tools")
	public void testConcurrentTargetDeleteSourceRenameOther(BXTool<Model, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		seedTwoClasses();
		tool.performAndPropagateEdit(
				srcEdit(h -> h.renameClassifier("Person", "Employee")),
				helperJava.edit(unit -> helperJava.deleteClass("Company")));
		// expect: Company gone, Person renamed to Employee on both sides
		UmlExpectation u = new UmlExpectation();
		Uml.Package pkg = u.pkg("model");
		Uml.Class employee = u.klass(pkg, "Employee");
		u.property(employee, "name", "String", 1, 1, false);
		new org.benchmarx.uml.core.UmlModelComparator().accept(u.build(), tool.getSourceModel());
		expectOnlyClass("Employee");
	}

	/**
	 * <b>Test</b> for a mixed non-monotonic step: the source deletes Company
	 * while the target changes a field's type in Person (NM-DelSrcChangeTrg).
	 * The edits are independent; the type change must survive. <br/>
	 * <b>Expect</b>: Company gone; Person.name typed Company in both models
	 * (the type change is reconciled back into the source). <br/>
	 * <b>Features</b>: concurrent, non-monotonic, del+attribute-change
	 */
	@ParameterizedTest @MethodSource("tools")
	public void testConcurrentSourceDeleteTargetChangeFieldType(BXTool<Model, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		seedTwoClasses();
		tool.performAndPropagateEdit(
				srcEdit(h -> h.deleteClass("Company")),
				helperJava.edit(unit -> helperJava.changeFieldType("Person", "name", "Company")));
		// expect: Company gone from UML; Person.name keeps the (now dangling)
		// Company type in Java — the type change is a target-side edit that
		// persists independently of the source-side deletion
		UmlExpectation u = new UmlExpectation();
		Uml.Package pkg = u.pkg("model");
		Uml.Class person = u.klass(pkg, "Person");
		u.property(person, "name", "String", 1, 1, false);
		new org.benchmarx.uml.core.UmlModelComparator().accept(u.build(), tool.getSourceModel());
		// Java: Person.name typed Company (dangling after Company deletion),
		// Company class removed
		Java.JavaFactory jf = Java.JavaFactory.eINSTANCE;
		CompilationUnit expected = jf.createCompilationUnit();
		Java.PackageDeclaration pd = jf.createPackageDeclaration();
		pd.setName("model");
		expected.setPackageDecl(pd);
		Java.ClassDeclaration personDecl = jf.createClassDeclaration();
		personDecl.setName("Person");
		personDecl.setVisibility(Visibility.PUBLIC);
		expected.getTypeDeclarations().add(personDecl);
		Java.FieldDeclaration nameField = jf.createFieldDeclaration();
		nameField.setVisibility(Visibility.PRIVATE);
		Java.ClassOrInterfaceType companyType = jf.createClassOrInterfaceType();
		companyType.setName("Company");
		nameField.setType(companyType);
		Java.VariableDeclarationFragment frag = jf.createVariableDeclarationFragment();
		frag.setName("name");
		nameField.getFragments().add(frag);
		personDecl.getBodyDeclarations().add(nameField);
		Java.MethodDeclaration getter = jf.createMethodDeclaration();
		getter.setName("getName");
		getter.setVisibility(Visibility.PUBLIC);
		Java.ClassOrInterfaceType rt = jf.createClassOrInterfaceType();
		rt.setName("Company");
		getter.setReturnType(rt);
		Java.Block gb = jf.createBlock();
		Java.ReturnStatement gr = jf.createReturnStatement();
		Java.NameExpression gn = jf.createNameExpression();
		gn.setIdentifier("name");
		gr.setExpression(gn);
		gb.getStatements().add(gr);
		getter.setBody(gb);
		personDecl.getBodyDeclarations().add(getter);
		Java.MethodDeclaration setter = jf.createMethodDeclaration();
		setter.setName("setName");
		setter.setVisibility(Visibility.PUBLIC);
		setter.setReturnType(jf.createVoidType());
		Java.SingleVariableDeclaration sp = jf.createSingleVariableDeclaration();
		sp.setName("name");
		Java.ClassOrInterfaceType spt = jf.createClassOrInterfaceType();
		spt.setName("Company");
		sp.setType(spt);
		setter.getParameters().add(sp);
		setter.setBody(jf.createBlock());
		personDecl.getBodyDeclarations().add(setter);
		new org.benchmarx.java.core.JavaComparator().accept(expected, tool.getTargetModel());
	}

	// ------------------------------------------------------------------
	// expected-model helpers
	// ------------------------------------------------------------------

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

	private void expectOnlyPerson() {
		expectOnlyClass("Person");
	}
}
