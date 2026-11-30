package org.benchmarx.uml.core;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Supplier;

import org.eclipse.emf.ecore.EAttribute;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EReference;

import Uml.AggregationKind;
import Uml.Association;
import Uml.Class;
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
import Uml.Signal;
import Uml.Type;
import Uml.UmlFactory;
import Uml.UmlPackage;
import Uml.VisibilityKind;

/**
 * Fluent builder for UML class-diagram models, following the benchmarx
 * builder convention (see {@code org.benchmarx.pdb1.core.Pdb1DatabaseBuilder}).
 * Edit-recording callbacks are optional and may be {@code null}.
 *
 * <p>Example:
 * <pre>
 * UmlModelBuilder b = new UmlModelBuilder(() -> model, null, null, null);
 * b.package_("p")
 *    .klass("Person")
 *      .attribute("name", b.STRING).id()
 *      .attribute("names", b.STRING).mult(0, -1)
 *      .attribute("fullName", b.STRING).derived()
 *    .endClass()
 *    .klass("Company")
 *      .attribute("owner", b.className("Person")).mult(0, 1)
 *    .endClass()
 *    .association(
 *        UmlModelBuilder.end("Company", "employees", 0, -1, AggregationKind.NONE),
 *        UmlModelBuilder.end("Person", "employer", 0, 1, AggregationKind.NONE))
 *  .endPackage();
 * </pre>
 */
public class UmlModelBuilder {

	/** UML unlimited multiplicity (*), encoded as -1 (EMF convention). */
	public static final int UNLIMITED = -1;

	private final Supplier<Model> model;
	private final Consumer<EObject> createNode;
	private final BiConsumer<EReference, List<EObject>> createEdge;
	private final BiConsumer<EAttribute, List<?>> changeAttribute;

	private final UmlFactory f = UmlFactory.eINSTANCE;

	private UmlPackageBuilder currentPackage;
	private UmlClassBuilder currentClass;

	/** Lazy handles for the standard primitive types. */
	public final Supplier<PrimitiveType> STRING = () -> primitiveType("String");
	public final Supplier<PrimitiveType> INTEGER = () -> primitiveType("Integer");
	public final Supplier<PrimitiveType> BOOLEAN = () -> primitiveType("Boolean");
	public final Supplier<PrimitiveType> UNLIMITED_NATURAL = () -> primitiveType("UnlimitedNatural");
	public final Supplier<PrimitiveType> REAL = () -> primitiveType("Real");

	public UmlModelBuilder(Supplier<Model> model,
			Consumer<EObject> createNode,
			BiConsumer<EReference, List<EObject>> createEdge,
			BiConsumer<EAttribute, List<?>> changeAttribute) {
		this.model = model;
		this.createNode = createNode;
		this.createEdge = createEdge;
		this.changeAttribute = changeAttribute;
	}

	public Model getModel() {
		return model.get();
	}

	// ------------------------------------------------------------------
	// Primitive types
	// ------------------------------------------------------------------

	/**
	 * Returns the named primitive type from the {@code PrimitiveTypes}
	 * package, creating package and type lazily.
	 */
	public PrimitiveType primitiveType(String name) {
		Package primitives = model.get().getNestedPackages().stream()
				.filter(p -> "PrimitiveTypes".equals(p.getName()))
				.findFirst().orElse(null);
		if (primitives == null) {
			primitives = f.createPackage();
			primitives.setName("PrimitiveTypes");
			model.get().getNestedPackages().add(primitives);
			recordNode(primitives);
			recordEdge(UmlPackage.Literals.PACKAGE__NESTED_PACKAGES, model.get(), primitives);
		}
		for (org.eclipse.emf.ecore.EObject el : primitives.eContents()) {
			if (el instanceof PrimitiveType pt && name.equals(pt.getName())) return pt;
		}
		PrimitiveType pt = f.createPrimitiveType();
		pt.setName(name);
		primitives.getPackagedElements().add(pt);
		recordNode(pt);
		recordEdge(UmlPackage.Literals.PACKAGE__PACKAGED_ELEMENTS, primitives, pt);
		return pt;
	}

