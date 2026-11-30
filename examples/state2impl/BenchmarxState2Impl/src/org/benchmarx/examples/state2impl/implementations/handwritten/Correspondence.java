package org.benchmarx.examples.state2impl.implementations.handwritten;

import java.util.LinkedHashMap;
import java.util.Map;

import org.eclipse.emf.ecore.EObject;

/**
 * Bidirectional correspondence map between statechart and Java elements (a
 * BiMap without the Guava dependency). One instance per synchronisation
 * dialogue; both transformation directions keep it up to date.
 */
public class Correspondence {

	private final Map<EObject, EObject> scToJava = new LinkedHashMap<>();
	private final Map<EObject, EObject> javaToSc = new LinkedHashMap<>();

	/** Links a statechart element to its Java counterpart (both directions). */
	public void link(EObject sc, EObject java) {
		scToJava.put(sc, java);
		if (java != null) {
			javaToSc.put(java, sc);
		}
	}

	/** Java counterpart of a statechart element, or null. */
	public EObject javaFor(EObject sc) {
		return scToJava.get(sc);
	}

	/** Statechart counterpart of a Java element, or null. */
	public EObject scFor(EObject java) {
		return javaToSc.get(java);
	}

	public boolean containsSc(EObject sc) {
		return scToJava.containsKey(sc);
	}

	public boolean containsJava(EObject java) {
		return javaToSc.containsKey(java);
	}

	/** Removes the link for a statechart element (and its Java side, if linked). */
	public void unlinkSc(EObject sc) {
		EObject java = scToJava.remove(sc);
		if (java != null) {
			javaToSc.remove(java);
		}
	}

	/** Removes the link for a Java element (and its statechart side, if linked). */
	public void unlinkJava(EObject java) {
		EObject sc = javaToSc.remove(java);
		if (sc != null) {
			scToJava.remove(sc);
		}
	}

	/** Iterates all sc->Java pairs (order of linking). */
	public Iterable<Map.Entry<EObject, EObject>> pairs() {
		return scToJava.entrySet();
	}

	public void clear() {
		scToJava.clear();
		javaToSc.clear();
	}
}
