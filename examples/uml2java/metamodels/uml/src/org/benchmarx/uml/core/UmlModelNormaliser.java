package org.benchmarx.uml.core;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import Uml.Class;
import Uml.Enumeration;
import Uml.Interface;
import Uml.Model;
import Uml.NamedElement;
import Uml.Package;

/**
 * Normalises UML class-diagram models for order-insensitive comparison:
 * sorts packaged elements and classifier members by name.
 */
public class UmlModelNormaliser {

	private static final Comparator<NamedElement> BY_NAME =
			Comparator.comparing(e -> e.getName() == null ? "" : e.getName());

	// Sorting copies (not the live EMF lists) to avoid triggering EMF's
	// uniqueness constraint during reordering; the normalised order is used
	// only for rendering.
	public void normalize(Model model) {
		List<Package> pkgs = new ArrayList<>(model.getNestedPackages());
		pkgs.sort(BY_NAME);
		applyOrder(model.getNestedPackages(), pkgs);
		for (Package p : model.getNestedPackages()) {
			normalizePackage(p);
		}
	}

	@SuppressWarnings("unchecked")
	private void normalizePackage(Package pkg) {
		// sort nested packages of this package as well
		List<Package> nestedPkgs = new ArrayList<>(pkg.getNestedPackages());
		nestedPkgs.sort(BY_NAME);
		applyOrder(pkg.getNestedPackages(), nestedPkgs);
		List<org.eclipse.emf.ecore.EObject> els = new ArrayList<>(pkg.getPackagedElements());
		els.sort((a, b) -> BY_NAME.compare((NamedElement) a, (NamedElement) b));
		applyOrder((List<org.eclipse.emf.ecore.EObject>) (List<?>) pkg.getPackagedElements(), els);
		for (org.eclipse.emf.ecore.EObject el : pkg.getPackagedElements()) {
			if (el instanceof Class c) {
				List<org.eclipse.emf.ecore.EObject> attrs = new ArrayList<>(c.getOwnedAttributes());
				attrs.sort((a, b) -> BY_NAME.compare((NamedElement) a, (NamedElement) b));
				applyOrder((List<org.eclipse.emf.ecore.EObject>) (List<?>) c.getOwnedAttributes(), attrs);
				List<org.eclipse.emf.ecore.EObject> ops = new ArrayList<>(c.getOwnedOperations());
				ops.sort((a, b) -> BY_NAME.compare((NamedElement) a, (NamedElement) b));
				applyOrder((List<org.eclipse.emf.ecore.EObject>) (List<?>) c.getOwnedOperations(), ops);
			} else if (el instanceof Interface i) {
				List<org.eclipse.emf.ecore.EObject> attrs = new ArrayList<>(i.getOwnedAttributes());
				attrs.sort((a, b) -> BY_NAME.compare((NamedElement) a, (NamedElement) b));
				applyOrder((List<org.eclipse.emf.ecore.EObject>) (List<?>) i.getOwnedAttributes(), attrs);
				List<org.eclipse.emf.ecore.EObject> ops = new ArrayList<>(i.getOwnedOperations());
				ops.sort((a, b) -> BY_NAME.compare((NamedElement) a, (NamedElement) b));
				applyOrder((List<org.eclipse.emf.ecore.EObject>) (List<?>) i.getOwnedOperations(), ops);
			} else if (el instanceof Enumeration e) {
				List<org.eclipse.emf.ecore.EObject> lits = new ArrayList<>(e.getOwnedLiterals());
				lits.sort((a, b) -> BY_NAME.compare((NamedElement) a, (NamedElement) b));
				applyOrder((List<org.eclipse.emf.ecore.EObject>) (List<?>) e.getOwnedLiterals(), lits);
			}
		}
		for (Package nested : pkg.getNestedPackages()) {
			normalizePackage(nested);
		}
	}

	private <T> void applyOrder(List<T> live, List<T> sorted) {
		if (live.size() != sorted.size()) throw new IllegalStateException("size mismatch");
		live.clear();
		live.addAll(sorted);
	}
}
