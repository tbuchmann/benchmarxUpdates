package org.benchmarx.examples.uml2java.testsuite;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Supplier;

import org.eclipse.emf.ecore.EAttribute;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EReference;
import org.benchmarx.edit.ChangeAttribute;
import org.benchmarx.edit.CreateEdge;
import org.benchmarx.edit.CreateNode;
import org.benchmarx.edit.DeleteEdge;
import org.benchmarx.edit.DeleteNode;
import org.benchmarx.edit.Edit;
import org.benchmarx.edit.IEdit;
import org.benchmarx.uml.core.UmlModelBuilder;

import Uml.Model;
import Uml.UmlPackage;

/**
 * Helper that mutates a UML model directly while recording the edits, exactly
 * like the {@code FamilyHelper} pattern: helpers perform the model change and
 * record an {@link IEdit} describing it.
 */
public class UmlHelper {

	private final Supplier<Model> model;
	private final Supplier<IEdit<Model>> edit;
	private final UmlModelBuilder builder;

	public UmlHelper(Supplier<Model> model, Supplier<IEdit<Model>> edit) {
		this.model = model;
		this.edit = edit;
		Consumer<EObject> createNode = n -> edit.get().getSteps().add(new CreateNode<Model>(n));
		BiConsumer<EReference, List<EObject>> createEdge =
				(ref, srcTrg) -> edit.get().getSteps().add(new CreateEdge<Model>(ref, srcTrg.get(0), srcTrg.get(1)));
		BiConsumer<EAttribute, List<?>> changeAttribute =
				(attr, vals) -> edit.get().getSteps().add(new ChangeAttribute<Model>(attr, (EObject) vals.get(0), vals.get(1), vals.get(2)));
		Consumer<EObject> deleteNode = n -> edit.get().getSteps().add(new DeleteNode<Model>(n));
		BiConsumer<EReference, List<EObject>> deleteEdge =
				(ref, srcTrg) -> edit.get().getSteps().add(new DeleteEdge<Model>(ref, srcTrg.get(0), srcTrg.get(1)));
		this.builder = new UmlModelBuilder(model, createNode, createEdge, changeAttribute);
	}

	public UmlModelBuilder getBuilder() {
		return builder;
	}

	public Model getModel() {
		return model.get();
	}

	public IEdit<Model> getEdit() {
		return edit.get();
	}

	/**
	 * Deferred edit: the runnable runs at edit.get() time (mutation +
	 * recording) against the live model.
	 */
	public Supplier<IEdit<Model>> editSupplier(Runnable ops) {
		return () -> {
			ops.run();
			return edit.get();
		};
	}

	/** Eagerly resolves a supplier (cf. BXToolTimer.materialize). */
	public <E> Supplier<E> materialize(Supplier<E> edit) {
		E materialized = edit.get();
		return () -> materialized;
	}

	// ------------------------------------------------------------------
	// convenience edit operations (direct mutation + recording)
	// ------------------------------------------------------------------

	/** Renames a classifier and records the attribute change. */
	public void renameClassifier(String oldName, String newName) {
		Uml.NamedElement el = findClassifier(oldName);
		if (el == null) throw new IllegalStateException("Classifier '" + oldName + "' not found");
		el.setName(newName);
		edit.get().getSteps().add(new ChangeAttribute<Model>(
				UmlPackage.Literals.NAMED_ELEMENT__NAME, el, oldName, newName));
	}

	/** Changes a property's multiplicity and records the structural change. */
	public void changeMultiplicity(String className, String propName, int lower, int upper) {
		Uml.Property p = findProperty(className, propName);
		int oldLower = p.getLower();
		int oldUpper = p.getUpper();
		p.setLower(lower);
		p.setUpper(upper);
		recordChange(p, UmlPackage.Literals.PROPERTY__LOWER, oldLower, lower);
		recordChange(p, UmlPackage.Literals.PROPERTY__UPPER, oldUpper, upper);
	}

	/** Flips a property's derived flag and records the structural change. */
	public void flipDerived(String className, String propName, boolean derived) {
		Uml.Property p = findProperty(className, propName);
		boolean old = p.isIsDerived();
		p.setIsDerived(derived);
		recordChange(p, UmlPackage.Literals.PROPERTY__IS_DERIVED, old, derived);
	}

