package org.benchmarx.examples.uml2java.testsuite.batch.fwd;

import java.util.Collection;

import org.benchmarx.BXTool;
import org.benchmarx.examples.uml2java.testsuite.Decisions;
import org.benchmarx.examples.uml2java.testsuite.UmlExpectation;
import org.benchmarx.examples.uml2java.testsuite.UmlToJavaTestCase;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import Uml.Model;
import Uml.Package;
import Uml.UmlFactory;
import Java.CompilationUnit;
import Java.Visibility;

/**
 * Nested package handling: the UML package hierarchy maps to a dotted Java
 * package name (model.sub), and backward splits the qualified name back into
 * nested packages. Incremental forward recomputes the qualified name when a
 * nested package is added.
 */
@ExtendWith(org.benchmarx.examples.uml2java.testsuite.BXToolParameterResolver.class)
public class NestedPackages extends UmlToJavaTestCase {

	public NestedPackages() {
	}

	public static Collection<BXTool<Model, CompilationUnit, Decisions>> tools() {
		return UmlToJavaTestCase.tools();
	}

	private java.util.function.Supplier<Uml.PrimitiveType> STRING(
			org.benchmarx.examples.uml2java.testsuite.UmlHelper h) {
		return () -> h.getBuilder().primitiveType("String");
	}

