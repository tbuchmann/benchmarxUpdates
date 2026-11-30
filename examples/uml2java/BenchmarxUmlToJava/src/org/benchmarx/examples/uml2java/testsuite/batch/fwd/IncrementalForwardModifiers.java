package org.benchmarx.examples.uml2java.testsuite.batch.fwd;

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
 * Incremental forward tests for attribute modifier changes: readonly
 * (→ final), static, and default value (→ initializer).
 */
@ExtendWith(org.benchmarx.examples.uml2java.testsuite.BXToolParameterResolver.class)
public class IncrementalForwardModifiers extends UmlToJavaTestCase {

	public IncrementalForwardModifiers() {
	}

	public static Collection<BXTool<Model, CompilationUnit, Decisions>> tools() {
		return UmlToJavaTestCase.tools();
	}

	private java.util.function.Supplier<Uml.PrimitiveType> STRING(
			org.benchmarx.examples.uml2java.testsuite.UmlHelper h) {
		return () -> h.getBuilder().primitiveType("String");
	}

	/**
	 * <b>Test</b> for flipping an attribute to readonly incrementally. <br/>
	 * <b>Expect</b>: the field becomes final. <br/>
	 * <b>Features</b>: fwd, incr, modifier change
	 */
	@ParameterizedTest @MethodSource("tools")
	public void testFlipReadonly(BXTool<Model, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.getBuilder()
			.package_("model")
				.klass("Person").attribute("name", STRING(h)).endClass()
			.done()));
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.flipReadonly("Person", "name", true)));
		assertJava(java -> {
			Java.ClassDeclaration person = klass(java, "Person");
			person.getBodyDeclarations().add(field(true, false, null));
			person.getBodyDeclarations().add(getter());
		});
	}

	/**
	 * <b>Test</b> for flipping an attribute to static incrementally. <br/>
	 * <b>Expect</b>: the field becomes static. <br/>
	 * <b>Features</b>: fwd, incr, modifier change
	 */
	@ParameterizedTest @MethodSource("tools")
	public void testFlipStatic(BXTool<Model, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.getBuilder()
			.package_("model")
				.klass("Person").attribute("name", STRING(h)).endClass()
			.done()));
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.flipStatic("Person", "name", true)));
		assertJava(java -> {
			Java.ClassDeclaration person = klass(java, "Person");
			person.getBodyDeclarations().add(field(false, true, null));
			person.getBodyDeclarations().add(getter(true));
			person.getBodyDeclarations().add(setter(true));
		});
	}

	/**
	 * <b>Test</b> for setting a default value incrementally. <br/>
	 * <b>Expect</b>: the field gains the initializer. <br/>
	 * <b>Features</b>: fwd, incr, default value
	 */
	@ParameterizedTest @MethodSource("tools")
	public void testSetDefaultValue(BXTool<Model, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.getBuilder()
			.package_("model")
				.klass("Person").attribute("name", STRING(h)).endClass()
			.done()));
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.changeDefaultValue("Person", "name", "n/a")));
		assertJava(java -> {
			Java.ClassDeclaration person = klass(java, "Person");
			person.getBodyDeclarations().add(field(false, false, "n/a"));
			person.getBodyDeclarations().add(getter());
			person.getBodyDeclarations().add(setter());
		});
	}

	// ------------------------------------------------------------------
	// expected-model helpers
	// ------------------------------------------------------------------

	private void assertJava(java.util.function.Consumer<CompilationUnit> content) {
		Java.JavaFactory jf = Java.JavaFactory.eINSTANCE;
		CompilationUnit expected = jf.createCompilationUnit();
		Java.PackageDeclaration pd = jf.createPackageDeclaration();
		pd.setName("model");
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

	private Java.MethodDeclaration getter() {
		return getter(false);
	}

	private Java.MethodDeclaration getter(boolean isStatic) {
		Java.JavaFactory jf = Java.JavaFactory.eINSTANCE;
		Java.MethodDeclaration m = jf.createMethodDeclaration();
		m.setName("getName");
		m.setVisibility(Visibility.PUBLIC);
		m.setIsStatic(isStatic);
		Java.ClassOrInterfaceType t = jf.createClassOrInterfaceType();
		t.setName("String");
		m.setReturnType(t);
		Java.Block b = jf.createBlock();
		Java.ReturnStatement r = jf.createReturnStatement();
		Java.NameExpression n = jf.createNameExpression();
		n.setIdentifier("name");
		r.setExpression(n);
		b.getStatements().add(r);
		m.setBody(b);
		return m;
	}

	private Java.MethodDeclaration setter() {
		return setter(false);
	}

	private Java.MethodDeclaration setter(boolean isStatic) {
		Java.JavaFactory jf = Java.JavaFactory.eINSTANCE;
		Java.MethodDeclaration m = jf.createMethodDeclaration();
		m.setName("setName");
		m.setVisibility(Visibility.PUBLIC);
		m.setIsStatic(isStatic);
		m.setReturnType(jf.createVoidType());
		Java.SingleVariableDeclaration p = jf.createSingleVariableDeclaration();
		p.setName("name");
		Java.ClassOrInterfaceType t = jf.createClassOrInterfaceType();
		t.setName("String");
		p.setType(t);
		m.getParameters().add(p);
		m.setBody(jf.createBlock());
		return m;
	}

	private Java.FieldDeclaration field(boolean isFinal, boolean isStatic, String defaultValue) {
		Java.JavaFactory jf = Java.JavaFactory.eINSTANCE;
		Java.FieldDeclaration f = jf.createFieldDeclaration();
		f.setVisibility(Visibility.PRIVATE);
		f.setIsFinal(isFinal);
		f.setIsStatic(isStatic);
		Java.ClassOrInterfaceType t = jf.createClassOrInterfaceType();
		t.setName("String");
		f.setType(t);
		Java.VariableDeclarationFragment frag = jf.createVariableDeclarationFragment();
		frag.setName("name");
		if (defaultValue != null) {
			Java.StringLiteral lit = jf.createStringLiteral();
			lit.setValue(defaultValue);
			frag.setInitializer(lit);
		}
		f.getFragments().add(frag);
		return f;
	}
}
