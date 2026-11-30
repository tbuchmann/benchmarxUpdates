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
import Uml.UmlFactory;
import Java.CompilationUnit;
import Java.Visibility;

/**
 * Bound fixtures: every non-default multiplicity combination (2..4, 1..*,
 * 3..*, 1..3, 0..2) round-trips through forward and backward via the
 * @Min/@Max annotation encoding. Expected Java models are hand-written;
 * backward expectations are hand-written UML.
 */
@ExtendWith(org.benchmarx.examples.uml2java.testsuite.BXToolParameterResolver.class)
public class BoundFixtures extends UmlToJavaTestCase {

	public BoundFixtures() {
	}

	public static Collection<BXTool<Model, CompilationUnit, Decisions>> tools() {
		return UmlToJavaTestCase.tools();
	}

	/**
	 * Forward: one class carrying one attribute per bound combination.
	 * Expected Java: List<T> fields with @Min/@Max as encoded.
	 */
	@ParameterizedTest @MethodSource("tools")
	public void testForwardBounds(BXTool<Model, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.getBuilder()
			.package_("model")
				.klass("Holder")
					.attribute("twoToFour", () -> h.getBuilder().primitiveType("String")).mult(2, 4)
					.attribute("oneToStar", () -> h.getBuilder().primitiveType("String")).mult(1, -1)
					.attribute("threeToStar", () -> h.getBuilder().primitiveType("String")).mult(3, -1)
					.attribute("oneToThree", () -> h.getBuilder().primitiveType("String")).mult(1, 3)
					.attribute("zeroToTwo", () -> h.getBuilder().primitiveType("String")).mult(0, 2)
				.endClass()
			.done()));
		assertJava(java -> {
			Java.JavaFactory jf = Java.JavaFactory.eINSTANCE;
			Java.ClassDeclaration c = klass(java, "Holder");
			// 2..4 -> List + Min(2) + Max(4)
			addMulti(c, jf, "twoToFour", 2, 4);
			// 1..* -> List + Min(1)
			addMulti(c, jf, "oneToStar", 1, -1);
			// 3..* -> List + Min(3)
			addMulti(c, jf, "threeToStar", 3, -1);
			// 1..3 -> List + Min(1) + Max(3)
			addMulti(c, jf, "oneToThree", 1, 3);
			// 0..2 -> List + Max(2)
			addMulti(c, jf, "zeroToTwo", 0, 2);
		});
	}

	/**
	 * Backward: a class with List fields carrying @Min/@Max in every
	 * combination; expected UML restores the exact bounds.
	 */
	@ParameterizedTest @MethodSource("tools")
	public void testBackwardBounds(BXTool<Model, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.getBuilder()
			.package_("model")
				.klass("Holder").attribute("name", () -> h.getBuilder().primitiveType("String")).endClass()
			.done()));
		tool.performAndPropagateTargetEdit(helperJava.edit(unit -> {
			Java.JavaFactory jf = Java.JavaFactory.eINSTANCE;
			Java.ClassDeclaration c = (Java.ClassDeclaration) unit.getTypeDeclarations().get(0);
			addBoundedProperty(c, jf, "twoToFour", 2, 4);
			addBoundedProperty(c, jf, "oneToStar", 1, -1);
			addBoundedProperty(c, jf, "threeToStar", 3, -1);
			addBoundedProperty(c, jf, "oneToThree", 1, 3);
			addBoundedProperty(c, jf, "zeroToTwo", 0, 2);
		}));
		// expected UML: exact bounds restored
		org.benchmarx.uml.core.UmlModelComparator cmp = new org.benchmarx.uml.core.UmlModelComparator();
		Uml.Model expected = UmlFactory.eINSTANCE.createModel();
		expected.setName("UmlModel");
		Uml.Package pkg = UmlFactory.eINSTANCE.createPackage();
		pkg.setName("model");
		expected.getNestedPackages().add(pkg);
		Uml.Package primitives = UmlFactory.eINSTANCE.createPackage();
		primitives.setName("PrimitiveTypes");
		Uml.PrimitiveType string = UmlFactory.eINSTANCE.createPrimitiveType();
		string.setName("String");
		primitives.getPackagedElements().add(string);
		expected.getNestedPackages().add(primitives);
		Uml.Class holder = UmlFactory.eINSTANCE.createClass();
		holder.setName("Holder");
		holder.setVisibility(Uml.VisibilityKind.PUBLIC);
		pkg.getPackagedElements().add(holder);
		addProp(holder, "name", string, 1, 1);
		addWritableProp(holder, "twoToFour", string, 2, 4);
		addWritableProp(holder, "oneToStar", string, 1, -1);
		addWritableProp(holder, "threeToStar", string, 3, -1);
		addWritableProp(holder, "oneToThree", string, 1, 3);
		addWritableProp(holder, "zeroToTwo", string, 0, 2);
		cmp.accept(expected, tool.getSourceModel());
	}

	/** Writable property (has accessors -> not read-only). */
	private void addWritableProp(Uml.Class owner, String name, Uml.Type type, int lower, int upper) {
		Uml.Property p = addProp(owner, name, type, lower, upper);
		p.setIsReadOnly(false);
	}

	/** Adds a bounded List property with accessors to the Java class. */
	private void addBoundedProperty(Java.ClassDeclaration c, Java.JavaFactory jf, String name, int min, int max) {
		Java.FieldDeclaration field = listField(jf, name, "String", min, max);
		helperJava.addField(c, field);
		Java.MethodDeclaration getter = jf.createMethodDeclaration();
		getter.setName("get" + Character.toUpperCase(name.charAt(0)) + name.substring(1));
		getter.setVisibility(Visibility.PUBLIC);
		Java.ClassOrInterfaceType list = jf.createClassOrInterfaceType();
		list.setName("List");
		Java.TypeArgument arg = jf.createTypeArgument();
		arg.setWildcard(Java.WildcardKind.NONE);
		Java.ClassOrInterfaceType el = jf.createClassOrInterfaceType();
		el.setName("String");
		arg.setBound(el);
		list.getTypeArguments().add(arg);
		getter.setReturnType(list);
		Java.Block gb = jf.createBlock();
		Java.ReturnStatement gr = jf.createReturnStatement();
		Java.NameExpression gn = jf.createNameExpression();
		gn.setIdentifier(name);
		gr.setExpression(gn);
		gb.getStatements().add(gr);
		getter.setBody(gb);
		helperJava.addMethod(c, getter);
		for (String prefix : new String[]{"add", "remove"}) {
			Java.MethodDeclaration m = jf.createMethodDeclaration();
			m.setName(prefix + Character.toUpperCase(name.charAt(0)) + name.substring(1));
			m.setVisibility(Visibility.PUBLIC);
			m.setReturnType(jf.createVoidType());
			Java.SingleVariableDeclaration p = jf.createSingleVariableDeclaration();
			p.setName(name);
			Java.ClassOrInterfaceType pt = jf.createClassOrInterfaceType();
			pt.setName("String");
			p.setType(pt);
			m.getParameters().add(p);
			m.setBody(jf.createBlock());
			helperJava.addMethod(c, m);
		}
	}

	private Uml.Property addProp(Uml.Class owner, String name, Uml.Type type, int lower, int upper) {
		Uml.Property p = Uml.UmlFactory.eINSTANCE.createProperty();
		p.setName(name);
		p.setVisibility(Uml.VisibilityKind.PUBLIC);
		p.setLower(lower);
		p.setUpper(upper);
		p.setType(type);
		owner.getOwnedAttributes().add(p);
		return p;
	}

	// ------------------------------------------------------------------
	// expected Java field helpers
	// ------------------------------------------------------------------

	private Java.ClassDeclaration klass(CompilationUnit unit, String name) {
		Java.JavaFactory jf = Java.JavaFactory.eINSTANCE;
		Java.ClassDeclaration c = jf.createClassDeclaration();
		c.setName(name);
		c.setVisibility(Visibility.PUBLIC);
		unit.getTypeDeclarations().add(c);
		return c;
	}

	private Java.FieldDeclaration listField(Java.JavaFactory jf, String name, String element, int min, int max) {
		Java.FieldDeclaration f = jf.createFieldDeclaration();
		f.setVisibility(Visibility.PRIVATE);
		Java.ClassOrInterfaceType list = jf.createClassOrInterfaceType();
		list.setName("List");
		Java.TypeArgument arg = jf.createTypeArgument();
		arg.setWildcard(Java.WildcardKind.NONE);
		Java.ClassOrInterfaceType el = jf.createClassOrInterfaceType();
		el.setName(element);
		arg.setBound(el);
		list.getTypeArguments().add(arg);
		f.setType(list);
		if (min != 0) {
			Java.Annotation minA = jf.createAnnotation();
			Java.ClassOrInterfaceType minT = jf.createClassOrInterfaceType();
			minT.setName("Min");
			minA.setType(minT);
			Java.AnnotationValuePair vp = jf.createAnnotationValuePair();
			vp.setName("value");
			Java.NumberLiteral lit = jf.createNumberLiteral();
			lit.setToken(String.valueOf(min));
			vp.setValue(lit);
			minA.getValues().add(vp);
			f.getAnnotations().add(minA);
		}
		if (max != -1) {
			Java.Annotation maxA = jf.createAnnotation();
			Java.ClassOrInterfaceType maxT = jf.createClassOrInterfaceType();
			maxT.setName("Max");
			maxA.setType(maxT);
			Java.AnnotationValuePair vp = jf.createAnnotationValuePair();
			vp.setName("value");
			Java.NumberLiteral lit = jf.createNumberLiteral();
			lit.setToken(String.valueOf(max));
			vp.setValue(lit);
			maxA.getValues().add(vp);
			f.getAnnotations().add(maxA);
		}
		Java.VariableDeclarationFragment frag = jf.createVariableDeclarationFragment();
		frag.setName(name);
		f.getFragments().add(frag);
		return f;
	}

	/** List field with bounds + getter + add + remove accessors. */
	private void addMulti(Java.ClassDeclaration c, Java.JavaFactory jf, String name, int min, int max) {
		c.getBodyDeclarations().add(listField(jf, name, "String", min, max));
		Java.MethodDeclaration getter = jf.createMethodDeclaration();
		getter.setName("get" + Character.toUpperCase(name.charAt(0)) + name.substring(1));
		getter.setVisibility(Visibility.PUBLIC);
		Java.ClassOrInterfaceType list = jf.createClassOrInterfaceType();
		list.setName("List");
		Java.TypeArgument arg = jf.createTypeArgument();
		arg.setWildcard(Java.WildcardKind.NONE);
		Java.ClassOrInterfaceType el = jf.createClassOrInterfaceType();
		el.setName("String");
		arg.setBound(el);
		list.getTypeArguments().add(arg);
		getter.setReturnType(list);
		Java.Block gb = jf.createBlock();
		Java.ReturnStatement gr = jf.createReturnStatement();
		Java.NameExpression gn = jf.createNameExpression();
		gn.setIdentifier(name);
		gr.setExpression(gn);
		gb.getStatements().add(gr);
		getter.setBody(gb);
		c.getBodyDeclarations().add(getter);
		for (String prefix : new String[]{"add", "remove"}) {
			Java.MethodDeclaration m = jf.createMethodDeclaration();
			m.setName(prefix + Character.toUpperCase(name.charAt(0)) + name.substring(1));
			m.setVisibility(Visibility.PUBLIC);
			m.setReturnType(jf.createVoidType());
			Java.SingleVariableDeclaration p = jf.createSingleVariableDeclaration();
			p.setName(name);
			Java.ClassOrInterfaceType pt = jf.createClassOrInterfaceType();
			pt.setName("String");
			p.setType(pt);
			m.getParameters().add(p);
			m.setBody(jf.createBlock());
			c.getBodyDeclarations().add(m);
		}
	}

	private void assertJava(java.util.function.Consumer<CompilationUnit> content) {
		Java.JavaFactory jf = Java.JavaFactory.eINSTANCE;
		CompilationUnit expected = jf.createCompilationUnit();
		Java.PackageDeclaration pd = jf.createPackageDeclaration();
		pd.setName("model");
		expected.setPackageDecl(pd);
		content.accept(expected);
		new org.benchmarx.java.core.JavaComparator().accept(expected, tool.getTargetModel());
	}
}