	/**
	 * <b>Test</b> for a class in a nested package (batch forward). <br/>
	 * <b>Expect</b>: package declaration {@code model.sub}; the class is a
	 * top-level type in the (single) compilation unit. <br/>
	 * <b>Features</b>: fwd, batch, nested packages
	 */
	@ParameterizedTest @MethodSource("tools")
	public void testBatchForwardNestedPackage(BXTool<Model, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.getBuilder()
			.package_("model")
				.package_("sub")
					.klass("Inner").attribute("name", STRING(h)).endClass()
				.endPackage()
				.klass("Outer").attribute("name", STRING(h)).endClass()
			.done()));
		assertJava(java -> {
			Java.ClassDeclaration inner = klass(java, "Inner");
			nameProperty(inner);
			Java.ClassDeclaration outer = klass(java, "Outer");
			nameProperty(outer);
		});
	}

	/**
	 * <b>Test</b> for adding a nested package with a class incrementally. <br/>
	 * <b>Expect</b>: the package declaration is recomputed to
	 * {@code model.sub}; both classes are present. <br/>
	 * <b>Features</b>: fwd, incr, nested packages
	 */
	@ParameterizedTest @MethodSource("tools")
	public void testIncrementalForwardAddNestedPackage(BXTool<Model, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.getBuilder()
			.package_("model")
				.klass("Outer").attribute("name", STRING(h)).endClass()
			.done()));
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.getBuilder()
			.package_("model")
				.package_("sub")
					.klass("Inner").attribute("name", STRING(h)).endClass()
				.endPackage()
			.done()));
		assertJava(java -> {
			Java.ClassDeclaration inner = klass(java, "Inner");
			nameProperty(inner);
			Java.ClassDeclaration outer = klass(java, "Outer");
			nameProperty(outer);
		});
	}

	/**
	 * <b>Test</b> for batch backward from a dotted package name. <br/>
	 * <b>Expect</b>: the UML model has nested packages model → sub with the
	 * class in sub. <br/>
	 * <b>Features</b>: bwd, batch, nested packages
	 */
	@ParameterizedTest @MethodSource("tools")
	public void testBatchBackwardNestedPackage(BXTool<Model, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		// seed the target with a dotted package declaration
		tool.performAndPropagateTargetEdit(helperJava.edit(unit -> {
			Java.JavaFactory jf = Java.JavaFactory.eINSTANCE;
			Java.PackageDeclaration pd = jf.createPackageDeclaration();
			pd.setName("model.sub");
			unit.setPackageDecl(pd);
			Java.ClassDeclaration c = jf.createClassDeclaration();
			c.setName("Inner");
			c.setVisibility(Visibility.PUBLIC);
			unit.getTypeDeclarations().add(c);
			Java.FieldDeclaration f = jf.createFieldDeclaration();
			f.setVisibility(Visibility.PRIVATE);
			Java.ClassOrInterfaceType t = jf.createClassOrInterfaceType();
			t.setName("String");
			f.setType(t);
			Java.VariableDeclarationFragment frag = jf.createVariableDeclarationFragment();
			frag.setName("name");
			f.getFragments().add(frag);
			c.getBodyDeclarations().add(f);
		}));
		// batch backward
		if (tool instanceof org.benchmarx.examples.uml2java.implementations.handwritten.HandwrittenUml2Java h) {
			h.performBatchBackward();
		} else {
			tool.performAndPropagateTargetEdit(() -> org.benchmarx.edit.IEdit.idleEdit());
		}
		// expect: model -> sub -> Inner
		Uml.Model expected = UmlFactory.eINSTANCE.createModel();
		expected.setName("UmlModel");
		Uml.Package primitives = UmlFactory.eINSTANCE.createPackage();
		primitives.setName("PrimitiveTypes");
		Uml.PrimitiveType string = UmlFactory.eINSTANCE.createPrimitiveType();
		string.setName("String");
		primitives.getPackagedElements().add(string);
		expected.getNestedPackages().add(primitives);
		Uml.Package model = UmlFactory.eINSTANCE.createPackage();
		model.setName("model");
		expected.getNestedPackages().add(model);
		Uml.Package sub = UmlFactory.eINSTANCE.createPackage();
		sub.setName("sub");
		model.getNestedPackages().add(sub);
		Uml.Class inner = UmlFactory.eINSTANCE.createClass();
		inner.setName("Inner");
		inner.setVisibility(Uml.VisibilityKind.PUBLIC);
		sub.getPackagedElements().add(inner);
		Uml.Property name = UmlFactory.eINSTANCE.createProperty();
		name.setName("name");
		name.setVisibility(Uml.VisibilityKind.PUBLIC);
		name.setLower(1);
		name.setUpper(1);
		name.setType(string);
		inner.getOwnedAttributes().add(name);
		new org.benchmarx.uml.core.UmlModelComparator().accept(expected, tool.getSourceModel());
	}

	/**
	 * <b>Test</b> for a roundtrip through nested packages: forward, then
	 * backward, then forward again must be stable. <br/>
	 * <b>Expect</b>: the final target equals the intermediate target. <br/>
	 * <b>Features</b>: roundtrip, nested packages
	 */
	@ParameterizedTest @MethodSource("tools")
	public void testRoundtripNestedPackages(BXTool<Model, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.getBuilder()
			.package_("model")
				.package_("sub")
					.klass("Inner").attribute("name", STRING(h)).endClass()
				.endPackage()
			.done()));
		String targetAfterForward = new org.benchmarx.java.core.JavaComparator().toString(tool.getTargetModel());

		// batch backward, then batch forward again
		if (tool instanceof org.benchmarx.examples.uml2java.implementations.handwritten.HandwrittenUml2Java h) {
			h.performBatchBackward();
			h.performBatchForward();
		} else {
			tool.performAndPropagateTargetEdit(() -> org.benchmarx.edit.IEdit.idleEdit());
			tool.performAndPropagateSourceEdit(() -> org.benchmarx.edit.IEdit.idleEdit());
		}
		String targetAfterRoundtrip = new org.benchmarx.java.core.JavaComparator().toString(tool.getTargetModel());
		org.junit.jupiter.api.Assertions.assertEquals(targetAfterForward, targetAfterRoundtrip);
	}

	// ------------------------------------------------------------------
	// expected-model helpers
	// ------------------------------------------------------------------

	private void assertJava(java.util.function.Consumer<CompilationUnit> content) {
		Java.JavaFactory jf = Java.JavaFactory.eINSTANCE;
		CompilationUnit expected = jf.createCompilationUnit();
		Java.PackageDeclaration pd = jf.createPackageDeclaration();
		pd.setName("model.sub");
		expected.setPackageDecl(pd);
		content.accept(expected);
		new org.benchmarx.java.core.JavaComparator().accept(expected, tool.getTargetModel());
	}

	private Java.ClassDeclaration klass(CompilationUnit unit, String name) {
		Java.JavaFactory jf = Java.JavaFactory.eINSTANCE;
		Java.ClassDeclaration c = jf.createClassDeclaration();
		c.setName(name);
		c.setVisibility(Visibility.PUBLIC);
		unit.getTypeDeclarations().add(c);
		return c;
	}

	private void nameProperty(Java.ClassDeclaration c) {
		Java.JavaFactory jf = Java.JavaFactory.eINSTANCE;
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
	}
}