	/** Flips a property's readonly flag and records the structural change. */
	public void flipReadonly(String className, String propName, boolean readOnly) {
		Uml.Property p = findProperty(className, propName);
		boolean old = p.isIsReadOnly();
		p.setIsReadOnly(readOnly);
		recordChange(p, UmlPackage.Literals.PROPERTY__IS_READ_ONLY, old, readOnly);
	}

	/** Flips a property's static flag and records the structural change. */
	public void flipStatic(String className, String propName, boolean isStatic) {
		Uml.Property p = findProperty(className, propName);
		boolean old = p.isIsStatic();
		p.setIsStatic(isStatic);
		recordChange(p, UmlPackage.Literals.FEATURE__IS_STATIC, old, isStatic);
	}

	/** Changes a property's default value and records the structural change. */
	public void changeDefaultValue(String className, String propName, String defaultValue) {
		Uml.Property p = findProperty(className, propName);
		String old = p.getDefaultValue();
		p.setDefaultValue(defaultValue);
		recordChange(p, UmlPackage.Literals.PROPERTY__DEFAULT_VALUE, old, defaultValue);
	}

	/** Changes a property's type and records the structural change. */
	public void changeType(String className, String propName, Uml.Type newType) {
		Uml.Property p = findProperty(className, propName);
		Uml.Type old = p.getType();
		p.setType(newType);
		recordChange(p, UmlPackage.Literals.PROPERTY__TYPE, old, newType);
	}

	/** Moves a property (e.g. an association end) to a different class, recording edge delete/create. */
	public void moveMember(String fromClass, String propName, String toClass) {
		Uml.Class from = findClass(fromClass);
		Uml.Class to = findClass(toClass);
		Uml.Property p = findProperty(fromClass, propName);
		if (from == null || to == null || p == null) throw new IllegalStateException("Move: element not found");
		from.getOwnedAttributes().remove(p);
		edit.get().getSteps().add(new org.benchmarx.edit.DeleteEdge<Model>(
				UmlPackage.Literals.CLASS__OWNED_ATTRIBUTES, from, p));
		to.getOwnedAttributes().add(p);
		edit.get().getSteps().add(new org.benchmarx.edit.CreateEdge<Model>(
				UmlPackage.Literals.CLASS__OWNED_ATTRIBUTES, to, p));
	}

	/** Deletes a property (and, for paired ends, the whole association on the Java side). */
	public void deleteMember(String className, String propName) {
		Uml.Class klasse = findClass(className);
		Uml.Property p = findProperty(className, propName);
		if (klasse == null || p == null) throw new IllegalStateException("Delete: element not found");
		klasse.getOwnedAttributes().remove(p);
		edit.get().getSteps().add(new org.benchmarx.edit.DeleteNode<Model>(p));
	}

	/** Deletes a class and records the node deletion. */
	public void deleteClass(String className) {
		Uml.Class klasse = findClass(className);
		if (klasse == null) throw new IllegalStateException("Class '" + className + "' not found");
		System.out.println("[DBG] helper.deleteClass " + className + " container=" + klasse.eContainer());
		if (klasse.eContainer() instanceof Uml.Package pkg) {
			pkg.getPackagedElements().remove(klasse);
		}
		edit.get().getSteps().add(new org.benchmarx.edit.DeleteNode<Model>(klasse));
	}

	/** Records the containment edge for an interface attribute added by the test. */
	public void recordInterfaceAttribute(Uml.Interface iface, Uml.Property attr) {
		edit.get().getSteps().add(new org.benchmarx.edit.CreateNode<Model>(attr));
		edit.get().getSteps().add(new org.benchmarx.edit.CreateEdge<Model>(
				UmlPackage.Literals.INTERFACE__OWNED_ATTRIBUTES, iface, attr));
	}

	private Uml.Property findProperty(String className, String propName) {
		Uml.Class klasse = findClass(className);
		if (klasse == null) throw new IllegalStateException("Class '" + className + "' not found");
		for (Uml.Property p : klasse.getOwnedAttributes()) {
			if (propName.equals(p.getName())) return p;
		}
		throw new IllegalStateException("Property '" + propName + "' not found in " + className);
	}

	private void recordChange(EObject node, org.eclipse.emf.ecore.EAttribute attr, Object oldV, Object newV) {
		edit.get().getSteps().add(new org.benchmarx.edit.ChangeAttribute<Model>(attr, node, oldV, newV));
	}

