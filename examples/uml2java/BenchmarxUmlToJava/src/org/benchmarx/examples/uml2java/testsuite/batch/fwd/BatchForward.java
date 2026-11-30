package org.benchmarx.examples.uml2java.testsuite.batch.fwd;

import java.util.Collection;

import org.benchmarx.BXTool;
import org.benchmarx.examples.uml2java.testsuite.Decisions;
import org.benchmarx.examples.uml2java.testsuite.JavaExpectation;
import org.benchmarx.examples.uml2java.testsuite.UmlHelper;
import org.benchmarx.examples.uml2java.testsuite.UmlToJavaTestCase;
import org.benchmarx.uml.core.UmlModelBuilder;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import Uml.AggregationKind;
import Uml.Model;
import Java.CompilationUnit;

@ExtendWith(org.benchmarx.examples.uml2java.testsuite.BXToolParameterResolver.class)
public class BatchForward extends UmlToJavaTestCase {

	public BatchForward() {
	}

	public static Collection<BXTool<Model, CompilationUnit, Decisions>> tools() {
		return UmlToJavaTestCase.tools();
	}

	/**
	 * <b>Test</b> for agreed upon starting state.<br/>
	 * <b>Expect</b> empty compilation unit.<br/>
	 * <b>Features</b>: fwd, fixed
	 */
	@ParameterizedTest @MethodSource("tools")
	public void testInitialiseSynchronisation(BXTool<Model, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		//------------
		utilAssertEmpty();
	}

	private void utilAssertEmpty() {
		// an empty UML model must map to an empty compilation unit
		Java.JavaFactory jf = Java.JavaFactory.eINSTANCE;
		CompilationUnit expected = jf.createCompilationUnit();
		new org.benchmarx.java.core.JavaComparator().accept(expected, tool.getTargetModel());
	}

	/**
	 * <b>Test</b> for a single class with all attribute forms.<br/>
	 * <b>Expect</b> corresponding Java class with private fields, accessors
	 * carrying the property visibility, derived getter, modifiers.<br/>
	 * <b>Features</b>: fwd, fixed
	 */
	@ParameterizedTest @MethodSource("tools")
	public void testClassWithAttributes(BXTool<Model, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		//------------
		tool.performAndPropagateSourceEdit(srcEdit(helper -> buildClassWithAttributes(helper)));
		assertClassWithAttributes();
	}

	private void buildClassWithAttributes(UmlHelper helper) {
		helper.getBuilder()
			.package_("model")
				.klass("Person")
					.attribute("name", b_STRING(helper)).id()
					.attribute("age", b_INTEGER(helper)).mult(0, 1)
					.attribute("nicknames", b_STRING(helper)).mult(0, -1)
					.attribute("fullName", b_STRING(helper)).derived()
					.attribute("ssn", b_STRING(helper)).readonly()
					.attribute("counter", b_INTEGER(helper)).static_()
					.attribute("title", b_STRING(helper)).defaultValue("n/a")
				.endClass()
			.done();
	}

	private java.util.function.Supplier<Uml.PrimitiveType> b_STRING(UmlHelper h) {
		return () -> h.getBuilder().primitiveType("String");
	}

	private java.util.function.Supplier<Uml.PrimitiveType> b_INTEGER(UmlHelper h) {
		return () -> h.getBuilder().primitiveType("Integer");
	}

	private void assertClassWithAttributes() {
		JavaExpectation e = new JavaExpectation().pkg("model");
		var person = e.klass("Person");
		// id -> readonly: getter only, no setter
		e.propertyReadonly(person, "name", "String");
		// age : int [0..1] -> @Nullable, writable
		e.propertyNullable(person, "age", "int");
		// nicknames : List<String>, writable
		e.propertyMulti(person, "nicknames", "String");
		// fullName: derived -> getter returning null
		e.propertyDerived(person, "fullName", "String");
		// ssn : String (readonly -> getter only)
		e.propertyReadonly(person, "ssn", "String");
		// counter : static int, writable
		e.propertyStatic(person, "counter", "int");
		// title : String = "n/a"
		e.propertyDefault(person, "title", "String", "n/a");
		e.assertMatches(tool.getTargetModel());
	}

