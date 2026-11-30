package org.benchmarx.examples.uml2java.implementations.handwritten;

import java.util.LinkedHashMap;
import java.util.Map;

import org.eclipse.emf.ecore.EObject;

/**
 * Bidirectional correspondence map between UML and Java elements (a BiMap
 * without the Guava dependency). One instance per synchronisation dialogue;
 * both transformation directions keep it up to date.
 */
public class Correspondence {

	private final Map<EObject, EObject> umlToJava = new LinkedHashMap<>();
	private final Map<EObject, EObject> javaToUml = new LinkedHashMap<>();

	/** Links a UML element to its Java counterpart (both directions). Null java links only the UML side. */
	public void link(EObject uml, EObject java) {
		umlToJava.put(uml, java);
		if (java != null) {
			javaToUml.put(java, uml);
		}
	}

	/** Java counterpart of a UML element, or null. */
	public EObject javaFor(EObject uml) {
		return umlToJava.get(uml);
	}

	/** UML counterpart of a Java element, or null. */
	public EObject umlFor(EObject java) {
		return javaToUml.get(java);
	}

	public boolean containsUml(EObject uml) {
		return umlToJava.containsKey(uml);
	}

	public boolean containsJava(EObject java) {
		return javaToUml.containsKey(java);
	}

	/** Removes the link for a UML element (and its Java side, if linked). */
	public void unlinkUml(EObject uml) {
		EObject java = umlToJava.remove(uml);
		if (java != null) {
			javaToUml.remove(java);
		}
	}

	/** Removes the link for a Java element (and its UML side, if linked). */
	public void unlinkJava(EObject java) {
		EObject uml = javaToUml.remove(java);
		if (uml != null) {
			umlToJava.remove(uml);
		}
	}

	/** Iterates all UML->Java pairs (order of linking). Used for reverse lookups by kind. */
	public Iterable<Map.Entry<EObject, EObject>> pairs() {
		return umlToJava.entrySet();
	}

	public void clear() {
		umlToJava.clear();
		javaToUml.clear();
	}
}
