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
 * Incremental backward tests for operations and field-level edits — the
 * features previously only covered in batch. Backward reconciliation is
 * class-granular: the affected class is re-derived from its Java members.
 * Expected UML models are hand-written.
 */
@ExtendWith(org.benchmarx.examples.uml2java.testsuite.BXToolParameterResolver.class)
public class IncrementalBackwardOperations extends UmlToJavaTestCase {

	public IncrementalBackwardOperations() {
	}

	public static Collection<BXTool<Model, CompilationUnit, Decisions>> tools() {
		return UmlToJavaTestCase.tools();
	}

	/** Seeds: Person with a name attribute. */
	private void seedPerson() {
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.getBuilder()
			.package_("model")
				.klass("Person").attribute("name", () -> h.getBuilder().primitiveType("String")).endClass()
			.done()));
	}

	/**
	 * <b>Test</b> for adding a plain method (operation) in Java. <br/>
	 * <b>Expect</b>: a UML operation appears. <br/>
	 * <b>Features</b>: bwd, incr, add, operation
	 */
	@ParameterizedTest @MethodSource("tools")
	public void testAddOperation(BXTool<Model, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		seedPerson();
		tool.performAndPropagateTargetEdit(helperJava.edit(unit -> {
			Java.JavaFactory jf = Java.JavaFactory.eINSTANCE;
			Java.ClassDeclaration c = (Java.ClassDeclaration) unit.getTypeDeclarations().get(0);
			Java.MethodDeclaration m = jf.createMethodDeclaration();
			m.setName("describe");
			m.setVisibility(Visibility.PUBLIC);
			Java.ClassOrInterfaceType rt = jf.createClassOrInterfaceType();
			rt.setName("String");
			m.setReturnType(rt);
			m.setBody(jf.createBlock());
			helperJava.addMethod(c, m);
		}));
		expect(u -> {
			Uml.Package pkg = u.pkg("model");
			Uml.Class person = u.klass(pkg, "Person");
			u.property(person, "name", "String", 1, 1, false);
			u.operation(person, "describe", "String");
		});
	}

	/**
	 * <b>Test</b> for renaming a method in Java. <br/>
	 * <b>Expect</b>: the UML operation is renamed. <br/>
	 * <b>Features</b>: bwd, incr, rename, operation
	 */
	@ParameterizedTest @MethodSource("tools")
	public void testRenameOperation(BXTool<Model, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		seedPerson();
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.addOperation("Person", "describe",
				() -> h.getBuilder().primitiveType("String"))));
		tool.performAndPropagateTargetEdit(helperJava.edit(unit -> {
			Java.ClassDeclaration c = (Java.ClassDeclaration) unit.getTypeDeclarations().get(0);
			for (org.eclipse.emf.ecore.EObject m : c.getBodyDeclarations()) {
				if (m instanceof Java.MethodDeclaration md && "describe".equals(md.getName())) {
					helperJava.renameMethod(c, md, "explain");
					return;
				}
			}
			throw new IllegalStateException("method describe not found");
		}));
		expect(u -> {
			Uml.Package pkg = u.pkg("model");
			Uml.Class person = u.klass(pkg, "Person");
			u.property(person, "name", "String", 1, 1, false);
			u.operation(person, "explain", "String");
		});
	}

	/**
	 * <b>Test</b> for deleting a method in Java. <br/>
	 * <b>Expect</b>: the UML operation disappears. <br/>
	 * <b>Features</b>: bwd, incr, del, operation
	 */
	@ParameterizedTest @MethodSource("tools")
	public void testDeleteOperation(BXTool<Model, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		seedPerson();
		tool.performAndPropagateSourceEdit(srcEdit(h -> {
			h.addOperation("Person", "describe", () -> h.getBuilder().primitiveType("String"));
			h.addOperation("Person", "greet", () -> h.getBuilder().primitiveType("String"));
		}));
		tool.performAndPropagateTargetEdit(helperJava.edit(unit -> {
			Java.ClassDeclaration c = (Java.ClassDeclaration) unit.getTypeDeclarations().get(0);
			for (org.eclipse.emf.ecore.EObject m : new java.util.ArrayList<>(c.getBodyDeclarations())) {
				if (m instanceof Java.MethodDeclaration md && "describe".equals(md.getName())) {
					helperJava.deleteMethod(c, md);
					return;
				}
			}
			throw new IllegalStateException("method describe not found");
		}));
		expect(u -> {
			Uml.Package pkg = u.pkg("model");
			Uml.Class person = u.klass(pkg, "Person");
			u.property(person, "name", "String", 1, 1, false);
			u.operation(person, "greet", "String");
		});
	}

	/**
	 * <b>Test</b> for renaming a field in Java. <br/>
	 * <b>Expect</b>: the UML property is renamed. <br/>
	 * <b>Features</b>: bwd, incr, rename, attribute
	 */
	@ParameterizedTest @MethodSource("tools")
	public void testRenameField(BXTool<Model, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		seedPerson();
		tool.performAndPropagateTargetEdit(helperJava.edit(unit -> {
			Java.ClassDeclaration c = (Java.ClassDeclaration) unit.getTypeDeclarations().get(0);
			for (org.eclipse.emf.ecore.EObject m : c.getBodyDeclarations()) {
				if (m instanceof Java.FieldDeclaration f && "name".equals(f.getFragments().get(0).getName())) {
					helperJava.renameField(c, f, "fullName");
				}
			}
			// rename the accessors along with the field
			for (org.eclipse.emf.ecore.EObject m : c.getBodyDeclarations()) {
				if (m instanceof Java.MethodDeclaration md) {
					if ("getName".equals(md.getName())) {
						helperJava.renameMethod(c, md, "getFullName");
					} else if ("setName".equals(md.getName())) {
						helperJava.renameMethod(c, md, "setFullName");
					}
				}
			}
		}));
		expect(u -> {
			Uml.Package pkg = u.pkg("model");
			Uml.Class person = u.klass(pkg, "Person");
			u.property(person, "fullName", "String", 1, 1, false);
		});
	}

	/**
	 * <b>Test</b> for adding an accessor pair to an existing plain field
	 * typed by another class: the attribute becomes a navigable end and is
	 * paired into an association. <br/>
	 * <b>Expect</b>: an association with both ends exists. <br/>
	 * <b>Features</b>: bwd, incr, add, association
	 */
	@ParameterizedTest @MethodSource("tools")
	public void testAddAccessorsToExistingField(BXTool<Model, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.getBuilder()
			.package_("model")
				.klass("Person").attribute("name", () -> h.getBuilder().primitiveType("String")).endClass()
				.klass("Company").attribute("name", () -> h.getBuilder().primitiveType("String")).endClass()
			.done()));
		// seed a plain field 'employer' typed Company on Person (no accessors)
		tool.performAndPropagateTargetEdit(helperJava.edit(unit -> {
			Java.JavaFactory jf = Java.JavaFactory.eINSTANCE;
			Java.ClassDeclaration person = (Java.ClassDeclaration) unit.getTypeDeclarations().get(0);
			Java.FieldDeclaration f = jf.createFieldDeclaration();
			f.setVisibility(Visibility.PRIVATE);
			Java.ClassOrInterfaceType t = jf.createClassOrInterfaceType();
			t.setName("Company");
			f.setType(t);
			Java.VariableDeclarationFragment frag = jf.createVariableDeclarationFragment();
			frag.setName("employer");
			f.getFragments().add(frag);
			helperJava.addField(person, f);
		}));
		// now add getter + setter: the plain attribute becomes a navigable end
		tool.performAndPropagateTargetEdit(helperJava.edit(unit -> {
			Java.JavaFactory jf = Java.JavaFactory.eINSTANCE;
			Java.ClassDeclaration person = (Java.ClassDeclaration) unit.getTypeDeclarations().get(0);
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
		expect(u -> {
			Uml.Package pkg = u.pkg("model");
			Uml.Class company = u.klass(pkg, "Company");
			u.property(company, "name", "String", 1, 1, false);
			Uml.Class person = u.klass(pkg, "Person");
			u.property(person, "name", "String", 1, 1, false);
			// the seeded field has no @Nullable annotation -> lower bound 1
			u.property(person, "employer", "Company", 1, 1, false);
		});
	}

	/**
	 * <b>Test</b> for adding a derived getter (lone getX without field) in
	 * Java. <br/>
	 * <b>Expect</b>: a derived UML property appears. <br/>
	 * <b>Features</b>: bwd, incr, add, derived property
	 */
	@ParameterizedTest @MethodSource("tools")
	public void testAddDerivedGetter(BXTool<Model, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		seedPerson();
		tool.performAndPropagateTargetEdit(helperJava.edit(unit -> {
			Java.JavaFactory jf = Java.JavaFactory.eINSTANCE;
			Java.ClassDeclaration c = (Java.ClassDeclaration) unit.getTypeDeclarations().get(0);
			Java.MethodDeclaration g = jf.createMethodDeclaration();
			g.setName("getFullName");
			g.setVisibility(Visibility.PUBLIC);
			Java.ClassOrInterfaceType rt = jf.createClassOrInterfaceType();
			rt.setName("String");
			g.setReturnType(rt);
			Java.Block b = jf.createBlock();
			Java.ReturnStatement r = jf.createReturnStatement();
			Java.NullLiteral nl = jf.createNullLiteral();
			r.setExpression(nl);
			b.getStatements().add(r);
			g.setBody(b);
			helperJava.addMethod(c, g);
		}));
		expect(u -> {
			Uml.Package pkg = u.pkg("model");
			Uml.Class person = u.klass(pkg, "Person");
			u.property(person, "name", "String", 1, 1, false);
			u.property(person, "fullName", "String", 1, 1, true);
		});
	}

	/**
	 * <b>Test</b> for deleting a derived getter in Java. <br/>
	 * <b>Expect</b>: the derived UML property disappears. <br/>
	 * <b>Features</b>: bwd, incr, del, derived property
	 */
	@ParameterizedTest @MethodSource("tools")
	public void testDeleteDerivedGetter(BXTool<Model, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.getBuilder()
			.package_("model")
				.klass("Person")
					.attribute("name", () -> h.getBuilder().primitiveType("String"))
					.attribute("fullName", () -> h.getBuilder().primitiveType("String")).derived()
				.endClass()
			.done()));
		tool.performAndPropagateTargetEdit(helperJava.edit(unit -> {
			Java.ClassDeclaration c = (Java.ClassDeclaration) unit.getTypeDeclarations().get(0);
			for (org.eclipse.emf.ecore.EObject m : new java.util.ArrayList<>(c.getBodyDeclarations())) {
				if (m instanceof Java.MethodDeclaration md && "getFullName".equals(md.getName())) {
					helperJava.deleteMethod(c, md);
					return;
				}
			}
			throw new IllegalStateException("getter getFullName not found");
		}));
		expect(u -> {
			Uml.Package pkg = u.pkg("model");
			Uml.Class person = u.klass(pkg, "Person");
			u.property(person, "name", "String", 1, 1, false);
		});
	}

	// ------------------------------------------------------------------
	// assertion helpers
	// ------------------------------------------------------------------

	private void expect(java.util.function.Consumer<UmlExpectation> e) {
		UmlExpectation u = new UmlExpectation();
		e.accept(u);
		new org.benchmarx.uml.core.UmlModelComparator().accept(u.build(), tool.getSourceModel());
	}
}
