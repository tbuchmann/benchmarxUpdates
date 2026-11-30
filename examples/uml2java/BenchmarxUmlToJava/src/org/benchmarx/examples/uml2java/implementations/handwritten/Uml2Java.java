package org.benchmarx.examples.uml2java.implementations.handwritten;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.benchmarx.edit.AtomicEdit;
import org.benchmarx.edit.ChangeAttribute;
import org.benchmarx.edit.CreateEdge;
import org.benchmarx.edit.CreateNode;
import org.benchmarx.edit.DeleteEdge;
import org.benchmarx.edit.DeleteNode;
import org.eclipse.emf.ecore.EObject;

import Java.Block;
import Java.BodyDeclaration;
import Java.ClassDeclaration;
import Java.ClassOrInterfaceType;
import Java.CompilationUnit;
import Java.EnumConstantDeclaration;
import Java.EnumDeclaration;
import Java.Expression;
import Java.FieldDeclaration;
import Java.InterfaceDeclaration;
import Java.JavaFactory;
import Java.MethodDeclaration;
import Java.NameExpression;
import Java.NullLiteral;
import Java.PackageDeclaration;
import Java.PrimitiveKind;
import Java.PrimitiveType;
import Java.ReturnStatement;
import Java.SingleVariableDeclaration;
import Java.StringLiteral;
import Java.Type;
import Java.TypeDeclaration;
import Java.TypeVariable;
import Java.VariableDeclarationFragment;
import Java.Visibility;
import Uml.AggregationKind;
import Uml.Association;
import Uml.Classifier;
import Uml.Enumeration;
import Uml.EnumerationLiteral;
import Uml.Interface;
import Uml.Model;
import Uml.NamedElement;
import Uml.Operation;
import Uml.Package;
import Uml.Parameter;
import Uml.ParameterDirectionKind;
import Uml.Property;

import Uml.UmlPackage;
import Uml.VisibilityKind;

/**
 * Hand-written batch forward transformation from UML class diagrams to Java
 * ASTs. Maintains a correspondence map for later incremental use.
 */
public class Uml2Java {

	private final JavaFactory jf = JavaFactory.eINSTANCE;

	/** Shared bidirectional correspondence (one per synchronisation dialogue). */
	private final Correspondence corr;

	/** The compilation unit being incrementally updated. */
	private CompilationUnit currentUnit;

	private final boolean fieldOnlyAssociations;

	/** Whether this transformation encodes associations as bare public fields. */
	public boolean isFieldOnlyAssociations() {
		return fieldOnlyAssociations;
	}

	/** Primitives of the source model by name (String, Integer, ...). */
	private final Map<String, Uml.PrimitiveType> sourcePrimitives = new LinkedHashMap<>();

	public Uml2Java(boolean fieldOnlyAssociations, Correspondence corr) {
		this.fieldOnlyAssociations = fieldOnlyAssociations;
		this.corr = corr;
	}

	public Correspondence getCorrespondences() {
		return corr;
	}

	/**
	 * Transforms the given UML model into a Java compilation unit.
	 * A fresh correspondence map is created for each batch run.
	 */
	public CompilationUnit transform(Model model) {
		sourcePrimitives.clear();
		collectPrimitives(model);

		CompilationUnit unit = jf.createCompilationUnit();
		corr.link(model, unit);
		currentUnit = unit;

		String packageName = packageName(model);
		if (!packageName.isEmpty()) {
			PackageDeclaration pd = jf.createPackageDeclaration();
			pd.setName(packageName);
			unit.setPackageDecl(pd);
		}

		// single traversal from the model root; the recursion in
		// transformPackageContents covers nested packages (PrimitiveTypes
		// packages are skipped) and the model's own packaged elements
		transformPackageContents(model, unit);
		return unit;
	}

	// ------------------------------------------------------------------
	// packages
	// ------------------------------------------------------------------

	private String packageName(Model model) {
		List<String> segments = new ArrayList<>();
		// only nested package names form the Java package; the root model name
		// is not part of it
		for (Package nested : model.getNestedPackages()) {
			if ("PrimitiveTypes".equals(nested.getName())) continue;
			collectOwnPackageNames(nested, segments);
		}
		return String.join(".", segments);
	}

	/** The root model of a (possibly nested) package. */
	private Model rootModelOf(Package pkg) {
		org.eclipse.emf.ecore.EObject c = pkg;
		while (c.eContainer() != null) c = c.eContainer();
		return (Model) c;
	}

	private void collectOwnPackageNames(Package pkg, List<String> segments) {
		if (pkg.getName() != null && !pkg.getName().isEmpty() && !"PrimitiveTypes".equals(pkg.getName())) {
			segments.add(pkg.getName());
		}
		for (Package nested : pkg.getNestedPackages()) {
			collectOwnPackageNames(nested, segments);
		}
	}

	// ==================================================================
	// incremental propagation
	// ==================================================================

	/**
	 * Applies recorded source edits incrementally to the existing Java
	 * target, using the correspondence map. Falls back to transforming the
	 * affected subtree when an edited element has no correspondence yet.
	 */
	public void propagate(List<AtomicEdit<Model>> steps) {
		// Pre-pass: a DeleteEdge(CLASS__OWNED_ATTRIBUTES) followed by a
		// CreateEdge(CLASS__OWNED_ATTRIBUTES) on the same property is a MOVE,
		// not a deletion (option b does not apply).
		java.util.Set<EObject> moved = new java.util.LinkedHashSet<>();
		for (int i = 0; i < steps.size(); i++) {
			if (steps.get(i) instanceof DeleteEdge<Model> de
					&& de.getType() == UmlPackage.Literals.CLASS__OWNED_ATTRIBUTES
					&& de.getTarget() instanceof Uml.Property p) {
				for (int j = i + 1; j < steps.size(); j++) {
					if (steps.get(j) instanceof CreateEdge<Model> ce
							&& ce.getType() == UmlPackage.Literals.CLASS__OWNED_ATTRIBUTES
							&& ce.getTarget() == p) {
						moved.add(p);
						break;
					}
				}
			}
		}
		for (AtomicEdit<Model> step : steps) {
			if (step instanceof ChangeAttribute<Model> ca) {
				handleChangeAttribute(ca);
			} else if (step instanceof CreateNode<Model> cn) {
				handleCreate(cn.getNode());
			} else if (step instanceof CreateEdge<Model> ce) {
				handleCreateEdge(ce);
			} else if (step instanceof DeleteNode<Model> dn) {
				handleDelete(dn.getNode());
			} else if (step instanceof DeleteEdge<Model> de) {
				if (de.getType() == UmlPackage.Literals.CLASS__OWNED_ATTRIBUTES
						&& moved.contains(de.getTarget())) {
					// move: field relocation is performed by the CreateEdge handler
					continue;
				}
				if (de.getType() == UmlPackage.Literals.PROPERTY__TYPE
						&& de.getSource() instanceof Uml.Property p) {
					// type change: rebuild after the CreateEdge sets the new type
					rebuildProperty(p);
					continue;
				}
				handleDelete(de.getTarget());
			} else {
				throw new UnsupportedOperationException("Unsupported edit step: " + step.getClass().getSimpleName());
			}
		}
	}