	// ------------------------------------------------------------------
	// Packages and classifiers
	// ------------------------------------------------------------------

	public UmlPackageBuilder package_(String name) {
		// reuse an existing package with the same name at the top level
		for (Package p : model.get().getNestedPackages()) {
			if (name.equals(p.getName())) {
				UmlPackageBuilder existing = new UmlPackageBuilder(this, p, null);
				return existing;
			}
		}
		return new UmlPackageBuilder(this, model.get(), name, null);
	}

	public UmlModelBuilder endPackage() {
		if (currentPackage != null) {
			currentPackage = currentPackage.parent;
		}
		return this;
	}

	public UmlModelBuilder done() {
		currentPackage = null;
		currentClass = null;
		return this;
	}

	// ------------------------------------------------------------------
	// Associations
	// ------------------------------------------------------------------

	/**
	 * Creates a binary association between the two named classes of the
	 * current package. An end with {@code name == null} is non-navigable:
	 * no property is created in that class, only the member end with
	 * multiplicity and aggregation is recorded on the association.
	 */
	public UmlModelBuilder association(End end1, End end2) {
		requirePackage();
		Class c1 = typeByName(end1.className) instanceof Class ? (Class) typeByName(end1.className) : null;
		Class c2 = typeByName(end2.className) instanceof Class ? (Class) typeByName(end2.className) : null;
		require(c1 != null, "Class not found: " + end1.className);
		require(c2 != null, "Class not found: " + end2.className);

		Association assoc = f.createAssociation();
		// current metamodel: Association is not a PackageableElement; own it in the first class
		c1.getOwnedAssociations().add(assoc);
		recordNode(assoc);
		recordEdge(UmlPackage.Literals.CLASS__OWNED_ASSOCIATIONS, c1, assoc);

		createEnd(assoc, c1, end1, typeByName(end2.className));
		createEnd(assoc, c2, end2, typeByName(end1.className));
		return this;
	}

	/**
	 * Creates one end. UML semantics: the property {@code end.name} lives in
	 * {@code owner} and is typed by the class at the OTHER end; multiplicity
	 * and aggregation are the ones written at {@code end}.
	 */
	private void createEnd(Association assoc, Class owner, End end, Type otherType) {
		// member end always exists on the association (carries name/mult/aggregation)
		Property member = f.createProperty();
		member.setName(end.name);
		member.setLower(end.lower);
		member.setUpper(end.upper);
		member.setAggregation(end.aggregation);
		member.setAssociation(assoc);
		assoc.getMemberEnds().add(member);
		recordNode(member);
		recordEdge(UmlPackage.Literals.ASSOCIATION__MEMBER_ENDS, assoc, member);

		if (end.navigable) {
			member.setType(otherType);
			owner.getOwnedAttributes().add(member);
			recordEdge(UmlPackage.Literals.CLASS__OWNED_ATTRIBUTES, owner, member);
		} else {
			member.setType(otherType);
		}
	}

	/**
	 * One end of an association. The property named {@code name} will be
	 * created in the class named {@code className}, typed by the class named
	 * at the opposite end, with this end's multiplicity and aggregation.
	 *
	 * @param className  class owning the property for this end
	 * @param name       property name in {@code className}'s class
	 *                   (may be {@code null} for a non-navigable end)
	 */
	public static End end(String className, String name, int lower, int upper, AggregationKind aggregation) {
		return new End(className, name, lower, upper, aggregation, true);
	}

	/** As {@link #end(String, String, int, int, AggregationKind)} with explicit navigability. */
	public static End end(String className, String name, int lower, int upper, AggregationKind aggregation, boolean navigable) {
		return new End(className, name, lower, upper, aggregation, navigable);
	}

	public static final class End {
		final String className;
		final String name;
		final int lower;
		final int upper;
		final AggregationKind aggregation;
		final boolean navigable;