	private void recordChange(EObject node, org.eclipse.emf.ecore.EReference ref, Object oldV, Object newV) {
		// reference changes are recorded as delete+create edge pair semantics;
		// for type changes the interpreter rebuilds via ChangeAttribute on the
		// containment feature — approximated here with a ChangeAttribute on the
		// node's name feature carrying a marker is wrong, so record edge edits
		edit.get().getSteps().add(new org.benchmarx.edit.DeleteEdge<Model>(ref, node, (EObject) oldV));
		edit.get().getSteps().add(new org.benchmarx.edit.CreateEdge<Model>(ref, node, (EObject) newV));
	}

	/** Adds a generalization child -> parent between existing classifiers (direct mutation + edit recording). */
	public void addGeneralization(String childName, String parentName) {
		Uml.Classifier child = (Uml.Classifier) findClassifier(childName);
		Uml.Classifier parent = (Uml.Classifier) findClassifier(parentName);
		if (child == null || parent == null) throw new IllegalStateException("Classifiers not found");
		Uml.Generalization g = Uml.UmlFactory.eINSTANCE.createGeneralization();
		g.setGeneral(parent);
		g.setSpecific(child);
		edit.get().getSteps().add(new org.benchmarx.edit.CreateNode<Model>(g));
	}

	/** Adds an interface realization class -> interface (direct mutation + edit recording). */
	public void addInterfaceRealization(String className, String interfaceName) {
		Uml.Class klasse = findClass(className);
		Uml.Interface iface = findInterface(interfaceName);
		if (klasse == null || iface == null) throw new IllegalStateException("Class/interface not found");
		Uml.InterfaceRealization ir = Uml.UmlFactory.eINSTANCE.createInterfaceRealization();
		ir.setContract(iface);
		ir.setImplementingClassifier(klasse);
		edit.get().getSteps().add(new org.benchmarx.edit.CreateNode<Model>(ir));
	}

	private Uml.Interface findInterface(String name) {
		for (Uml.Package pkg : model.get().getNestedPackages()) {
			for (org.eclipse.emf.ecore.EObject el : pkg.getPackagedElements()) {
				if (el instanceof Uml.Interface i && name.equals(i.getName())) return i;
			}
		}
		return null;
	}

	/** Adds an attribute to an existing class (direct mutation + edit recording). */
	public void addAttribute(String className, String propName, java.util.function.Supplier<Uml.PrimitiveType> type) {
		Uml.Class klasse = findClass(className);
		if (klasse == null) throw new IllegalStateException("Class '" + className + "' not found");
		Uml.Property p = Uml.UmlFactory.eINSTANCE.createProperty();
		p.setName(propName);
		p.setType(type.get());
		klasse.getOwnedAttributes().add(p);
		edit.get().getSteps().add(new org.benchmarx.edit.CreateNode<Model>(p));
		edit.get().getSteps().add(new org.benchmarx.edit.CreateEdge<Model>(
				UmlPackage.Literals.CLASS__OWNED_ATTRIBUTES, klasse, p));
	}

	/** Adds an operation to an existing class (direct mutation + edit recording). */
	public void addOperation(String className, String opName, java.util.function.Supplier<Uml.PrimitiveType> returnType) {
		Uml.Class klasse = findClass(className);
		if (klasse == null) throw new IllegalStateException("Class '" + className + "' not found");
		Uml.Operation o = Uml.UmlFactory.eINSTANCE.createOperation();
		o.setName(opName);
		if (returnType != null) {
			Uml.Parameter ret = Uml.UmlFactory.eINSTANCE.createParameter();
			ret.setName("return");
			ret.setDirection(Uml.ParameterDirectionKind.RETURN);
			ret.setType(returnType.get());
			o.getOwnedParameters().add(ret);
		}
		klasse.getOwnedOperations().add(o);
		edit.get().getSteps().add(new org.benchmarx.edit.CreateNode<Model>(o));
		edit.get().getSteps().add(new org.benchmarx.edit.CreateEdge<Model>(
				UmlPackage.Literals.CLASS__OWNED_OPERATIONS, klasse, o));
	}