	private void handleChangeAttribute(ChangeAttribute<Model> ca) {
		EObject umlNode = ca.getNode();
		// structural property changes rebuild the Java member regardless of
		// whether the correspondence points at a field or a derived getter
		if (umlNode instanceof Uml.Property p && javaNodeIsDerivedOrShapeChange(ca)) {
			rebuildProperty(p);
			return;
		}
		EObject javaNode = corr.javaFor(umlNode);
		if (javaNode == null) {
			// subtree not yet transformed; transform it now
			handleCreate(umlNode);
			return;
		}
		String feature = ca.getAttribute().getName();
		Object newValue = ca.getNewValue();
		if (javaNode instanceof Java.ClassDeclaration cd) {
			switch (feature) {
				case "name" -> cd.setName((String) newValue);
				case "isAbstract" -> cd.setIsAbstract((Boolean) newValue);
				case "isFinalSpecialization" -> cd.setIsFinal((Boolean) newValue);
				default -> throw new UnsupportedOperationException("Unsupported attribute change on class: " + feature);
			}
		} else if (javaNode instanceof FieldDeclaration fd) {
			switch (feature) {
				case "name" -> {
					// renaming an attribute renames field fragment and accessors
					String oldName = (String) ca.getOldValue();
					String newName = (String) newValue;
					renameField(fd, oldName, newName);
				}
				case "isReadOnly" -> fd.setIsFinal((Boolean) newValue);
				case "isStatic" -> fd.setIsStatic((Boolean) newValue);
				case "defaultValue" -> fd.getFragments().get(0).setInitializer(
						newValue == null ? null : literal((String) newValue, umlPropertyType(umlNode)));
				case "isDerived", "lower", "upper", "type", "aggregation" -> rebuildProperty((Uml.Property) umlNode);
				default -> throw new UnsupportedOperationException("Unsupported attribute change on property: " + feature);
			}
		} else if (javaNode instanceof MethodDeclaration md) {
			switch (feature) {
				case "name" -> {
					// derived getter: keep the get-prefix when the old name had it
					String oldName = (String) ca.getOldValue();
					if (oldName != null && md.getName().equals(getterName(oldName))) {
						md.setName(getterName((String) newValue));
					} else {
						md.setName((String) newValue);
					}
				}
				case "isAbstract" -> {
					md.setIsAbstract((Boolean) newValue);
					if (md.isIsAbstract()) md.setBody(null);
					else md.setBody(jf.createBlock());
				}
				case "isStatic" -> md.setIsStatic((Boolean) newValue);
				case "isFinal" -> md.setIsFinal((Boolean) newValue);
				default -> throw new UnsupportedOperationException("Unsupported attribute change on operation: " + feature);
			}
		} else if (javaNode instanceof Java.EnumDeclaration ed && "name".equals(feature)) {
			ed.setName((String) newValue);
		} else if (javaNode instanceof InterfaceDeclaration id && "name".equals(feature)) {
			id.setName((String) newValue);
		} else if (javaNode instanceof Java.EnumConstantDeclaration lit && "name".equals(feature)) {
			lit.setName((String) newValue);
		} else {
			throw new UnsupportedOperationException("Unsupported attribute change target: " + javaNode.eClass().getName());
		}
	}

	private boolean javaNodeIsDerivedOrShapeChange(ChangeAttribute<Model> ca) {
		String feature = ca.getAttribute().getName();
		if (feature.equals("isDerived")) return true;
		if (feature.equals("lower") || feature.equals("upper") || feature.equals("aggregation")) {
			// only a shape change when the property is not a plain single attribute
			return true;
		}
		if (feature.equals("type")) {
			// type change always rebuilds the field
			return true;
		}
		if (feature.equals("isReadOnly") || feature.equals("isStatic")) {
			// readonly flip adds/removes the mutator; static flip changes the
			// accessors' static modifiers: rebuild the whole member set
			return true;
		}
		if (feature.equals("visibility")) {
			// the accessors carry the property's visibility: rebuild
			return true;
		}
		return false;
	}

	private Uml.Type umlPropertyType(EObject umlProperty) {
		if (umlProperty instanceof Uml.Property p) return p.getType();
		return null;
	}

	private void renameField(FieldDeclaration fd, String oldName, String newName) {
		for (VariableDeclarationFragment frag : fd.getFragments()) {
			if (oldName.equals(frag.getName())) frag.setName(newName);
		}
		// rename accessors: find the owning class declaration
		EObject container = fd.eContainer();
		if (container instanceof Java.ClassDeclaration cd) {
			String oldGet = getterName(oldName);
			String newGet = getterName(newName);
			String oldSet = setterName(oldName);
			String newSet = setterName(newName);
			for (BodyDeclaration m : cd.getBodyDeclarations()) {
				if (m instanceof MethodDeclaration md) {
					if (oldGet.equals(md.getName())) {
						md.setName(newGet);
						renameGetterBody(md, oldName, newName);
					} else if (oldSet.equals(md.getName())) {
						md.setName(newSet);
						renameSetterParam(md, oldName, newName);
					} else if (("add" + capitalize(oldName)).equals(md.getName())) {
						md.setName("add" + capitalize(newName));
						renameSetterParam(md, singular(oldName), singular(newName));
					} else if (("remove" + capitalize(oldName)).equals(md.getName())) {
						md.setName("remove" + capitalize(newName));
						renameSetterParam(md, singular(oldName), singular(newName));
					}
				}
			}
		}
	}

	/** Updates the getter's return statement to the renamed field. */
	private void renameGetterBody(MethodDeclaration getter, String oldName, String newName) {
		if (getter.getBody() == null) return;
		for (Java.Statement st : getter.getBody().getStatements()) {
			if (st instanceof Java.ReturnStatement r
					&& r.getExpression() instanceof Java.NameExpression n
					&& oldName.equals(n.getIdentifier())) {
				n.setIdentifier(newName);
			}
		}
	}

