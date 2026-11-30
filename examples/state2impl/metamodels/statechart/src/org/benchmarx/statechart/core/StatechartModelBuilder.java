package org.benchmarx.statechart.core;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Supplier;

import org.eclipse.emf.ecore.EAttribute;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EReference;

import Statechart.CompositeState;
import Statechart.FinalState;
import Statechart.Pseudostate;
import Statechart.PseudostateKind;
import Statechart.Region;
import Statechart.SimpleState;
import Statechart.State;
import Statechart.StateMachine;
import Statechart.StatechartFactory;
import Statechart.StatechartPackage;
import Statechart.Transition;
import Statechart.Vertex;

/**
 * Fluent builder for statechart models, following the benchmarx builder
 * convention (see {@code UmlModelBuilder}). Edit-recording callbacks are
 * optional and may be {@code null}.
 *
 * <p>Example:
 * <pre>
 * StatechartModelBuilder b = new StatechartModelBuilder(() -> machine, null, null, null);
 * b.statechart("TrafficLight")
 *    .region()
 *      .initial("init").target("red")
 *      .state("red").entry("logRed()").endState()
 *      .state("green").endState()
 *      .transition("red", "green").on("switch").guard("powerOn").action("go()").endTransition()
 *    .endRegion()
 *  .done();
 * </pre>
 */
public class StatechartModelBuilder {

	private final Supplier<StateMachine> model;
	private final Consumer<EObject> createNode;
	private final BiConsumer<EReference, List<EObject>> createEdge;
	private final BiConsumer<EAttribute, List<?>> changeAttribute;

	private final StatechartFactory f = StatechartFactory.eINSTANCE;

	private RegionBuilder currentRegion;
	private StateBuilder currentState;

	public StatechartModelBuilder(Supplier<StateMachine> model,
			Consumer<EObject> createNode,
			BiConsumer<EReference, List<EObject>> createEdge,
			BiConsumer<EAttribute, List<?>> changeAttribute) {
		this.model = model;
		this.createNode = createNode;
		this.createEdge = createEdge;
		this.changeAttribute = changeAttribute;
	}

	public StateMachine getModel() {
		return model.get();
	}

	// ------------------------------------------------------------------
	// Statechart / regions
	// ------------------------------------------------------------------

	/** Enters (or creates) the first top-level region of the state machine. */
	public StatechartModelBuilder statechart(String name) {
		StateMachine m = model.get();
		if (name != null && !name.equals(m.getName())) {
			String old = m.getName();
			m.setName(name);
			recordChange(m, StatechartPackage.Literals.NAMED_ELEMENT__NAME, old, name);
		}
		return this;
	}

	/** Creates a new top-level region (or reuses the single existing one). */
	public RegionBuilder region() {
		return region(null);
	}

	public RegionBuilder region(String name) {
		StateMachine m = model.get();
		if (name == null && m.getRegions().size() == 1) {
			currentRegion = new RegionBuilder(this, m.getRegions().get(0));
			return currentRegion;
		}
		Region r = f.createRegion();
		if (name != null) r.setName(name);
		m.getRegions().add(r);
		recordNode(r);
		recordEdge(StatechartPackage.Literals.STATE_MACHINE__REGIONS, m, r);
		currentRegion = new RegionBuilder(this, r);
		return currentRegion;
	}

	public StatechartModelBuilder endRegion() {
		currentRegion = null;
		return this;
	}

	public StatechartModelBuilder done() {
		currentRegion = null;
		currentState = null;
		return this;
	}

	// ------------------------------------------------------------------
	// recording
	// ------------------------------------------------------------------

	void recordNode(EObject node) {
		if (createNode != null) createNode.accept(node);
	}

	void recordEdge(EReference ref, EObject src, EObject trg) {
		if (createEdge != null) createEdge.accept(ref, List.of(src, trg));
	}

	void recordChange(EObject node, EAttribute attr, Object oldV, Object newV) {
		if (changeAttribute != null) changeAttribute.accept(attr, java.util.Arrays.asList(node, oldV, newV));
	}

	// ------------------------------------------------------------------
	// nested builders
	// ------------------------------------------------------------------

	/** Builds the vertices and transitions of one region. */
	public class RegionBuilder {
		private final StatechartModelBuilder parent;
		private final Region region;

		RegionBuilder(StatechartModelBuilder parent, Region region) {
			this.parent = parent;
			this.region = region;
		}

		public Region getRegion() {
			return region;
		}

		/** Creates an initial pseudostate. */
		public RegionBuilder initial(String name) {
			return pseudostate(name, PseudostateKind.INITIAL);
		}

		/** Creates an initial pseudostate with a transition to the named target. */
		public RegionBuilder initial(String name, String target) {
			initial(name);
			Vertex src = region.getVertices().get(region.getVertices().size() - 1);
			Vertex trg = vertex(target);
			Transition t = f.createTransition();
			t.setSource(src);
			t.setTarget(trg);
			region.getTransitions().add(t);
			recordNode(t);
			recordEdge(StatechartPackage.Literals.REGION__TRANSITIONS, region, t);
			return this;
		}

