package org.benchmarx.examples.uml2java.testsuite.batch.bwd;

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

/**
 * Incremental backward tests for attribute modifier changes: readonly
 * (→ final), static, and default value (→ initializer). Backward
 * reconciliation is class-granular, so the modifiers are picked up by the
 * re-derivation of the affected class.
 */
@ExtendWith(org.benchmarx.examples.uml2java.testsuite.BXToolParameterResolver.class)
public class IncrementalBackwardModifiers extends UmlToJavaTestCase {

	public IncrementalBackwardModifiers() {
	}

	public static Collection<BXTool<Model, CompilationUnit, Decisions>> tools() {
		return UmlToJavaTestCase.tools();
	}

	private void seedPerson() {
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.getBuilder()
			.package_("model")
				.klass("Person").attribute("name", () -> h.getBuilder().primitiveType("String")).endClass()
			.done()));
	}

	private Java.FieldDeclaration findNameField(Java.ClassDeclaration c) {
		for (org.eclipse.emf.ecore.EObject m : c.getBodyDeclarations()) {
			if (m instanceof Java.FieldDeclaration f && "name".equals(f.getFragments().get(0).getName())) {
				return f;
			}
		}
		throw new IllegalStateException("field name not found");
	}

	/**
	 * <b>Test</b> for deleting the setter in Java (the read-only encoding). <br/>
	 * <b>Expect</b>: the UML property becomes readonly. <br/>
	 * <b>Features</b>: bwd, incr, modifier change
	 */
	@ParameterizedTest @MethodSource("tools")
	public void testDeleteSetterMakesReadonly(BXTool<Model, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		seedPerson();
		tool.performAndPropagateTargetEdit(helperJava.edit(unit -> {
			Java.ClassDeclaration c = (Java.ClassDeclaration) unit.getTypeDeclarations().get(0);
			for (org.eclipse.emf.ecore.EObject m : new java.util.ArrayList<>(c.getBodyDeclarations())) {
				if (m instanceof Java.MethodDeclaration md && "setName".equals(md.getName())) {
					helperJava.deleteMethod(c, md);
					return;
				}
			}
			throw new IllegalStateException("setter setName not found");
		}));
		expect(u -> {
			Uml.Package pkg = u.pkg("model");
			Uml.Class person = u.klass(pkg, "Person");
			u.propertyReadOnly(person, "name", "String", 1, 1, false);
		});
	}

	/**
	 * <b>Test</b> for making a field static in Java. <br/>
	 * <b>Expect</b>: the UML property becomes static. <br/>
	 * <b>Features</b>: bwd, incr, modifier change
	 */
	@ParameterizedTest @MethodSource("tools")
	public void testFlipFieldStatic(BXTool<Model, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		seedPerson();
		tool.performAndPropagateTargetEdit(helperJava.edit(unit -> {
			Java.ClassDeclaration c = (Java.ClassDeclaration) unit.getTypeDeclarations().get(0);
			helperJava.flipFieldStatic(c, findNameField(c), true);
		}));
		expect(u -> {
			Uml.Package pkg = u.pkg("model");
			Uml.Class person = u.klass(pkg, "Person");
			u.propertyStatic(person, "name", "String", 1, 1, false);
		});
	}

	/**
	 * <b>Test</b> for setting a field initializer in Java. <br/>
	 * <b>Expect</b>: the UML property gains the default value. <br/>
	 * <b>Features</b>: bwd, incr, default value
	 */
	@ParameterizedTest @MethodSource("tools")
	public void testSetFieldInitializer(BXTool<Model, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		seedPerson();
		tool.performAndPropagateTargetEdit(helperJava.edit(unit -> {
			Java.ClassDeclaration c = (Java.ClassDeclaration) unit.getTypeDeclarations().get(0);
			helperJava.setFieldInitializer(c, findNameField(c), "n/a");
		}));
		expect(u -> {
			Uml.Package pkg = u.pkg("model");
			Uml.Class person = u.klass(pkg, "Person");
			u.propertyDefault(person, "name", "String", 1, 1, false, "n/a");
		});
	}

	private void expect(java.util.function.Consumer<UmlExpectation> e) {
		UmlExpectation u = new UmlExpectation();
		e.accept(u);
		new org.benchmarx.uml.core.UmlModelComparator().accept(u.build(), tool.getSourceModel());
	}
}