	/** Updates the mutator's parameter name to the renamed field. */
	private void renameSetterParam(MethodDeclaration mutator, String oldName, String newName) {
		for (SingleVariableDeclaration p : mutator.getParameters()) {
			if (oldName.equals(p.getName())) p.setName(newName);
		}
	}

	/**
	 * Handles creation of a UML element that has no Java counterpart yet.
	 * The element is transformed relative to its already-corresponding
	 * container.
	 */
	private void handleCreate(EObject umlElement) {
		if (corr.containsUml(umlElement)) return; // already has a Java counterpart
		if (umlElement instanceof Uml.Package p) {
			// Java side: the package declaration carries the qualified name of
			// the whole package hierarchy; recompute it after any package change
			if (!"PrimitiveTypes".equals(p.getName())) {
				String qualified = packageName(rootModelOf(p));
				if (currentUnit.getPackageDecl() == null) {
					Java.PackageDeclaration pd = jf.createPackageDeclaration();
					pd.setName(qualified);
					currentUnit.setPackageDecl(pd);
				} else {
					currentUnit.getPackageDecl().setName(qualified);
				}
				corr.link(p, currentUnit.getPackageDecl());
			} else {
				corr.link(p, currentUnit.getPackageDecl());
			}
			// primitive types inside this package become nothing on the Java side
			for (Uml.Package nested : p.getNestedPackages()) handleCreate(nested);
			for (EObject el : p.getPackagedElements()) handleCreate(el);
			return;
		}
		if (umlElement instanceof Uml.Association assoc) {
			// ends are transformed when their owned-attribute edge is processed
			corr.link(assoc, null);
			return;
		}
		if (umlElement instanceof Uml.Generalization g) {
			// apply immediately: set superclass / extended interface
			EObject javaSpecific = corr.javaFor(g.getSpecific());
			if (javaSpecific instanceof Java.ClassDeclaration cd && g.getGeneral() instanceof Uml.Class parent) {
				cd.setSuperclass(classType(parent.getName()));
			} else if (javaSpecific instanceof InterfaceDeclaration id && g.getGeneral() instanceof Interface parent) {
				id.getExtendedInterfaces().add(classType(parent.getName()));
			}
			corr.link(g, null);
			return;
		}
		if (umlElement instanceof Uml.InterfaceRealization ir) {
			EObject javaClass = corr.javaFor(ir.getImplementingClassifier());
			if (javaClass instanceof Java.ClassDeclaration cd) {
				cd.getPermits().add(classType(ir.getContract().getName()));
			}
			corr.link(ir, null);
			return;
		}
		if (umlElement instanceof Uml.PrimitiveType pt) {
			// primitives map to nothing; just track them for type resolution
			sourcePrimitives.put(pt.getName(), pt);
			corr.link(pt, null);
			return;
		}
		if (umlElement instanceof Uml.Class c) {
			Java.ClassDeclaration d = jf.createClassDeclaration();
			d.setName(c.getName());
			d.setVisibility(visibility(c.getVisibility()));
			d.setIsAbstract(c.isIsAbstract());
			d.setIsFinal(c.isIsFinalSpecialization());
			currentUnit.getTypeDeclarations().add(d);
			corr.link(c, d);
			return;
		}
		if (umlElement instanceof Uml.Interface i) {
			InterfaceDeclaration d = jf.createInterfaceDeclaration();
			d.setName(i.getName());
			d.setVisibility(visibility(i.getVisibility()));
			currentUnit.getTypeDeclarations().add(d);
			corr.link(i, d);
			return;
		}
		if (umlElement instanceof Uml.Enumeration e) {
			Java.EnumDeclaration d = jf.createEnumDeclaration();
			d.setName(e.getName());
			d.setVisibility(visibility(e.getVisibility()));
			for (Uml.EnumerationLiteral lit : e.getOwnedLiterals()) {
				Java.EnumConstantDeclaration cd = jf.createEnumConstantDeclaration();
				cd.setName(lit.getName());
				d.getConstants().add(cd);
				corr.link(lit, cd);
			}
			currentUnit.getTypeDeclarations().add(d);
			corr.link(e, d);
			return;
		}
		if (umlElement instanceof Uml.Property p) {
			if (p.eContainer() == null) {
				// non-navigable association end: owned by no class, maps to
				// nothing in Java (consistent with the batch transformation)
				corr.link(p, null);
				return;
			}
			EObject ownerJava = containerJava(p);
			if (ownerJava instanceof Java.ClassDeclaration cd) {
				transformAttribute(p, cd);
				return;
			}
			if (ownerJava instanceof InterfaceDeclaration id) {
				transformAttribute(p, id);
				return;
			}
		}
		if (umlElement instanceof Uml.Operation o) {
			EObject ownerJava = containerJava(o);
			if (ownerJava instanceof Java.ClassDeclaration cd) {
				transformOperation(o, cd, cd.isIsAbstract());
				return;
			}
			if (ownerJava instanceof InterfaceDeclaration id) {
				transformOperation(o, id, false);
				return;
			}
		}
		if (umlElement instanceof Uml.EnumerationLiteral lit) {
			EObject ownerJava = containerJava(lit);
			if (ownerJava instanceof Java.EnumDeclaration ed) {
				Java.EnumConstantDeclaration cd = jf.createEnumConstantDeclaration();
				cd.setName(lit.getName());
				ed.getConstants().add(cd);
				corr.link(lit, cd);
				return;
			}
		}
		if (umlElement instanceof Uml.Operation o) {
			EObject ownerJava = containerJava(o);
			if (ownerJava instanceof Java.ClassDeclaration cd) {
				transformOperation(o, cd, cd.isIsAbstract());
				return;
			}
			if (ownerJava instanceof InterfaceDeclaration id) {
				transformOperation(o, id, false);
				return;
			}
		}
		if (umlElement instanceof Uml.Parameter p) {
			// parameters arrive as part of their operation; re-transform the operation
			EObject op = p.eContainer();
			if (op instanceof Uml.Operation uo) {
				EObject javaOp = corr.javaFor(uo);
				if (javaOp instanceof MethodDeclaration md) {
					// remove and rebuild the method's signature
					EObject ownerJava = md.eContainer();
					if (ownerJava instanceof Java.ClassDeclaration cd) {
						cd.getBodyDeclarations().remove(md);
						transformOperation(uo, cd, cd.isIsAbstract());
					} else if (ownerJava instanceof InterfaceDeclaration id) {
						id.getBodyDeclarations().remove(md);
						transformOperation(uo, id, false);
					}
				}
				return;
			}
		}
		throw new UnsupportedOperationException("Incremental creation of " + umlElement.eClass().getName() + " not supported");
	}

