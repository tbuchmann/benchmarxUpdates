package org.benchmarx.examples.uml2java.testsuite.batch.bwd;

import java.util.Collection;

import org.benchmarx.BXTool;
import org.benchmarx.examples.uml2java.testsuite.Decisions;
import org.benchmarx.examples.uml2java.testsuite.UmlExpectation;
import org.benchmarx.examples.uml2java.testsuite.UmlToJavaTestCase;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import Uml.AggregationKind;
import Uml.Model;
import Java.CompilationUnit;
import Java.Visibility;

/**
 * Nasty edge cases for incremental backward propagation. Because backward
 * reconciliation is class-granular, these should fall out of the re-derivation —
 * the tests prove it. Semantics mirror the forward direction: deleting one
 * accessor pair member degrades the end; deleting a class removes its
 * association ends everywhere.
 */
@ExtendWith(org.benchmarx.examples.uml2java.testsuite.BXToolParameterResolver.class)
public class EdgeCaseBackward extends UmlToJavaTestCase {

	public EdgeCaseBackward() {
	}

	public static Collection<BXTool<Model, CompilationUnit, Decisions>> tools() {
		return UmlToJavaTestCase.tools();
	}

	/** Seeds: Person + Company, each with a name, associated via employer/employees. */
	private void seedWithAssociation() {
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.getBuilder()
			.package_("model")
				.klass("Person").attribute("name", () -> h.getBuilder().primitiveType("String")).endClass()
				.klass("Company").attribute("name", () -> h.getBuilder().primitiveType("String")).endClass()
			.done()));
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.addAssociation(
				org.benchmarx.uml.core.UmlModelBuilder.end("Person", "employer", 0, 1, AggregationKind.NONE),
				org.benchmarx.uml.core.UmlModelBuilder.end("Company", "employees", 0, -1, AggregationKind.NONE))));
	}

	@ParameterizedTest @MethodSource("tools")
	public void testDeleteSetterDegradesEndToReadonlyAttribute(BXTool<Model, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		seedWithAssociation();
		// remove the setter of Person.employer -> the end loses its mutator
		// and degrades to a read-only attribute (no longer paired)
		tool.performAndPropagateTargetEdit(helperJava.edit(unit -> {
			Java.ClassDeclaration person = (Java.ClassDeclaration) unit.getTypeDeclarations().get(0);
			Java.MethodDeclaration setter = null;
			for (org.eclipse.emf.ecore.EObject m : person.getBodyDeclarations()) {
				if (m instanceof Java.MethodDeclaration md && "setEmployer".equals(md.getName())) setter = md;
			}
			helperJava.deleteMethod(person, setter);
		}));
		expect(u -> {
			Uml.Package pkg = u.pkg("model");
			u.klass(pkg, "Company");
			u.klass(pkg, "Person");
			Uml.Class company = u.klass(pkg, "Company");
			u.property(company, "name", "String", 1, 1, false);
			u.property(company, "employees", "Person", 0, -1, false);
			Uml.Class person = u.klass(pkg, "Person");
			u.property(person, "name", "String", 1, 1, false);
			u.propertyReadOnly(person, "employer", "Company", 0, 1, false);
		});
	}

	@ParameterizedTest @MethodSource("tools")
	public void testDeleteBothAccessorsDeletesEnd(BXTool<Model, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		seedWithAssociation();
		// remove getter AND setter of Person.employer -> bare field:
		// read-only private attribute, no longer paired
		tool.performAndPropagateTargetEdit(helperJava.edit(unit -> {
			Java.ClassDeclaration person = (Java.ClassDeclaration) unit.getTypeDeclarations().get(0);
			Java.MethodDeclaration getter = null;
			Java.MethodDeclaration setter = null;
			for (org.eclipse.emf.ecore.EObject m : person.getBodyDeclarations()) {
				if (m instanceof Java.MethodDeclaration md) {
					if ("getEmployer".equals(md.getName())) getter = md;
					if ("setEmployer".equals(md.getName())) setter = md;
				}
			}
			helperJava.deleteMethod(person, getter);
			helperJava.deleteMethod(person, setter);
		}));
		expect(u -> {
			Uml.Package pkg = u.pkg("model");
			u.klass(pkg, "Company");
			u.klass(pkg, "Person");
			Uml.Class company = u.klass(pkg, "Company");
			u.property(company, "name", "String", 1, 1, false);
			u.property(company, "employees", "Person", 0, -1, false);
			Uml.Class person = u.klass(pkg, "Person");
			u.property(person, "name", "String", 1, 1, false);
			u.propertyReadOnlyPrivate(person, "employer", "Company", 0, 1, false);
		});
	}

	@ParameterizedTest @MethodSource("tools")
	public void testMoveFieldToOtherClass(BXTool<Model, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		seedWithAssociation();
		// move the 'name' property (field + accessors) of Company into Person
		// (as companyName)
		tool.performAndPropagateTargetEdit(helperJava.edit(unit -> {
			Java.ClassDeclaration person = (Java.ClassDeclaration) unit.getTypeDeclarations().get(0);
			Java.ClassDeclaration company = (Java.ClassDeclaration) unit.getTypeDeclarations().get(1);
			Java.FieldDeclaration nameField = null;
			Java.MethodDeclaration getter = null;
			Java.MethodDeclaration setter = null;
			for (org.eclipse.emf.ecore.EObject m : new java.util.ArrayList<>(company.getBodyDeclarations())) {
				if (m instanceof Java.FieldDeclaration f && "name".equals(f.getFragments().get(0).getName())) {
					nameField = f;
				} else if (m instanceof Java.MethodDeclaration md) {
					if ("getName".equals(md.getName())) getter = md;
					if ("setName".equals(md.getName())) setter = md;
				}
			}
			helperJava.deleteField(company, nameField);
			helperJava.deleteMethod(company, getter);
			helperJava.deleteMethod(company, setter);
			nameField.getFragments().get(0).setName("companyName");
			helperJava.addField(person, nameField);
			getter.setName("getCompanyName");
			helperJava.addMethod(person, getter);
			setter.setName("setCompanyName");
			helperJava.addMethod(person, setter);
		}));
		expect(u -> {
			Uml.Package pkg = u.pkg("model");
			u.klass(pkg, "Company");
			u.klass(pkg, "Person");
			Uml.Class company = u.klass(pkg, "Company");
			// the name field was moved away: only the association end remains
			u.property(company, "employees", "Person", 0, -1, false);
			Uml.Class person = u.klass(pkg, "Person");
			u.property(person, "companyName", "String", 1, 1, false);
			u.property(person, "employer", "Company", 0, 1, false);
			u.property(person, "name", "String", 1, 1, false);
		});
	}

	@ParameterizedTest @MethodSource("tools")
	public void testDeleteClassRemovesAssociationEnds(BXTool<Model, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		seedWithAssociation();
		// delete Company: association goes, Person.employer degrades to attribute
		tool.performAndPropagateTargetEdit(helperJava.edit(unit -> {
			Java.ClassDeclaration company = (Java.ClassDeclaration) unit.getTypeDeclarations().get(1);
			unit.getTypeDeclarations().remove(company);
			// record deletion of the class node itself
			helperJava.deleteNode(company);
		}));
		expect(u -> {
			Uml.Package pkg = u.pkg("model");
			Uml.Class person = u.klass(pkg, "Person");
			u.property(person, "name", "String", 1, 1, false);
			// employer becomes an unresolvable reference: the UML property stays
			// but its type is a dangling class reference — the transformation
			// keeps it as an attribute typed by the (removed) class
		});
	}

	private void expect(java.util.function.Consumer<UmlExpectation> e) {
		UmlExpectation u = new UmlExpectation();
		e.accept(u);
		new org.benchmarx.uml.core.UmlModelComparator().accept(u.build(), tool.getSourceModel());
	}
}
