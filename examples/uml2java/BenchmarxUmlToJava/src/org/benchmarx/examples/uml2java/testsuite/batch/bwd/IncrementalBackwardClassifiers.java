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
import Java.Visibility;

/**
 * Incremental backward tests for interfaces and enumerations: adding,
 * renaming, editing and deleting Java interface/enum declarations is
 * reconciled into the UML source.
 */
@ExtendWith(org.benchmarx.examples.uml2java.testsuite.BXToolParameterResolver.class)
public class IncrementalBackwardClassifiers extends UmlToJavaTestCase {

	public IncrementalBackwardClassifiers() {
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

	/**
	 * <b>Test</b> for adding an interface declaration in Java. <br/>
	 * <b>Expect</b>: a UML interface appears. <br/>
	 * <b>Features</b>: bwd, incr, add, interface
	 */
	@ParameterizedTest @MethodSource("tools")
	public void testAddInterface(BXTool<Model, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		seedPerson();
		tool.performAndPropagateTargetEdit(helperJava.edit(unit -> {
			Java.JavaFactory jf = Java.JavaFactory.eINSTANCE;
			Java.InterfaceDeclaration i = jf.createInterfaceDeclaration();
			i.setName("Named");
			i.setVisibility(Visibility.PUBLIC);
			unit.getTypeDeclarations().add(i);
			helperJava.addTypeDeclaration(i);
		}));
		expect(u -> {
			Uml.Package pkg = u.pkg("model");
			Uml.Class person = u.klass(pkg, "Person");
			u.property(person, "name", "String", 1, 1, false);
			u.interface_(pkg, "Named");
		});
	}

	/**
	 * <b>Test</b> for renaming an interface in Java. <br/>
	 * <b>Expect</b>: the UML interface is renamed. <br/>
	 * <b>Features</b>: bwd, incr, rename, interface
	 */
	@ParameterizedTest @MethodSource("tools")
	public void testRenameInterface(BXTool<Model, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.getBuilder()
			.package_("model")
				.klass("Person").attribute("name", () -> h.getBuilder().primitiveType("String")).endClass()
				.interface_("Named").endInterface()
			.done()));
		tool.performAndPropagateTargetEdit(helperJava.edit(unit -> {
			for (Java.TypeDeclaration t : unit.getTypeDeclarations()) {
				if (t instanceof Java.InterfaceDeclaration i && "Named".equals(i.getName())) {
					helperJava.renameTypeDeclaration(i, "Identified");
					return;
				}
			}
			throw new IllegalStateException("interface Named not found");
		}));
		expect(u -> {
			Uml.Package pkg = u.pkg("model");
			Uml.Class person = u.klass(pkg, "Person");
			u.property(person, "name", "String", 1, 1, false);
			u.interface_(pkg, "Identified");
		});
	}

	/**
	 * <b>Test</b> for adding an operation to an interface in Java. <br/>
	 * <b>Expect</b>: the UML interface gains the operation. <br/>
	 * <b>Features</b>: bwd, incr, add, interface member
	 */
	@ParameterizedTest @MethodSource("tools")
	public void testAddOperationToInterface(BXTool<Model, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.getBuilder()
			.package_("model")
				.klass("Person").attribute("name", () -> h.getBuilder().primitiveType("String")).endClass()
				.interface_("Named").endInterface()
			.done()));
		tool.performAndPropagateTargetEdit(helperJava.edit(unit -> {
			Java.JavaFactory jf = Java.JavaFactory.eINSTANCE;
			for (Java.TypeDeclaration t : unit.getTypeDeclarations()) {
				if (t instanceof Java.InterfaceDeclaration i && "Named".equals(i.getName())) {
					Java.MethodDeclaration m = jf.createMethodDeclaration();
					m.setName("getName");
					m.setVisibility(Visibility.PUBLIC);
					Java.ClassOrInterfaceType rt = jf.createClassOrInterfaceType();
					rt.setName("String");
					m.setReturnType(rt);
					helperJava.addMethod(i, m);
					return;
				}
			}
			throw new IllegalStateException("interface Named not found");
		}));
		expect(u -> {
			Uml.Package pkg = u.pkg("model");
			Uml.Class person = u.klass(pkg, "Person");
			u.property(person, "name", "String", 1, 1, false);
			Uml.Interface named = u.interface_(pkg, "Named");
			u.interfaceOperation(named, "getName", "String");
		});
	}

	/**
	 * <b>Test</b> for deleting an interface in Java. <br/>
	 * <b>Expect</b>: the UML interface disappears. <br/>
	 * <b>Features</b>: bwd, incr, del, interface
	 */
	@ParameterizedTest @MethodSource("tools")
	public void testDeleteInterface(BXTool<Model, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.getBuilder()
			.package_("model")
				.klass("Person").attribute("name", () -> h.getBuilder().primitiveType("String")).endClass()
				.interface_("Named").endInterface()
			.done()));
		tool.performAndPropagateTargetEdit(helperJava.edit(unit -> {
			for (Java.TypeDeclaration t : new java.util.ArrayList<>(unit.getTypeDeclarations())) {
				if (t instanceof Java.InterfaceDeclaration i && "Named".equals(i.getName())) {
					helperJava.deleteTypeDeclaration(i);
					return;
				}
			}
			throw new IllegalStateException("interface Named not found");
		}));
		expect(u -> {
			Uml.Package pkg = u.pkg("model");
			Uml.Class person = u.klass(pkg, "Person");
			u.property(person, "name", "String", 1, 1, false);
		});
	}

	/**
	 * <b>Test</b> for adding an enum declaration in Java. <br/>
	 * <b>Expect</b>: a UML enumeration with its literals appears. <br/>
	 * <b>Features</b>: bwd, incr, add, enumeration
	 */
	@ParameterizedTest @MethodSource("tools")
	public void testAddEnum(BXTool<Model, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		seedPerson();
		tool.performAndPropagateTargetEdit(helperJava.edit(unit -> {
			Java.JavaFactory jf = Java.JavaFactory.eINSTANCE;
			Java.EnumDeclaration e = jf.createEnumDeclaration();
			e.setName("Color");
			e.setVisibility(Visibility.PUBLIC);
			Java.EnumConstantDeclaration red = jf.createEnumConstantDeclaration();
			red.setName("RED");
			e.getConstants().add(red);
			unit.getTypeDeclarations().add(e);
			helperJava.addTypeDeclaration(e);
		}));
		expect(u -> {
			Uml.Package pkg = u.pkg("model");
			Uml.Class person = u.klass(pkg, "Person");
			u.property(person, "name", "String", 1, 1, false);
			u.enumeration(pkg, "Color", "RED");
		});
	}

	/**
	 * <b>Test</b> for adding a literal to an enum in Java. <br/>
	 * <b>Expect</b>: the UML enumeration gains the literal. <br/>
	 * <b>Features</b>: bwd, incr, add, enumeration literal
	 */
	@ParameterizedTest @MethodSource("tools")
	public void testAddEnumLiteral(BXTool<Model, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.getBuilder()
			.package_("model")
				.klass("Person").attribute("name", () -> h.getBuilder().primitiveType("String")).endClass()
				.enumeration("Color", "RED")
			.done()));
		tool.performAndPropagateTargetEdit(helperJava.edit(unit -> {
			Java.JavaFactory jf = Java.JavaFactory.eINSTANCE;
			for (Java.TypeDeclaration t : unit.getTypeDeclarations()) {
				if (t instanceof Java.EnumDeclaration e && "Color".equals(e.getName())) {
					Java.EnumConstantDeclaration green = jf.createEnumConstantDeclaration();
					green.setName("GREEN");
					e.getConstants().add(green);
					helperJava.addEnumConstant(e, green);
					return;
				}
			}
			throw new IllegalStateException("enum Color not found");
		}));
		expect(u -> {
			Uml.Package pkg = u.pkg("model");
			Uml.Class person = u.klass(pkg, "Person");
			u.property(person, "name", "String", 1, 1, false);
			u.enumeration(pkg, "Color", "RED", "GREEN");
		});
	}

	/**
	 * <b>Test</b> for deleting an enum in Java. <br/>
	 * <b>Expect</b>: the UML enumeration disappears. <br/>
	 * <b>Features</b>: bwd, incr, del, enumeration
	 */
	@ParameterizedTest @MethodSource("tools")
	public void testDeleteEnum(BXTool<Model, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.getBuilder()
			.package_("model")
				.klass("Person").attribute("name", () -> h.getBuilder().primitiveType("String")).endClass()
				.enumeration("Color", "RED")
			.done()));
		tool.performAndPropagateTargetEdit(helperJava.edit(unit -> {
			for (Java.TypeDeclaration t : new java.util.ArrayList<>(unit.getTypeDeclarations())) {
				if (t instanceof Java.EnumDeclaration e && "Color".equals(e.getName())) {
					helperJava.deleteTypeDeclaration(e);
					return;
				}
			}
			throw new IllegalStateException("enum Color not found");
		}));
		expect(u -> {
			Uml.Package pkg = u.pkg("model");
			Uml.Class person = u.klass(pkg, "Person");
			u.property(person, "name", "String", 1, 1, false);
		});
	}

	private void expect(java.util.function.Consumer<UmlExpectation> e) {
		UmlExpectation u = new UmlExpectation();
		e.accept(u);
		new org.benchmarx.uml.core.UmlModelComparator().accept(u.build(), tool.getSourceModel());
	}
}
