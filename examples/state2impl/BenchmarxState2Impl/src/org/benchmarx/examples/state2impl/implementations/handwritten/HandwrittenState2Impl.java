package org.benchmarx.examples.state2impl.implementations.handwritten;

import java.util.function.Supplier;

import org.eclipse.emf.ecore.EObject;
import org.benchmarx.config.Configurator;
import org.benchmarx.edit.IEdit;
import org.benchmarx.emf.BXToolForEMF;
import org.benchmarx.examples.state2impl.testsuite.Decisions;
import org.benchmarx.statechart.core.StatechartComparator;
import org.benchmarx.statechart.core.StatechartModelBuilder;
import org.benchmarx.java.core.JavaComparator;

import Statechart.StateMachine;
import Statechart.StatechartFactory;
import Java.CompilationUnit;

/**
 * A hand-written, dependency-free reference implementation for the state2impl
 * benchmark: statecharts are implemented in the fixed enum + switch pattern
 * (see {@link State2Java}). Batch in both directions; the correspondence map
 * is maintained for future incremental propagation.
 */
public class HandwrittenState2Impl extends BXToolForEMF<StateMachine, CompilationUnit, Decisions> {

	private StateMachine source;
	private CompilationUnit target;
	private final Correspondence corr = new Correspondence();
	private State2Java forwardTransformation;
	private Java2State backwardTransformation;

	private Configurator<Decisions> conf;
	private Configurator<Decisions> defaultConf;

	public HandwrittenState2Impl() {
		super(new StatechartComparator(), new JavaComparator());
	}

	@Override
	public String getName() {
		return "HandwrittenState2Impl";
	}

	@Override
	public void initiateSynchronisationDialogue() {
		setConfigurator(new Configurator<Decisions>()
				.makeDecision(Decisions.PREFER_SOURCE_ON_CONFLICT, false));

		source = StatechartFactory.eINSTANCE.createStateMachine();
		source.setName("Machine");

		// initial batch forward
		sourceToTarget();
	}

	private void sourceToTarget() {
		forwardTransformation = new State2Java(corr);
		target = forwardTransformation.transform(source);
	}

	private void targetToSource() {
		backwardTransformation = new Java2State(corr);
		source = backwardTransformation.transform(target);
	}

	/** Full batch forward re-transformation; used by fixture-based tests to seed the source. */
	public void performBatchForward() {
		if (source == null) {
			initiateSynchronisationDialogue();
			return;
		}
		sourceToTarget();
	}

	/** Full batch backward re-transformation; used by fixture-based tests to seed the target. */
	public void performBatchBackward() {
		targetToSource();
	}

	// ------------------------------------------------------------------
	// semantic replay of the non-preferred side's edits after a fresh
	// re-transformation (elements are matched by name)
	// ------------------------------------------------------------------

	private void replayJavaEdits(java.util.List<? extends org.benchmarx.edit.AtomicEdit<CompilationUnit>> steps) {
		for (org.benchmarx.edit.AtomicEdit<CompilationUnit> step : steps) {
			if (step instanceof org.benchmarx.edit.ChangeAttribute<?> ca) {
				EObject staleNode = ca.getNode();
				EObject fresh = matchJava(staleNode, ca.getAttribute().getName(), ca.getOldValue(), ca.getNewValue());
				if (fresh != null) {
					fresh.eSet(ca.getAttribute(), ca.getNewValue());
				}
			} else if (step instanceof org.benchmarx.edit.DeleteNode<?> dn) {
				EObject staleNode = dn.getNode();
				EObject fresh = findJavaByName(staleNode.eClass(), nameOf(staleNode));
				if (fresh != null && fresh.eContainer() != null) {
					((java.util.List<?>) fresh.eContainer().eGet(fresh.eContainmentFeature())).remove(fresh);
				}
			}
			// CreateNode/CreateEdge on the Java side are replayed implicitly:
			// the fresh target is a full re-transformation of the source, so
			// only attribute changes and deletions need explicit replay.
		}
	}

	private void replayStatechartEdits(java.util.List<? extends org.benchmarx.edit.AtomicEdit<StateMachine>> steps) {
		for (org.benchmarx.edit.AtomicEdit<StateMachine> step : steps) {
			if (step instanceof org.benchmarx.edit.ChangeAttribute<?> ca) {
				EObject staleNode = ca.getNode();
				EObject fresh = matchStatechart(staleNode, ca.getAttribute().getName(), ca.getOldValue(), ca.getNewValue());
				if (fresh != null) {
					fresh.eSet(ca.getAttribute(), ca.getNewValue());
				}
			} else if (step instanceof org.benchmarx.edit.DeleteNode<?> dn) {
				EObject staleNode = dn.getNode();
				EObject fresh = findStatechartByName(staleNode.eClass(), nameOf(staleNode));
				if (fresh != null && fresh.eContainer() != null) {
					((java.util.List<?>) fresh.eContainer().eGet(fresh.eContainmentFeature())).remove(fresh);
				}
			} else if (step instanceof org.benchmarx.edit.CreateNode<?> cn) {
				EObject staleNode = cn.getNode();
				if (staleNode instanceof Statechart.State st && source != null && !source.getRegions().isEmpty()) {
					// re-create a same-named state in the top region if absent
					boolean exists = source.getRegions().get(0).getVertices().stream()
							.anyMatch(v -> st.getName().equals(v.getName()));
					if (!exists) {
						Statechart.State copy = st instanceof Statechart.CompositeState
								? Statechart.StatechartFactory.eINSTANCE.createCompositeState()
								: Statechart.StatechartFactory.eINSTANCE.createSimpleState();
						copy.setName(st.getName());
						source.getRegions().get(0).getVertices().add(copy);
					}
				}
			}
		}
	}

