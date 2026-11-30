package org.benchmarx.examples.uml2java.testsuite;

import java.util.function.Supplier;

import org.benchmarx.edit.ChangeAttribute;
import org.benchmarx.edit.CreateNode;
import org.benchmarx.edit.DeleteNode;
import org.benchmarx.edit.CreateNode;
import org.benchmarx.edit.DeleteNode;
import org.benchmarx.edit.Edit;
import org.benchmarx.edit.IEdit;

import Uml.Model;
import Java.Visibility;
import Java.ClassDeclaration;
import Java.CompilationUnit;
import Java.FieldDeclaration;
import Java.MethodDeclaration;

/**
 * Java-side edit helper (mirror of {@link UmlHelper}): mutations are applied
 * to the live target immediately AND recorded as steps so the incremental
 * backward propagation can find the affected classes. Since backward
 * reconciliation works at class granularity, one recorded step per touched
 * member is sufficient.
 */
public class JavaHelper {

	private final Supplier<CompilationUnit> unit;

	public JavaHelper(Supplier<CompilationUnit> unit) {
		this.unit = unit;
	}

	public CompilationUnit getUnit() {
		return unit.get();
	}

	/** Wraps a deferred mutation + edit recording (same Edit for all record() calls). */
	public Supplier<IEdit<CompilationUnit>> edit(Consumer<CompilationUnit> mutation) {
		return () -> {
			Edit<CompilationUnit> current = new Edit<CompilationUnit>();
			currentEdit = current;
			mutation.accept(unit.get());
			currentEdit = null;
			return current;
		};
	}

	private Edit<CompilationUnit> currentEdit;

	// -- recorded edit conveniences --------------------------------------

	public void renameClass(ClassDeclaration c, String newName) {
		String old = c.getName();
		c.setName(newName);
		record(new ChangeAttribute<CompilationUnit>(
				org.eclipse.emf.ecore.EcorePackage.Literals.ENAMED_ELEMENT__NAME, c, old, newName));
	}

	/** Renames a field fragment (and records the change). Accessors are NOT renamed. */
	public void renameField(ClassDeclaration c, FieldDeclaration f, String newName) {
		String old = f.getFragments().get(0).getName();
		f.getFragments().get(0).setName(newName);
		record(new ChangeAttribute<CompilationUnit>(
				org.eclipse.emf.ecore.EcorePackage.Literals.ENAMED_ELEMENT__NAME,
				f.getFragments().get(0), old, newName));
	}

	/** Renames a method (and records the change). For accessors, the getter
	 * body identifier and the setter parameter are updated to the property
	 * name as well (mirroring a realistic rename refactoring). */
	public void renameMethod(ClassDeclaration c, MethodDeclaration m, String newName) {
		String old = m.getName();
		m.setName(newName);
		record(new ChangeAttribute<CompilationUnit>(
				org.eclipse.emf.ecore.EcorePackage.Literals.ENAMED_ELEMENT__NAME, m, old, newName));
		// accessor-internal consistency: getFoo returns foo, setFoo takes foo
		if (newName.startsWith("get") && newName.length() > 3) {
			String prop = Character.toLowerCase(newName.charAt(3)) + newName.substring(4);
			updateGetterBody(m, prop);
		} else if ((newName.startsWith("set") || newName.startsWith("add") || newName.startsWith("remove"))
				&& newName.length() > 3 && !m.getParameters().isEmpty()) {
			String prop = Character.toLowerCase(newName.charAt(3)) + newName.substring(4);
			m.getParameters().get(0).setName(prop);
		}
	}

	private void updateGetterBody(MethodDeclaration getter, String propertyName) {
		if (getter.getBody() == null) return;
		for (Java.Statement st : getter.getBody().getStatements()) {
			if (st instanceof Java.ReturnStatement r
					&& r.getExpression() instanceof Java.NameExpression n) {
				n.setIdentifier(propertyName);
			}
		}
	}

	/** Flips a field's final modifier (and records the change). */
	public void flipFieldFinal(ClassDeclaration c, FieldDeclaration f, boolean isFinal) {
		boolean old = f.isIsFinal();
		f.setIsFinal(isFinal);
		record(new ChangeAttribute<CompilationUnit>(
				Java.JavaPackage.Literals.FIELD_DECLARATION__IS_FINAL, f, old, isFinal));
	}

	/** Flips a field's static modifier (and records the change). */
	public void flipFieldStatic(ClassDeclaration c, FieldDeclaration f, boolean isStatic) {
		boolean old = f.isIsStatic();
		f.setIsStatic(isStatic);
		record(new ChangeAttribute<CompilationUnit>(
				Java.JavaPackage.Literals.FIELD_DECLARATION__IS_STATIC, f, old, isStatic));
	}