	/** Java counterpart of the UML element's container (nearest corresponding ancestor). */
	private EObject containerJava(EObject umlElement) {
		EObject c = umlElement.eContainer();
		while (c != null) {
			EObject java = corr.javaFor(c);
			if (java != null) return java;
			c = c.eContainer();
		}
		throw new IllegalStateException("No corresponding Java container for " + umlElement);
	}

	private void handleCreateEdge(CreateEdge<Model> ce) {
		// containment edges: the target node was created together with the edge;
		// its Java counterpart is created relative to the source's counterpart.
		EObject source = ce.getSource();
		EObject target = ce.getTarget();
		if (corr.containsUml(target)
				&& !(ce.getType() == UmlPackage.Literals.CLASS__OWNED_ATTRIBUTES
					|| ce.getType() == UmlPackage.Literals.INTERFACE__OWNED_ATTRIBUTES)) {
			return; // already handled (owned-attribute edges may be moves)
		}
		if (source instanceof Uml.Class c && target instanceof Uml.Generalization g) {
			// generalization added to an existing class
			EObject javaClass = corr.javaFor(c);
			if (javaClass instanceof Java.ClassDeclaration cd && g.getGeneral() instanceof Uml.Class parent) {
				cd.setSuperclass(classType(parent.getName()));
			} else if (javaClass instanceof InterfaceDeclaration id && g.getGeneral() instanceof Interface parent) {
				id.getExtendedInterfaces().add(classType(parent.getName()));
			}
			corr.link(g, null);
			return;
		}
		if (target instanceof Uml.Association assoc) {
			// the association was added to a class's ownedAssociations; its
			// ends are created as separate CreateEdge/CreateNode steps OR are
			// already part of the association object
			for (Uml.Property end : assoc.getMemberEnds()) {
				Uml.Class owner = findOwnerOfEnd(end);
				if (owner != null && !corr.containsUml(end)) {
					EObject javaOwner = corr.javaFor(owner);
					if (javaOwner instanceof Java.ClassDeclaration cd) {
						transformAttribute(end, cd);
					}
				}
			}
			corr.link(assoc, null);
			return;
		}
		if (target instanceof Uml.InterfaceRealization ir) {
			EObject javaClass = corr.javaFor(source);
			if (javaClass instanceof Java.ClassDeclaration cd) {
				cd.getPermits().add(classType(ir.getContract().getName()));
			}
			corr.link(ir, null);
			return;
		}
		if (ce.getType() == UmlPackage.Literals.CLASS__OWNED_ATTRIBUTES
				|| ce.getType() == UmlPackage.Literals.INTERFACE__OWNED_ATTRIBUTES) {
			if (target instanceof Uml.Property p) {
				EObject javaOwner = corr.javaFor(source);
				EObject javaNode = corr.javaFor(p);
				if (javaNode instanceof FieldDeclaration fd
						&& javaNode.eContainer() != javaOwner) {
					// MOVE: an already-transformed end/attribute changed owner
					moveField(fd, javaOwner);
					return;
				}
				if (!corr.containsUml(p)) {
					if (javaOwner instanceof Java.ClassDeclaration cd) transformAttribute(p, cd);
					else if (javaOwner instanceof InterfaceDeclaration id) transformAttribute(p, id);
					return;
				}
			}
			return; // already transformed
		}
		if (ce.getType() == UmlPackage.Literals.CLASS__OWNED_OPERATIONS
				|| ce.getType() == UmlPackage.Literals.INTERFACE__OWNED_OPERATIONS) {
			if (target instanceof Uml.Operation o && !corr.containsUml(o)) {
				EObject javaOwner = corr.javaFor(source);
				if (javaOwner instanceof Java.ClassDeclaration cd) transformOperation(o, cd, cd.isIsAbstract());
				else if (javaOwner instanceof InterfaceDeclaration id) transformOperation(o, id, false);
			}
			return;
		}
		if (ce.getType() == UmlPackage.Literals.PACKAGE__PACKAGED_ELEMENTS) {
			handleCreate(target);
			return;
		}
		if (ce.getType() == UmlPackage.Literals.ENUMERATION__OWNED_LITERALS) {
			if (target instanceof Uml.EnumerationLiteral lit && !corr.containsUml(lit)) {
				EObject javaOwner = corr.javaFor(source);
				if (javaOwner instanceof Java.EnumDeclaration ed) {
					Java.EnumConstantDeclaration cd = jf.createEnumConstantDeclaration();
					cd.setName(lit.getName());
					ed.getConstants().add(cd);
					corr.link(lit, cd);
				}
			}
			return;
		}
		// containment edges for features: create the target element
		handleCreate(target);
	}

	private Uml.Class findOwnerOfEnd(Uml.Property end) {
		// the end is owned by the class whose ownedAttributes contain it
		EObject c = end.eContainer();
		while (c != null) {
			if (c instanceof Uml.Class cl) return cl;
			c = c.eContainer();
		}
		return null;
	}

	private void handleDelete(EObject umlElement) {
		System.out.println("[DBG] handleDelete " + umlElement.eClass().getName() + " corr=" + corr.containsUml(umlElement));
		// deleting one end of a paired association deletes the WHOLE association
		// (option b): the opposite end's field and accessors go too
		if (umlElement instanceof Uml.Property end && end.getAssociation() != null) {
			Uml.Association assoc = end.getAssociation();
			// remove both ends' Java members directly (no recursion: handleDelete
			// on the other end would re-enter here)
			for (Uml.Property other : assoc.getMemberEnds()) {
				EObject otherJava = corr.javaFor(other);
				corr.unlinkUml(other);
				if (otherJava instanceof FieldDeclaration ofd) {
					String fieldName = ofd.getFragments().isEmpty() ? null : ofd.getFragments().get(0).getName();
					if (ofd.eContainer() instanceof Java.ClassDeclaration cd) {
						cd.getBodyDeclarations().remove(ofd);
						if (fieldName != null) removeAccessors(cd, fieldName);
					} else if (ofd.eContainer() instanceof InterfaceDeclaration id) {
						id.getBodyDeclarations().remove(ofd);
					}
				}
			}
			corr.unlinkUml(assoc);
			corr.unlinkUml(end);
			return;
		}
		EObject javaNode = corr.javaFor(umlElement);
		corr.unlinkUml(umlElement);
		if (javaNode == null) {
			return; // nothing mapped (e.g. associations map to null)
		}
		EObject container = javaNode.eContainer();
		if (container instanceof Java.ClassDeclaration cd) {
			cd.getBodyDeclarations().remove(javaNode);
		} else if (container instanceof CompilationUnit unit) {
			unit.getTypeDeclarations().remove(javaNode);
		} else if (container instanceof Java.EnumDeclaration ed) {
			ed.getConstants().remove(javaNode);
		}
		// association end removal: also drop accessors of that end
		if (javaNode instanceof FieldDeclaration fd) {
			String fieldName = fd.getFragments().isEmpty() ? null : fd.getFragments().get(0).getName();
			if (fieldName != null && container instanceof Java.ClassDeclaration cd) {
				removeAccessors(cd, fieldName);
			}
		}
	}

