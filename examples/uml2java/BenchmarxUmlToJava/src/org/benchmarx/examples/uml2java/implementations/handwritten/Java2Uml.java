package org.benchmarx.examples.uml2java.implementations.handwritten;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.eclipse.emf.ecore.EObject;

import Java.Block;
import Java.BodyDeclaration;
import Java.ClassDeclaration;
import Java.ClassOrInterfaceType;
import Java.CompilationUnit;
import Java.EnumConstantDeclaration;
import Java.EnumDeclaration;
import Java.FieldDeclaration;
import Java.InterfaceDeclaration;
import Java.MethodDeclaration;
import Java.PackageDeclaration;
import Java.SingleVariableDeclaration;
import Java.Type;
import Java.TypeArgument;
import Java.VariableDeclarationFragment;
import Java.Visibility;
import Uml.AggregationKind;
import Uml.Association;
import Uml.Enumeration;
import Uml.EnumerationLiteral;
import Uml.Interface;
import Uml.Model;
import Uml.Operation;
import Uml.Package;
import Uml.Parameter;
import Uml.ParameterDirectionKind;
import Uml.PrimitiveType;
import Uml.Property;
import Uml.UmlFactory;
import Uml.VisibilityKind;

/**
 * Hand-written batch backward transformation from Java ASTs to UML class
 * diagrams. Recognises exactly the shapes the forward direction generates
 * (mirror mapping), so forward-then-backward roundtrips restore the source.
 *
 *   - field + getXxx + setXxx            -> writable property (end candidate if class-typed)
 *   - List-typed field + get/add/remove  -> writable multi-valued property (end candidate)
 *   - field + getXxx, no mutator         -> read-only property (isReadOnly)
 *   - field without accessors            -> plain attribute
 *   - lone getXxx (no field, no setter)  -> derived property (isDerived)
 * The field is always private; the accessors carry the property's
 * visibility.
 */
public class Java2Uml {

	private final Correspondence corr;

	public Java2Uml(Correspondence corr) {
		this.corr = corr;
	}

	private final UmlFactory uf = UmlFactory.eINSTANCE;

	/** All classes by name, for type resolution and association pairing. */
	private final Map<String, Uml.Class> classesByName = new LinkedHashMap<>();

	/** All interfaces by name. */
	private final Map<String, Interface> interfacesByName = new LinkedHashMap<>();

	/** Navigable-end candidates per owning class (paired in pass 2). */
	private final Map<Uml.Class, List<Property>> endCandidates = new LinkedHashMap<>();

	/** Primitive types package of the target model, created lazily. */
	private Package primitiveTypesPkg;

	/** Non-primitive end candidates with their Java type name (for pairing). */
	private final Map<Property, String> endTypeNames = new LinkedHashMap<>();

	/** End candidates with their full Java type (for primitive resolution). */
	private final Map<Property, Type> endJavaTypes = new LinkedHashMap<>();

	public Correspondence getCorrespondences() {
		return corr;
	}

	/**
	 * Transforms the given compilation unit into a UML model. A fresh
	 * correspondence map is created per batch run.
	 */
	public Model transform(CompilationUnit unit) {
		classesByName.clear();
		deletedClassNames.clear();
		interfacesByName.clear();
		endCandidates.clear();
		endTypeNames.clear();
		endJavaTypes.clear();
		primitiveTypesPkg = null;

		Model model = uf.createModel();
		model.setName("UmlModel");
		corr.link(model, unit);

		String packageName = unit.getPackageDecl() == null ? "" : unit.getPackageDecl().getName();
		Package target = model;
		if (!packageName.isEmpty()) {
			// the qualified name encodes the package hierarchy: a.b -> a -> b
			for (String segment : packageName.split("\\.")) {
				Package nested = null;
				for (Package p : target.getNestedPackages()) {
					if (segment.equals(p.getName())) {
						nested = p;
						break;
					}
				}
				if (nested == null) {
					nested = uf.createPackage();
					nested.setName(segment);
					target.getNestedPackages().add(nested);
				}
				target = nested;
			}
			corr.link(target, unit.getPackageDecl());
		}
		setTargetPackage(target);

		// pass 1: classifiers (classes registered for type resolution)
		for (Java.TypeDeclaration d : unit.getTypeDeclarations()) {
			if (d instanceof ClassDeclaration c) transformClass(c, target);
			else if (d instanceof InterfaceDeclaration i) transformInterface(i, target);
			else if (d instanceof EnumDeclaration e) transformEnum(e, target);
		}
		// pass 2: pair navigable ends into associations
		for (Uml.Class uc : new ArrayList<>(classesByName.values())) {
			pairEnds(uc, target);
		}
		return model;
	}

