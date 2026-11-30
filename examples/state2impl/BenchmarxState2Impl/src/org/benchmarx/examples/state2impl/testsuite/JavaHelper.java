package org.benchmarx.examples.state2impl.testsuite;

import java.util.function.Supplier;

import org.benchmarx.edit.ChangeAttribute;
import org.benchmarx.edit.CreateNode;
import org.benchmarx.edit.DeleteNode;
import org.benchmarx.edit.Edit;
import org.benchmarx.edit.IEdit;

import Statechart.StateMachine;
import Java.ClassDeclaration;
import Java.CompilationUnit;
import Java.EnumConstantDeclaration;
import Java.EnumDeclaration;
import Java.MethodDeclaration;
import Java.TypeDeclaration;

/**
 * Java-side edit helper (mirror of {@link StatechartHelper}): mutations are
 * applied to the live target immediately AND recorded as steps.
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
		// keep the generated enum consistent: <Machine>State follows the class name
		String oldEnum = old + "State";
		String newEnum = newName + "State";
		for (TypeDeclaration t : unit.get().getTypeDeclarations()) {
			if (t instanceof EnumDeclaration e && oldEnum.equals(e.getName())) {
				e.setName(newEnum);
				record(new ChangeAttribute<CompilationUnit>(
						org.eclipse.emf.ecore.EcorePackage.Literals.ENAMED_ELEMENT__NAME, e, oldEnum, newEnum));
			}
		}
	}

	/** Renames an enum constant (and records the change). Identifier
	 * occurrences in the switch statements are renamed as well, like a real
	 * rename refactoring. */
	public void renameEnumConstant(EnumDeclaration e, EnumConstantDeclaration c, String newName) {
		String old = c.getName();
		c.setName(newName);
		record(new ChangeAttribute<CompilationUnit>(
				org.eclipse.emf.ecore.EcorePackage.Literals.ENAMED_ELEMENT__NAME, c, old, newName));
		renameIdentifiers(old, newName);
	}

	private void renameCaseLabels(String oldName, String newName) {
		for (TypeDeclaration t : unit.get().getTypeDeclarations()) {
			if (t instanceof Java.ClassDeclaration cls) {
				for (Java.BodyDeclaration m : cls.getBodyDeclarations()) {
					if (m instanceof Java.MethodDeclaration meth && meth.getBody() != null) {
						for (Java.Statement st : meth.getBody().getStatements()) {
							if (st instanceof Java.SwitchStatement sw) {
								renameCaseLabels(sw, oldName, newName);
							}
						}
					}
				}
			}
		}
	}

	private void renameCaseLabels(Java.SwitchStatement sw, String oldName, String newName) {
		for (Java.SwitchCase c : sw.getCases()) {
			for (Java.Expression l : c.getLabels()) {
				if (l instanceof Java.NameExpression n && oldName.equals(n.getIdentifier())) {
					n.setIdentifier(newName);
				}
			}
			for (Java.Statement st : c.getBody()) {
				if (st instanceof Java.SwitchStatement inner) {
					renameCaseLabels(inner, oldName, newName);
				}
			}
		}
	}

	/** Renames identifier occurrences (case labels, assignment RHS) in all
	 * switch statements of the unit, like a real rename refactoring. */
	private void renameIdentifiers(String oldName, String newName) {
		for (TypeDeclaration t : unit.get().getTypeDeclarations()) {
			if (t instanceof Java.ClassDeclaration cls) {
				for (Java.BodyDeclaration m : cls.getBodyDeclarations()) {
					if (m instanceof Java.MethodDeclaration meth && meth.getBody() != null) {
						for (Java.Statement st : meth.getBody().getStatements()) {
							if (st instanceof Java.SwitchStatement sw) {
								renameInSwitch(sw, oldName, newName);
							}
						}
					}
				}
			}
		}
	}

	private void renameInSwitch(Java.SwitchStatement sw, String oldName, String newName) {
		for (Java.SwitchCase c : sw.getCases()) {
			for (Java.Expression l : c.getLabels()) {
				if (l instanceof Java.NameExpression n && oldName.equals(n.getIdentifier())) {
					n.setIdentifier(newName);
				}
			}
			for (Java.Statement st : c.getBody()) {
				if (st instanceof Java.SwitchStatement inner) {
					renameInSwitch(inner, oldName, newName);
				} else if (st instanceof Java.ExpressionStatement es) {
					renameInExpression(es.getExpression(), oldName, newName);
				} else if (st instanceof Java.IfStatement iff) {
					renameInExpression(iff.getCondition(), oldName, newName);
					renameInStatement(iff.getThenStatement(), oldName, newName);
				}
			}
		}
	}

	private void renameInStatement(Java.Statement st, String oldName, String newName) {
		if (st instanceof Java.Block b) {
			for (Java.Statement s : b.getStatements()) {
				renameInStatement(s, oldName, newName);
			}
		} else if (st instanceof Java.ExpressionStatement es) {
			renameInExpression(es.getExpression(), oldName, newName);
		}
	}

	private void renameInExpression(Java.Expression e, String oldName, String newName) {
		if (e instanceof Java.Assignment a) {
			renameInExpression(a.getLeftHandSide(), oldName, newName);
			renameInExpression(a.getRightHandSide(), oldName, newName);
		} else if (e instanceof Java.NameExpression n && oldName.equals(n.getIdentifier())) {
			n.setIdentifier(newName);
		}
	}

	/** Renames a method (and records the change). */
	public void renameMethod(ClassDeclaration c, MethodDeclaration m, String newName) {
		String old = m.getName();
		m.setName(newName);
		record(new ChangeAttribute<CompilationUnit>(
				org.eclipse.emf.ecore.EcorePackage.Literals.ENAMED_ELEMENT__NAME, m, old, newName));
	}

	/** Adds an enum constant to an enum declaration (and records it). */
	public void addEnumConstant(EnumDeclaration e, String name) {
		Java.JavaFactory jf = Java.JavaFactory.eINSTANCE;
		EnumConstantDeclaration c = jf.createEnumConstantDeclaration();
		c.setName(name);
		e.getConstants().add(c);
		record(new CreateNode<CompilationUnit>(c));
		record(new org.benchmarx.edit.CreateEdge<CompilationUnit>(
				Java.JavaPackage.Literals.ENUM_DECLARATION__CONSTANTS, e, c));
	}

	/** Deletes an enum constant from an enum declaration (and records it).
	 * Referencing switch cases are removed as well, like a real deletion
	 * refactoring. */
	public void deleteEnumConstant(EnumDeclaration e, String name) {
		for (EnumConstantDeclaration c : new java.util.ArrayList<>(e.getConstants())) {
			if (name.equals(c.getName())) {
				e.getConstants().remove(c);
				record(new DeleteNode<CompilationUnit>(c));
				removeReferences(name);
				return;
			}
		}
		throw new IllegalStateException("Enum constant '" + name + "' not found");
	}

	/** Removes switch cases whose labels reference the deleted constant. */
	private void removeReferences(String name) {
		for (TypeDeclaration t : unit.get().getTypeDeclarations()) {
			if (t instanceof Java.ClassDeclaration cls) {
				for (Java.BodyDeclaration m : new java.util.ArrayList<>(cls.getBodyDeclarations())) {
					if (m instanceof Java.MethodDeclaration meth && meth.getBody() != null) {
						for (Java.Statement st : new java.util.ArrayList<>(meth.getBody().getStatements())) {
							if (st instanceof Java.SwitchStatement sw) {
								removeCases(sw, name);
							}
						}
					}
				}
			}
		}
	}

	private void removeCases(Java.SwitchStatement sw, String name) {
		for (Java.SwitchCase c : new java.util.ArrayList<>(sw.getCases())) {
			boolean references = c.getLabels().stream()
					.anyMatch(l -> l instanceof Java.NameExpression n && name.equals(n.getIdentifier()));
			if (references) {
				sw.getCases().remove(c);
			} else {
				for (Java.Statement st : c.getBody()) {
					if (st instanceof Java.SwitchStatement inner) {
						removeCases(inner, name);
					}
				}
			}
		}
	}

	/** Deletes a type declaration from the unit (and records it). */
	public void deleteTypeDeclaration(TypeDeclaration t) {
		record(new DeleteNode<CompilationUnit>(t));
		unit.get().getTypeDeclarations().remove(t);
	}

	/** Deletes the named class from the target. */
	public void deleteClass(String name) {
		for (TypeDeclaration t : unit.get().getTypeDeclarations()) {
			if (name.equals(t.getName())) {
				deleteTypeDeclaration(t);
				return;
			}
		}
		throw new IllegalStateException("Type '" + name + "' not found in target");
	}

	private void record(org.benchmarx.edit.AtomicEdit<CompilationUnit> step) {
		if (currentEdit != null) {
			currentEdit.getSteps().add(step);
		}
	}

	/** No-op edit for "one side is idle" concurrent scenarios. */
	public void idleDelta() {
	}

	public interface Consumer<T> {
		void accept(T t);
	}
}