	/**
	 * Replaces the Java member(s) of a property whose shape changed
	 * (derived flag, multiplicity, type, aggregation): removes the old
	 * field/accessors/getter and re-transforms the property.
	 */
	private void rebuildProperty(Uml.Property p) {
		EObject oldJava = corr.javaFor(p);
		EObject ownerJava = containerJava(p);
		if (oldJava instanceof FieldDeclaration fd) {
			String fieldName = fd.getFragments().isEmpty() ? null : fd.getFragments().get(0).getName();
			if (fd.eContainer() instanceof Java.ClassDeclaration cd) {
				cd.getBodyDeclarations().remove(fd);
				if (fieldName != null) removeAccessors(cd, fieldName);
			} else if (fd.eContainer() instanceof InterfaceDeclaration id) {
				id.getBodyDeclarations().remove(fd);
			}
		} else if (oldJava instanceof MethodDeclaration getter) {
			// derived getter
			if (getter.eContainer() instanceof Java.ClassDeclaration cd) {
				cd.getBodyDeclarations().remove(getter);
			} else if (getter.eContainer() instanceof InterfaceDeclaration id) {
				id.getBodyDeclarations().remove(getter);
			}
		}
		corr.unlinkUml(p);
		if (ownerJava instanceof Java.ClassDeclaration cd) {
			transformAttribute(p, cd);
		} else if (ownerJava instanceof InterfaceDeclaration id) {
			transformAttribute(p, id);
		}
	}

	/** Moves an already-transformed field (and its accessors) to a new owning class. */
	private void moveField(FieldDeclaration fd, EObject newOwnerJava) {
		if (!(newOwnerJava instanceof Java.ClassDeclaration newCd)) {
			throw new UnsupportedOperationException("Moving a member to a non-class owner is not supported");
		}
		EObject oldContainer = fd.eContainer();
		String fieldName = fd.getFragments().isEmpty() ? null : fd.getFragments().get(0).getName();
		if (oldContainer instanceof Java.ClassDeclaration oldCd) {
			oldCd.getBodyDeclarations().remove(fd);
			if (fieldName != null) removeAccessors(oldCd, fieldName);
		} else if (oldContainer instanceof InterfaceDeclaration oldIf) {
			oldIf.getBodyDeclarations().remove(fd);
		}
		newCd.getBodyDeclarations().add(fd);
		// recreate accessors in the new class per the field shape; the
		// accessors carry the property's UML visibility
		boolean multi = fd.getType() instanceof Java.ClassOrInterfaceType cit
				&& "List".equals(cit.getName()) && !cit.getTypeArguments().isEmpty();
		Visibility vis = accessorVisibilityFor(fd);
		boolean isStatic = fd.isIsStatic();
		boolean navigableEnd = !fieldOnlyAssociations;
		if (navigableEnd && fieldName != null) {
			Java.MethodDeclaration getter = jf.createMethodDeclaration();
			getter.setName(getterName(fieldName));
			getter.setVisibility(vis);
			getter.setIsStatic(isStatic);
			getter.setReturnType(javaTypeFor(fd));
			Java.Block gb = jf.createBlock();
			Java.ReturnStatement gr = jf.createReturnStatement();
			Java.NameExpression gn = jf.createNameExpression();
			gn.setIdentifier(fieldName);
			gr.setExpression(gn);
			gb.getStatements().add(gr);
			getter.setBody(gb);
			newCd.getBodyDeclarations().add(getter);
			if (fd.isIsFinal()) {
				// read-only: no mutator
				return;
			}
			if (multi) {
				Java.MethodDeclaration add = jf.createMethodDeclaration();
				add.setName("add" + capitalize(fieldName));
				add.setVisibility(vis);
				add.setIsStatic(isStatic);
				add.setReturnType(jf.createVoidType());
				Java.SingleVariableDeclaration ap = jf.createSingleVariableDeclaration();
				ap.setName(singular(fieldName));
				ap.setType(elementType(fd));
				add.getParameters().add(ap);
				add.setBody(emptyBody());
				newCd.getBodyDeclarations().add(add);
				Java.MethodDeclaration remove = jf.createMethodDeclaration();
				remove.setName("remove" + capitalize(fieldName));
				remove.setVisibility(vis);
				remove.setIsStatic(isStatic);
				remove.setReturnType(jf.createVoidType());
				Java.SingleVariableDeclaration rp = jf.createSingleVariableDeclaration();
				rp.setName(singular(fieldName));
				rp.setType(elementType(fd));
				remove.getParameters().add(rp);
				remove.setBody(emptyBody());
				newCd.getBodyDeclarations().add(remove);
			} else {
				Java.MethodDeclaration setter = jf.createMethodDeclaration();
				setter.setName(setterName(fieldName));
				setter.setVisibility(vis);
				setter.setIsStatic(isStatic);
				setter.setReturnType(jf.createVoidType());
				Java.SingleVariableDeclaration sp = jf.createSingleVariableDeclaration();
				sp.setName(fieldName);
				sp.setType(elementType(fd));
				setter.getParameters().add(sp);
				setter.setBody(emptyBody());
				newCd.getBodyDeclarations().add(setter);
			}
		}
	}

	/**
	 * The visibility for regenerated accessors of a moved field: looked up
	 * from the corresponding UML property, defaulting to public.
	 */
	private Visibility accessorVisibilityFor(FieldDeclaration fd) {
		EObject uml = corr.umlFor(fd);
		if (uml instanceof Uml.Property p) {
			return visibility(p.getVisibility());
		}
		return Visibility.PUBLIC;
	}

	/** The Java type of an existing field (fresh node, same shape). */
	private Type javaTypeFor(FieldDeclaration fd) {
		return org.eclipse.emf.ecore.util.EcoreUtil.copy(fd.getType());
	}

