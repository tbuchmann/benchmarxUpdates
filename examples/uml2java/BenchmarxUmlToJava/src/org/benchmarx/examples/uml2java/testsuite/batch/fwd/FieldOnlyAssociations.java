package org.benchmarx.examples.uml2java.testsuite.batch.fwd;

import java.util.Collection;

import org.benchmarx.BXTool;
import org.benchmarx.examples.uml2java.testsuite.Decisions;
import org.benchmarx.examples.uml2java.testsuite.UmlToJavaTestCase;
import org.benchmarx.uml.core.UmlModelBuilder;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import Uml.AggregationKind;
import Uml.Model;
import Java.CompilationUnit;
import Java.Visibility;

/**
 * Tests the {@link Decisions#PREFER_FIELD_ONLY_ASSOCIATIONS} decision: when
 * enabled, association ends map to bare public fields instead of private
 * fields + accessors.
 */
@ExtendWith(org.benchmarx.examples.uml2java.testsuite.BXToolParameterResolver.class)
public class FieldOnlyAssociations extends UmlToJavaTestCase {

	public FieldOnlyAssociations() {
	}

	public static Collection<BXTool<Model, CompilationUnit, Decisions>> tools() {
		return UmlToJavaTestCase.tools();
	}

	private java.util.function.Supplier<Uml.PrimitiveType> STRING(
			org.benchmarx.examples.uml2java.testsuite.UmlHelper h) {
		return () -> h.getBuilder().primitiveType("String");
	}

	/**
	 * <b>Test</b> for the field-only association encoding. <br/>
	 * <b>Expect</b>: each navigable end becomes a single public field without
	 * accessors. <br/>
	 * <b>Features</b>: fwd, batch, decision
	 */
	@ParameterizedTest @MethodSource("tools")
	public void testFieldOnlyEncoding(BXTool<Model, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		util.configure().makeDecision(Decisions.PREFER_FIELD_ONLY_ASSOCIATIONS, true);
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.getBuilder()
			.package_("model")
				.klass("Person").attribute("name", STRING(h)).endClass()
				.klass("Company").attribute("name", STRING(h)).endClass()
			.done()));
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.addAssociation(
				UmlModelBuilder.end("Person", "employer", 0, 1, AggregationKind.NONE),
				UmlModelBuilder.end("Company", "employees", 0, -1, AggregationKind.NONE))));
		assertJava(java -> {
			Java.JavaFactory jf = Java.JavaFactory.eINSTANCE;
			Java.ClassDeclaration person = klass(java, "Person");
			person.getBodyDeclarations().add(publicField(jf, "name", "String"));
			person.getBodyDeclarations().add(publicNullableField(jf, "employer", "Company"));
			Java.ClassDeclaration company = klass(java, "Company");
			company.getBodyDeclarations().add(publicField(jf, "name", "String"));
			company.getBodyDeclarations().add(publicListField(jf, "employees", "Person"));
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

	private Java.FieldDeclaration publicNullableField(Java.JavaFactory jf, String name, String typeName) {
		Java.FieldDeclaration f = publicField(jf, name, typeName);
		Java.Annotation a = jf.createAnnotation();
		Java.ClassOrInterfaceType nt = jf.createClassOrInterfaceType();
		nt.setName("Nullable");
		a.setType(nt);
		f.getAnnotations().add(a);
		return f;
	}

	private Java.FieldDeclaration publicField(Java.JavaFactory jf, String name, String typeName) {
		Java.FieldDeclaration f = jf.createFieldDeclaration();
		f.setVisibility(Visibility.PUBLIC);
		Java.ClassOrInterfaceType t = jf.createClassOrInterfaceType();
		t.setName(typeName);
		f.setType(t);
		Java.VariableDeclarationFragment frag = jf.createVariableDeclarationFragment();
		frag.setName(name);
		f.getFragments().add(frag);
		return f;
	}

	private Java.FieldDeclaration publicListField(Java.JavaFactory jf, String name, String element) {
		Java.FieldDeclaration f = jf.createFieldDeclaration();
		f.setVisibility(Visibility.PUBLIC);
		Java.ClassOrInterfaceType list = jf.createClassOrInterfaceType();
		list.setName("List");
		Java.TypeArgument arg = jf.createTypeArgument();
		arg.setWildcard(Java.WildcardKind.NONE);
		Java.ClassOrInterfaceType el = jf.createClassOrInterfaceType();
		el.setName(element);
		arg.setBound(el);
		list.getTypeArguments().add(arg);
		f.setType(list);
		Java.VariableDeclarationFragment frag = jf.createVariableDeclarationFragment();
		frag.setName(name);
		f.getFragments().add(frag);
		return f;
	}
}
