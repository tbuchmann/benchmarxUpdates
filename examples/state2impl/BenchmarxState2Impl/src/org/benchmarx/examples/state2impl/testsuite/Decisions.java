package org.benchmarx.examples.state2impl.testsuite;

public enum Decisions {
	/**
	 * Conflict resolution for simultaneous edits: if true, the source
	 * (statechart) edit is propagated last and dominates; if false, the target
	 * (Java) edit is propagated last (target wins).
	 */
	PREFER_SOURCE_ON_CONFLICT
}