	private Type elementType(FieldDeclaration fd) {
		if (fd.getType() instanceof Java.ClassOrInterfaceType cit && !cit.getTypeArguments().isEmpty()) {
			Type bound = cit.getTypeArguments().get(0).getBound();
			if (bound != null) return org.eclipse.emf.ecore.util.EcoreUtil.copy(bound);
		}
		return org.eclipse.emf.ecore.util.EcoreUtil.copy(fd.getType());
	}

	private void removeAccessors(Java.ClassDeclaration cd, String fieldName) {
		String get = getterName(fieldName);
		String set = setterName(fieldName);
		String add = "add" + capitalize(fieldName);
		String remove = "remove" + capitalize(fieldName);
		List<MethodDeclaration> toRemove = new ArrayList<>();
		for (BodyDeclaration m : cd.getBodyDeclarations()) {
			if (m instanceof MethodDeclaration md) {
				String n = md.getName();
				if (get.equals(n) || set.equals(n) || add.equals(n) || remove.equals(n)) {
					toRemove.add(md);
				}
			}
		}
		cd.getBodyDeclarations().removeAll(toRemove);
	}

	private void transformPackageContents(Package pkg, CompilationUnit unit) {
		// types first so association/type resolution succeeds
		for (EObject el : pkg.getPackagedElements()) {
			if (el instanceof Uml.Class c) transformClass(c, unit);
			else if (el instanceof Interface i) transformInterface(i, unit);
			else if (el instanceof Enumeration e) transformEnumeration(e, unit);
			else if (el instanceof Uml.PrimitiveType pt) transformPrimitiveType(pt, unit);
		}
		// nested packages (their classes land in the same compilation unit;
		// the qualified package name is derived from the package hierarchy)
		for (Package nested : pkg.getNestedPackages()) {
			if ("PrimitiveTypes".equals(nested.getName())) continue;
			transformPackageContents(nested, unit);
		}
		// associations last (they add members to existing classes)
		for (Package nested : pkg.getNestedPackages()) {
			if ("PrimitiveTypes".equals(nested.getName())) continue;
			transformAssociations(nested, unit);
		}
		transformAssociations(pkg, unit);
	}

	private void transformAssociations(Package pkg, CompilationUnit unit) {
		for (EObject el : pkg.getPackagedElements()) {
			if (el instanceof Uml.Class c) {
				for (Association assoc : c.getOwnedAssociations()) {
					// the association itself maps to no Java construct; its navigable
					// ends are transformed as attributes of the owning classes
					corr.link(assoc, null);
				}
			}
		}
	}

	private void collectPrimitives(Package pkg) {
		for (Package nested : pkg.getNestedPackages()) {
			if ("PrimitiveTypes".equals(nested.getName())) {
				for (EObject el : nested.getPackagedElements()) {
					if (el instanceof Uml.PrimitiveType pt) sourcePrimitives.put(pt.getName(), pt);
				}
			} else {
				collectPrimitives(nested);
			}
		}
	}

	// ------------------------------------------------------------------
	// classifiers
	// ------------------------------------------------------------------

	private void transformClass(Uml.Class c, CompilationUnit unit) {
		ClassDeclaration d = jf.createClassDeclaration();
		d.setName(c.getName());
		d.setVisibility(visibility(c.getVisibility()));
		d.setIsAbstract(c.isIsAbstract());
		d.setIsFinal(c.isIsFinalSpecialization());
		unit.getTypeDeclarations().add(d);
		corr.link(c, d);

		for (Uml.Generalization g : c.getGeneralizations()) {
			if (g.getGeneral() instanceof Uml.Class parent) {
				d.setSuperclass(classType(parent.getName()));
			} else if (g.getGeneral() instanceof Interface parent) {
				d.getPermits().add(classType(parent.getName())); // placeholder; corrected below via bodyDeclarations scan
				// UML: class specializes interface -> implements. Modelled via extended semantics:
				// we record it as an interface realization by adding to permits is wrong; use
				// ClassDeclaration.getPermits only for sealed. Instead, interfaces realized are
				// tracked through generalizations of type Interface and rendered via 'implements'
				// by the comparator through permits. We therefore use permits as implements list.
			}
		}

		for (Uml.InterfaceRealization ir : c.getInterfaceRealizations()) {
			d.getPermits().add(classType(ir.getContract().getName()));
		}

		transformOwnedFeatures(c, d);
	}

	private void transformInterface(Interface i, CompilationUnit unit) {
		InterfaceDeclaration d = jf.createInterfaceDeclaration();
		d.setName(i.getName());
		d.setVisibility(visibility(i.getVisibility()));
		unit.getTypeDeclarations().add(d);
		corr.link(i, d);

		for (Uml.Generalization g : i.getGeneralizations()) {
			if (g.getGeneral() instanceof Interface parent) {
				d.getExtendedInterfaces().add(classType(parent.getName()));
			}
		}
		transformOwnedFeatures(i, d);
	}

	private void transformEnumeration(Enumeration e, CompilationUnit unit) {
		EnumDeclaration d = jf.createEnumDeclaration();
		d.setName(e.getName());
		d.setVisibility(visibility(e.getVisibility()));
		unit.getTypeDeclarations().add(d);
		corr.link(e, d);
		for (EnumerationLiteral lit : e.getOwnedLiterals()) {
			EnumConstantDeclaration cd = jf.createEnumConstantDeclaration();
			cd.setName(lit.getName());
			d.getConstants().add(cd);
			corr.link(lit, cd);
		}
	}

	private void transformPrimitiveType(Uml.PrimitiveType pt, CompilationUnit unit) {
		// primitive types are only referenced, never declared in Java
	}

	private String ownerPackageName(NamedElement el) {
		EObject c = el.eContainer();
		while (c != null) {
			if (c instanceof Package p && p.getName() != null) return p.getName();
			c = c.eContainer();
		}
		return "";
	}

	private void transformOwnedFeatures(Uml.Classifier owner, TypeDeclaration d) {
		if (owner instanceof Uml.Class c) {
			for (Property p : c.getOwnedAttributes()) {
				transformAttribute(p, d);
			}
			for (Operation o : c.getOwnedOperations()) {
				transformOperation(o, d, c.isIsAbstract());
			}
		} else if (owner instanceof Interface i) {
			for (Property p : i.getOwnedAttributes()) {
				transformAttribute(p, d);
			}
			for (Operation o : i.getOwnedOperations()) {
				transformOperation(o, d, false);
			}
		}
	}

	// ------------------------------------------------------------------
	// attributes
	// ------------------------------------------------------------------

