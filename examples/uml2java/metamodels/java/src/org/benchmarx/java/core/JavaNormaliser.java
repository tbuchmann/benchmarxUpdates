package org.benchmarx.java.core;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import Java.BodyDeclaration;
import Java.CompilationUnit;
import Java.TypeDeclaration;

/**
 * Normalises compilation units for order-insensitive comparison:
 * sorts type declarations and body declarations by name. Statement order
 * inside blocks is preserved (order is semantic in Java).
 */
public class JavaNormaliser {

	// Sorting copies (not the live EMF lists) to avoid triggering EMF's
	// uniqueness constraint during reordering; the normalised order is used
	// only for rendering.
	public void normalize(CompilationUnit unit) {
		List<TypeDeclaration> types = new ArrayList<>(unit.getTypeDeclarations());
		types.sort(Comparator.comparing(TypeDeclaration::getName));
		applyOrder(unit.getTypeDeclarations(), types);
		for (TypeDeclaration t : unit.getTypeDeclarations()) {
			List<BodyDeclaration> bodies = new ArrayList<>(t.getBodyDeclarations());
			bodies.sort(Comparator.comparing(JavaNormaliser::memberName));
			applyOrder(t.getBodyDeclarations(), bodies);
		}
	}

	private <T> void applyOrder(List<T> live, List<T> sorted) {
		if (live.size() != sorted.size()) throw new IllegalStateException("size mismatch");
		live.clear();
		live.addAll(sorted);
	}

	private static String memberName(BodyDeclaration d) {
		if (d instanceof Java.MethodDeclaration m) return m.getName();
		if (d instanceof Java.ConstructorDeclaration c) return c.getName();
		if (d instanceof Java.FieldDeclaration f) {
			return f.getFragments().isEmpty() ? "" : f.getFragments().get(0).getName();
		}
		if (d instanceof Java.InitializerBlock i) return "~init" + (i.isIsStatic() ? "static" : "");
		return "";
	}
}
