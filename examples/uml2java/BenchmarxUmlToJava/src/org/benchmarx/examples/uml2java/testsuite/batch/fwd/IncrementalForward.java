package org.benchmarx.examples.uml2java.testsuite.batch.fwd;

import java.util.Collection;

import org.benchmarx.BXTool;
import org.benchmarx.examples.uml2java.testsuite.Decisions;
import org.benchmarx.examples.uml2java.testsuite.JavaExpectation;
import org.benchmarx.examples.uml2java.testsuite.UmlToJavaTestCase;
import org.benchmarx.uml.core.UmlModelBuilder;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import Uml.AggregationKind;
import Uml.Model;
import Java.CompilationUnit;

/**
 * Incremental forward tests: after the initial batch, recorded edits are
 * propagated incrementally (no full re-transformation). Expected Java models
 * are hand-written via {@link JavaExpectation}.
 */
@ExtendWith(org.benchmarx.examples.uml2java.testsuite.BXToolParameterResolver.class)
public class IncrementalForward extends UmlToJavaTestCase {

	public IncrementalForward() {
	}

	public static Collection<BXTool<Model, CompilationUnit, Decisions>> tools() {
		return UmlToJavaTestCase.tools();
	}

	private java.util.function.Supplier<Uml.PrimitiveType> STRING(org.benchmarx.examples.uml2java.testsuite.UmlHelper h) {
		return () -> h.getBuilder().primitiveType("String");
	}

	private java.util.function.Supplier<Uml.PrimitiveType> INTEGER(org.benchmarx.examples.uml2java.testsuite.UmlHelper h) {
		return () -> h.getBuilder().primitiveType("Integer");
	}

	@ParameterizedTest @MethodSource("tools")
	public void testRenameClass(BXTool<Model, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.getBuilder()
			.package_("model")
				.klass("Person").attribute("name", STRING(h)).endClass()
			.done()));
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.renameClassifier("Person", "Employee")));
		JavaExpectation e = new JavaExpectation().pkg("model");
		e.property(e.klass("Employee"), "name", "String");
		e.assertMatches(tool.getTargetModel());
	}

	@ParameterizedTest @MethodSource("tools")
	public void testRenameAttribute(BXTool<Model, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.getBuilder()
			.package_("model")
				.klass("Person")
					.attribute("name", STRING(h))
					.attribute("fullName", STRING(h)).derived()
				.endClass()
			.done()));
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.renameClassifierAttribute("Person", "fullName", "completeName")));
		JavaExpectation e = new JavaExpectation().pkg("model");
		var person = e.klass("Person");
		e.property(person, "name", "String");
		e.propertyDerived(person, "completeName", "String");
		e.assertMatches(tool.getTargetModel());
	}

	@ParameterizedTest @MethodSource("tools")
	public void testAddAttribute(BXTool<Model, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.getBuilder()
			.package_("model")
				.klass("Person").attribute("name", STRING(h)).endClass()
			.done()));
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.addAttribute("Person", "age", INTEGER(h))));
		JavaExpectation e = new JavaExpectation().pkg("model");
		var person = e.klass("Person");
		e.property(person, "name", "String");
		e.property(person, "age", "int");
		e.assertMatches(tool.getTargetModel());
	}

	@ParameterizedTest @MethodSource("tools")
	public void testAddClass(BXTool<Model, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.getBuilder()
			.package_("model")
				.klass("Person").attribute("name", STRING(h)).endClass()
			.done()));
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.getBuilder()
			.package_("model").klass("Company").attribute("name", STRING(h)).endClass().done()));
		JavaExpectation e = new JavaExpectation().pkg("model");
		e.property(e.klass("Person"), "name", "String");
		e.property(e.klass("Company"), "name", "String");
		e.assertMatches(tool.getTargetModel());
	}

	@ParameterizedTest @MethodSource("tools")
	public void testAddOperation(BXTool<Model, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.getBuilder()
			.package_("model")
				.klass("Person").attribute("name", STRING(h)).endClass()
			.done()));
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.addOperation("Person", "getName", STRING(h))));
		JavaExpectation e = new JavaExpectation().pkg("model");
		var person = e.klass("Person");
		e.property(person, "name", "String");
		Java.JavaFactory jf = Java.JavaFactory.eINSTANCE;
		Java.MethodDeclaration m = jf.createMethodDeclaration();
		m.setName("getName");
		m.setVisibility(Java.Visibility.PUBLIC);
		Java.ClassOrInterfaceType rt = jf.createClassOrInterfaceType();
		rt.setName("String");
		m.setReturnType(rt);
		m.setBody(jf.createBlock());
		person.getBodyDeclarations().add(m);
		e.assertMatches(tool.getTargetModel());
	}

	@ParameterizedTest @MethodSource("tools")
	public void testAssociationToExistingClasses(BXTool<Model, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.getBuilder()
			.package_("model")
				.klass("Person").attribute("name", STRING(h)).endClass()
				.klass("Company").attribute("name", STRING(h)).endClass()
			.done()));
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.addAssociation(
				UmlModelBuilder.end("Person", "employer", 0, 1, AggregationKind.NONE),
				UmlModelBuilder.end("Company", "employees", 0, -1, AggregationKind.NONE))));
		JavaExpectation e = new JavaExpectation().pkg("model");
		var person = e.klass("Person");
		e.property(person, "name", "String");
		e.propertyNullable(person, "employer", "Company");
		var company = e.klass("Company");
		e.property(company, "name", "String");
		e.propertyMulti(company, "employees", "Person");
		e.assertMatches(tool.getTargetModel());
	}
}