	/** Adds an operation with one IN parameter to an existing class (direct mutation + edit recording). */
	public void addOperationWithParam(String className, String opName,
			String paramName, java.util.function.Supplier<Uml.PrimitiveType> paramType,
			java.util.function.Supplier<Uml.PrimitiveType> returnType) {
		Uml.Class klasse = findClass(className);
		if (klasse == null) throw new IllegalStateException("Class '" + className + "' not found");
		Uml.UmlFactory f = Uml.UmlFactory.eINSTANCE;
		Uml.Operation o = f.createOperation();
		o.setName(opName);
		Uml.Parameter in = f.createParameter();
		in.setName(paramName);
		in.setDirection(Uml.ParameterDirectionKind.IN);
		in.setType(paramType.get());
		o.getOwnedParameters().add(in);
		if (returnType != null) {
			Uml.Parameter ret = f.createParameter();
			ret.setName("return");
			ret.setDirection(Uml.ParameterDirectionKind.RETURN);
			ret.setType(returnType.get());
			o.getOwnedParameters().add(ret);
		}
		klasse.getOwnedOperations().add(o);
		edit.get().getSteps().add(new org.benchmarx.edit.CreateNode<Model>(o));
		edit.get().getSteps().add(new org.benchmarx.edit.CreateEdge<Model>(
				UmlPackage.Literals.CLASS__OWNED_OPERATIONS, klasse, o));
	}

	/** Renames an operation of the named class and records the attribute change. */
	public void renameOperation(String className, String oldOpName, String newOpName) {
		Uml.Class klasse = findClass(className);
		if (klasse == null) throw new IllegalStateException("Class '" + className + "' not found");
		for (Uml.Operation o : klasse.getOwnedOperations()) {
			if (oldOpName.equals(o.getName())) {
				o.setName(newOpName);
				edit.get().getSteps().add(new org.benchmarx.edit.ChangeAttribute<Model>(
						UmlPackage.Literals.NAMED_ELEMENT__NAME, o, oldOpName, newOpName));
				return;
			}
		}
		throw new IllegalStateException("Operation '" + oldOpName + "' not found in " + className);
	}

	/** Deletes an operation of the named class (direct mutation + edit recording). */
	public void deleteOperation(String className, String opName) {
		Uml.Class klasse = findClass(className);
		if (klasse == null) throw new IllegalStateException("Class '" + className + "' not found");
		for (Uml.Operation o : new ArrayList<>(klasse.getOwnedOperations())) {
			if (opName.equals(o.getName())) {
				klasse.getOwnedOperations().remove(o);
				edit.get().getSteps().add(new org.benchmarx.edit.DeleteNode<Model>(o));
				return;
			}
		}
		throw new IllegalStateException("Operation '" + opName + "' not found in " + className);
	}

	/** Adds a literal to an existing enumeration (direct mutation + edit recording). */
	public void addEnumLiteral(String enumName, String literalName) {
		Uml.Enumeration e = findEnumeration(enumName);
		if (e == null) throw new IllegalStateException("Enumeration '" + enumName + "' not found");
		Uml.EnumerationLiteral lit = Uml.UmlFactory.eINSTANCE.createEnumerationLiteral();
		lit.setName(literalName);
		e.getOwnedLiterals().add(lit);
		edit.get().getSteps().add(new org.benchmarx.edit.CreateNode<Model>(lit));
		edit.get().getSteps().add(new org.benchmarx.edit.CreateEdge<Model>(
				UmlPackage.Literals.ENUMERATION__OWNED_LITERALS, e, lit));
	}

	/** Deletes a literal from an existing enumeration (direct mutation + edit recording). */
	public void deleteEnumLiteral(String enumName, String literalName) {
		Uml.Enumeration e = findEnumeration(enumName);
		if (e == null) throw new IllegalStateException("Enumeration '" + enumName + "' not found");
		for (Uml.EnumerationLiteral lit : new ArrayList<>(e.getOwnedLiterals())) {
			if (literalName.equals(lit.getName())) {
				e.getOwnedLiterals().remove(lit);
				edit.get().getSteps().add(new org.benchmarx.edit.DeleteNode<Model>(lit));
				return;
			}
		}
		throw new IllegalStateException("Literal '" + literalName + "' not found in " + enumName);
	}

	/** Deletes an interface from the model (direct mutation + edit recording). */
	public void deleteInterface(String interfaceName) {
		Uml.Interface iface = findInterface(interfaceName);
		if (iface == null) throw new IllegalStateException("Interface '" + interfaceName + "' not found");
		if (iface.eContainer() instanceof Uml.Package pkg) {
			pkg.getPackagedElements().remove(iface);
		}
		edit.get().getSteps().add(new org.benchmarx.edit.DeleteNode<Model>(iface));
	}

