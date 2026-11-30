package org.benchmarx.statechart.core;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import Statechart.CompositeState;
import Statechart.Region;
import Statechart.StateMachine;
import Statechart.Transition;
import Statechart.Vertex;

/**
 * Normalises state machines for order-insensitive comparison: sorts regions,
 * vertices and transitions by name. Transition order is not semantically
 * meaningful in the statechart itself (priorities are out of scope).
 */
public class StatechartNormaliser {

	public void normalize(StateMachine machine) {
		List<Region> regions = new ArrayList<>(machine.getRegions());
		regions.sort(Comparator.comparing(r -> r.getName() == null ? "" : r.getName()));
		applyOrder(machine.getRegions(), regions);
		for (Region r : machine.getRegions()) {
			normalizeRegion(r);
		}
	}

	private void normalizeRegion(Region region) {
		List<Vertex> vertices = new ArrayList<>(region.getVertices());
		vertices.sort(Comparator.comparing(v -> v.getName() == null ? "" : v.getName()));
		applyOrder(region.getVertices(), vertices);
		for (Vertex v : region.getVertices()) {
			if (v instanceof CompositeState c) {
				for (Region r : c.getRegions()) {
					normalizeRegion(r);
				}
			}
		}
		List<Transition> transitions = new ArrayList<>(region.getTransitions());
		transitions.sort(Comparator.comparing(StatechartNormaliser::transitionName));
		applyOrder(region.getTransitions(), transitions);
	}

	private static String transitionName(Transition t) {
		String src = t.getSource() == null ? "?" : t.getSource().getName();
		String trg = t.getTarget() == null ? "?" : t.getTarget().getName();
		return src + "->" + trg + ":" + (t.getTrigger() == null ? "" : t.getTrigger());
	}

	private <T> void applyOrder(List<T> live, List<T> sorted) {
		if (live.size() != sorted.size()) throw new IllegalStateException("size mismatch");
		live.clear();
		live.addAll(sorted);
	}
}