		End(String className, String name, int lower, int upper, AggregationKind aggregation, boolean navigable) {
			this.className = className;
			this.name = name;
			this.lower = lower;
			this.upper = upper;
			this.aggregation = aggregation;
			this.navigable = navigable;
		}

		public String className() { return className; }
		public String name() { return name; }
		public int lower() { return lower; }
		public int upper() { return upper; }
		public AggregationKind aggregation() { return aggregation; }
		public boolean navigable() { return navigable; }
	}

	// ------------------------------------------------------------------
	// internals
	// ------------------------------------------------------------------

	private Type typeByName(String name) {
		// search the model, then all nested packages recursively
		Type t = findType(model.get(), name);
		if (t != null) return t;
		throw new IllegalStateException("Type not found: " + name);
	}

	private Type findType(Package p, String name) {
		for (org.eclipse.emf.ecore.EObject el : p.eContents()) {
			if (el instanceof Type t && name.equals(t.getName())) return t;
		}
		for (Package nested : p.getNestedPackages()) {
			Type t = findType(nested, name);
			if (t != null) return t;
		}
		return null;
	}

	private void requirePackage() {
		require(currentPackage != null, "No current package - call package_(...) first");
	}

	private static void require(boolean cond, String msg) {
		if (!cond) throw new IllegalStateException(msg);
	}

	void recordNode(EObject n) {
		if (createNode != null) createNode.accept(n);
	}

	void recordEdge(EReference ref, EObject source, EObject target) {
		if (createEdge != null) createEdge.accept(ref, List.of(source, target));
	}

	void recordChange(EAttribute attr, EObject owner, Object oldValue, Object newValue) {
		if (changeAttribute != null) changeAttribute.accept(attr, List.of(owner, oldValue, newValue));
	}

	// ==================================================================
	// Package builder
	// ==================================================================

	public final class UmlPackageBuilder {
		final UmlModelBuilder b;
		final UmlPackageBuilder parent;
		final Package pkg;

		UmlPackageBuilder(UmlModelBuilder b, Package parentPkg, String name, UmlPackageBuilder parent) {
			this.b = b;
			this.parent = parent;
			this.pkg = f.createPackage();
			this.pkg.setName(name);
			parentPkg.getNestedPackages().add(pkg);
			recordNode(pkg);
			recordEdge(UmlPackage.Literals.PACKAGE__NESTED_PACKAGES, parentPkg, pkg);
			b.currentPackage = this;
		}

		/** Wraps an already existing package (used when re-entering package_(name)). */
		UmlPackageBuilder(UmlModelBuilder b, Package existing, UmlPackageBuilder parent) {
			this.b = b;
			this.parent = parent;
			this.pkg = existing;
			b.currentPackage = this;
		}

		/** Creates (or reuses) a nested package and switches to it. */
		public UmlPackageBuilder package_(String name) {
			for (Package p : pkg.getNestedPackages()) {
				if (name.equals(p.getName())) {
					return new UmlPackageBuilder(b, p, this);
				}
			}
			return new UmlPackageBuilder(b, pkg, name, this);
		}

		/** Closes this package; continues in the parent package. */
		public UmlPackageBuilder endPackage() {
			b.currentPackage = parent;
			return parent != null ? parent : this;
		}

		/** Closes all open packages; returns to the model level. */
		public UmlModelBuilder done() {
			return b.done();
		}

		public UmlClassBuilder klass(String name) {
			return new UmlClassBuilder(b, this, name);
		}

		public UmlInterfaceBuilder interface_(String name) {
			return new UmlInterfaceBuilder(b, this, name);
		}

		public UmlPackageBuilder enumeration(String name, String... literals) {
			Enumeration e = f.createEnumeration();
			e.setName(name);
			pkg.getPackagedElements().add(e);
			recordNode(e);
			recordEdge(UmlPackage.Literals.PACKAGE__PACKAGED_ELEMENTS, pkg, e);
			for (String lit : literals) {
				EnumerationLiteral l = f.createEnumerationLiteral();
				l.setName(lit);
				e.getOwnedLiterals().add(l);
				recordNode(l);
				recordEdge(UmlPackage.Literals.ENUMERATION__OWNED_LITERALS, e, l);
			}
			return this;
		}