		public RegionBuilder pseudostate(String name, PseudostateKind kind) {
			Pseudostate p = f.createPseudostate();
			p.setName(name);
			p.setKind(kind);
			region.getVertices().add(p);
			recordNode(p);
			recordEdge(StatechartPackage.Literals.REGION__VERTICES, region, p);
			return this;
		}

		/** Creates a simple state and enters it for entry/exit actions. */
		public StateBuilder state(String name) {
			SimpleState s = f.createSimpleState();
			s.setName(name);
			region.getVertices().add(s);
			recordNode(s);
			recordEdge(StatechartPackage.Literals.REGION__VERTICES, region, s);
			currentState = new StateBuilder(this, s);
			return currentState;
		}

		/** Creates a final state. */
		public RegionBuilder finalState(String name) {
			FinalState s = f.createFinalState();
			s.setName(name);
			region.getVertices().add(s);
			recordNode(s);
			recordEdge(StatechartPackage.Literals.REGION__VERTICES, region, s);
			return this;
		}

		/** Creates a composite state with one sub-region and enters it. */
		public CompositeBuilder composite(String name) {
			CompositeState c = f.createCompositeState();
			c.setName(name);
			region.getVertices().add(c);
			recordNode(c);
			recordEdge(StatechartPackage.Literals.REGION__VERTICES, region, c);
			CompositeBuilder cb = new CompositeBuilder(this, c);
			currentState = cb;
			return cb;
		}

		/** Creates a transition from src to trg (vertices resolved by name). */
		public TransitionBuilder transition(String src, String trg) {
			Vertex source = vertex(src);
			Vertex target = vertex(trg);
			return newTransition(source, target);
		}

		/** Creates a transition between already-resolved vertices. */
		public TransitionBuilder transition(Vertex src, Vertex trg) {
			return newTransition(src, trg);
		}

		private TransitionBuilder newTransition(Vertex source, Vertex target) {
			Transition t = f.createTransition();
			t.setSource(source);
			t.setTarget(target);
			region.getTransitions().add(t);
			recordNode(t);
			recordEdge(StatechartPackage.Literals.REGION__TRANSITIONS, region, t);
			return new TransitionBuilder(this, t);
		}

		Vertex vertex(String name) {
			for (Vertex v : region.getVertices()) {
				if (name.equals(v.getName())) return v;
			}
			throw new IllegalStateException("Vertex '" + name + "' not found in region");
		}

		public StatechartModelBuilder endRegion() {
			return parent.endRegion();
		}
	}

	/** Entry/exit actions of a state. */
	public class StateBuilder {
		protected final RegionBuilder regionBuilder;
		protected final State state;

		StateBuilder(RegionBuilder regionBuilder, State state) {
			this.regionBuilder = regionBuilder;
			this.state = state;
		}

		public StateBuilder entry(String action) {
			String old = state.getEntryAction();
			state.setEntryAction(action);
			recordChange(state, StatechartPackage.Literals.STATE__ENTRY_ACTION, old, action);
			return this;
		}

		public StateBuilder exit(String action) {
			String old = state.getExitAction();
			state.setExitAction(action);
			recordChange(state, StatechartPackage.Literals.STATE__EXIT_ACTION, old, action);
			return this;
		}

		public RegionBuilder endState() {
			currentState = null;
			return regionBuilder;
		}
	}

	/** A composite state with sub-regions. */
	public class CompositeBuilder extends StateBuilder {
		private final CompositeState composite;

		CompositeBuilder(RegionBuilder regionBuilder, CompositeState composite) {
			super(regionBuilder, composite);
			this.composite = composite;
		}

		/** Adds a sub-region to the composite state and enters it. */
		public RegionBuilder subRegion() {
			return subRegion(null);
		}

		public RegionBuilder subRegion(String name) {
			Region r = f.createRegion();
			if (name != null) r.setName(name);
			composite.getRegions().add(r);
			recordNode(r);
			recordEdge(StatechartPackage.Literals.COMPOSITE_STATE__REGIONS, composite, r);
			return new RegionBuilder(StatechartModelBuilder.this, r);
		}

		public CompositeBuilder endComposite() {
			currentState = null;
			return this;
		}
	}

	/** Trigger/guard/action of a transition. */
	public class TransitionBuilder {
		private final RegionBuilder regionBuilder;
		private final Transition transition;

		TransitionBuilder(RegionBuilder regionBuilder, Transition transition) {
			this.regionBuilder = regionBuilder;
			this.transition = transition;
		}

		public TransitionBuilder on(String trigger) {
			transition.setTrigger(trigger);
			return this;
		}

		public TransitionBuilder guard(String guard) {
			transition.setGuard(guard);
			return this;
		}

		public TransitionBuilder action(String action) {
			transition.setAction(action);
			return this;
		}

		public RegionBuilder endTransition() {
			return regionBuilder;
		}
	}
}
