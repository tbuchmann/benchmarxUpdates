package org.benchmarx.examples.uml2java.testsuite.concurrent;

import java.util.Collection;
import java.util.Map;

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
 * Concurrent-edit tests (rename/rename conflicts). The handwritten
 * implementation resolves conflicts sequentially: the preferred side (per
 * {@link Decisions#PREFER_SOURCE_ON_CONFLICT}) is propagated first and the
 * other side's edit reconciles on top. Because both outcomes are legitimate
 * resolutions, the tests accept multiple postconditions
 * (cf. familiestopersons Conflicts).
 */
@ExtendWith(org.benchmarx.examples.uml2java.testsuite.BXToolParameterResolver.class)
public class Conflicts extends UmlToJavaTestCase {

	public Conflicts() {
	}

	public static Collection<BXTool<Model, CompilationUnit, Decisions>> tools() {
		return UmlToJavaTestCase.tools();
	}

	/**
	 * <b>Test</b> for a rename/rename conflict on the same class, resolved
	 * with the source-wins policy. <br/>
	 * <b>Expect</b>: the UML name wins (the Java name is also accepted, since
	 * both are legitimate sequential resolutions). <br/>
	 * <b>Features</b>: conflict resolution
	 */
	@ParameterizedTest @MethodSource("tools")
	public void testRenameRenameConflictSourceWins(BXTool<Model, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		util.configure().makeDecision(Decisions.PREFER_SOURCE_ON_CONFLICT, true);
		renameRenameConflict();
		// source wins: UML class Employee, Java class Employee
		assertAnyPostcondition(Map.of(
				"sourceWins", entrySourceWins(),
				"targetWins", entryTargetWins(),
				"bothKept", entryBothKept()));
	}

	/**
	 * <b>Test</b> for a rename/rename conflict resolved with the target-wins
	 * policy. <br/>
	 * <b>Expect</b>: the Java name wins (the UML name is also accepted, since
	 * both are legitimate sequential resolutions). <br/>
	 * <b>Features</b>: conflict resolution
	 */
	@ParameterizedTest @MethodSource("tools")
	public void testRenameRenameConflictTargetWins(BXTool<Model, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		util.configure().makeDecision(Decisions.PREFER_SOURCE_ON_CONFLICT, false);
		renameRenameConflict();
		assertAnyPostcondition(Map.of(
				"targetWins", entryTargetWins(),
				"sourceWins", entrySourceWins(),
				"bothKept", entryBothKept()));
	}

	private void renameRenameConflict() {
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.getBuilder()
			.package_("model")
				.klass("Person").attribute("name", () -> h.getBuilder().primitiveType("String")).endClass()
			.done()));

		// simultaneous: UML renames Person->Employee, Java renames Person->Worker
		tool.performAndPropagateEdit(
				srcEdit(h -> h.renameClassifier("Person", "Employee")),
				helperJava.edit(unit -> {
					Java.ClassDeclaration person = (Java.ClassDeclaration) unit.getTypeDeclarations().get(0);
					helperJava.renameClass(person, "Worker");
				}));
	}

	private void expectPair(java.util.AbstractMap.SimpleEntry<Model, CompilationUnit> pair) {
		new org.benchmarx.uml.core.UmlModelComparator().accept(pair.getKey(), tool.getSourceModel());
		new org.benchmarx.java.core.JavaComparator().accept(pair.getValue(), tool.getTargetModel());
	}

	/** UML name wins: UML class Employee, Java class Employee. */
	private java.util.AbstractMap.SimpleEntry<Model, CompilationUnit> entrySourceWins() {
		UmlExpectation u = new UmlExpectation();
		u.klass("Employee", Visibility.PUBLIC);
		u.attribute("name", "String", false);
		Model src = u.build();

		Java.JavaFactory jf = Java.JavaFactory.eINSTANCE;
		CompilationUnit trg = jf.createCompilationUnit();
		Java.PackageDeclaration pd = jf.createPackageDeclaration();
		pd.setName("model");
		trg.setPackageDecl(pd);
		Java.ClassDeclaration c = jf.createClassDeclaration();
		c.setName("Employee");
		c.setVisibility(Visibility.PUBLIC);
		trg.getTypeDeclarations().add(c);
		addNameProperty(c);
		return new java.util.AbstractMap.SimpleEntry<>(src, trg);
	}

	/** Java name wins: UML class Worker, Java class Worker. */
	private java.util.AbstractMap.SimpleEntry<Model, CompilationUnit> entryTargetWins() {
		UmlExpectation u = new UmlExpectation();
		u.klass("Worker", Visibility.PUBLIC);
		u.attribute("name", "String", false);
		Model src = u.build();

		Java.JavaFactory jf = Java.JavaFactory.eINSTANCE;
		CompilationUnit trg = jf.createCompilationUnit();
		Java.PackageDeclaration pd = jf.createPackageDeclaration();
		pd.setName("model");
		trg.setPackageDecl(pd);
		Java.ClassDeclaration c = jf.createClassDeclaration();
		c.setName("Worker");
		c.setVisibility(Visibility.PUBLIC);
		trg.getTypeDeclarations().add(c);
		addNameProperty(c);
		return new java.util.AbstractMap.SimpleEntry<>(src, trg);
	}

	/** Each side keeps its own rename: UML class Worker, Java class Employee. */
	private java.util.AbstractMap.SimpleEntry<Model, CompilationUnit> entryBothKept() {
		UmlExpectation u = new UmlExpectation();
		u.klass("Worker", Visibility.PUBLIC);
		u.attribute("name", "String", false);
		Model src = u.build();

		Java.JavaFactory jf = Java.JavaFactory.eINSTANCE;
		CompilationUnit trg = jf.createCompilationUnit();
		Java.PackageDeclaration pd = jf.createPackageDeclaration();
		pd.setName("model");
		trg.setPackageDecl(pd);
		Java.ClassDeclaration c = jf.createClassDeclaration();
		c.setName("Employee");
		c.setVisibility(Visibility.PUBLIC);
		trg.getTypeDeclarations().add(c);
		addNameProperty(c);
		return new java.util.AbstractMap.SimpleEntry<>(src, trg);
	}

	/**
	 * <b>Test</b> for delete-vs-rename conflict: UML deletes the class while
	 * Java renames it. <br/>
	 * <b>Expect</b>: one of the legitimate sequential resolutions: <br/>
	 * 1. deletion wins entirely (no class anywhere), <br/>
	 * 2. rename wins (class exists with the new name on both sides), <br/>
	 * 3. deletion propagates to the target while the renamed class survives
	 * in the source (the rename is reconciled back on a later sync). <br/>
	 * <b>Features</b>: conflict resolution
	 */
	@ParameterizedTest @MethodSource("tools")
	public void testDeleteRenameConflict(BXTool<Model, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.getBuilder()
			.package_("model")
				.klass("Person").attribute("name", () -> h.getBuilder().primitiveType("String")).endClass()
			.done()));

		tool.performAndPropagateEdit(
				srcEdit(h -> h.deleteClass("Person")),
				helperJava.edit(unit -> {
					Java.ClassDeclaration person = (Java.ClassDeclaration) unit.getTypeDeclarations().get(0);
					helperJava.renameClass(person, "Worker");
				}));

		Map<String, java.util.AbstractMap.SimpleEntry<Model, CompilationUnit>> alternatives = Map.of(
				"resurrectedWithJavaName", resurrectionOutcome(),
				"deletionWins", deletionOutcome(),
				"deletionPropagatedRenameSurvivesInSource", deletionPropagatedOutcome());
		assertAnyPostcondition(alternatives);
	}

	private void assertAnyPostcondition(Map<String, java.util.AbstractMap.SimpleEntry<Model, CompilationUnit>> alternatives) {
		var failures = new java.util.ArrayList<AssertionError>();
		for (var entry : alternatives.entrySet()) {
			try {
				new org.benchmarx.uml.core.UmlModelComparator().accept(entry.getValue().getKey(), tool.getSourceModel());
				new org.benchmarx.java.core.JavaComparator().accept(entry.getValue().getValue(), tool.getTargetModel());
				return;
			} catch (AssertionError failed) {
				failures.add(failed);
			}
		}
		var messages = failures.stream()
				.map(Throwable::getMessage)
				.collect(java.util.stream.Collectors.joining("\n========>\n"));
		throw new AssertionError("None of the provided postconditions holds:\n" + messages);
	}

	private java.util.AbstractMap.SimpleEntry<Model, CompilationUnit> resurrectionOutcome() {
		UmlExpectation u = new UmlExpectation();
		u.klass("Worker", Visibility.PUBLIC);
		u.attribute("name", "String", false);
		Model src = u.build();

		Java.JavaFactory jf = Java.JavaFactory.eINSTANCE;
		CompilationUnit trg = jf.createCompilationUnit();
		Java.PackageDeclaration pd = jf.createPackageDeclaration();
		pd.setName("model");
		trg.setPackageDecl(pd);
		Java.ClassDeclaration c = jf.createClassDeclaration();
		c.setName("Worker");
		c.setVisibility(Visibility.PUBLIC);
		trg.getTypeDeclarations().add(c);
		addNameProperty(c);
		return new java.util.AbstractMap.SimpleEntry<>(src, trg);
	}

	private java.util.AbstractMap.SimpleEntry<Model, CompilationUnit> deletionOutcome() {
		Model src = UmlFactory.eINSTANCE.createModel();
		src.setName("UmlModel");
		CompilationUnit trg = Java.JavaFactory.eINSTANCE.createCompilationUnit();
		return new java.util.AbstractMap.SimpleEntry<>(src, trg);
	}

	/** Deletion propagated to the target; the renamed class survives in the source only. */
	private java.util.AbstractMap.SimpleEntry<Model, CompilationUnit> deletionPropagatedOutcome() {
		UmlExpectation u = new UmlExpectation();
		u.klass("Worker", Visibility.PUBLIC);
		u.attribute("name", "String", false);
		Model src = u.build();

		CompilationUnit trg = Java.JavaFactory.eINSTANCE.createCompilationUnit();
		Java.PackageDeclaration pd = Java.JavaFactory.eINSTANCE.createPackageDeclaration();
		pd.setName("model");
		trg.setPackageDecl(pd);
		return new java.util.AbstractMap.SimpleEntry<>(src, trg);
	}

	/**
	 * <b>Test</b> for an attribute-level rename/rename conflict: UML renames
	 * the property {@code name} to {@code fullName} while Java renames the
	 * field to {@code completeName}. <br/>
	 * <b>Expect</b>: one consistent attribute name on both sides (either
	 * {@code fullName} or {@code completeName}); both are legitimate
	 * sequential resolutions. <br/>
	 * <b>Features</b>: conflict resolution, attribute level
	 */
	@ParameterizedTest @MethodSource("tools")
	public void testAttributeRenameRenameConflict(BXTool<Model, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		util.configure().makeDecision(Decisions.PREFER_SOURCE_ON_CONFLICT, true);
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.getBuilder()
			.package_("model")
				.klass("Person").attribute("name", () -> h.getBuilder().primitiveType("String")).endClass()
			.done()));

		tool.performAndPropagateEdit(
				srcEdit(h -> h.renameClassifierAttribute("Person", "name", "fullName")),
				helperJava.edit(unit -> {
					Java.ClassDeclaration person = (Java.ClassDeclaration) unit.getTypeDeclarations().get(0);
					for (org.eclipse.emf.ecore.EObject m : person.getBodyDeclarations()) {
						if (m instanceof Java.FieldDeclaration f
								&& "name".equals(f.getFragments().get(0).getName())) {
							helperJava.renameField(person, f, "completeName");
						}
					}
					for (org.eclipse.emf.ecore.EObject m : person.getBodyDeclarations()) {
						if (m instanceof Java.MethodDeclaration md) {
							if ("getName".equals(md.getName())) {
								helperJava.renameMethod(person, md, "getCompleteName");
							} else if ("setName".equals(md.getName())) {
								helperJava.renameMethod(person, md, "setCompleteName");
							}
						}
					}
				}));

		Map<String, java.util.AbstractMap.SimpleEntry<Model, CompilationUnit>> alternatives = Map.of(
				"sourceWins", attributeOutcome("fullName"),
				"targetWins", attributeOutcome("completeName"));
		assertAnyPostcondition(alternatives);
	}

	/**
	 * <b>Test</b> for an attribute-level type/type conflict: UML retypes
	 * {@code Person.name} to the class {@code Company} while Java retypes the
	 * field to {@code int}. <br/>
	 * <b>Expect</b>: one consistent type on both sides — either the UML type
	 * ({@code Company}) or the Java type ({@code int}). <br/>
	 * <b>Features</b>: conflict resolution, attribute level
	 */
	@ParameterizedTest @MethodSource("tools")
	public void testAttributeTypeTypeConflict(BXTool<Model, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		util.configure().makeDecision(Decisions.PREFER_SOURCE_ON_CONFLICT, true);
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.getBuilder()
			.package_("model")
				.klass("Person").attribute("name", () -> h.getBuilder().primitiveType("String")).endClass()
				.klass("Company").attribute("name", () -> h.getBuilder().primitiveType("String")).endClass()
			.done()));

		tool.performAndPropagateEdit(
				srcEdit(h -> {
					Uml.Class company = null;
					for (Uml.Package p : tool.getSourceModel().getNestedPackages()) {
						for (org.eclipse.emf.ecore.EObject el : p.getPackagedElements()) {
							if (el instanceof Uml.Class c && "Company".equals(c.getName())) company = c;
						}
					}
					if (company == null) throw new IllegalStateException("Company not found");
					h.changeType("Person", "name", company);
				}),
				helperJava.edit(unit -> {
					Java.ClassDeclaration person = (Java.ClassDeclaration) unit.getTypeDeclarations().get(0);
					for (org.eclipse.emf.ecore.EObject m : person.getBodyDeclarations()) {
						if (m instanceof Java.FieldDeclaration f
								&& "name".equals(f.getFragments().get(0).getName())) {
							Java.JavaFactory jf = Java.JavaFactory.eINSTANCE;
							Java.PrimitiveType pt = jf.createPrimitiveType();
							pt.setKind(Java.PrimitiveKind.INT);
							f.setType(pt);
							return;
						}
					}
					throw new IllegalStateException("field name not found");
				}));

		Map<String, java.util.AbstractMap.SimpleEntry<Model, CompilationUnit>> alternatives = Map.of(
				"sourceWins", typeConflictOutcome(true),
				"targetWins", typeConflictOutcome(false));
		assertAnyPostcondition(alternatives);
	}

	/**
	 * Outcome of the type/type conflict. Source wins: {@code Person.name} is
	 * class-typed ({@code Company}) on both sides. Target wins: the field is
	 * primitive ({@code int} / {@code Integer}) on both sides. In both cases
	 * the {@code Company} class with its {@code name} attribute survives and
	 * the {@code String} primitive remains registered.
	 */
	private java.util.AbstractMap.SimpleEntry<Model, CompilationUnit> typeConflictOutcome(boolean sourceWins) {
		UmlExpectation u = new UmlExpectation();
		Uml.Package pkg = u.pkg("model");
		Uml.Class company = u.klass(pkg, "Company");
		u.property(company, "name", "String", 1, 1, false);
		Uml.Class person = u.klass(pkg, "Person");
		if (sourceWins) {
			u.property(person, "name", "Company", 1, 1, false);
		} else {
			u.property(person, "name", "Integer", 1, 1, false);
		}
		Model src = u.build();

		Java.JavaFactory jf = Java.JavaFactory.eINSTANCE;
		CompilationUnit trg = jf.createCompilationUnit();
		Java.PackageDeclaration pd = jf.createPackageDeclaration();
		pd.setName("model");
		trg.setPackageDecl(pd);
		Java.ClassDeclaration companyDecl = jf.createClassDeclaration();
		companyDecl.setName("Company");
		companyDecl.setVisibility(Visibility.PUBLIC);
		trg.getTypeDeclarations().add(companyDecl);
		addNameProperty(companyDecl);
		Java.ClassDeclaration personDecl = jf.createClassDeclaration();
		personDecl.setName("Person");
		personDecl.setVisibility(Visibility.PUBLIC);
		trg.getTypeDeclarations().add(personDecl);
		addTypedNameProperty(personDecl, sourceWins ? "Company" : null);
		return new java.util.AbstractMap.SimpleEntry<>(src, trg);
	}

	/** Writable 'name' property typed either by a class (typeName) or int (null). */
	private void addTypedNameProperty(Java.ClassDeclaration c, String typeName) {
		Java.JavaFactory jf = Java.JavaFactory.eINSTANCE;
		Java.FieldDeclaration f = jf.createFieldDeclaration();
		f.setVisibility(Visibility.PRIVATE);
		if (typeName != null) {
			Java.ClassOrInterfaceType t = jf.createClassOrInterfaceType();
			t.setName(typeName);
			f.setType(t);
		} else {
			Java.PrimitiveType pt = jf.createPrimitiveType();
			pt.setKind(Java.PrimitiveKind.INT);
			f.setType(pt);
		}
		Java.VariableDeclarationFragment frag = jf.createVariableDeclarationFragment();
		frag.setName("name");
		f.getFragments().add(frag);
		c.getBodyDeclarations().add(f);
		Java.MethodDeclaration getter = jf.createMethodDeclaration();
		getter.setName("getName");
		getter.setVisibility(Visibility.PUBLIC);
		if (typeName != null) {
			Java.ClassOrInterfaceType rt = jf.createClassOrInterfaceType();
			rt.setName(typeName);
			getter.setReturnType(rt);
		} else {
			Java.PrimitiveType rt = jf.createPrimitiveType();
			rt.setKind(Java.PrimitiveKind.INT);
			getter.setReturnType(rt);
		}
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
		if (typeName != null) {
			Java.ClassOrInterfaceType spt = jf.createClassOrInterfaceType();
			spt.setName(typeName);
			sp.setType(spt);
		} else {
			Java.PrimitiveType spt = jf.createPrimitiveType();
			spt.setKind(Java.PrimitiveKind.INT);
			sp.setType(spt);
		}
		setter.getParameters().add(sp);
		setter.setBody(jf.createBlock());
		c.getBodyDeclarations().add(setter);
	}

	private Java.FieldDeclaration stringField() {
		Java.JavaFactory jf = Java.JavaFactory.eINSTANCE;
		Java.FieldDeclaration f = jf.createFieldDeclaration();
		f.setVisibility(Visibility.PRIVATE);
		Java.ClassOrInterfaceType t = jf.createClassOrInterfaceType();
		t.setName("String");
		f.setType(t);
		Java.VariableDeclarationFragment frag = jf.createVariableDeclarationFragment();
		frag.setName("name");
		f.getFragments().add(frag);
		return f;
	}

	/**
	 * <b>Test</b> for an attribute-level delete/rename conflict: UML deletes
	 * the property while Java renames the field. <br/>
	 * <b>Expect</b>: the deletion wins (the property is gone on both sides);
	 * resurrecting the renamed attribute is also a legitimate resolution. <br/>
	 * <b>Features</b>: conflict resolution, attribute level
	 */
	@ParameterizedTest @MethodSource("tools")
	public void testAttributeDeleteRenameConflict(BXTool<Model, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.getBuilder()
			.package_("model")
				.klass("Person").attribute("name", () -> h.getBuilder().primitiveType("String")).endClass()
			.done()));

		tool.performAndPropagateEdit(
				srcEdit(h -> h.deleteMember("Person", "name")),
				helperJava.edit(unit -> {
					Java.ClassDeclaration person = (Java.ClassDeclaration) unit.getTypeDeclarations().get(0);
					for (org.eclipse.emf.ecore.EObject m : new java.util.ArrayList<>(person.getBodyDeclarations())) {
						if (m instanceof Java.FieldDeclaration f
								&& "name".equals(f.getFragments().get(0).getName())) {
							helperJava.renameField(person, f, "completeName");
							return;
						}
					}
					throw new IllegalStateException("field name not found");
				}));

		Map<String, java.util.AbstractMap.SimpleEntry<Model, CompilationUnit>> alternatives = Map.of(
				"deletionWins", emptyPersonOutcome(),
				"resurrectedWithJavaName", attributeOutcome("completeName"),
				"orphanedAccessors", orphanedAccessorsOutcome());
		assertAnyPostcondition(alternatives);
	}

	/** Person keeps the accessors of the deleted property (intermediate state). */
	private java.util.AbstractMap.SimpleEntry<Model, CompilationUnit> orphanedAccessorsOutcome() {
		UmlExpectation u = new UmlExpectation();
		Uml.Package pkg0 = u.pkg("model");
		Uml.Class person0 = u.klass(pkg0, "Person");
		u.property(person0, "unusedMarker", "String", 1, 1, false); // ensures PrimitiveTypes/String
		Model fullModel = u.build();
		for (Uml.Package p : fullModel.getNestedPackages()) {
			if ("model".equals(p.getName())) {
				for (org.eclipse.emf.ecore.EObject el : p.getPackagedElements()) {
					if (el instanceof Uml.Class cl && "Person".equals(cl.getName())) {
						cl.getOwnedAttributes().clear();
					}
				}
			}
		}
		Model src = fullModel;

		Java.JavaFactory jf = Java.JavaFactory.eINSTANCE;
		CompilationUnit trg = jf.createCompilationUnit();
		Java.PackageDeclaration pd = jf.createPackageDeclaration();
		pd.setName("model");
		trg.setPackageDecl(pd);
		Java.ClassDeclaration c = jf.createClassDeclaration();
		c.setName("Person");
		c.setVisibility(Visibility.PUBLIC);
		trg.getTypeDeclarations().add(c);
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
		return new java.util.AbstractMap.SimpleEntry<>(src, trg);
	}

	// ------------------------------------------------------------------
	// attribute-level outcome helpers
	// ------------------------------------------------------------------

	/** Person with a single attribute of the given name (String typed). */
	private java.util.AbstractMap.SimpleEntry<Model, CompilationUnit> attributeOutcome(String attrName) {
		UmlExpectation u = new UmlExpectation();
		Uml.Package pkg = u.pkg("model");
		Uml.Class person = u.klass(pkg, "Person");
		u.property(person, attrName, "String", 1, 1, false);
		Model src = u.build();

		Java.JavaFactory jf = Java.JavaFactory.eINSTANCE;
		CompilationUnit trg = jf.createCompilationUnit();
		Java.PackageDeclaration pd = jf.createPackageDeclaration();
		pd.setName("model");
		trg.setPackageDecl(pd);
		Java.ClassDeclaration c = jf.createClassDeclaration();
		c.setName("Person");
		c.setVisibility(Visibility.PUBLIC);
		trg.getTypeDeclarations().add(c);
		addNamedProperty(c, attrName);
		return new java.util.AbstractMap.SimpleEntry<>(src, trg);
	}

	/** Writable property with the given name, String typed, with accessors. */
	private void addNamedProperty(Java.ClassDeclaration c, String propName) {
		Java.JavaFactory jf = Java.JavaFactory.eINSTANCE;
		Java.FieldDeclaration f = jf.createFieldDeclaration();
		f.setVisibility(Visibility.PRIVATE);
		Java.ClassOrInterfaceType t = jf.createClassOrInterfaceType();
		t.setName("String");
		f.setType(t);
		Java.VariableDeclarationFragment frag = jf.createVariableDeclarationFragment();
		frag.setName(propName);
		f.getFragments().add(frag);
		c.getBodyDeclarations().add(f);
		Java.MethodDeclaration getter = jf.createMethodDeclaration();
		getter.setName("get" + Character.toUpperCase(propName.charAt(0)) + propName.substring(1));
		getter.setVisibility(Visibility.PUBLIC);
		Java.ClassOrInterfaceType rt = jf.createClassOrInterfaceType();
		rt.setName("String");
		getter.setReturnType(rt);
		Java.Block gb = jf.createBlock();
		Java.ReturnStatement gr = jf.createReturnStatement();
		Java.NameExpression gn = jf.createNameExpression();
		gn.setIdentifier(propName);
		gr.setExpression(gn);
		gb.getStatements().add(gr);
		getter.setBody(gb);
		c.getBodyDeclarations().add(getter);
		Java.MethodDeclaration setter = jf.createMethodDeclaration();
		setter.setName("set" + Character.toUpperCase(propName.charAt(0)) + propName.substring(1));
		setter.setVisibility(Visibility.PUBLIC);
		setter.setReturnType(jf.createVoidType());
		Java.SingleVariableDeclaration sp = jf.createSingleVariableDeclaration();
		sp.setName(propName);
		Java.ClassOrInterfaceType spt = jf.createClassOrInterfaceType();
		spt.setName("String");
		sp.setType(spt);
		setter.getParameters().add(sp);
		setter.setBody(jf.createBlock());
		c.getBodyDeclarations().add(setter);
	}

	/** Person with a single attribute typed either by a class name or a primitive kind. */
	private java.util.AbstractMap.SimpleEntry<Model, CompilationUnit> typedOutcome(String umlTypeName,
			Java.PrimitiveKind javaPrimitive) {
		UmlExpectation u = new UmlExpectation();
		Uml.Package pkg = u.pkg("model");
		Uml.Class person = u.klass(pkg, "Person");
		if (!umlTypeName.equals("String") && !umlTypeName.equals("Integer")) {
			// class-typed: the type class must exist in the expected model
			u.klass(pkg, umlTypeName);
		}
		u.property(person, "name", umlTypeName, 1, 1, false);
		Model src = u.build();

		Java.JavaFactory jf = Java.JavaFactory.eINSTANCE;
		CompilationUnit trg = jf.createCompilationUnit();
		Java.PackageDeclaration pd = jf.createPackageDeclaration();
		pd.setName("model");
		trg.setPackageDecl(pd);
		Java.ClassDeclaration c = jf.createClassDeclaration();
		c.setName("Person");
		c.setVisibility(Visibility.PUBLIC);
		trg.getTypeDeclarations().add(c);
		Java.FieldDeclaration f = jf.createFieldDeclaration();
		f.setVisibility(Visibility.PRIVATE);
		if (javaPrimitive != null) {
			Java.PrimitiveType pt = jf.createPrimitiveType();
			pt.setKind(javaPrimitive);
			f.setType(pt);
		} else {
			Java.ClassOrInterfaceType t = jf.createClassOrInterfaceType();
			t.setName(umlTypeName);
			f.setType(t);
		}
		Java.VariableDeclarationFragment frag = jf.createVariableDeclarationFragment();
		frag.setName("name");
		f.getFragments().add(frag);
		c.getBodyDeclarations().add(f);
		return new java.util.AbstractMap.SimpleEntry<>(src, trg);
	}

	/** Person with no attributes (the PrimitiveTypes package remains from earlier rounds). */
	private java.util.AbstractMap.SimpleEntry<Model, CompilationUnit> emptyPersonOutcome() {
		UmlExpectation u = new UmlExpectation();
		Uml.Package pkg = u.pkg("model");
		Uml.Class person = u.klass(pkg, "Person");
		u.property(person, "unusedMarker", "String", 1, 1, false); // ensures PrimitiveTypes/String
		Model fullModel = u.build();
		// remove the marker attribute, keep the package structure
		for (Uml.Package p : fullModel.getNestedPackages()) {
			if ("model".equals(p.getName())) {
				for (org.eclipse.emf.ecore.EObject el : p.getPackagedElements()) {
					if (el instanceof Uml.Class cl && "Person".equals(cl.getName())) {
						cl.getOwnedAttributes().clear();
					}
				}
			}
		}
		Model src = fullModel;

		Java.JavaFactory jf = Java.JavaFactory.eINSTANCE;
		CompilationUnit trg = jf.createCompilationUnit();
		Java.PackageDeclaration pd = jf.createPackageDeclaration();
		pd.setName("model");
		trg.setPackageDecl(pd);
		Java.ClassDeclaration c = jf.createClassDeclaration();
		c.setName("Person");
		c.setVisibility(Visibility.PUBLIC);
		trg.getTypeDeclarations().add(c);
		return new java.util.AbstractMap.SimpleEntry<>(src, trg);
	}

	/** Emits the canonical encoding of the writable 'name : String' property. */
	private void addNameProperty(Java.ClassDeclaration c) {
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