	/** Sets a field's initializer (and records the change as edge delete+create). */
	public void setFieldInitializer(ClassDeclaration c, FieldDeclaration f, String stringValue) {
		Java.JavaFactory jf = Java.JavaFactory.eINSTANCE;
		Java.StringLiteral lit = jf.createStringLiteral();
		lit.setValue(stringValue);
		Java.Expression old = f.getFragments().get(0).getInitializer();
		if (old != null) {
			record(new org.benchmarx.edit.DeleteEdge<CompilationUnit>(
					Java.JavaPackage.Literals.VARIABLE_DECLARATION_FRAGMENT__INITIALIZER,
					f.getFragments().get(0), old));
		}
		f.getFragments().get(0).setInitializer(lit);
		record(new org.benchmarx.edit.CreateEdge<CompilationUnit>(
				Java.JavaPackage.Literals.VARIABLE_DECLARATION_FRAGMENT__INITIALIZER,
				f.getFragments().get(0), lit));
	}

	public void deleteField(ClassDeclaration c, FieldDeclaration f) {
		// record the containment edge first: at propagation time the field is
		// already detached, so the affected class must be carried in the edit
		record(new org.benchmarx.edit.DeleteEdge<CompilationUnit>(
				Java.JavaPackage.Literals.TYPE_DECLARATION__BODY_DECLARATIONS, c, f));
		record(new DeleteNode<CompilationUnit>(f));
		c.getBodyDeclarations().remove(f);
	}

	public void deleteMethod(ClassDeclaration c, MethodDeclaration m) {
		// record the containment edge first: at propagation time the method is
		// already detached, so the affected class must be carried in the edit
		record(new org.benchmarx.edit.DeleteEdge<CompilationUnit>(
				Java.JavaPackage.Literals.TYPE_DECLARATION__BODY_DECLARATIONS, c, m));
		record(new DeleteNode<CompilationUnit>(m));
		c.getBodyDeclarations().remove(m);
	}

	public void addField(ClassDeclaration c, FieldDeclaration f) {
		c.getBodyDeclarations().add(f);
		record(new CreateNode<CompilationUnit>(f));
	}

	public void addMethod(Java.TypeDeclaration c, MethodDeclaration m) {
		c.getBodyDeclarations().add(m);
		record(new CreateNode<CompilationUnit>(m));
	}

	public void deleteNode(org.eclipse.emf.ecore.EObject node) {
		record(new DeleteNode<CompilationUnit>(node));
		org.eclipse.emf.ecore.EObject container = node.eContainer();
		if (container instanceof ClassDeclaration cd) {
			cd.getBodyDeclarations().remove(node);
		} else if (container instanceof CompilationUnit cu) {
			cu.getTypeDeclarations().remove(node);
		}
	}

	private void record(org.benchmarx.edit.AtomicEdit<CompilationUnit> step) {
		if (currentEdit != null) {
			currentEdit.getSteps().add(step);
		}
	}

	/** No-op edit for "one side is idle" concurrent scenarios. */
	public void idleDelta() {
	}

	/** Renames the named class in the target (direct mutation + recording). */
	public void renameType(String oldName, String newName) {
		for (Java.TypeDeclaration t : unit.get().getTypeDeclarations()) {
			if (oldName.equals(t.getName()) && t instanceof Java.ClassDeclaration cd) {
				renameClass(cd, newName);
				return;
			}
		}
		throw new IllegalStateException("Type '" + oldName + "' not found in target");
	}

	/** Adds a class with two attributes to the target. */
	public void addClassWithAttributes(String name) {
		Java.JavaFactory jf = Java.JavaFactory.eINSTANCE;
		Java.ClassDeclaration c = jf.createClassDeclaration();
		c.setName(name);
		c.setVisibility(Visibility.PUBLIC);
		unit.get().getTypeDeclarations().add(c);
		// properties with accessors (writable, public visibility)
		c.getBodyDeclarations().add(fieldWithAccessors(jf, c, "name", "String", false));
		c.getBodyDeclarations().add(fieldWithAccessors(jf, c, "value", "int", false));
		record(new CreateNode<CompilationUnit>(c));
	}

	/** Adds a private field plus getter and setter (public visibility). */
	private Java.FieldDeclaration fieldWithAccessors(Java.JavaFactory jf, Java.ClassDeclaration c,
			String name, String typeName, boolean isStatic) {
		Java.FieldDeclaration f = field(jf, name, typeName);
		f.setIsStatic(isStatic);
		c.getBodyDeclarations().add(f);
		Java.MethodDeclaration getter = jf.createMethodDeclaration();
		getter.setName("get" + Character.toUpperCase(name.charAt(0)) + name.substring(1));
		getter.setVisibility(Visibility.PUBLIC);
		getter.setIsStatic(isStatic);
		Java.ClassOrInterfaceType rt = jf.createClassOrInterfaceType();
		rt.setName(typeName);
		getter.setReturnType(rt);
		Java.Block gb = jf.createBlock();
		Java.ReturnStatement gr = jf.createReturnStatement();
		Java.NameExpression gn = jf.createNameExpression();
		gn.setIdentifier(name);
		gr.setExpression(gn);
		gb.getStatements().add(gr);
		getter.setBody(gb);
		c.getBodyDeclarations().add(getter);
		Java.MethodDeclaration setter = jf.createMethodDeclaration();
		setter.setName("set" + Character.toUpperCase(name.charAt(0)) + name.substring(1));
		setter.setVisibility(Visibility.PUBLIC);
		setter.setIsStatic(isStatic);
		setter.setReturnType(jf.createVoidType());
		Java.SingleVariableDeclaration sp = jf.createSingleVariableDeclaration();
		sp.setName(name);
		Java.ClassOrInterfaceType spt = jf.createClassOrInterfaceType();
		spt.setName(typeName);
		sp.setType(spt);
		setter.getParameters().add(sp);
		setter.setBody(jf.createBlock());
		c.getBodyDeclarations().add(setter);
		return f;
	}