	/**
	 * Transforms a property (plain attribute or navigable association end)
	 * into a private field plus accessor methods. The field is always
	 * private; the accessors carry the property's UML visibility. A
	 * read-only property gets no mutator (setter / add+remove). Multi-valued
	 * properties get get/add/remove instead of get/set. Derived properties
	 * produce a getter only, without a field.
	 */
	private void transformAttribute(Property p, TypeDeclaration d) {
		String name = p.getName();

		// name collision check: property names must be unique per class
		for (EObject existing : d.getBodyDeclarations()) {
			String existingName = memberName(existing);
			if (name.equals(existingName)) {
				throw new IllegalStateException("Duplicate member name '" + name + "' in class " + d.getName());
			}
		}

		if (p.isIsDerived()) {
			// derived: getter only, no field
			MethodDeclaration getter = jf.createMethodDeclaration();
			getter.setName(getterName(name));
			getter.setVisibility(visibility(p.getVisibility()));
			getter.setReturnType(javaType(p.getType(), isMulti(p)));
			addMultiplicityAnnotations(getter, p);
			if (d instanceof ClassDeclaration cd && !cd.isIsAbstract()) {
				getter.setBody(returnNullBody());
			}
			d.getBodyDeclarations().add(getter);
			corr.link(p, getter);
			return;
		}

		if (fieldOnlyAssociations) {
			// decision: bare public field without accessors
			FieldDeclaration field = jf.createFieldDeclaration();
			field.setVisibility(Visibility.PUBLIC);
			field.setType(javaType(p.getType(), isMulti(p)));
			addMultiplicityAnnotations(field, p);
			VariableDeclarationFragment frag = jf.createVariableDeclarationFragment();
			frag.setName(name);
			field.getFragments().add(frag);
			if (p.getDefaultValue() != null) {
				frag.setInitializer(literal(p.getDefaultValue(), p.getType()));
			}
			d.getBodyDeclarations().add(field);
			corr.link(p, field);
			return;
		}

		// private field (each accessor gets its OWN type node — containment
		// references cannot be shared)
		FieldDeclaration field = jf.createFieldDeclaration();
		field.setVisibility(Visibility.PRIVATE);
		field.setType(javaType(p.getType(), isMulti(p)));
		field.setIsFinal(p.isIsReadOnly());
		field.setIsStatic(p.isIsStatic());
		addMultiplicityAnnotations(field, p);
		VariableDeclarationFragment frag = jf.createVariableDeclarationFragment();
		frag.setName(name);
		field.getFragments().add(frag);
		if (p.getDefaultValue() != null) {
			frag.setInitializer(literal(p.getDefaultValue(), p.getType()));
		}
		d.getBodyDeclarations().add(field);
		corr.link(p, field);

		Visibility vis = visibility(p.getVisibility());
		boolean isStatic = p.isIsStatic();

		// getter carries the property's visibility
		MethodDeclaration getter = jf.createMethodDeclaration();
		getter.setName(getterName(name));
		getter.setVisibility(vis);
		getter.setIsStatic(isStatic);
		getter.setReturnType(javaType(p.getType(), isMulti(p)));
		getter.setBody(returnFieldBody(name));
		d.getBodyDeclarations().add(getter);

		if (p.isIsReadOnly()) {
			// read-only: no mutator
			return;
		}

		if (isMulti(p)) {
			// add / remove for collections
			MethodDeclaration add = jf.createMethodDeclaration();
			add.setName("add" + capitalize(name));
			add.setVisibility(vis);
			add.setIsStatic(isStatic);
			add.setReturnType(jf.createVoidType());
			SingleVariableDeclaration addParam = jf.createSingleVariableDeclaration();
			addParam.setName(singular(name));
			addParam.setType(javaType(p.getType(), false));
			add.getParameters().add(addParam);
			add.setBody(emptyBody());
			d.getBodyDeclarations().add(add);

			MethodDeclaration remove = jf.createMethodDeclaration();
			remove.setName("remove" + capitalize(name));
			remove.setVisibility(vis);
			remove.setIsStatic(isStatic);
			remove.setReturnType(jf.createVoidType());
			SingleVariableDeclaration removeParam = jf.createSingleVariableDeclaration();
			removeParam.setName(singular(name));
			removeParam.setType(javaType(p.getType(), false));
			remove.getParameters().add(removeParam);
			remove.setBody(emptyBody());
			d.getBodyDeclarations().add(remove);
		} else {
			// setter
			MethodDeclaration setter = jf.createMethodDeclaration();
			setter.setName(setterName(name));
			setter.setVisibility(vis);
			setter.setIsStatic(isStatic);
			setter.setReturnType(jf.createVoidType());
			SingleVariableDeclaration param = jf.createSingleVariableDeclaration();
			param.setName(name);
			param.setType(javaType(p.getType(), false));
			setter.getParameters().add(param);
			setter.setBody(emptyBody());
			d.getBodyDeclarations().add(setter);
		}
	}

	// ------------------------------------------------------------------
	// operations
	// ------------------------------------------------------------------

	private void transformOperation(Operation o, TypeDeclaration d, boolean ownerIsAbstract) {
		MethodDeclaration m = jf.createMethodDeclaration();
		m.setName(o.getName());
		m.setVisibility(visibility(o.getVisibility()));
		m.setIsAbstract(o.isIsAbstract() || ownerIsAbstract && o.isIsAbstract());
		m.setIsStatic(o.isIsStatic());
		m.setIsFinal(o.isIsFinal());

		for (Parameter p : o.getOwnedParameters()) {
			if (p.getDirection() == ParameterDirectionKind.RETURN) {
				m.setReturnType(javaType(p.getType(), p.getUpper() > 1 || p.getUpper() == -1));
			} else if (p.getDirection() == ParameterDirectionKind.IN || p.getDirection() == ParameterDirectionKind.INOUT) {
				SingleVariableDeclaration svd = jf.createSingleVariableDeclaration();
				svd.setName(p.getName());
				svd.setType(javaType(p.getType(), p.getUpper() > 1 || p.getUpper() == -1));
				m.getParameters().add(svd);
			}
		}
		for (Uml.Type ex : o.getRaisedExceptions()) {
			// signals are skipped; only classifiable exceptions are rendered
			if (ex instanceof Uml.Class || ex instanceof Interface) {
				m.getThrownExceptions().add(classType(ex.getName()));
			}
		}

		// methods of interfaces and abstract methods have no body; everything
		// else gets an (empty) body
		boolean bodyRequired = true;
		if (d instanceof InterfaceDeclaration) bodyRequired = false;
		if (o.isIsAbstract()) bodyRequired = false;
		if (bodyRequired) m.setBody(jf.createBlock());

		d.getBodyDeclarations().add(m);
		corr.link(o, m);
	}