	/** Deletes an enumeration from the model (direct mutation + edit recording). */
	public void deleteEnumeration(String enumName) {
		Uml.Enumeration e = findEnumeration(enumName);
		if (e == null) throw new IllegalStateException("Enumeration '" + enumName + "' not found");
		if (e.eContainer() instanceof Uml.Package pkg) {
			pkg.getPackagedElements().remove(e);
		}
		edit.get().getSteps().add(new org.benchmarx.edit.DeleteNode<Model>(e));
	}

	private Uml.Enumeration findEnumeration(String name) {
		for (Uml.Package pkg : model.get().getNestedPackages()) {
			for (org.eclipse.emf.ecore.EObject el : pkg.getPackagedElements()) {
				if (el instanceof Uml.Enumeration e && name.equals(e.getName())) return e;
			}
		}
		return null;
	}

	/** Adds an association between two existing classes (direct mutation + edit recording). */
	public void addAssociation(UmlModelBuilder.End end1, UmlModelBuilder.End end2) {
		Uml.Class c1 = findClass(end1.className());
		Uml.Class c2 = findClass(end2.className());
		if (c1 == null || c2 == null) throw new IllegalStateException("Classes not found");
		Uml.UmlFactory f = Uml.UmlFactory.eINSTANCE;
		Uml.Association assoc = f.createAssociation();
		c1.getOwnedAssociations().add(assoc);
		edit.get().getSteps().add(new org.benchmarx.edit.CreateNode<Model>(assoc));
		edit.get().getSteps().add(new org.benchmarx.edit.CreateEdge<Model>(
				UmlPackage.Literals.CLASS__OWNED_ASSOCIATIONS, c1, assoc));
		for (UmlModelBuilder.End spec : java.util.List.of(end1, end2)) {
			Uml.Class owner = spec.className().equals(c1.getName()) ? c1 : c2;
			Uml.Type endType = spec.className().equals(c1.getName()) ? c2 : c1;
			Uml.Property member = f.createProperty();
			member.setName(spec.name());
			member.setLower(spec.lower());
			member.setUpper(spec.upper());
			member.setAggregation(spec.aggregation());
			member.setType(endType);
			member.setAssociation(assoc);
			assoc.getMemberEnds().add(member);
			edit.get().getSteps().add(new org.benchmarx.edit.CreateEdge<Model>(
					UmlPackage.Literals.ASSOCIATION__MEMBER_ENDS, assoc, member));
			if (spec.navigable()) {
				owner.getOwnedAttributes().add(member);
				edit.get().getSteps().add(new org.benchmarx.edit.CreateEdge<Model>(
						UmlPackage.Literals.CLASS__OWNED_ATTRIBUTES, owner, member));
			}
		}
	}

	/** Renames a property of the named class and records the attribute change. */
	public void renameClassifierAttribute(String className, String oldPropName, String newPropName) {
		Uml.Class klasse = findClass(className);
		if (klasse == null) throw new IllegalStateException("Class '" + className + "' not found");
		for (Uml.Property p : klasse.getOwnedAttributes()) {
			if (oldPropName.equals(p.getName())) {
				p.setName(newPropName);
				edit.get().getSteps().add(new org.benchmarx.edit.ChangeAttribute<Model>(
						UmlPackage.Literals.NAMED_ELEMENT__NAME, p, oldPropName, newPropName));
				return;
			}
		}
		throw new IllegalStateException("Property '" + oldPropName + "' not found in " + className);
	}

	private Uml.Class findClass(String name) {
		for (Uml.Package pkg : model.get().getNestedPackages()) {
			for (org.eclipse.emf.ecore.EObject el : pkg.getPackagedElements()) {
				if (el instanceof Uml.Class c && name.equals(c.getName())) return c;
			}
		}
		return null;
	}

	private Uml.NamedElement findClassifier(String name) {
		for (Uml.Package pkg : model.get().getNestedPackages()) {
			for (EObject el : pkg.getPackagedElements()) {
				if (el instanceof Uml.NamedElement ne && name.equals(ne.getName())) return ne;
			}
		}
		return null;
	}
}