	/** Adds a type declaration (interface or enum) to the unit (and records it). */
	public void addTypeDeclaration(Java.TypeDeclaration t) {
		unit.get().getTypeDeclarations().add(t);
		record(new CreateNode<CompilationUnit>(t));
	}

	/** Removes a type declaration from the unit (and records the deletion). */
	public void deleteTypeDeclaration(Java.TypeDeclaration t) {
		record(new DeleteNode<CompilationUnit>(t));
		unit.get().getTypeDeclarations().remove(t);
	}

	/** Renames a type declaration (and records the change). */
	public void renameTypeDeclaration(Java.TypeDeclaration t, String newName) {
		String old = t.getName();
		t.setName(newName);
		record(new ChangeAttribute<CompilationUnit>(
				org.eclipse.emf.ecore.EcorePackage.Literals.ENAMED_ELEMENT__NAME, t, old, newName));
	}

	/** Adds an enum constant to an enum declaration (and records it). */
	public void addEnumConstant(Java.EnumDeclaration e, Java.EnumConstantDeclaration c) {
		e.getConstants().add(c);
		record(new CreateNode<CompilationUnit>(c));
		record(new org.benchmarx.edit.CreateEdge<CompilationUnit>(
				Java.JavaPackage.Literals.ENUM_DECLARATION__CONSTANTS, e, c));
	}

	/** Deletes the named class from the target. */
	public void deleteClass(String name) {
		for (Java.TypeDeclaration t : unit.get().getTypeDeclarations()) {
			if (name.equals(t.getName())) {
				unit.get().getTypeDeclarations().remove(t);
				record(new DeleteNode<CompilationUnit>(t));
				return;
			}
		}
		throw new IllegalStateException("Type '" + name + "' not found in target");
	}

	/** Changes a field's type (and its accessors' types) in the named class. */
	public void changeFieldType(String className, String fieldName, String newTypeName) {
		String cap = Character.toUpperCase(fieldName.charAt(0)) + fieldName.substring(1);
		for (Java.TypeDeclaration t : unit.get().getTypeDeclarations()) {
			if (!className.equals(t.getName())) continue;
			for (org.eclipse.emf.ecore.EObject m : t.getBodyDeclarations()) {
				if (m instanceof Java.FieldDeclaration f
						&& !f.getFragments().isEmpty()
						&& fieldName.equals(f.getFragments().get(0).getName())) {
					Java.JavaFactory jf = Java.JavaFactory.eINSTANCE;
					Java.ClassOrInterfaceType nt = jf.createClassOrInterfaceType();
					nt.setName(newTypeName);
					f.setType(nt);
				} else if (m instanceof Java.MethodDeclaration md) {
					Java.JavaFactory jf = Java.JavaFactory.eINSTANCE;
					if (("get" + cap).equals(md.getName())) {
						Java.ClassOrInterfaceType rt = jf.createClassOrInterfaceType();
						rt.setName(newTypeName);
						md.setReturnType(rt);
					} else if (("set" + cap).equals(md.getName()) && !md.getParameters().isEmpty()) {
						Java.ClassOrInterfaceType pt = jf.createClassOrInterfaceType();
						pt.setName(newTypeName);
						md.getParameters().get(0).setType(pt);
					}
				}
			}
			return;
		}
		throw new IllegalStateException("Field '" + fieldName + "' not found in " + className);
	}

	private Java.FieldDeclaration field(Java.JavaFactory jf, String name, String typeName) {
		Java.FieldDeclaration f = jf.createFieldDeclaration();
		f.setVisibility(Visibility.PRIVATE);
		if (typeName.equals("int")) {
			Java.PrimitiveType pt = jf.createPrimitiveType();
			pt.setKind(Java.PrimitiveKind.INT);
			f.setType(pt);
		} else {
			Java.ClassOrInterfaceType t = jf.createClassOrInterfaceType();
			t.setName(typeName);
			f.setType(t);
		}
		Java.VariableDeclarationFragment frag = jf.createVariableDeclarationFragment();
		frag.setName(name);
		f.getFragments().add(frag);
		return f;
	}

	public interface Consumer<T> {
		void accept(T t);
	}
}
