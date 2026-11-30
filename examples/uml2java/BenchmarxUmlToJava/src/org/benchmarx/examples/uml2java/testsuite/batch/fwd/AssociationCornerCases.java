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
 * Association corner cases: multiple associations between the same pair of
 * classes, and non-navigable ends (which produce no Java member).
 */
@ExtendWith(org.benchmarx.examples.uml2java.testsuite.BXToolParameterResolver.class)
public class AssociationCornerCases extends UmlToJavaTestCase {

	public AssociationCornerCases() {
	}

	public static Collection<BXTool<Model, CompilationUnit, Decisions>> tools() {
		return UmlToJavaTestCase.tools();
	}

	private java.util.function.Supplier<Uml.PrimitiveType> STRING(
			org.benchmarx.examples.uml2java.testsuite.UmlHelper h) {
		return () -> h.getBuilder().primitiveType("String");
	}

	/**
	 * <b>Test</b> for two associations between the same pair of classes. <br/>
	 * <b>Expect</b>: both pairs of ends become fields + accessors. <br/>
	 * <b>Features</b>: fwd, batch, associations
	 */
	@ParameterizedTest @MethodSource("tools")
	public void testMultipleAssociationsBetweenSameClasses(BXTool<Model, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.getBuilder()
			.package_("model")
				.klass("Person").attribute("name", STRING(h)).endClass()
				.klass("Company").attribute("name", STRING(h)).endClass()
			.done()));
		tool.performAndPropagateSourceEdit(srcEdit(h -> {
			h.addAssociation(
					UmlModelBuilder.end("Person", "employer", 0, 1, AggregationKind.NONE),
					UmlModelBuilder.end("Company", "employees", 0, -1, AggregationKind.NONE));
			h.addAssociation(
					UmlModelBuilder.end("Person", "formerEmployers", 0, -1, AggregationKind.NONE),
					UmlModelBuilder.end("Company", "formerEmployees", 0, -1, AggregationKind.NONE));
		}));
		assertJava(java -> {
			Java.ClassDeclaration person = klass(java, "Person");
			nameProperty(person);
			addEnd(person, "employer", "Company", false);
			addMultiEnd(person, "formerEmployers", "Company");
			Java.ClassDeclaration company = klass(java, "Company");
			nameProperty(company);
			addMultiEnd(company, "employees", "Person");
			addMultiEnd(company, "formerEmployees", "Person");
		});
	}

	/**
	 * <b>Test</b> for a non-navigable end: it produces no Java member; only
	 * the navigable opposite end is rendered. <br/>
	 * <b>Expect</b>: only the navigable side's field + accessors exist. <br/>
	 * <b>Features</b>: fwd, batch, non-navigable ends
	 */
	@ParameterizedTest @MethodSource("tools")
	public void testNonNavigableEnd(BXTool<Model, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.getBuilder()
			.package_("model")
				.klass("Person").attribute("name", STRING(h)).endClass()
				.klass("Company").attribute("name", STRING(h)).endClass()
			.done()));
		// navigable end 'employer' on Person; opposite end is non-navigable
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.getBuilder().package_("model")
			.association(
					UmlModelBuilder.end("Person", "employer", 0, 1, AggregationKind.NONE),
					UmlModelBuilder.end("Company", null, 0, -1, AggregationKind.NONE, false))
			.done()));
		assertJava(java -> {
			Java.ClassDeclaration person = klass(java, "Person");
			nameProperty(person);
			addEnd(person, "employer", "Company", false);
			Java.ClassDeclaration company = klass(java, "Company");
			nameProperty(company);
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

	private void nameProperty(Java.ClassDeclaration c) {
		c.getBodyDeclarations().add(field("name", "String", false, false));
		c.getBodyDeclarations().add(getter("name", "String", false));
		c.getBodyDeclarations().add(mutator("setName", "name", "String", false));
	}

	private Java.FieldDeclaration field(String name, String typeName, boolean nullable, boolean isStatic) {
		Java.JavaFactory jf = Java.JavaFactory.eINSTANCE;
		Java.FieldDeclaration f = jf.createFieldDeclaration();
		f.setVisibility(Visibility.PRIVATE);
		f.setIsStatic(isStatic);
		Java.ClassOrInterfaceType t = jf.createClassOrInterfaceType();
		t.setName(typeName);
		f.setType(t);
		if (nullable) {
			Java.Annotation a = jf.createAnnotation();
			Java.ClassOrInterfaceType nt = jf.createClassOrInterfaceType();
			nt.setName("Nullable");
			a.setType(nt);
			f.getAnnotations().add(a);
		}
		Java.VariableDeclarationFragment frag = jf.createVariableDeclarationFragment();
		frag.setName(name);
		f.getFragments().add(frag);
		return f;
	}

	private Java.MethodDeclaration getter(String name, String typeName, boolean isStatic) {
		Java.JavaFactory jf = Java.JavaFactory.eINSTANCE;
		Java.MethodDeclaration m = jf.createMethodDeclaration();
		m.setName("get" + Character.toUpperCase(name.charAt(0)) + name.substring(1));
		m.setVisibility(Visibility.PUBLIC);
		m.setIsStatic(isStatic);
		Java.ClassOrInterfaceType t = jf.createClassOrInterfaceType();
		t.setName(typeName);
		m.setReturnType(t);
		Java.Block b = jf.createBlock();
		Java.ReturnStatement r = jf.createReturnStatement();
		Java.NameExpression n = jf.createNameExpression();
		n.setIdentifier(name);
		r.setExpression(n);
		b.getStatements().add(r);
		m.setBody(b);
		return m;
	}

	private Java.MethodDeclaration mutator(String methodName, String paramName, String typeName, boolean isStatic) {
		Java.JavaFactory jf = Java.JavaFactory.eINSTANCE;
		Java.MethodDeclaration m = jf.createMethodDeclaration();
		m.setName(methodName);
		m.setVisibility(Visibility.PUBLIC);
		m.setIsStatic(isStatic);
		m.setReturnType(jf.createVoidType());
		Java.SingleVariableDeclaration p = jf.createSingleVariableDeclaration();
		p.setName(paramName);
		Java.ClassOrInterfaceType t = jf.createClassOrInterfaceType();
		t.setName(typeName);
		p.setType(t);
		m.getParameters().add(p);
		m.setBody(jf.createBlock());
		return m;
	}

	private Java.ClassOrInterfaceType listType(String element) {
		Java.JavaFactory jf = Java.JavaFactory.eINSTANCE;
		Java.ClassOrInterfaceType list = jf.createClassOrInterfaceType();
		list.setName("List");
		Java.TypeArgument arg = jf.createTypeArgument();
		arg.setWildcard(Java.WildcardKind.NONE);
		Java.ClassOrInterfaceType el = jf.createClassOrInterfaceType();
		el.setName(element);
		arg.setBound(el);
		list.getTypeArguments().add(arg);
		return list;
	}

	private Java.ClassOrInterfaceType refType(String name) {
		Java.JavaFactory jf = Java.JavaFactory.eINSTANCE;
		Java.ClassOrInterfaceType t = jf.createClassOrInterfaceType();
		t.setName(name);
		return t;
	}

	/** Adds field + getter + setter for a single-valued end (with @Nullable). */
	private void addEnd(Java.ClassDeclaration c, String endName, String endType, boolean multi) {
		c.getBodyDeclarations().add(field(endName, endType, true, false));
		c.getBodyDeclarations().add(getter(endName, endType, false));
		c.getBodyDeclarations().add(mutator("set" + capitalize(endName), endName, endType, false));
	}

	/** Adds field + getter + add/remove for a multi-valued end. */
	private void addMultiEnd(Java.ClassDeclaration c, String endName, String endType) {
		Java.JavaFactory jf = Java.JavaFactory.eINSTANCE;
		Java.FieldDeclaration field = jf.createFieldDeclaration();
		field.setVisibility(Visibility.PRIVATE);
		field.setType(listType(endType));
		Java.VariableDeclarationFragment frag = jf.createVariableDeclarationFragment();
		frag.setName(endName);
		field.getFragments().add(frag);
		c.getBodyDeclarations().add(field);

		Java.MethodDeclaration getter = jf.createMethodDeclaration();
		getter.setName("get" + capitalize(endName));
		getter.setVisibility(Visibility.PUBLIC);
		getter.setReturnType(listType(endType));
		Java.Block gb = jf.createBlock();
		Java.ReturnStatement gr = jf.createReturnStatement();
		Java.NameExpression gn = jf.createNameExpression();
		gn.setIdentifier(endName);
		gr.setExpression(gn);
		gb.getStatements().add(gr);
		getter.setBody(gb);
		c.getBodyDeclarations().add(getter);

		Java.MethodDeclaration add = jf.createMethodDeclaration();
		add.setName("add" + capitalize(endName));
		add.setVisibility(Visibility.PUBLIC);
		add.setReturnType(jf.createVoidType());
		Java.SingleVariableDeclaration ap = jf.createSingleVariableDeclaration();
		ap.setName(singularize(endName));
		ap.setType(refType(endType));
		add.getParameters().add(ap);
		add.setBody(jf.createBlock());
		c.getBodyDeclarations().add(add);

		Java.MethodDeclaration remove = jf.createMethodDeclaration();
		remove.setName("remove" + capitalize(endName));
		remove.setVisibility(Visibility.PUBLIC);
		remove.setReturnType(jf.createVoidType());
		Java.SingleVariableDeclaration rp = jf.createSingleVariableDeclaration();
		rp.setName(singularize(endName));
		rp.setType(refType(endType));
		remove.getParameters().add(rp);
		remove.setBody(jf.createBlock());
		c.getBodyDeclarations().add(remove);
	}

	private String capitalize(String s) {
		return Character.toUpperCase(s.charAt(0)) + s.substring(1);
	}

	private String singularize(String name) {
		if (name.endsWith("ies")) return name.substring(0, name.length() - 3) + "y";
		if (name.endsWith("ses")) return name.substring(0, name.length() - 2);
		if (name.endsWith("s") && !name.endsWith("ss")) return name.substring(0, name.length() - 1);
		return name;
	}
}