		public UmlModelBuilder association(End end1, End end2) {
			return b.association(end1, end2);
		}
	}

	// ==================================================================
	// Interface builder
	// ==================================================================

	public final class UmlInterfaceBuilder {
		private final UmlModelBuilder b;
		private final UmlPackageBuilder pkgBuilder;
		private final Interface iface;
		private Operation lastOperation;

		UmlInterfaceBuilder(UmlModelBuilder b, UmlPackageBuilder pkgBuilder, String name) {
			this.b = b;
			this.pkgBuilder = pkgBuilder;
			this.iface = f.createInterface();
			this.iface.setName(name);
			pkgBuilder.pkg.getPackagedElements().add(iface);
			recordNode(iface);
			recordEdge(UmlPackage.Literals.PACKAGE__PACKAGED_ELEMENTS, pkgBuilder.pkg, iface);
		}

		public UmlInterfaceBuilder attribute(String name, Supplier<PrimitiveType> type) {
			Property p = f.createProperty();
			p.setName(name);
			p.setType((Type) type.get());
			iface.getOwnedAttributes().add(p);
			recordNode(p);
			recordEdge(UmlPackage.Literals.INTERFACE__OWNED_ATTRIBUTES, iface, p);
			return this;
		}

		public UmlInterfaceBuilder operation(String name) {
			lastOperation = f.createOperation();
			lastOperation.setName(name);
			iface.getOwnedOperations().add(lastOperation);
			recordNode(lastOperation);
			recordEdge(UmlPackage.Literals.INTERFACE__OWNED_OPERATIONS, iface, lastOperation);
			return this;
		}

		public UmlInterfaceBuilder returnType(Supplier<PrimitiveType> type) {
			require(lastOperation != null, "No operation to configure");
			Parameter p = f.createParameter();
			p.setName("return");
			p.setType((Type) type.get());
			p.setDirection(ParameterDirectionKind.RETURN);
			lastOperation.getOwnedParameters().add(p);
			recordNode(p);
			recordEdge(UmlPackage.Literals.OPERATION__OWNED_PARAMETERS, lastOperation, p);
			return this;
		}

		/** Closes the interface; continues in the same package. */
		public UmlPackageBuilder endInterface() {
			return pkgBuilder;
		}
	}

	// ==================================================================
	// Class builder
	// ==================================================================

	public final class UmlClassBuilder {
		private final UmlModelBuilder b;
		private final UmlPackageBuilder pkgBuilder;
		private final Class klass;
		private Property lastAttribute;
		private Operation lastOperation;

		UmlClassBuilder(UmlModelBuilder b, UmlPackageBuilder pkgBuilder, String name) {
			this.b = b;
			this.pkgBuilder = pkgBuilder;
			this.klass = f.createClass();
			this.klass.setName(name);
			pkgBuilder.pkg.getPackagedElements().add(klass);
			recordNode(klass);
			recordEdge(UmlPackage.Literals.PACKAGE__PACKAGED_ELEMENTS, pkgBuilder.pkg, klass);
			b.currentClass = this;
		}

		public UmlClassBuilder abstract_() {
			klass.setIsAbstract(true);
			return this;
		}

		public UmlClassBuilder finalSpecialization() {
			klass.setIsFinalSpecialization(true);
			return this;
		}

		public UmlClassBuilder visibility(VisibilityKind v) {
			klass.setVisibility(v);
			return this;
		}

		public UmlClassBuilder attribute(String name, Supplier<PrimitiveType> type) {
			return attribute(name, (Type) type.get());
		}

		/** Attribute of a class/interface/enum type in the current model. */
		public UmlClassBuilder attribute(String name, String typeName) {
			return attribute(name, typeByName(typeName));
		}