	// ------------------------------------------------------------------
	// pass 1: classifiers
	// ------------------------------------------------------------------

	private void transformClass(ClassDeclaration c, Package pkg) {
		Uml.Class uc = uf.createClass();
		uc.setName(c.getName());
		uc.setVisibility(visibility(c.getVisibility()));
		uc.setIsAbstract(c.isIsAbstract());
		uc.setIsFinalSpecialization(c.isIsFinal());
		pkg.getPackagedElements().add(uc);
		corr.link(uc, c);
		classesByName.put(c.getName(), uc);

		if (c.getSuperclass() != null) {
			Uml.Class parent = resolveClassRef(c.getSuperclass().getName(), pkg);
			Uml.Generalization g = uf.createGeneralization();
			g.setGeneral(parent);
			g.setSpecific(uc);
		}
		for (ClassOrInterfaceType t : c.getPermits()) {
			Interface contract = resolveInterfaceRef(t.getName(), pkg);
			Uml.InterfaceRealization ir = uf.createInterfaceRealization();
			ir.setContract(contract);
			ir.setImplementingClassifier(uc);
		}

		analyseMembers(c, uc);
	}

	private void transformInterface(InterfaceDeclaration i, Package pkg) {
		Interface ui = uf.createInterface();
		ui.setName(i.getName());
		ui.setVisibility(visibility(i.getVisibility()));
		pkg.getPackagedElements().add(ui);
		corr.link(ui, i);
		interfacesByName.put(i.getName(), ui);

		for (ClassOrInterfaceType t : i.getExtendedInterfaces()) {
			Interface parent = resolveInterfaceRef(t.getName(), pkg);
			Uml.Generalization g = uf.createGeneralization();
			g.setGeneral(parent);
			g.setSpecific(ui);
		}
		for (BodyDeclaration m : i.getBodyDeclarations()) {
			if (m instanceof MethodDeclaration md) {
				transformOperation(md, ui);
			}
		}
	}

	private void transformEnum(EnumDeclaration e, Package pkg) {
		Enumeration ue = uf.createEnumeration();
		ue.setName(e.getName());
		ue.setVisibility(visibility(e.getVisibility()));
		pkg.getPackagedElements().add(ue);
		corr.link(ue, e);
		for (EnumConstantDeclaration cd : e.getConstants()) {
			EnumerationLiteral lit = uf.createEnumerationLiteral();
			lit.setName(cd.getName());
			ue.getOwnedLiterals().add(lit);
			corr.link(lit, cd);
		}
	}

	// ------------------------------------------------------------------
	// member analysis (fields + accessor patterns + operations)
	// ------------------------------------------------------------------

