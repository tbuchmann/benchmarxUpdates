package org.benchmarx.examples.uml2java.testsuite.batch.bwd;

import java.util.Collection;

import org.benchmarx.BXTool;
import org.benchmarx.examples.uml2java.testsuite.Decisions;
import org.benchmarx.examples.uml2java.testsuite.JavaHelper;
import org.benchmarx.examples.uml2java.testsuite.UmlExpectation;
import org.benchmarx.examples.uml2java.testsuite.UmlToJavaTestCase;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import Uml.Model;
import Uml.UmlFactory;
import Java.CompilationUnit;
import Java.Visibility;

/**
 * Incremental backward tests: after the initial batch (forward), recorded
 * Java edits are propagated incrementally to the UML source.
 * Expected UML models are hand-written.
 */
@ExtendWith(org.benchmarx.examples.uml2java.testsuite.BXToolParameterResolver.class)
public class IncrementalBackward extends UmlToJavaTestCase {

	public IncrementalBackward() {
	}

	public static Collection<BXTool<Model, CompilationUnit, Decisions>> tools() {
		return UmlToJavaTestCase.tools();
	}



	/** Seeds via forward from a simple one-class model. */
	private void seedSimple() {
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.getBuilder()
			.package_("model")
				.klass("Person")
					.attribute("name", () -> h.getBuilder().primitiveType("String"))
				.endClass()
			.done()));
	}

	@ParameterizedTest @MethodSource("tools")
	public void testRenameClass(BXTool<Model, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		seedSimple();
		tool.performAndPropagateTargetEdit(helperJava.edit(unit ->
			helperJava.renameClass((Java.ClassDeclaration) unit.getTypeDeclarations().get(0), "Employee")));
		expectUnit(u -> {
			u.klass("Employee", Visibility.PUBLIC);
			u.attribute("name", "String", false);
		});
	}

	@ParameterizedTest @MethodSource("tools")
	public void testAddField(BXTool<Model, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		seedSimple();
		tool.performAndPropagateTargetEdit(helperJava.edit(unit -> {
			Java.JavaFactory jf = Java.JavaFactory.eINSTANCE;
			Java.ClassDeclaration c = (Java.ClassDeclaration) unit.getTypeDeclarations().get(0);
			Java.FieldDeclaration f = jf.createFieldDeclaration();
			f.setVisibility(Visibility.PRIVATE);
			Java.PrimitiveType pt = jf.createPrimitiveType();
			pt.setKind(Java.PrimitiveKind.INT);
			f.setType(pt);
			Java.VariableDeclarationFragment frag = jf.createVariableDeclarationFragment();
			frag.setName("age");
			f.getFragments().add(frag);
			helperJava.addField(c, f);
			// accessors make the property writable (public visibility)
			Java.MethodDeclaration getter = jf.createMethodDeclaration();
			getter.setName("getAge");
			getter.setVisibility(Visibility.PUBLIC);
			Java.PrimitiveType rt = jf.createPrimitiveType();
			rt.setKind(Java.PrimitiveKind.INT);
			getter.setReturnType(rt);
			Java.Block gb = jf.createBlock();
			Java.ReturnStatement gr = jf.createReturnStatement();
			Java.NameExpression gn = jf.createNameExpression();
			gn.setIdentifier("age");
			gr.setExpression(gn);
			gb.getStatements().add(gr);
			getter.setBody(gb);
			helperJava.addMethod(c, getter);
			Java.MethodDeclaration setter = jf.createMethodDeclaration();
			setter.setName("setAge");
			setter.setVisibility(Visibility.PUBLIC);
			setter.setReturnType(jf.createVoidType());
			Java.SingleVariableDeclaration sp = jf.createSingleVariableDeclaration();
			sp.setName("age");
			Java.PrimitiveType spt = jf.createPrimitiveType();
			spt.setKind(Java.PrimitiveKind.INT);
			sp.setType(spt);
			setter.getParameters().add(sp);
			setter.setBody(jf.createBlock());
			helperJava.addMethod(c, setter);
		}));
		expectUnit(u -> {
			u.klass("Person", Visibility.PUBLIC);
			u.attribute("name", "String", false);
			u.attribute("age", "Integer", false);
		});
	}

	@ParameterizedTest @MethodSource("tools")
	public void testAddAccessorSetCreatesEnd(BXTool<Model, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		// two classes, no association
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.getBuilder()
			.package_("model")
				.klass("Person").attribute("name", () -> h.getBuilder().primitiveType("String")).endClass()
				.klass("Company").attribute("name", () -> h.getBuilder().primitiveType("String")).endClass()
			.done()));
		// add field + getter + setter on Person typed Company -> navigable end
		tool.performAndPropagateTargetEdit(helperJava.edit(unit -> {
			Java.JavaFactory jf = Java.JavaFactory.eINSTANCE;
			Java.ClassDeclaration person = (Java.ClassDeclaration) unit.getTypeDeclarations().get(0);
			Java.FieldDeclaration f = jf.createFieldDeclaration();
			f.setVisibility(Visibility.PRIVATE);
			Java.ClassOrInterfaceType t = jf.createClassOrInterfaceType();
			t.setName("Company");
			f.setType(t);
			// 0..1 marker, consistent with the forward encoding
			Java.Annotation nullable = jf.createAnnotation();
			Java.ClassOrInterfaceType nt = jf.createClassOrInterfaceType();
			nt.setName("Nullable");
			nullable.setType(nt);
			f.getAnnotations().add(nullable);
			Java.VariableDeclarationFragment frag = jf.createVariableDeclarationFragment();
			frag.setName("employer");
			f.getFragments().add(frag);
			helperJava.addField(person, f);
			Java.MethodDeclaration getter = jf.createMethodDeclaration();
			getter.setName("getEmployer");
			getter.setVisibility(Visibility.PUBLIC);
			Java.ClassOrInterfaceType rt = jf.createClassOrInterfaceType();
			rt.setName("Company");
			getter.setReturnType(rt);
			Java.Block b = jf.createBlock();
			Java.ReturnStatement r = jf.createReturnStatement();
			Java.NameExpression ne = jf.createNameExpression();
			ne.setIdentifier("employer");
			r.setExpression(ne);
			b.getStatements().add(r);
			getter.setBody(b);
			helperJava.addMethod(person, getter);
			Java.MethodDeclaration setter = jf.createMethodDeclaration();
			setter.setName("setEmployer");
			setter.setVisibility(Visibility.PUBLIC);
			setter.setReturnType(jf.createVoidType());
			Java.SingleVariableDeclaration sp = jf.createSingleVariableDeclaration();
			sp.setName("employer");
			Java.ClassOrInterfaceType spt = jf.createClassOrInterfaceType();
			spt.setName("Company");
			sp.setType(spt);
			setter.getParameters().add(sp);
			setter.setBody(jf.createBlock());
			helperJava.addMethod(person, setter);
		}));
		// expect: end property on Person, paired association absent (only one side) but end typed Company
		expect(u -> {
			Uml.Package pkg = u.pkg("model");
			Uml.Class company = u.klass(pkg, "Company");
			u.property(company, "name", "String", 1, 1, false);
			Uml.Class person = u.klass(pkg, "Person");
			u.property(person, "name", "String", 1, 1, false);
			u.property(person, "employer", "Company", 0, 1, false);
		});
	}

	private interface Expectation {
		void accept(UmlExpectation u);
	}

	private void expect(Expectation e) {
		UmlExpectation u = new UmlExpectation();
		e.accept(u);
		new org.benchmarx.uml.core.UmlModelComparator().accept(u.build(), tool.getSourceModel());
	}

	private void expectUnit(java.util.function.Consumer<UmlExpectation> e) {
		UmlExpectation u = new UmlExpectation();
		e.accept(u);
		new org.benchmarx.uml.core.UmlModelComparator().accept(u.build(), tool.getSourceModel());
	}

}
