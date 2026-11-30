package org.benchmarx.examples.uml2java.testsuite.roundtrip;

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
 * Roundtrip tests: alternating forward and backward edits with intermediate
 * idle edits, asserting a consistent pair of models after each roundtrip
 * (cf. familiestopersons RoundtripTests). Each test performs at least one
 * source edit and one target edit before the final assertion. The expected
 * postcondition pairs are XMI fixtures in resources/ (Roundtrip*Uml.xmi /
 * Roundtrip*Java.xmi).
 */
@ExtendWith(org.benchmarx.examples.uml2java.testsuite.BXToolParameterResolver.class)
public class RoundtripTests extends UmlToJavaTestCase {

	public RoundtripTests() {
	}

	public static Collection<BXTool<Model, CompilationUnit, Decisions>> tools() {
		return UmlToJavaTestCase.tools();
	}

	/**
	 * <b>Test</b> for a roundtrip with an edit on each side: a class is added
	 * in UML, then a field is added to it in Java, then the class is renamed
	 * in UML. <br/>
	 * <b>Expect</b>: both models contain the renamed class with both fields
	 * (fixture {@code RoundtripEditUml}/{@code RoundtripEditJava}). <br/>
	 * <b>Features</b>: roundtrip, fwd+bwd, add+rename
	 */
	@ParameterizedTest @MethodSource("tools")
	public void testRoundtripEdit(BXTool<Model, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		// fwd: create Person with name
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.getBuilder()
			.package_("model")
				.klass("Person").attribute("name", () -> h.getBuilder().primitiveType("String")).endClass()
			.done()));
		// bwd: add an age field in Java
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
		// fwd: rename the class in UML
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.renameClassifier("Person", "Employee")));

		util.assertPostcondition("RoundtripEditUml", "RoundtripEditJava");
	}

	/**
	 * <b>Test</b> for a roundtrip with additions on both sides: a class is
	 * added in UML, then another class is added in Java, then a third class
	 * is added in UML. <br/>
	 * <b>Expect</b>: all three classes exist on both sides (fixture
	 * {@code RoundtripAddUml}/{@code RoundtripAddJava}). <br/>
	 * <b>Features</b>: roundtrip, fwd+bwd, add
	 */
	@ParameterizedTest @MethodSource("tools")
	public void testRoundtripAdd(BXTool<Model, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		// fwd: create Person
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.getBuilder()
			.package_("model")
				.klass("Person").attribute("name", () -> h.getBuilder().primitiveType("String")).endClass()
			.done()));
		// bwd: add Company in Java
		tool.performAndPropagateTargetEdit(helperJava.edit(unit ->
			helperJava.addClassWithAttributes("Company")));
		// fwd: add Department in UML
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.getBuilder()
			.package_("model")
				.klass("Department").attribute("name", () -> h.getBuilder().primitiveType("String")).endClass()
			.done()));

		util.assertPostcondition("RoundtripAddUml", "RoundtripAddJava");
	}

	/**
	 * <b>Test</b> for a roundtrip with deletions on both sides: a class is
	 * deleted in UML, then another class is deleted in Java. <br/>
	 * <b>Expect</b>: both classes are gone (fixture
	 * {@code RoundtripDeleteUml}/{@code RoundtripDeleteJava}). <br/>
	 * <b>Features</b>: roundtrip, fwd+bwd, del
	 */
	@ParameterizedTest @MethodSource("tools")
	public void testRoundtripDelete(BXTool<Model, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		// fwd: create Person and Company
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.getBuilder()
			.package_("model")
				.klass("Person").attribute("name", () -> h.getBuilder().primitiveType("String")).endClass()
				.klass("Company").attribute("name", () -> h.getBuilder().primitiveType("String")).endClass()
			.done()));
		// bwd: delete Company in Java
		tool.performAndPropagateTargetEdit(helperJava.edit(unit ->
			helperJava.deleteClass("Company")));
		// fwd: delete Person in UML
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.deleteClass("Person")));

		util.assertPostcondition("RoundtripDeleteUml", "RoundtripDeleteJava");
	}

	/**
	 * <b>Test</b> for a roundtrip with a rename on each side of different
	 * classes: rename in Java, rename in UML. <br/>
	 * <b>Expect</b>: both renames are preserved consistently (fixture
	 * {@code RoundtripRenamesUml}/{@code RoundtripRenamesJava}). <br/>
	 * <b>Features</b>: roundtrip, fwd+bwd, rename
	 */
	@ParameterizedTest @MethodSource("tools")
	public void testRoundtripRenames(BXTool<Model, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		// fwd: create Person and Company
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.getBuilder()
			.package_("model")
				.klass("Person").attribute("name", () -> h.getBuilder().primitiveType("String")).endClass()
				.klass("Company").attribute("name", () -> h.getBuilder().primitiveType("String")).endClass()
			.done()));
		// bwd: rename Company -> Organisation in Java
		tool.performAndPropagateTargetEdit(helperJava.edit(unit ->
			helperJava.renameType("Company", "Organisation")));
		// fwd: rename Person -> Employee in UML
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.renameClassifier("Person", "Employee")));

		util.assertPostcondition("RoundtripRenamesUml", "RoundtripRenamesJava");
	}
}