	private void analyseMembers(ClassDeclaration c, Uml.Class uc) {
		Map<String, FieldInfo> fields = new LinkedHashMap<>();
		Map<String, List<MethodDeclaration>> methods = new LinkedHashMap<>();

		for (BodyDeclaration m : c.getBodyDeclarations()) {
			if (m instanceof FieldDeclaration fd) {
				for (VariableDeclarationFragment frag : fd.getFragments()) {
					fields.put(frag.getName(), new FieldInfo(fd, frag));
				}
			} else if (m instanceof MethodDeclaration md) {
				methods.computeIfAbsent(md.getName(), k -> new ArrayList<>()).add(md);
			}
		}

		for (Map.Entry<String, FieldInfo> entry : fields.entrySet()) {
			String name = entry.getKey();
			FieldInfo info = entry.getValue();
			boolean multi = isListType(info.field().getType());
			boolean hasGetter = findMethod(methods, getterName(name)) != null;
			boolean hasSetter = findMethod(methods, setterName(name)) != null;
			boolean hasAdd = findMethod(methods, "add" + capitalize(name)) != null
					|| findMethod(methods, "remove" + capitalize(name)) != null;

			Property p = uf.createProperty();
			p.setName(name);
			// the accessors carry the property's visibility; fall back to the
			// field's own visibility when no accessor exists
			p.setVisibility(accessorVisibility(hasGetter ? findMethod(methods, getterName(name)) : null,
					info.field()));
			p.setIsStatic(info.field().isIsStatic());
			// read-only is encoded by the ABSENCE of a mutator (setter /
			// add+remove); the final modifier is not the encoding
			p.setIsReadOnly(!hasSetter && !(multi && hasAdd));
			java.util.List<Java.Annotation> ann = info.field().getAnnotations();
			if (multi) {
				p.setLower(annotationInt(ann, "Min", 0));
				p.setUpper(annotationInt(ann, "Max", -1));
			} else {
				boolean nullable = hasAnnotation(ann, "Nullable");
				p.setLower(nullable ? 0 : 1);
				p.setUpper(annotationInt(ann, "Max", 1));
				if (p.getLower() < 1 && !nullable) p.setLower(0); // Min without Nullable
			}
			// association ends own their type node in UML; resolve in pass 2
			p.setType(null);
			endTypeNames.put(p, javaTypeName(info.field().getType()));
			endJavaTypes.put(p, info.field().getType());
			uc.getOwnedAttributes().add(p);
			corr.link(p, info.field());

			setDefaultValue(p, info.fragment());
			if (hasSetter || (multi && hasAdd)) {
				// writable property: end candidate (paired into an
				// association in pass 2 when class-typed)
				endCandidates.computeIfAbsent(uc, k -> new ArrayList<>()).add(p);
			}
			if (!hasSetter && !hasAdd) {
				// not an end candidate: plain (possibly read-only) attribute,
				// resolve type now
				p.setType(umlType(info.field().getType(), pkg()));
			}
		}

		// derived properties: getters without a matching field
		for (Map.Entry<String, List<MethodDeclaration>> entry : methods.entrySet()) {
			for (MethodDeclaration md : entry.getValue()) {
				String potentialField = decapitalize(entry.getKey().substring(3));
				boolean getterPattern = entry.getKey().startsWith("get") && md.getParameters().isEmpty()
						&& !fields.containsKey(potentialField);
				if (getterPattern) {
					Property p = uf.createProperty();
					p.setName(potentialField);
					p.setVisibility(visibility(md.getVisibility()));
					p.setIsDerived(true);
					java.util.List<Java.Annotation> ann = md.getAnnotations();
					boolean nullable = hasAnnotation(ann, "Nullable");
					p.setLower(nullable ? 0 : 1);
					p.setUpper(annotationInt(ann, "Max", 1));
					p.setType(md.getReturnType() == null ? null : umlType(md.getReturnType(), pkg()));
					uc.getOwnedAttributes().add(p);
					corr.link(p, md);
					continue;
				}
				if (isConsumedAccessor(entry.getKey(), fields)) continue;
				transformOperation(md, uc);
			}
		}
	}

	/** Accessor methods (get/set/add/remove of known fields) do not become operations. */
	private boolean isConsumedAccessor(String methodName, Map<String, FieldInfo> fields) {
		for (String fieldName : fields.keySet()) {
			if (methodName.equals(getterName(fieldName))
					|| methodName.equals(setterName(fieldName))
					|| methodName.equals("add" + capitalize(fieldName))
					|| methodName.equals("remove" + capitalize(fieldName))) {
				return true;
			}
		}
		return false;
	}

	private void transformOperation(MethodDeclaration md, Uml.Classifier owner) {
		Operation o = uf.createOperation();
		o.setName(md.getName());
		o.setVisibility(visibility(md.getVisibility()));
		o.setIsStatic(md.isIsStatic());
		o.setIsFinal(md.isIsFinal());
		boolean bodyless = md.getBody() == null;
		o.setIsAbstract(md.isIsAbstract() || (owner instanceof Uml.Class cc && cc.isIsAbstract() && bodyless));
		if (owner instanceof Uml.Class oc) {
			oc.getOwnedOperations().add(o);
		} else if (owner instanceof Interface oi) {
			oi.getOwnedOperations().add(o);
		}
		corr.link(o, md);

		for (SingleVariableDeclaration p : md.getParameters()) {
			Parameter up = uf.createParameter();
			up.setName(p.getName());
			up.setDirection(ParameterDirectionKind.IN);
			up.setLower(1);
			up.setUpper(1);
			up.setType(umlType(p.getType(), pkg()));
			o.getOwnedParameters().add(up);
			corr.link(up, p);
		}
		if (md.getReturnType() != null && !(md.getReturnType() instanceof Java.VoidType)) {
			Parameter ret = uf.createParameter();
			ret.setName("return");
			ret.setDirection(ParameterDirectionKind.RETURN);
			ret.setLower(1);
			ret.setUpper(1);
			ret.setType(umlType(md.getReturnType(), pkg()));
			o.getOwnedParameters().add(ret);
			corr.link(ret, md);
		}
		for (ClassOrInterfaceType t : md.getThrownExceptions()) {
			Uml.Class ex = classesByName.get(t.getName());
			if (ex != null) {
				o.getRaisedExceptions().add(ex);
			}
		}
	}

	// ------------------------------------------------------------------
	// pass 2: pair navigable ends into associations
	// ------------------------------------------------------------------

