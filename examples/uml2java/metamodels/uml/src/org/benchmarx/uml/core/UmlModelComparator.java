package org.benchmarx.uml.core;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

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
import Uml.Type;
import Uml.VisibilityKind;

/**
 * Compares two {@link Model}s by rendering them to a canonical string
 * (order-insensitive via {@link UmlModelNormaliser}) and asserting equality.
 * Follows the {@code Pdb1Comparator} style.
 */
public class UmlModelComparator implements BiConsumer<Model, Model> {

	private final UmlModelNormaliser normaliser = new UmlModelNormaliser();
	private final boolean checkAttributeValues;

	public UmlModelComparator() {
		this(true);
	}

	public UmlModelComparator(boolean checkAttributeValues) {
		this.checkAttributeValues = checkAttributeValues;
	}

	@Override
	public void accept(Model expected, Model actual) {
		String expectedStr = toString(expected);
		String actualStr = toString(actual);
		if (!expectedStr.startsWith("Model")) {
			throw new IllegalStateException("Expected string to start with 'Model' but was: " + expectedStr);
		}
		if (!expectedStr.equals(actualStr)) {
			throw new AssertionError("Expected:\n" + expectedStr + "\nbut was:\n" + actualStr);
		}
	}

	public String toString(Model model) {
		normaliser.normalize(model);
		StringBuilder sb = new StringBuilder();
		sb.append("Model ").append(model.getName()).append(" {\n");
		for (Package p : model.getNestedPackages()) {
			appendPackage(sb, p, 1);
		}
		sb.append("}");
		return sb.toString();
	}

	private void appendPackage(StringBuilder sb, Package pkg, int indent) {
		ind(sb, indent).append("package ").append(pkg.getName()).append(" {\n");
		for (org.eclipse.emf.ecore.EObject el : pkg.getPackagedElements()) {
			if (el instanceof Package p) appendPackage(sb, p, indent + 1);
			else if (el instanceof Class c) appendClass(sb, c, indent + 1);
			else if (el instanceof Interface i) appendInterface(sb, i, indent + 1);
			else if (el instanceof Enumeration e) appendEnumeration(sb, e, indent + 1);
			else if (el instanceof PrimitiveType pt) appendPrimitive(sb, pt, indent + 1);
			else if (el instanceof Association a) appendAssociation(sb, a, indent + 1);
		}
		ind(sb, indent).append("}\n");
	}

	private void appendClass(StringBuilder sb, Class c, int indent) {
		ind(sb, indent).append(visibility(c.getVisibility()));
		if (c.isIsAbstract()) sb.append("abstract ");
		sb.append("class ").append(c.getName()).append(" {\n");
		for (Property p : c.getOwnedAttributes()) {
			appendProperty(sb, p, indent + 1);
		}
		for (Operation o : c.getOwnedOperations()) {
			appendOperation(sb, o, indent + 1);
		}
		ind(sb, indent).append("}\n");
	}

	private void appendInterface(StringBuilder sb, Interface i, int indent) {
		ind(sb, indent).append(visibility(i.getVisibility()));
		sb.append("interface ").append(i.getName()).append(" {\n");
		for (Property p : i.getOwnedAttributes()) {
			appendProperty(sb, p, indent + 1);
		}
		for (Operation o : i.getOwnedOperations()) {
			appendOperation(sb, o, indent + 1);
		}
		ind(sb, indent).append("}\n");
	}

	private void appendEnumeration(StringBuilder sb, Enumeration e, int indent) {
		ind(sb, indent).append("enum ").append(e.getName()).append(" { ");
		List<String> lits = new ArrayList<>();
		for (EnumerationLiteral l : e.getOwnedLiterals()) lits.add(l.getName());
		sb.append(String.join(", ", lits)).append(" }\n");
	}

	private void appendPrimitive(StringBuilder sb, PrimitiveType pt, int indent) {
		ind(sb, indent).append("primitive ").append(pt.getName()).append("\n");
	}

	private void appendAssociation(StringBuilder sb, Association a, int indent) {
		ind(sb, indent).append("association {\n");
		for (Property end : a.getMemberEnds()) {
			ind(sb, indent + 1).append("end ");
			Type t = end.getType();
			sb.append(t == null ? "?" : t.getName());
			if (end.getName() != null) sb.append(".").append(end.getName());
			sb.append("[").append(mult(end)).append("]");
			if (end.getAggregation() != AggregationKind.NONE) {
				sb.append(" ").append(end.getAggregation().getLiteral());
			}
			sb.append("\n");
		}
		ind(sb, indent).append("}\n");
	}

	private void appendProperty(StringBuilder sb, Property p, int indent) {
		ind(sb, indent).append(visibility(p.getVisibility()));
		if (p.isIsStatic()) sb.append("static ");
		if (p.isIsDerived()) sb.append("/");
		sb.append(p.getName()).append(" : ");
		sb.append(p.getType() == null ? "?" : p.getType().getName());
		sb.append("[").append(mult(p)).append("]");
		if (p.isIsReadOnly()) sb.append(" {readOnly}");
		if (p.getDefaultValue() != null) sb.append(" = ").append(p.getDefaultValue());
		sb.append("\n");
	}

	private void appendOperation(StringBuilder sb, Operation o, int indent) {
		ind(sb, indent).append(visibility(o.getVisibility()));
		if (o.isIsStatic()) sb.append("static ");
		if (o.isIsAbstract()) sb.append("abstract ");
		sb.append(o.getName()).append("(");
		List<String> params = new ArrayList<>();
		Parameter ret = null;
		for (Parameter p : o.getOwnedParameters()) {
			if (p.getDirection() == ParameterDirectionKind.RETURN) {
				ret = p;
			} else {
				params.add(p.getDirection().getLiteral() + " " + p.getName() + " : "
						+ (p.getType() == null ? "?" : p.getType().getName()));
			}
		}
		sb.append(String.join(", ", params)).append(")");
		if (ret != null) {
			sb.append(" : ").append(ret.getType() == null ? "?" : ret.getType().getName());
			if (ret.getUpper() != 1) sb.append("[").append(ret.getLower()).append("..")
					.append(ret.getUpper() == UmlModelBuilder.UNLIMITED ? "*" : String.valueOf(ret.getUpper())).append("]");
		}
		sb.append("\n");
	}

	private String mult(Property p) {
		int lower = p.getLower();
		int upper = p.getUpper();
		if (lower == 0 && upper == UmlModelBuilder.UNLIMITED) return "*";
		if (lower == upper) return String.valueOf(lower);
		return lower + ".." + (upper == UmlModelBuilder.UNLIMITED ? "*" : String.valueOf(upper));
	}

	private String visibility(VisibilityKind v) {
		return switch (v) {
			case PUBLIC -> "public ";
			case PRIVATE -> "private ";
			case PROTECTED -> "protected ";
			case PACKAGE -> "";
		};
	}

	private static StringBuilder ind(StringBuilder sb, int n) {
		sb.append("    ".repeat(Math.max(0, n)));
		return sb;
	}
}