	/**
	 * <b>Test</b> for operations.<br/>
	 * <b>Expect</b> methods with parameters, return type, abstract methods in abstract classes.<br/>
	 * <b>Features</b>: fwd, fixed
	 */
	@ParameterizedTest @MethodSource("tools")
	public void testOperations(BXTool<Model, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		tool.performAndPropagateSourceEdit(srcEdit(helper -> {
			helper.getBuilder()
				.package_("model")
					.klass("Shape")
						.abstract_()
						.operation("area").returnType(b_DOUBLE(helper)).abstractOp()
						.operation("describe").param("prefix", b_STRING(helper)).returnType(b_STRING(helper))
					.endClass()
				.done();
		}));
		assertOperations();
	}

	private java.util.function.Supplier<Uml.PrimitiveType> b_DOUBLE(UmlHelper h) {
		return () -> h.getBuilder().primitiveType("Double");
	}

	private void assertOperations() {
		JavaExpectation e = new JavaExpectation().pkg("model");
		var shape = e.klass("Shape");
		shape.setIsAbstract(true);
		// abstract operation: no body
		Java.JavaFactory jf = Java.JavaFactory.eINSTANCE;
		Java.MethodDeclaration area = jf.createMethodDeclaration();
		area.setName("area");
		area.setVisibility(Java.Visibility.PUBLIC);
		Java.PrimitiveType doubleT = jf.createPrimitiveType();
		doubleT.setKind(Java.PrimitiveKind.DOUBLE);
		area.setReturnType(doubleT);
		area.setIsAbstract(true);
		shape.getBodyDeclarations().add(area);
		// concrete operation with parameter and empty body
		Java.MethodDeclaration describe = jf.createMethodDeclaration();
		describe.setName("describe");
		describe.setVisibility(Java.Visibility.PUBLIC);
		Java.ClassOrInterfaceType retT = jf.createClassOrInterfaceType();
		retT.setName("String");
		describe.setReturnType(retT);
		Java.SingleVariableDeclaration p = jf.createSingleVariableDeclaration();
		p.setName("prefix");
		Java.ClassOrInterfaceType paramT = jf.createClassOrInterfaceType();
		paramT.setName("String");
		p.setType(paramT);
		describe.getParameters().add(p);
		describe.setBody(jf.createBlock());
		shape.getBodyDeclarations().add(describe);
		e.assertMatches(tool.getTargetModel());
	}

	/**
	 * <b>Test</b> for all association multiplicity/decorator combinations.<br/>
	 * <b>Expect</b> private fields + accessors per end.<br/>
	 * <b>Features</b>: fwd, fixed
	 */
	@ParameterizedTest @MethodSource("tools")
	public void testAssociations(BXTool<Model, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		tool.performAndPropagateSourceEdit(srcEdit(helper -> {
			helper.getBuilder()
				.package_("model")
					.klass("A").attribute("name", b_STRING(helper)).endClass()
					.klass("B").attribute("name", b_STRING(helper)).endClass()
					.klass("C").attribute("name", b_STRING(helper)).endClass()
					.klass("D").attribute("name", b_STRING(helper)).endClass()
					.klass("E").attribute("name", b_STRING(helper)).endClass()
					.klass("F").attribute("name", b_STRING(helper)).endClass()
					.klass("G").attribute("name", b_STRING(helper)).endClass()
					.klass("H").attribute("name", b_STRING(helper)).endClass()
				.done();
			helper.getBuilder().package_("model")
				// 0..1 - 0..1
				.association(
					UmlModelBuilder.end("A", "b", 0, 1, AggregationKind.NONE),
					UmlModelBuilder.end("B", "a", 0, 1, AggregationKind.NONE))
				// 0..1 - 0..*
				.association(
					UmlModelBuilder.end("C", "ds", 0, -1, AggregationKind.NONE),
					UmlModelBuilder.end("D", "c", 0, 1, AggregationKind.NONE))
				// 0..* - 0..*
				.association(
					UmlModelBuilder.end("E", "fs", 0, -1, AggregationKind.NONE),
					UmlModelBuilder.end("F", "es", 0, -1, AggregationKind.NONE))
				// composite
				.association(
					UmlModelBuilder.end("G", "parts", 0, -1, AggregationKind.COMPOSITE),
					UmlModelBuilder.end("H", "whole", 0, 1, AggregationKind.NONE))
				.done();
		}));
		assertAssociations();
	}

