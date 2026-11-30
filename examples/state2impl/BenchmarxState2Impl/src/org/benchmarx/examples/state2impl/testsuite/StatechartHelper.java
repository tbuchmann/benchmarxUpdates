package org.benchmarx.examples.state2impl.testsuite;

import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Supplier;

import org.eclipse.emf.ecore.EAttribute;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EReference;
import org.benchmarx.edit.ChangeAttribute;
import org.benchmarx.edit.CreateEdge;
import org.benchmarx.edit.CreateNode;
import org.benchmarx.edit.DeleteEdge;
import org.benchmarx.edit.DeleteNode;
import org.benchmarx.edit.Edit;
import org.benchmarx.edit.IEdit;
import org.benchmarx.statechart.core.StatechartModelBuilder;

import Statechart.StateMachine;
import Statechart.StatechartPackage;

/**
 * Helper that mutates a statechart directly while recording the edits, exactly
 * like the {@code UmlHelper} pattern: helpers perform the model change and
 * record an {@link IEdit} describing it.
 */
public class StatechartHelper {

	private final Supplier<StateMachine> model;
	private final Supplier<IEdit<StateMachine>> edit;
	private final StatechartModelBuilder builder;

	public StatechartHelper(Supplier<StateMachine> model, Supplier<IEdit<StateMachine>> edit) {
		this.model = model;
		this.edit = edit;
		Consumer<EObject> createNode = n -> edit.get().getSteps().add(new CreateNode<StateMachine>(n));
		BiConsumer<EReference, java.util.List<EObject>> createEdge =
				(ref, srcTrg) -> edit.get().getSteps().add(new CreateEdge<StateMachine>(ref, srcTrg.get(0), srcTrg.get(1)));
		BiConsumer<EAttribute, java.util.List<?>> changeAttribute =
				(attr, vals) -> edit.get().getSteps().add(new ChangeAttribute<StateMachine>(attr, (EObject) vals.get(0), vals.get(1), vals.get(2)));
		this.builder = new StatechartModelBuilder(model, createNode, createEdge, changeAttribute);
	}

	public StatechartModelBuilder getBuilder() {
		return builder;
	}

	public StateMachine getModel() {
		return model.get();
	}

	public IEdit<StateMachine> getEdit() {
		return edit.get();
	}

	/**
	 * Deferred edit: the runnable runs at edit.get() time (mutation +
	 * recording) against the live model.
	 */
	public Supplier<IEdit<StateMachine>> editSupplier(Runnable ops) {
		return () -> {
			ops.run();
			return edit.get();
		};
	}

	// ------------------------------------------------------------------
	// convenience edit operations (direct mutation + recording)
	// ------------------------------------------------------------------

	/** Renames a vertex in the first region and records the attribute change. */
	public void renameState(String oldName, String newName) {
		Statechart.Vertex v = findVertex(oldName);
		if (v == null) throw new IllegalStateException("State '" + oldName + "' not found");
		v.setName(newName);
		edit.get().getSteps().add(new ChangeAttribute<StateMachine>(
				StatechartPackage.Literals.NAMED_ELEMENT__NAME, v, oldName, newName));
	}

	/** Renames the state machine and records the attribute change. */
	public void renameMachine(String newName) {
		String old = model.get().getName();
		model.get().setName(newName);
		edit.get().getSteps().add(new ChangeAttribute<StateMachine>(
				StatechartPackage.Literals.NAMED_ELEMENT__NAME, model.get(), old, newName));
	}

	/** Sets a state's entry action and records the attribute change. */
	public void setEntryAction(String stateName, String action) {
		Statechart.State s = findState(stateName);
		String old = s.getEntryAction();
		s.setEntryAction(action);
		edit.get().getSteps().add(new ChangeAttribute<StateMachine>(
				StatechartPackage.Literals.STATE__ENTRY_ACTION, s, old, action));
	}

	/** Sets a state's exit action and records the attribute change. */
	public void setExitAction(String stateName, String action) {
		Statechart.State s = findState(stateName);
		String old = s.getExitAction();
		s.setExitAction(action);
		edit.get().getSteps().add(new ChangeAttribute<StateMachine>(
				StatechartPackage.Literals.STATE__EXIT_ACTION, s, old, action));
	}

	/** Sets a transition's guard and records the attribute change. */
	public void setGuard(String src, String trg, String guard) {
		Statechart.Transition t = findTransition(src, trg);
		String old = t.getGuard();
		t.setGuard(guard);
		edit.get().getSteps().add(new ChangeAttribute<StateMachine>(
				StatechartPackage.Literals.TRANSITION__GUARD, t, old, guard));
	}

	/** Sets a transition's action and records the attribute change. */
	public void setAction(String src, String trg, String action) {
		Statechart.Transition t = findTransition(src, trg);
		String old = t.getAction();
		t.setAction(action);
		edit.get().getSteps().add(new ChangeAttribute<StateMachine>(
				StatechartPackage.Literals.TRANSITION__ACTION, t, old, action));
	}

	/** Deletes a state (and its transitions) from the first region. */
	public void deleteState(String name) {
		Statechart.Vertex v = findVertex(name);
		if (v == null) throw new IllegalStateException("State '" + name + "' not found");
		Statechart.Region region = (Statechart.Region) v.eContainer();
		for (Statechart.Transition t : new java.util.ArrayList<>(v.getOutgoing())) {
			edit.get().getSteps().add(new DeleteNode<StateMachine>(t));
		}
		for (Statechart.Vertex other : region.getVertices()) {
			for (Statechart.Transition t : new java.util.ArrayList<>(other.getOutgoing())) {
				if (t.getTarget() == v) {
					edit.get().getSteps().add(new DeleteNode<StateMachine>(t));
				}
			}
		}
		region.getVertices().remove(v);
		edit.get().getSteps().add(new DeleteNode<StateMachine>(v));
	}

	private Statechart.Vertex findVertex(String name) {
		for (Statechart.Region r : model.get().getRegions()) {
			for (Statechart.Vertex v : r.getVertices()) {
				if (name.equals(v.getName())) return v;
			}
		}
		return null;
	}

	private Statechart.State findState(String name) {
		Statechart.Vertex v = findVertex(name);
		if (v instanceof Statechart.State s) return s;
		throw new IllegalStateException("State '" + name + "' not found");
	}

	private Statechart.Transition findTransition(String src, String trg) {
		for (Statechart.Region r : model.get().getRegions()) {
			for (Statechart.Vertex v : r.getVertices()) {
				for (Statechart.Transition t : v.getOutgoing()) {
					if (src.equals(t.getSource().getName()) && trg.equals(t.getTarget().getName())) return t;
				}
			}
		}
		throw new IllegalStateException("Transition '" + src + "->" + trg + "' not found");
	}
}