		public UmlClassBuilder attribute(String name, Type type) {
			lastAttribute = f.createProperty();
			lastAttribute.setName(name);
			lastAttribute.setType(type);
			klass.getOwnedAttributes().add(lastAttribute);
			recordNode(lastAttribute);
			recordEdge(UmlPackage.Literals.CLASS__OWNED_ATTRIBUTES, klass, lastAttribute);
			return this;
		}

		public UmlClassBuilder mult(int lower, int upper) {
			require(lastAttribute != null, "No attribute to configure");
			lastAttribute.setLower(lower);
			lastAttribute.setUpper(upper);
			return this;
		}

		public UmlClassBuilder derived() {
			require(lastAttribute != null, "No attribute to configure");
			lastAttribute.setIsDerived(true);
			return this;
		}

		public UmlClassBuilder readonly() {
			require(lastAttribute != null, "No attribute to configure");
			lastAttribute.setIsReadOnly(true);
			return this;
		}

		public UmlClassBuilder static_() {
			require(lastAttribute != null, "No attribute to configure");
			lastAttribute.setIsStatic(true);
			return this;
		}

		public UmlClassBuilder id() {
			require(lastAttribute != null, "No attribute to configure");
			lastAttribute.setIsReadOnly(true);
			lastAttribute.setIsDerived(false);
			return this;
		}

		public UmlClassBuilder defaultValue(String value) {
			require(lastAttribute != null, "No attribute to configure");
			lastAttribute.setDefaultValue(value);
			return this;
		}

		public UmlClassBuilder operation(String name) {
			lastOperation = f.createOperation();
			lastOperation.setName(name);
			klass.getOwnedOperations().add(lastOperation);
			recordNode(lastOperation);
			recordEdge(UmlPackage.Literals.CLASS__OWNED_OPERATIONS, klass, lastOperation);
			return this;
		}

		public UmlClassBuilder param(String name, Supplier<PrimitiveType> type) {
			return param(name, (Type) type.get());
		}

		public UmlClassBuilder param(String name, String typeName) {
			return param(name, typeByName(typeName));
		}

		public UmlClassBuilder param(String name, Type type) {
			require(lastOperation != null, "No operation to configure");
			Parameter p = f.createParameter();
			p.setName(name);
			p.setType(type);
			p.setDirection(ParameterDirectionKind.IN);
			lastOperation.getOwnedParameters().add(p);
			recordNode(p);
			recordEdge(UmlPackage.Literals.OPERATION__OWNED_PARAMETERS, lastOperation, p);
			return this;
		}

		public UmlClassBuilder returnType(Supplier<PrimitiveType> type) {
			return returnType((Type) type.get());
		}

		public UmlClassBuilder returnType(String typeName) {
			return returnType(typeByName(typeName));
		}

		public UmlClassBuilder returnType(Type type) {
			require(lastOperation != null, "No operation to configure");
			Parameter p = f.createParameter();
			p.setName("return");
			p.setType(type);
			p.setDirection(ParameterDirectionKind.RETURN);
			lastOperation.getOwnedParameters().add(p);
			recordNode(p);
			recordEdge(UmlPackage.Literals.OPERATION__OWNED_PARAMETERS, lastOperation, p);
			return this;
		}

		public UmlClassBuilder abstractOp() {
			require(lastOperation != null, "No operation to configure");
			lastOperation.setIsAbstract(true);
			return this;
		}

		public UmlClassBuilder staticOp() {
			require(lastOperation != null, "No operation to configure");
			lastOperation.setIsStatic(true);
			return this;
		}

		public UmlClassBuilder exception(Signal s) {
			require(lastOperation != null, "No operation to configure");
			lastOperation.getRaisedExceptions().add(s);
			return this;
		}

		/** Closes this class; further {@code klass(...)} calls stay in the same package. */
		public UmlPackageBuilder endClass() {
			b.currentClass = null;
			return pkgBuilder;
		}
	}
}