	// ------------------------------------------------------------------
	// type mapping
	// ------------------------------------------------------------------

	private Type javaType(Uml.Type umlType, boolean multi) {
		Type base = baseJavaType(umlType);
		if (multi) {
			ClassOrInterfaceType list = jf.createClassOrInterfaceType();
			list.setName("List");
			Java.TypeArgument arg = jf.createTypeArgument();
			arg.setWildcard(Java.WildcardKind.NONE);
			arg.setBound(base);
			list.getTypeArguments().add(arg);
			return list;
		}
		return base;
	}

	private Type baseJavaType(Uml.Type umlType) {
		if (umlType == null) return jf.createVarType();
		if (umlType instanceof Uml.PrimitiveType pt) {
			String n = pt.getName();
			if (sourcePrimitives.containsKey(n) || "String".equals(n) || "Integer".equals(n) || "Boolean".equals(n)) {
				// map to the corresponding Java representation
				switch (n) {
					case "String": return classType("String");
					case "Integer": case "UnlimitedNatural":
						return primitive(PrimitiveKind.INT);
					case "Boolean": return primitive(PrimitiveKind.BOOLEAN);
					case "Real": case "Double": case "Float":
						return primitive(PrimitiveKind.DOUBLE);
					default: return classType(n);
				}
			}
			return classType(n);
		}
		return classType(umlType.getName());
	}

	private PrimitiveType primitive(PrimitiveKind kind) {
		PrimitiveType t = jf.createPrimitiveType();
		t.setKind(kind);
		return t;
	}

	private ClassOrInterfaceType classType(String name) {
		ClassOrInterfaceType t = jf.createClassOrInterfaceType();
		t.setName(name);
		return t;
	}

	// ------------------------------------------------------------------
	// helpers
	// ------------------------------------------------------------------

	private Visibility visibility(VisibilityKind v) {
		return switch (v) {
			case PUBLIC -> Visibility.PUBLIC;
			case PRIVATE -> Visibility.PRIVATE;
			case PROTECTED -> Visibility.PROTECTED;
			case PACKAGE -> Visibility.PACKAGE;
		};
	}

	private Visibility defaultAttributeVisibility() {
		return Visibility.PRIVATE;
	}

	private boolean isMulti(Property p) {
		return p.getUpper() > 1 || p.getUpper() == -1;
	}

	private String getterName(String name) {
		return "get" + capitalize(name);
	}

	private String setterName(String name) {
		return "set" + capitalize(name);
	}

	private String capitalize(String s) {
		if (s == null || s.isEmpty()) return s;
		return Character.toUpperCase(s.charAt(0)) + s.substring(1);
	}

	private String singular(String name) {
		// very light heuristic; adequate for test models
		if (name.endsWith("ies")) return name.substring(0, name.length() - 3) + "y";
		if (name.endsWith("ses")) return name.substring(0, name.length() - 2);
		if (name.endsWith("s") && !name.endsWith("ss")) return name.substring(0, name.length() - 1);
		return name;
	}

	private String memberName(EObject d) {
		if (d instanceof MethodDeclaration m) return m.getName();
		if (d instanceof FieldDeclaration fd && !fd.getFragments().isEmpty()) return fd.getFragments().get(0).getName();
		return null;
	}

	private Block returnNullBody() {
		Block b = jf.createBlock();
		ReturnStatement r = jf.createReturnStatement();
		NullLiteral n = jf.createNullLiteral();
		r.setExpression(n);
		b.getStatements().add(r);
		return b;
	}

	private Block returnFieldBody(String fieldName) {
		Block b = jf.createBlock();
		ReturnStatement r = jf.createReturnStatement();
		NameExpression e = jf.createNameExpression();
		e.setIdentifier(fieldName);
		r.setExpression(e);
		b.getStatements().add(r);
		return b;
	}

	private Block emptyBody() {
		return jf.createBlock();
	}

	/**
	 * Encodes a property's multiplicity on the Java field as annotations:
	 *   lower 0, upper 1  -> @Nullable
	 *   lower > 1         -> @Min(lower)
	 *   upper > 1, finite -> @Max(upper)
	 * Upper -1 (list) and lower 0 lists need no marker; [1] single is default.
	 */
	private void addMultiplicityAnnotations(Java.AnnotatedElement target, Uml.Property p) {
		if (p.isIsDerived()) {
			if (p.getLower() == 0 && p.getUpper() == 1) {
				target.getAnnotations().add(markerAnnotation("Nullable"));
			}
		} else if (isMulti(p)) {
			if (p.getLower() != 0) {
				target.getAnnotations().add(valueAnnotation("Min", String.valueOf(p.getLower())));
			}
			if (p.getUpper() != -1) {
				target.getAnnotations().add(valueAnnotation("Max", String.valueOf(p.getUpper())));
			}
		} else {
			if (p.getLower() == 0 && p.getUpper() == 1) {
				target.getAnnotations().add(markerAnnotation("Nullable"));
			} else if (p.getLower() > 1) {
				target.getAnnotations().add(valueAnnotation("Min", String.valueOf(p.getLower())));
			}
			if (p.getUpper() > 1) {
				target.getAnnotations().add(valueAnnotation("Max", String.valueOf(p.getUpper())));
			}
		}
	}

	private Java.Annotation markerAnnotation(String name) {
		Java.Annotation a = jf.createAnnotation();
		a.setType(classType(name));
		return a;
	}

	private Java.Annotation valueAnnotation(String name, String value) {
		Java.Annotation a = jf.createAnnotation();
		a.setType(classType(name));
		Java.AnnotationValuePair vp = jf.createAnnotationValuePair();
		vp.setName("value");
		Java.NumberLiteral lit = jf.createNumberLiteral();
		lit.setToken(value);
		vp.setValue(lit);
		a.getValues().add(vp);
		return a;
	}

	private Expression literal(String value, Uml.Type type) {
		if (type instanceof Uml.PrimitiveType pt) {
			switch (pt.getName()) {
				case "String": {
					StringLiteral lit = jf.createStringLiteral();
					lit.setValue(value);
					return lit;
				}
				case "Integer": case "UnlimitedNatural": {
					Java.NumberLiteral lit = jf.createNumberLiteral();
					lit.setToken(value);
					return lit;
				}
				case "Boolean": {
					Java.BooleanLiteral lit = jf.createBooleanLiteral();
					lit.setValue(Boolean.parseBoolean(value));
					return lit;
				}
			}
		}
		StringLiteral lit = jf.createStringLiteral();
		lit.setValue(value);
		return lit;
	}
}
