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
 * Nasty edge cases for incremental forward propagation. Expected Java models
 * are hand-written via {@link JavaExpectation}. Semantics: deleting one end
 * of a paired association deletes the whole association (option b).
 */
@ExtendWith(org.benchmarx.examples.uml2java.testsuite.BXToolParameterResolver.class)
public class EdgeCaseForward extends UmlToJavaTestCase {

	public EdgeCaseForward() {
	}

	public static Collection<BXTool<Model, CompilationUnit, Decisions>> tools() {
		return UmlToJavaTestCase.tools();
	}

	private java.util.function.Supplier<Uml.PrimitiveType> STRING(
			org.benchmarx.examples.uml2java.testsuite.UmlHelper h) {
		return () -> h.getBuilder().primitiveType("String");
	}

	@ParameterizedTest @MethodSource("tools")
	public void testMoveAssociationEnd(BXTool<Model, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.getBuilder()
			.package_("model")
				.klass("A").attribute("name", STRING(h)).endClass()
				.klass("B").attribute("name", STRING(h)).endClass()
				.klass("C").attribute("name", STRING(h)).endClass()
			.done()));
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.addAssociation(
				UmlModelBuilder.end("A", "b", 0, 1, AggregationKind.NONE),
				UmlModelBuilder.end("B", "a", 0, 1, AggregationKind.NONE))));
		// move end 'b' (owned by A) to C
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.moveMember("A", "b", "C")));
		JavaExpectation e = new JavaExpectation().pkg("model");
		e.property(e.klass("A"), "name", "String");
		var b = e.klass("B");
		e.property(b, "name", "String");
		e.propertyNullable(b, "a", "A");
		var c = e.klass("C");
		e.property(c, "name", "String");
		e.propertyNullable(c, "b", "B");
		e.assertMatches(tool.getTargetModel());
	}

	@ParameterizedTest @MethodSource("tools")
	public void testDeletePairedEndRemovesWholeAssociation(BXTool<Model, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.getBuilder()
			.package_("model")
				.klass("A").attribute("name", STRING(h)).endClass()
				.klass("B").attribute("name", STRING(h)).endClass()
			.done()));
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.addAssociation(
				UmlModelBuilder.end("A", "b", 0, 1, AggregationKind.NONE),
				UmlModelBuilder.end("B", "a", 0, 1, AggregationKind.NONE))));
		// delete end 'a' on B -> whole association goes (option b)
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.deleteMember("B", "a")));
		JavaExpectation e = new JavaExpectation().pkg("model");
		e.property(e.klass("A"), "name", "String");
		e.property(e.klass("B"), "name", "String");
		e.assertMatches(tool.getTargetModel());
	}

	@ParameterizedTest @MethodSource("tools")
	public void testMultiplicityChange(BXTool<Model, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.getBuilder()
			.package_("model")
				.klass("Person").attribute("name", STRING(h)).endClass()
			.done()));
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.addAttribute("Person", "nick", STRING(h))));
		// change nick from 1..1 to 0..1
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.changeMultiplicity("Person", "nick", 0, 1)));
		JavaExpectation e = new JavaExpectation().pkg("model");
		var person = e.klass("Person");
		e.property(person, "name", "String");
		e.propertyNullable(person, "nick", "String");
		e.assertMatches(tool.getTargetModel());
	}

	@ParameterizedTest @MethodSource("tools")
	public void testDerivedFlip(BXTool<Model, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.getBuilder()
			.package_("model")
				.klass("Person")
					.attribute("name", STRING(h))
					.attribute("fullName", STRING(h)).derived()
				.endClass()
			.done()));
		// flip fullName to non-derived: getter disappears, field + accessors appear
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.flipDerived("Person", "fullName", false)));
		JavaExpectation e = new JavaExpectation().pkg("model");
		var person = e.klass("Person");
		e.property(person, "name", "String");
		e.property(person, "fullName", "String");
		e.assertMatches(tool.getTargetModel());
	}

	@ParameterizedTest @MethodSource("tools")
	public void testTypeChange(BXTool<Model, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.getBuilder()
			.package_("model")
				.klass("Person").attribute("name", STRING(h)).endClass()
				.klass("Company").attribute("name", STRING(h)).endClass()
			.done()));
		// change Person.name type from String to Company
		tool.performAndPropagateSourceEdit(srcEdit(h -> {
			Uml.Class company = null;
			for (Uml.Package p2 : tool.getSourceModel().getNestedPackages()) {
				for (org.eclipse.emf.ecore.EObject el : p2.getPackagedElements()) {
					if (el instanceof Uml.Class c && "Company".equals(c.getName())) company = c;
				}
			}
			if (company == null) throw new IllegalStateException("Company not found");
			h.changeType("Person", "name", company);
		}));
		JavaExpectation e = new JavaExpectation().pkg("model");
		var person = e.klass("Person");
		e.property(person, "name", "Company");
		e.property(e.klass("Company"), "name", "String");
		e.assertMatches(tool.getTargetModel());
	}

	@ParameterizedTest @MethodSource("tools")
	public void testDeleteClassWithAssociation(BXTool<Model, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.getBuilder()
			.package_("model")
				.klass("A").attribute("name", STRING(h)).endClass()
				.klass("B").attribute("name", STRING(h)).endClass()
			.done()));
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.addAssociation(
				UmlModelBuilder.end("A", "b", 0, 1, AggregationKind.NONE),
				UmlModelBuilder.end("B", "a", 0, 1, AggregationKind.NONE))));
		// delete class A entirely: its Java class and the association ends go
		tool.performAndPropagateSourceEdit(srcEdit(h -> {
			h.deleteMember("A", "b");
			h.deleteClass("A");
		}));
		JavaExpectation e = new JavaExpectation().pkg("model");
		e.property(e.klass("B"), "name", "String");
		e.assertMatches(tool.getTargetModel());
	}

	@ParameterizedTest @MethodSource("tools")
	public void testInterfaceMemberAdd(BXTool<Model, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.getBuilder()
			.package_("model")
				.interface_("Named").operation("getName").returnType(STRING(h)).endInterface()
			.done()));
		// add attribute to the interface
		tool.performAndPropagateSourceEdit(srcEdit(h -> {
			Uml.Interface named = null;
			for (Uml.Package p : tool.getSourceModel().getNestedPackages()) {
				for (org.eclipse.emf.ecore.EObject el : p.getPackagedElements()) {
					if (el instanceof Uml.Interface i && "Named".equals(i.getName())) named = i;
				}
			}
			Uml.UmlFactory f = Uml.UmlFactory.eINSTANCE;
			Uml.Property attr = f.createProperty();
			attr.setName("label");
			attr.setType(f.createPrimitiveType());
			((Uml.PrimitiveType) attr.getType()).setName("String");
			named.getOwnedAttributes().add(attr);
			// record the edge
			h.recordInterfaceAttribute(named, attr);
		}));
		JavaExpectation e = new JavaExpectation().pkg("model");
		var named = e.iface("Named");
		Java.JavaFactory jf = Java.JavaFactory.eINSTANCE;
		// interface attribute: private field + public getter + setter
		Java.FieldDeclaration f = jf.createFieldDeclaration();
		f.setVisibility(Java.Visibility.PRIVATE);
		Java.ClassOrInterfaceType t = jf.createClassOrInterfaceType();
		t.setName("String");
		f.setType(t);
		Java.VariableDeclarationFragment frag = jf.createVariableDeclarationFragment();
		frag.setName("label");
		f.getFragments().add(frag);
		named.getBodyDeclarations().add(f);
		Java.MethodDeclaration getLabel = jf.createMethodDeclaration();
		getLabel.setName("getLabel");
		getLabel.setVisibility(Java.Visibility.PUBLIC);
		Java.ClassOrInterfaceType rt = jf.createClassOrInterfaceType();
		rt.setName("String");
		getLabel.setReturnType(rt);
		Java.Block gb = jf.createBlock();
		Java.ReturnStatement gr = jf.createReturnStatement();
		Java.NameExpression gn = jf.createNameExpression();
		gn.setIdentifier("label");
		gr.setExpression(gn);
		gb.getStatements().add(gr);
		getLabel.setBody(gb);
		named.getBodyDeclarations().add(getLabel);
		Java.MethodDeclaration setLabel = jf.createMethodDeclaration();
		setLabel.setName("setLabel");
		setLabel.setVisibility(Java.Visibility.PUBLIC);
		setLabel.setReturnType(jf.createVoidType());
		Java.SingleVariableDeclaration sp = jf.createSingleVariableDeclaration();
		sp.setName("label");
		Java.ClassOrInterfaceType spt = jf.createClassOrInterfaceType();
		spt.setName("String");
		sp.setType(spt);
		setLabel.getParameters().add(sp);
		setLabel.setBody(jf.createBlock());
		named.getBodyDeclarations().add(setLabel);
		Java.MethodDeclaration getName = jf.createMethodDeclaration();
		getName.setName("getName");
		getName.setVisibility(Java.Visibility.PUBLIC);
		Java.ClassOrInterfaceType rt2 = jf.createClassOrInterfaceType();
		rt2.setName("String");
		getName.setReturnType(rt2);
		named.getBodyDeclarations().add(getName);
		e.assertMatches(tool.getTargetModel());
	}
}
