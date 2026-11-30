package org.benchmarx.statechart.core;

import java.util.function.BiConsumer;

import Statechart.StateMachine;

/**
 * Compares two {@link StateMachine}s by rendering them to a canonical string
 * (order-insensitive over regions/vertices/transitions via
 * {@link StatechartNormaliser}) and asserting equality.
 */
public class StatechartComparator implements BiConsumer<StateMachine, StateMachine> {

	private final StatechartNormaliser normaliser = new StatechartNormaliser();

	@Override
	public void accept(StateMachine expected, StateMachine actual) {
		String expectedStr = toString(expected);
		String actualStr = toString(actual);
		if (!expectedStr.startsWith("StateMachine")) {
			throw new IllegalStateException("Expected string to start with 'StateMachine' but was: " + expectedStr);
		}
		if (!expectedStr.equals(actualStr)) {
			throw new AssertionError("Expected:\n" + expectedStr + "\nbut was:\n" + actualStr);
		}
	}

	public String toString(StateMachine machine) {
		normaliser.normalize(machine);
		StringBuilder sb = new StringBuilder();
		sb.append("StateMachine ").append(name(machine.getName())).append(" {\n");
		for (Statechart.Region r : machine.getRegions()) {
			appendRegion(sb, r, 1);
		}
		sb.append("}");
		return sb.toString();
	}

	private void appendRegion(StringBuilder sb, Statechart.Region r, int indent) {
		ind(sb, indent);
		sb.append("region ").append(name(r.getName())).append(" {\n");
		for (Statechart.Vertex v : r.getVertices()) {
			appendVertex(sb, v, indent + 1);
		}
		for (Statechart.Transition t : r.getTransitions()) {
			ind(sb, indent + 1);
			sb.append("-> ").append(name(t.getTarget() == null ? "?" : t.getTarget().getName()));
			if (t.getTrigger() != null && !t.getTrigger().isEmpty()) sb.append(" on ").append(t.getTrigger());
			if (t.getGuard() != null && !t.getGuard().isEmpty()) sb.append(" [").append(t.getGuard()).append("]");
			if (t.getAction() != null && !t.getAction().isEmpty()) sb.append(" / ").append(t.getAction());
			sb.append("\n");
		}
		ind(sb, indent).append("}\n");
	}

	private void appendVertex(StringBuilder sb, Statechart.Vertex v, int indent) {
		ind(sb, indent);
		if (v instanceof Statechart.CompositeState c) {
			sb.append("composite ").append(name(v.getName()));
			appendActions(sb, c);
			sb.append(" {\n");
			for (Statechart.Region r : c.getRegions()) {
				appendRegion(sb, r, indent + 1);
			}
			ind(sb, indent).append("}\n");
		} else if (v instanceof Statechart.SimpleState s) {
			sb.append("state ").append(name(v.getName()));
			appendActions(sb, s);
			sb.append("\n");
		} else if (v instanceof Statechart.FinalState f) {
			sb.append("final ").append(name(v.getName()));
			appendActions(sb, f);
			sb.append("\n");
		} else if (v instanceof Statechart.Pseudostate p) {
			sb.append("pseudo ").append(name(v.getName())).append(" ").append(p.getKind()).append("\n");
		} else {
			sb.append("vertex ").append(name(v.getName())).append("\n");
		}
	}

	private void appendActions(StringBuilder sb, Statechart.State s) {
		if (s.getEntryAction() != null && !s.getEntryAction().isEmpty()) {
			sb.append(" entry / ").append(s.getEntryAction());
		}
		if (s.getExitAction() != null && !s.getExitAction().isEmpty()) {
			sb.append(" exit / ").append(s.getExitAction());
		}
	}

	private static String name(String n) {
		return n == null ? "" : n;
	}

	private static StringBuilder ind(StringBuilder sb, int n) {
		sb.append("    ".repeat(Math.max(0, n)));
		return sb;
	}
}