	private void pairEnds(Uml.Class uc, Package pkg) {
		List<Property> ends = endCandidates.get(uc);
		if (ends == null) return;
		for (Property end : ends) {
			if (end.getAssociation() != null) continue;
			String typeName = endTypeNames.get(end);
			Uml.Class other = typeName == null ? null : classesByName.get(typeName);
			if (other == null) {
				// not a class-to-class end: plain attribute with resolved type
				Type javaType = endJavaTypes.get(end);
				end.setType(javaType != null ? umlType(javaType, pkg) : umlTypeByName(typeName, pkg));
				continue;
			}
			Association assoc = uf.createAssociation();
			uc.getOwnedAssociations().add(assoc);
			assoc.getMemberEnds().add(end);
			end.setAssociation(assoc);
			end.setType(other);

			// find the opposite end owned by 'other' typed with uc
			Property opposite = null;
			List<Property> otherCandidates = endCandidates.get(other);
			if (otherCandidates != null) {
				for (Property candidate : otherCandidates) {
					if (candidate.getAssociation() == null && uc.getName().equals(endTypeNames.get(candidate))) {
						opposite = candidate;
						break;
					}
				}
			}
			if (opposite != null) {
				assoc.getMemberEnds().add(opposite);
				opposite.setAssociation(assoc);
				opposite.setType(uc);
			}
		}
	}

	// ------------------------------------------------------------------
	// type mapping
	// ------------------------------------------------------------------

	private String javaTypeName(Type t) {
		if (t instanceof ClassOrInterfaceType cit) {
			if ("List".equals(cit.getName()) && !cit.getTypeArguments().isEmpty()) {
				TypeArgument arg = cit.getTypeArguments().get(0);
				if (arg.getBound() instanceof ClassOrInterfaceType bound) return bound.getName();
			}
			return cit.getName();
		}
		return null;
	}

	private boolean isListType(Type t) {
		return t instanceof ClassOrInterfaceType cit && "List".equals(cit.getName())
				&& !cit.getTypeArguments().isEmpty();
	}

	private Uml.Type umlType(Type javaType, Package pkg) {
		String name = javaTypeName(javaType);
		if (name == null) {
			if (javaType instanceof Java.PrimitiveType pt) {
				return switch (pt.getKind()) {
					case BOOLEAN -> primitive("Boolean", pkg);
					case DOUBLE, FLOAT -> primitive("Real", pkg);
					default -> primitive("Integer", pkg);
				};
			}
			return primitive("Integer", pkg);
		}
		return umlTypeByName(name, pkg);
	}

	private Uml.Type umlTypeByName(String name, Package pkg) {
		Uml.Class c = classesByName.get(name);
		if (c != null) return c;
		Interface i = interfacesByName.get(name);
		if (i != null) return i;
		return switch (name) {
			case "String" -> primitive("String", pkg);
			case "Integer" -> primitive("Integer", pkg);
			case "Boolean" -> primitive("Boolean", pkg);
			case "Double", "Real", "Float" -> primitive("Real", pkg);
			default -> resolveClassRef(name, pkg);
		};
	}

	private Uml.Class resolveClassRef(String name, Package pkg) {
		Uml.Class existing = classesByName.get(name);
		if (existing != null) return existing;
		// reference to a class outside the compilation unit: create a stub
		Uml.Class stub = uf.createClass();
		stub.setName(name);
		stub.setVisibility(VisibilityKind.PACKAGE);
		pkg().getPackagedElements().add(stub);
		classesByName.put(name, stub);
		return stub;
	}

	private Interface resolveInterfaceRef(String name, Package pkg) {
		Interface existing = interfacesByName.get(name);
		if (existing != null) return existing;
		Interface stub = uf.createInterface();
		stub.setName(name);
		stub.setVisibility(VisibilityKind.PACKAGE);
		pkg().getPackagedElements().add(stub);
		interfacesByName.put(name, stub);
		return stub;
	}

	private PrimitiveType primitive(String name, Package pkg) {
		if (primitiveTypesPkg == null) {
			primitiveTypesPkg = uf.createPackage();
			primitiveTypesPkg.setName("PrimitiveTypes");
			((Model) rootOf(pkg)).getNestedPackages().add(primitiveTypesPkg);
		}
		for (org.eclipse.emf.ecore.EObject el : primitiveTypesPkg.getPackagedElements()) {
			if (el instanceof Uml.PrimitiveType pt && name.equals(pt.getName())) return pt;
		}
		Uml.PrimitiveType pt = uf.createPrimitiveType();
		pt.setName(name);
		primitiveTypesPkg.getPackagedElements().add(pt);
		return pt;
	}

	private Uml.NamedElement rootOf(Package pkg) {
		EObject e = pkg;
		while (e.eContainer() != null) e = e.eContainer();
		return (Uml.NamedElement) e;
	}