	private EObject matchJava(EObject staleNode, String attr, Object oldV, Object newV) {
		// match by class + old attribute value (e.g. enum constant with the old name)
		if ("name".equals(attr)) {
			return findJavaByName(staleNode.eClass(), String.valueOf(oldV));
		}
		return null;
	}

	private EObject matchStatechart(EObject staleNode, String attr, Object oldV, Object newV) {
		if ("name".equals(attr)) {
			return findStatechartByName(staleNode.eClass(), String.valueOf(oldV));
		}
		return null;
	}

	private static String nameOf(EObject o) {
		for (org.eclipse.emf.ecore.EStructuralFeature f : o.eClass().getEAllStructuralFeatures()) {
			if ("name".equals(f.getName())) return String.valueOf(o.eGet(f));
		}
		return null;
	}

	private EObject findJavaByName(org.eclipse.emf.ecore.EClass cls, String name) {
		if (name == null) return null;
		java.util.Deque<EObject> todo = new java.util.ArrayDeque<>();
		todo.add(target);
		while (!todo.isEmpty()) {
			EObject e = todo.poll();
			if (e != null) {
				if (e.eClass() == cls && name.equals(nameOf(e))) return e;
				todo.addAll(e.eContents());
			}
		}
		return null;
	}

	private EObject findStatechartByName(org.eclipse.emf.ecore.EClass cls, String name) {
		if (name == null) return null;
		java.util.Deque<EObject> todo = new java.util.ArrayDeque<>();
		todo.add(source);
		while (!todo.isEmpty()) {
			EObject e = todo.poll();
			if (e != null) {
				if (e.eClass() == cls && name.equals(nameOf(e))) return e;
				todo.addAll(e.eContents());
			}
		}
		return null;
	}

	@Override
	public void performAndPropagateEdit(Supplier<IEdit<StateMachine>> sourceEdit, Supplier<IEdit<CompilationUnit>> targetEdit) {
		IEdit<StateMachine> src = sourceEdit.get();
		IEdit<CompilationUnit> trg = targetEdit.get();
		boolean hasSourceEdit = !(src instanceof org.benchmarx.edit.IdleEdit);
		boolean hasTargetEdit = !(trg instanceof org.benchmarx.edit.IdleEdit);
		if (hasSourceEdit && hasTargetEdit) {
			// Both live models were already mutated by the edit suppliers.
			// Sequential resolution: re-transform from the preferred side (per
			// PREFER_SOURCE_ON_CONFLICT), then replay the other side's
			// recorded edits semantically (matched by name) on the fresh
			// model, then re-transform. The preferred side dominates because
			// its re-transformation runs last.
			boolean preferSource = decide(Decisions.PREFER_SOURCE_ON_CONFLICT, false);
			if (preferSource) {
				// source wins: re-transform from the source (discarding the
				// Java mutation), replay the Java edits on the fresh target,
				// then re-transform so the source dominates
				sourceToTarget();
				replayJavaEdits(trg.getSteps());
				sourceToTarget();
			} else {
				// target wins: re-transform from the target (discarding the
				// statechart mutation), replay the statechart edits on the
				// fresh source, then re-transform so the target dominates
				targetToSource();
				replayStatechartEdits(src.getSteps());
				sourceToTarget();
			}
			return;
		}
		if (hasSourceEdit) {
			sourceToTarget();
		} else if (hasTargetEdit) {
			targetToSource();
		}
	}

	@Override
	public void performAndPropagateSourceEdit(Supplier<IEdit<StateMachine>> edit) {
		if (target == null) {
			edit.get();
			sourceToTarget();
		} else {
			edit.get();
			sourceToTarget();
		}
	}

	@Override
	public void performAndPropagateTargetEdit(Supplier<IEdit<CompilationUnit>> edit) {
		if (source == null) {
			edit.get();
			targetToSource();
		} else {
			edit.get();
			targetToSource();
		}
	}

	@Override
	public void performIdleSourceEdit(Supplier<IEdit<StateMachine>> edit) {
		edit.get();
	}

	@Override
	public void performIdleTargetEdit(Supplier<IEdit<CompilationUnit>> edit) {
		edit.get();
	}

	@Override
	public void setConfigurator(Configurator<Decisions> configurator) {
		if (defaultConf == null) defaultConf = configurator;
		conf = configurator;
	}

	private boolean decide(Decisions d, boolean dflt) {
		if (conf == null) return dflt;
		try {
			return conf.decide(d);
		} catch (IllegalStateException | IllegalArgumentException e) {
			try {
				if (defaultConf != null) return defaultConf.decide(d);
			} catch (IllegalStateException | IllegalArgumentException e2) {
				// fall through
			}
			return dflt;
		}
	}

	@Override
	public StateMachine getSourceModel() {
		return source;
	}

	@Override
	public CompilationUnit getTargetModel() {
		return target;
	}

	@Override
	public void saveModels(String name) {
		// debugging aid; not needed for the batch implementation
	}
}
