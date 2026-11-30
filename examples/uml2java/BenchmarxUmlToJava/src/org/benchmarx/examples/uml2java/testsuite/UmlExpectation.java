package org.benchmarx.examples.uml2java.testsuite;

import Java.Visibility;
import Uml.Model;

/**
 * Hand-written expected UML model builder for backward tests. Primitives are
 * registered lazily: only ones actually referenced end up in the
 * PrimitiveTypes package (matching the transformation's behaviour).
 */
public class UmlExpectation {

	private final Uml.UmlFactory uf = Uml.UmlFactory.eINSTANCE;
	private final Model model = uf.createModel();
	private Uml.Package current;
	private Uml.Class lastClass;
	private final java.util.Map<String, Uml.PrimitiveType> deferred = new java.util.LinkedHashMap<>();

	public UmlExpectation() {
		model.setName("UmlModel");
		current = uf.createPackage();
		current.setName("model");
		model.getNestedPackages().add(current);
	}

	public Uml.Package pkg(String name) {
		return current;
	}

	public Uml.Class klass(String name, Visibility vis) {
		Uml.Class c = klass(current, name);
		c.setVisibility(visibility(vis));
		return c;
	}

	public Uml.Class klass(Uml.Package pkg, String name) {
		for (org.eclipse.emf.ecore.EObject el : pkg.getPackagedElements()) {
			if (el instanceof Uml.Class c && name.equals(c.getName())) {
				lastClass = c;
				return c;
			}
		}
		Uml.Class c = uf.createClass();
		c.setName(name);
		c.setVisibility(Uml.VisibilityKind.PUBLIC);
		pkg.getPackagedElements().add(c);
		lastClass = c;
		return c;
	}

	/** Finds or creates a UML interface in the package. */
	public Uml.Interface interface_(Uml.Package pkg, String name) {
		for (org.eclipse.emf.ecore.EObject el : pkg.getPackagedElements()) {
			if (el instanceof Uml.Interface i && name.equals(i.getName())) {
				return i;
			}
		}
		Uml.Interface i = uf.createInterface();
		i.setName(name);
		i.setVisibility(Uml.VisibilityKind.PUBLIC);
		pkg.getPackagedElements().add(i);
		return i;
	}

	/** Adds an operation with a return type to a UML interface. */
	public void interfaceOperation(Uml.Interface owner, String name, String returnTypeName) {
		Uml.Operation o = uf.createOperation();
		o.setName(name);
		o.setVisibility(Uml.VisibilityKind.PUBLIC);
		Uml.Parameter ret = uf.createParameter();
		ret.setName("return");
		ret.setDirection(Uml.ParameterDirectionKind.RETURN);
		ret.setLower(1);
		ret.setUpper(1);
		ret.setType(resolve(returnTypeName));
		o.getOwnedParameters().add(ret);
		owner.getOwnedOperations().add(o);
	}

	/** Finds or creates a UML enumeration with the given literals. */
	public Uml.Enumeration enumeration(Uml.Package pkg, String name, String... literals) {
		Uml.Enumeration e = null;
		for (org.eclipse.emf.ecore.EObject el : pkg.getPackagedElements()) {
			if (el instanceof Uml.Enumeration en && name.equals(en.getName())) {
				e = en;
				break;
			}
		}
		if (e == null) {
			e = uf.createEnumeration();
			e.setName(name);
			e.setVisibility(Uml.VisibilityKind.PUBLIC);
			pkg.getPackagedElements().add(e);
		}
		for (String lit : literals) {
			boolean present = false;
			for (Uml.EnumerationLiteral l : e.getOwnedLiterals()) {
				if (lit.equals(l.getName())) {
					present = true;
					break;
				}
			}
			if (!present) {
				Uml.EnumerationLiteral l = uf.createEnumerationLiteral();
				l.setName(lit);
				e.getOwnedLiterals().add(l);
			}
		}
		return e;
	}

	public Uml.Property property(Uml.Class owner, String name, String typeName, int lower, int upper, boolean derived) {
		Uml.Property p = uf.createProperty();
		p.setName(name);
		p.setVisibility(Uml.VisibilityKind.PUBLIC);
		p.setLower(lower);
		p.setUpper(upper);
		p.setIsDerived(derived);
		p.setType(resolve(typeName));
		owner.getOwnedAttributes().add(p);
		return p;
	}

	/** Property with the readonly modifier. */
	public Uml.Property propertyReadOnly(Uml.Class owner, String name, String typeName, int lower, int upper, boolean derived) {
		Uml.Property p = property(owner, name, typeName, lower, upper, derived);
		p.setIsReadOnly(true);
		return p;
	}

	/** Read-only property with private visibility (bare field). */
	public Uml.Property propertyReadOnlyPrivate(Uml.Class owner, String name, String typeName, int lower, int upper, boolean derived) {
		Uml.Property p = property(owner, name, typeName, lower, upper, derived);
		p.setIsReadOnly(true);
		p.setVisibility(Uml.VisibilityKind.PRIVATE);
		return p;
	}

	/** Property with the static modifier. */
	public Uml.Property propertyStatic(Uml.Class owner, String name, String typeName, int lower, int upper, boolean derived) {
		Uml.Property p = property(owner, name, typeName, lower, upper, derived);
		p.setIsStatic(true);
		return p;
	}

	/** Property with a default value. */
	public Uml.Property propertyDefault(Uml.Class owner, String name, String typeName, int lower, int upper, boolean derived,
			String defaultValue) {
		Uml.Property p = property(owner, name, typeName, lower, upper, derived);
		p.setDefaultValue(defaultValue);
		return p;
	}

	public void attribute(String name, String typeName, boolean derived) {
		property(lastClass, name, typeName, 1, 1, derived);
	}

	/** Adds an operation with a single return parameter to the last class. */
	public void operation(Uml.Class owner, String name, String returnTypeName) {
		Uml.Operation o = uf.createOperation();
		o.setName(name);
		o.setVisibility(Uml.VisibilityKind.PUBLIC);
		Uml.Parameter ret = uf.createParameter();
		ret.setName("return");
		ret.setDirection(Uml.ParameterDirectionKind.RETURN);
		ret.setLower(1);
		ret.setUpper(1);
		ret.setType(resolve(returnTypeName));
		o.getOwnedParameters().add(ret);
		owner.getOwnedOperations().add(o);
	}

	private Uml.VisibilityKind visibility(Visibility v) {
		return switch (v) {
			case PUBLIC -> Uml.VisibilityKind.PUBLIC;
			case PRIVATE -> Uml.VisibilityKind.PRIVATE;
			case PROTECTED -> Uml.VisibilityKind.PROTECTED;
			case PACKAGE -> Uml.VisibilityKind.PACKAGE;
		};
	}

	private Uml.Type resolve(String name) {
		for (org.eclipse.emf.ecore.EObject el : current.getPackagedElements()) {
			if (el instanceof Uml.Class c && c.getName().equals(name)) return c;
		}
		if (java.util.List.of("String", "Integer", "Real").contains(name)) {
			return deferred.computeIfAbsent(name, n -> {
				Uml.PrimitiveType pt = uf.createPrimitiveType();
				pt.setName(n);
				return pt;
			});
		}
		throw new IllegalStateException("Unknown type: " + name);
	}

	public Model build() {
		if (!deferred.isEmpty()) {
			Uml.Package primitives = uf.createPackage();
			primitives.setName("PrimitiveTypes");
			model.getNestedPackages().add(primitives);
			for (Uml.PrimitiveType pt : deferred.values()) {
				primitives.getPackagedElements().add(pt);
			}
		}
		return model;
	}
}