	private void assertAssociations() {
		JavaExpectation e = new JavaExpectation().pkg("model");
		// A.b / B.a : 0..1-0..1
		e.property(e.klass("A"), "name", "String");
		e.propertyNullable(e.klass("A"), "b", "B");
		e.property(e.klass("B"), "name", "String");
		e.propertyNullable(e.klass("B"), "a", "A");
		// C.ds / D.c : 0..*-0..1
		e.property(e.klass("C"), "name", "String");
		e.propertyMulti(e.klass("C"), "ds", "D");
		e.property(e.klass("D"), "name", "String");
		e.propertyNullable(e.klass("D"), "c", "C");
		// E.fs / F.es : 0..*-0..*
		e.property(e.klass("E"), "name", "String");
		e.propertyMulti(e.klass("E"), "fs", "F");
		e.property(e.klass("F"), "name", "String");
		e.propertyMulti(e.klass("F"), "es", "E");
		// G.parts / H.whole : composite
		e.property(e.klass("G"), "name", "String");
		e.propertyMulti(e.klass("G"), "parts", "H");
		e.property(e.klass("H"), "name", "String");
		e.propertyNullable(e.klass("H"), "whole", "G");
		e.assertMatches(tool.getTargetModel());
	}

	/**
	 * <b>Test</b> for inheritance, interfaces and enumerations.<br/>
	 * <b>Expect</b> extends/implements/enum declaration.<br/>
	 * <b>Features</b>: fwd, fixed
	 */
	@ParameterizedTest @MethodSource("tools")
	public void testInheritanceInterfacesEnums(BXTool<Model, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		tool.performAndPropagateSourceEdit(srcEdit(helper -> {
			helper.getBuilder()
				.package_("model")
					.klass("Animal").attribute("name", b_STRING(helper)).endClass()
					.klass("Dog").endClass()
					.interface_("Pet").operation("getName").returnType(b_STRING(helper)).endInterface()
					.klass("Cat").endClass()
					.enumeration("Color", "RED", "GREEN")
				.done();
			// relationships (recorded edits)
			helper.addGeneralization("Dog", "Animal");
			helper.addInterfaceRealization("Cat", "Pet");
		}));
		assertInheritance();
	}

	private void assertInheritance() {
		JavaExpectation e = new JavaExpectation().pkg("model");
		var animal = e.klass("Animal");
		e.property(animal, "name", "String");
		e.klass("Dog").setSuperclass(refType("Animal"));
		var pet = e.iface("Pet");
		pet.getBodyDeclarations().add(method("getName", "String"));
		e.klass("Cat").getPermits().add(refType("Pet"));
		e.enumeration("Color", "RED", "GREEN");
		e.assertMatches(tool.getTargetModel());
	}

	private Java.ClassOrInterfaceType refType(String name) {
		Java.JavaFactory jf = Java.JavaFactory.eINSTANCE;
		Java.ClassOrInterfaceType t = jf.createClassOrInterfaceType();
		t.setName(name);
		return t;
	}

	private Java.MethodDeclaration method(String name, String returnTypeName) {
		Java.JavaFactory jf = Java.JavaFactory.eINSTANCE;
		Java.MethodDeclaration m = jf.createMethodDeclaration();
		m.setName(name);
		m.setVisibility(Java.Visibility.PUBLIC);
		Java.ClassOrInterfaceType rt = jf.createClassOrInterfaceType();
		rt.setName(returnTypeName);
		m.setReturnType(rt);
		return m;
	}
}