	/** The package new stubs and references belong to; set from the model root. */
	private Package currentPkg;

	private Package pkg() {
		return currentPkg;
	}

	public void setTargetPackage(Package pkg) {
		this.currentPkg = pkg;
	}

	// ------------------------------------------------------------------
	// helpers
	// ------------------------------------------------------------------

	private record FieldInfo(FieldDeclaration field, VariableDeclarationFragment fragment) {}

	private void setDefaultValue(Property p, VariableDeclarationFragment frag) {
		Java.Expression init = frag.getInitializer();
		if (init instanceof Java.StringLiteral sl) {
			p.setDefaultValue(sl.getValue());
		} else if (init instanceof Java.NumberLiteral nl) {
			p.setDefaultValue(nl.getToken());
		} else if (init instanceof Java.BooleanLiteral bl) {
			p.setDefaultValue(String.valueOf(bl.isValue()));
		} else if (init instanceof Java.NullLiteral) {
			p.setDefaultValue("null");
		}
	}

	private int annotationInt(java.util.List<Java.Annotation> annotations, String name, int dflt) {
		for (Java.Annotation a : annotations) {
			if (a.getType() != null && name.equals(a.getType().getName())) {
				for (Java.AnnotationValuePair vp : a.getValues()) {
					if ("value".equals(vp.getName()) && vp.getValue() instanceof Java.NumberLiteral lit) {
						try { return Integer.parseInt(lit.getToken()); } catch (NumberFormatException e) { return dflt; }
					}
				}
			}
		}
		return dflt;
	}

	private boolean hasAnnotation(java.util.List<Java.Annotation> annotations, String name) {
		for (Java.Annotation a : annotations) {
			if (a.getType() != null && name.equals(a.getType().getName())) return true;
		}
		return false;
	}

