package org.benchmarx.examples.uml2java.testsuite;

public enum Decisions {
	/** If true, association ends map to bare public fields instead of private fields + accessors. */
	PREFER_FIELD_ONLY_ASSOCIATIONS,

	/**
	 * Conflict resolution for simultaneous edits: if true, the source (UML)
	 * edit is propagated first and the target (Java) edit reconciles
	 * afterwards (source wins for conflicting changes); if false, the target
	 * edit is reconciled first (target wins).
	 */
	PREFER_SOURCE_ON_CONFLICT
}