	private MethodDeclaration findMethod(Map<String, List<MethodDeclaration>> methods, String name) {
		List<MethodDeclaration> l = methods.get(name);
		return l == null || l.isEmpty() ? null : l.get(0);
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

	private String decapitalize(String s) {
		if (s == null || s.isEmpty()) return s;
		return Character.toLowerCase(s.charAt(0)) + s.substring(1);
	}

	/** The property's visibility: taken from the accessor if present, else from the field. */
	private VisibilityKind accessorVisibility(MethodDeclaration accessor, FieldDeclaration field) {
		if (accessor != null) {
			return visibility(accessor.getVisibility());
		}
		return visibility(field.getVisibility());
	}

	private VisibilityKind visibility(Visibility v) {
		return switch (v) {
			case PUBLIC -> VisibilityKind.PUBLIC;
			case PRIVATE -> VisibilityKind.PRIVATE;
			case PROTECTED -> VisibilityKind.PROTECTED;
			case PACKAGE -> VisibilityKind.PACKAGE;
		};
	}

	// ==================================================================
	// incremental backward propagation (class-granularity reconciliation)
	// ==================================================================

	/**
	 * Applies recorded Java edits incrementally: determines the affected type
	 * declarations and re-derives their UML counterparts in place. Structural
	 * Java edits are coarse, so class granularity is exact for the shapes
	 * this benchmark handles.
	 */
	/** The existing UML model that incremental reconciliation updates. */
	private Model existingModel;

	public void setExistingModel(Model model) {
		this.existingModel = model;
	}

	/** Classes deleted since the last batch transform (persist across rounds). */
	private final java.util.Set<String> deletedClassNames = new java.util.LinkedHashSet<>();

	public void propagate(java.util.List<org.benchmarx.edit.AtomicEdit<CompilationUnit>> steps) {
		if (existingModel != null) {
			// adopt existing PrimitiveTypes package instead of creating a second one
			for (Package p : existingModel.getNestedPackages()) {
				if ("PrimitiveTypes".equals(p.getName())) {
					primitiveTypesPkg = p;
					break;
				}
			}
			// register the existing classifiers so type resolution finds them
			// instead of creating stubs
			classesByName.clear();
			interfacesByName.clear();
			for (Package p : existingModel.getNestedPackages()) {
				registerClassifiers(p);
			}
			// reuse the model-level package linked to the unit's package declaration,
			// or the model itself when there is no package declaration
			Package container = null;
			for (Map.Entry<EObject, EObject> e : corr.pairs()) {
				if (e.getKey() instanceof Package p && e.getValue() instanceof PackageDeclaration
						&& p.eContainer() == existingModel) {
					container = p;
					break;
				}
			}
			setTargetPackage(container != null ? container : existingModel);
		} else {
			setTargetPackage(currentUmlContainer());
		}
		java.util.Set<ClassDeclaration> affected = new java.util.LinkedHashSet<>();
		java.util.List<ClassDeclaration> deleted = new ArrayList<>();
		java.util.Set<InterfaceDeclaration> affectedIfaces = new java.util.LinkedHashSet<>();
		java.util.List<InterfaceDeclaration> deletedIfaces = new ArrayList<>();
		java.util.Set<EnumDeclaration> affectedEnums = new java.util.LinkedHashSet<>();
		java.util.List<EnumDeclaration> deletedEnums = new ArrayList<>();
		for (org.benchmarx.edit.AtomicEdit<CompilationUnit> step : steps) {
			collectAffected(step, affected, deleted, affectedIfaces, deletedIfaces, affectedEnums, deletedEnums);
		}
		for (ClassDeclaration cd : deleted) {
			deleteUmlFor(cd);
		}
		for (InterfaceDeclaration id : deletedIfaces) {
			deleteUmlFor(id);
		}
		for (EnumDeclaration ed : deletedEnums) {
			deleteUmlFor(ed);
		}
		java.util.Set<Uml.Class> toPair = new java.util.LinkedHashSet<>();
		for (ClassDeclaration cd : affected) {
			if (deleted.contains(cd)) continue;
			if (corr.containsJava(cd)) {
				toPair.addAll(reconcileClass(cd));
			} else {
				createUmlFor(cd);
			}
		}
		for (InterfaceDeclaration id : affectedIfaces) {
			if (deletedIfaces.contains(id)) continue;
			if (corr.containsJava(id)) {
				reconcileInterface(id);
			} else {
				transformInterface(id, pkg());
			}
		}
		for (EnumDeclaration ed : affectedEnums) {
			if (deletedEnums.contains(ed)) continue;
			if (corr.containsJava(ed)) {
				reconcileEnum(ed);
			} else {
				transformEnum(ed, pkg());
			}
		}
		// re-pair ends of affected classes and their opposites
		for (ClassDeclaration cd : affected) {
			if (corr.umlFor(cd) instanceof Uml.Class uc) toPair.add(uc);
			for (BodyDeclaration m : cd.getBodyDeclarations()) {
				if (m instanceof FieldDeclaration fd) {
					Uml.Class other = classesByName.get(javaTypeName(fd.getType()));
					if (other != null) toPair.add(other);
				}
			}
		}
		for (Uml.Class uc : toPair) {
			pairEnds(uc, pkg());
		}
		if (existingModel != null) {
		}
	}

	private void collectAffected(org.benchmarx.edit.AtomicEdit<CompilationUnit> step,
			java.util.Set<ClassDeclaration> affected, java.util.List<ClassDeclaration> deleted,
			java.util.Set<InterfaceDeclaration> affectedIfaces, java.util.List<InterfaceDeclaration> deletedIfaces,
			java.util.Set<EnumDeclaration> affectedEnums, java.util.List<EnumDeclaration> deletedEnums) {
		if (step instanceof org.benchmarx.edit.CreateNode<?> cn) {
			affectedByNode(cn.getNode(), affected, deleted, affectedIfaces, deletedIfaces, affectedEnums, deletedEnums);
		} else if (step instanceof org.benchmarx.edit.ChangeAttribute<?> ca) {
			affectedByNode(ca.getNode(), affected, deleted, affectedIfaces, deletedIfaces, affectedEnums, deletedEnums);
		} else if (step instanceof org.benchmarx.edit.DeleteNode<?> dn) {
			affectedByNode(dn.getNode(), affected, deleted, affectedIfaces, deletedIfaces, affectedEnums, deletedEnums);
		} else if (step instanceof org.benchmarx.edit.CreateEdge<?> ce) {
			affectedByNode(ce.getSource(), affected, deleted, affectedIfaces, deletedIfaces, affectedEnums, deletedEnums);
			affectedByNode(ce.getTarget(), affected, deleted, affectedIfaces, deletedIfaces, affectedEnums, deletedEnums);
		} else if (step instanceof org.benchmarx.edit.DeleteEdge<?> de) {
			affectedByNode(de.getSource(), affected, deleted, affectedIfaces, deletedIfaces, affectedEnums, deletedEnums);
			affectedByNode(de.getTarget(), affected, deleted, affectedIfaces, deletedIfaces, affectedEnums, deletedEnums);
		}
	}

	/** Registers all classes and interfaces of the package (recursively) for type resolution. */
	private void registerClassifiers(Package pkg) {
		for (org.eclipse.emf.ecore.EObject el : pkg.getPackagedElements()) {
			if (el instanceof Uml.Class c) {
				classesByName.put(c.getName(), c);
			} else if (el instanceof Interface i) {
				interfacesByName.put(i.getName(), i);
			} else if (el instanceof Package nested) {
				registerClassifiers(nested);
			}
		}
	}

	private void affectedByNode(EObject node, java.util.Set<ClassDeclaration> affected, java.util.List<ClassDeclaration> deleted,
			java.util.Set<InterfaceDeclaration> affectedIfaces, java.util.List<InterfaceDeclaration> deletedIfaces,
			java.util.Set<EnumDeclaration> affectedEnums, java.util.List<EnumDeclaration> deletedEnums) {
		if (node instanceof ClassDeclaration cd) {
			if (corr.containsJava(cd) && cd.eContainer() == null) {
				deleted.add(cd);
			} else {
				affected.add(cd);
			}
			return;
		}
		if (node instanceof InterfaceDeclaration id) {
			if (corr.containsJava(id) && id.eContainer() == null) {
				deletedIfaces.add(id);
			} else {
				affectedIfaces.add(id);
			}
			return;
		}
		if (node instanceof EnumDeclaration ed) {
			if (corr.containsJava(ed) && ed.eContainer() == null) {
				deletedEnums.add(ed);
			} else {
				affectedEnums.add(ed);
			}
			return;
		}
		EObject c = node;
		while (c != null) {
			if (c instanceof ClassDeclaration cd) {
				affected.add(cd);
				return;
			}
			if (c instanceof InterfaceDeclaration id) {
				affectedIfaces.add(id);
				return;
			}
			if (c instanceof EnumDeclaration ed) {
				affectedEnums.add(ed);
				return;
			}
			c = c.eContainer();
		}
	}

	private void deleteUmlFor(ClassDeclaration cd) {
		EObject uml = corr.umlFor(cd);
		corr.unlinkJava(cd);
		if (uml instanceof Uml.Class uc) {
			// destroy owned associations and remove opposite ends from their owners
			for (Uml.Association assoc : new ArrayList<>(uc.getOwnedAssociations())) {
				for (Uml.Property end : new ArrayList<>(assoc.getMemberEnds())) {
					if (end.eContainer() instanceof Uml.Class otherOwner && otherOwner != uc) {
						otherOwner.getOwnedAttributes().remove(end);
					}
				}
			}
			// remove attributes in other classes typed by the deleted class
			// (they would otherwise dangle)
			if (existingModel != null) {
				for (Package p : existingModel.getNestedPackages()) {
					for (org.eclipse.emf.ecore.EObject el : new ArrayList<>(p.getPackagedElements())) {
						if (el instanceof Uml.Class other && other != uc) {
							for (Uml.Property prop : new ArrayList<>(other.getOwnedAttributes())) {
								if (prop.getType() == uc) {
									other.getOwnedAttributes().remove(prop);
									corr.unlinkUml(prop);
								}
							}
						}
					}
				}
			}
			if (uc.eContainer() instanceof Package pkg) {
				pkg.getPackagedElements().remove(uc);
			}
			classesByName.remove(uc.getName());
			deletedClassNames.add(uc.getName());
		}
	}

	/** Removes the UML counterpart of a deleted Java interface. */
	private void deleteUmlFor(InterfaceDeclaration id) {
		EObject uml = corr.umlFor(id);
		corr.unlinkJava(id);
		if (uml instanceof Interface ui) {
			if (ui.eContainer() instanceof Package pkg) {
				pkg.getPackagedElements().remove(ui);
			}
			interfacesByName.remove(ui.getName());
		}
	}

	/** Removes the UML counterpart of a deleted Java enum. */
	private void deleteUmlFor(EnumDeclaration ed) {
		EObject uml = corr.umlFor(ed);
		corr.unlinkJava(ed);
		if (uml instanceof Enumeration ue) {
			if (ue.eContainer() instanceof Package pkg) {
				pkg.getPackagedElements().remove(ue);
			}
		}
	}

	/** Re-derives the UML counterpart of an existing Java interface in place. */
	private void reconcileInterface(InterfaceDeclaration i) {
		if (!(corr.umlFor(i) instanceof Interface ui)) return;
		for (Uml.Generalization g : new ArrayList<>(ui.getGeneralizations())) {
			ui.getGeneralizations().remove(g);
		}
		for (Uml.Property a : new ArrayList<>(ui.getOwnedAttributes())) {
			corr.unlinkUml(a);
			ui.getOwnedAttributes().remove(a);
		}
		for (Uml.Operation o : new ArrayList<>(ui.getOwnedOperations())) {
			corr.unlinkUml(o);
			ui.getOwnedOperations().remove(o);
		}
		ui.setName(i.getName());
		ui.setVisibility(visibility(i.getVisibility()));
		interfacesByName.put(i.getName(), ui);
		for (ClassOrInterfaceType t : i.getExtendedInterfaces()) {
			Interface parent = resolveInterfaceRef(t.getName(), pkg());
			Uml.Generalization g = uf.createGeneralization();
			g.setGeneral(parent);
			g.setSpecific(ui);
		}
		for (BodyDeclaration m : i.getBodyDeclarations()) {
			if (m instanceof MethodDeclaration md) {
				transformOperation(md, ui);
			}
		}
	}

	/** Re-derives the UML counterpart of an existing Java enum in place. */
	private void reconcileEnum(EnumDeclaration e) {
		if (!(corr.umlFor(e) instanceof Enumeration ue)) return;
		for (Uml.EnumerationLiteral lit : new ArrayList<>(ue.getOwnedLiterals())) {
			corr.unlinkUml(lit);
			ue.getOwnedLiterals().remove(lit);
		}
		ue.setName(e.getName());
		ue.setVisibility(visibility(e.getVisibility()));
		for (EnumConstantDeclaration cd : e.getConstants()) {
			EnumerationLiteral lit = uf.createEnumerationLiteral();
			lit.setName(cd.getName());
			ue.getOwnedLiterals().add(lit);
			corr.link(lit, cd);
		}
	}

	/** Re-derives the UML counterpart of an existing Java class in place.
	 *  Returns the classes owning opposite ends of cleared associations
	 *  (they must be re-paired afterwards). */
	private java.util.Set<Uml.Class> reconcileClass(ClassDeclaration c) {
		java.util.Set<Uml.Class> opposites = new java.util.LinkedHashSet<>();
		if (!(corr.umlFor(c) instanceof Uml.Class uc)) return opposites;
		// unpair: degrade opposite ends to plain attributes, keep them
		for (Uml.Association assoc : new ArrayList<>(uc.getOwnedAssociations())) {
			for (Uml.Property end : new ArrayList<>(assoc.getMemberEnds())) {
				if (end.eContainer() instanceof Uml.Class otherOwner && otherOwner != uc) {
					end.setAssociation(null);
					opposites.add(otherOwner);
				}
			}
		}
		uc.getOwnedAssociations().clear();
		for (Uml.Property a : new ArrayList<>(uc.getOwnedAttributes())) {
			corr.unlinkUml(a);
			uc.getOwnedAttributes().remove(a);
		}
		for (Uml.Operation o : new ArrayList<>(uc.getOwnedOperations())) {
			corr.unlinkUml(o);
			uc.getOwnedOperations().remove(o);
		}
		uc.getGeneralizations().clear();
		uc.getInterfaceRealizations().clear();
		endCandidates.remove(uc);
		uc.setName(c.getName());
		uc.setVisibility(visibility(c.getVisibility()));
		uc.setIsAbstract(c.isIsAbstract());
		uc.setIsFinalSpecialization(c.isIsFinal());
		if (c.getSuperclass() != null) {
			Uml.Class parent = resolveClassRef(c.getSuperclass().getName(), pkg());
			Uml.Generalization g = uf.createGeneralization();
			g.setGeneral(parent);
			g.setSpecific(uc);
		}
		for (ClassOrInterfaceType t : c.getPermits()) {
			Interface contract = resolveInterfaceRef(t.getName(), pkg());
			Uml.InterfaceRealization ir = uf.createInterfaceRealization();
			ir.setContract(contract);
			ir.setImplementingClassifier(uc);
		}
		classesByName.put(c.getName(), uc);
		analyseMembers(c, uc);
		return opposites;
	}

	/** Derives the UML counterpart of a Java class newly added to the unit. */
	private void createUmlFor(ClassDeclaration c) {
		transformClass(c, existingModel != null ? umlContainerIn(existingModel) : currentUmlContainer());
	}

	private Package umlContainerIn(Model model) {
		// prefer the package linked to the unit's package declaration
		for (Map.Entry<EObject, EObject> e : corr.pairs()) {
			if (e.getKey() instanceof Package p && e.getValue() instanceof PackageDeclaration
					&& p.eContainer() == model) {
				return p;
			}
		}
		return model;
	}

	private Package currentUmlContainer() {
		for (Map.Entry<EObject, EObject> e : corr.pairs()) {
			if (e.getKey() instanceof Package p && e.getValue() instanceof PackageDeclaration) {
				return p;
			}
		}
		for (Map.Entry<EObject, EObject> e : corr.pairs()) {
			if (e.getKey() instanceof CompilationUnit && e.getValue() instanceof Model m) {
				return m;
			}
		}
		throw new IllegalStateException("No UML container known for the compilation unit");
	}
}
