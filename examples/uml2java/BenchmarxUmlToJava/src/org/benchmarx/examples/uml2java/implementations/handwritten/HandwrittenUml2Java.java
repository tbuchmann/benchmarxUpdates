package org.benchmarx.examples.uml2java.implementations.handwritten;

import java.util.function.Supplier;

import org.benchmarx.config.Configurator;
import org.benchmarx.edit.IEdit;
import org.benchmarx.emf.BXToolForEMF;
import org.benchmarx.examples.uml2java.testsuite.Decisions;
import org.benchmarx.java.core.JavaComparator;
import org.benchmarx.uml.core.UmlModelComparator;

import Uml.Model;
import Uml.UmlFactory;
import Java.CompilationUnit;

/**
 * A hand-written, dependency-free forward transformation from UML class
 * diagrams to Java ASTs, used as the reference implementation for the
 * uml2java benchmark. Currently batch forward: every source edit triggers a
 * full re-transformation; the correspondence map is maintained for future
 * incremental propagation.
 */
public class HandwrittenUml2Java extends BXToolForEMF<Model, CompilationUnit, Decisions> {

	private Model source;
	private CompilationUnit target;
	private final Correspondence corr = new Correspondence();
	private Uml2Java forwardTransformation;
	private Java2Uml backwardTransformation;

	private Configurator<Decisions> conf;
	private Configurator<Decisions> defaultConf;

	public HandwrittenUml2Java() {
		super(new UmlModelComparator(), new JavaComparator());
	}

	@Override
	public String getName() {
		return "HandwrittenUml2Java";
	}

	@Override
	public void initiateSynchronisationDialogue() {
		setConfigurator(new Configurator<Decisions>()
				.makeDecision(Decisions.PREFER_FIELD_ONLY_ASSOCIATIONS, false));

		source = UmlFactory.eINSTANCE.createModel();
		source.setName("UmlModel");

		// initial batch forward
		sourceToTarget();
	}

	private void sourceToTarget() {
		forwardTransformation = new Uml2Java(fieldOnly(), corr);
		target = forwardTransformation.transform(source);
	}

	private void targetToSourceBatch() {
		backwardTransformation = new Java2Uml(corr);
		source = backwardTransformation.transform(target);
	}

	/** Full batch forward re-transformation; used by fixture-based tests to seed the source. */
	public void performBatchForward() {
		if (source == null) {
			initiateSynchronisationDialogue();
		}
		sourceToTarget();
	}

	/** Incremental forward: applies recorded edits to the existing target. */
	private void propagateForward(Supplier<IEdit<Model>> edit) {
		IEdit<Model> e = edit.get();
		if (forwardTransformation == null) {
			sourceToTarget();
			return;
		}
		if (forwardTransformation.isFieldOnlyAssociations() != fieldOnly()) {
			// the decision changed since the transformation was created:
			// re-transform from scratch with the new encoding
			sourceToTarget();
			return;
		}
		forwardTransformation.propagate(e.getSteps());
	}

	private void targetToSource() {
		if (backwardTransformation == null) {
			backwardTransformation = new Java2Uml(corr);
		}
		source = backwardTransformation.transform(target);
	}

	/** Incremental backward: applies recorded Java edits to the existing source. */
	private void propagateBackward(Supplier<IEdit<CompilationUnit>> edit) {
		IEdit<CompilationUnit> e = edit.get();
		if (backwardTransformation == null || source == null) {
			targetToSource();
			return;
		}
		backwardTransformation.setExistingModel(source);
		backwardTransformation.propagate(e.getSteps());
	}

	/** Full batch backward re-transformation; used by fixture-based tests to seed the target. */
	public void performBatchBackward() {
		targetToSource();
	}

	private boolean fieldOnly() {
		return decide(Decisions.PREFER_FIELD_ONLY_ASSOCIATIONS, false);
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
	public void performAndPropagateEdit(Supplier<IEdit<Model>> sourceEdit, Supplier<IEdit<CompilationUnit>> targetEdit) {
		IEdit<Model> src = sourceEdit.get();
		IEdit<CompilationUnit> trg = targetEdit.get();
		for (Uml.Package pp : source.getNestedPackages()) {
		}
		boolean hasSourceEdit = !(src instanceof org.benchmarx.edit.IdleEdit);
		boolean hasTargetEdit = !(trg instanceof org.benchmarx.edit.IdleEdit);
		if (hasSourceEdit && hasTargetEdit) {
			// Both live models were already mutated by the edit suppliers.
			// Propagate incrementally in both directions: first the preferred
			// side (PREFER_SOURCE_ON_CONFLICT), then the other side, so both
			// sets of changes are preserved unless they genuinely conflict.
			// Batch transformations would discard the other side's edits,
			// so only incremental propagation is used here.
			if (forwardTransformation == null) {
				forwardTransformation = new Uml2Java(fieldOnly(), corr);
			}
			if (backwardTransformation == null) {
				backwardTransformation = new Java2Uml(corr);
				backwardTransformation.setExistingModel(source);
			}
			boolean preferSource = decide(Decisions.PREFER_SOURCE_ON_CONFLICT, false);
			if (preferSource) {
				// reconcile target edits into the source first, then forward:
				// the forward propagation runs last so source decisions dominate
				backwardTransformation.setExistingModel(source);
				backwardTransformation.propagate(trg.getSteps());
				forwardTransformation.propagate(src.getSteps());
			} else {
				// propagate source edits into the target first, then backward:
				// the backward reconciliation runs last so target decisions dominate
				forwardTransformation.propagate(src.getSteps());
				backwardTransformation.setExistingModel(source);
				backwardTransformation.propagate(trg.getSteps());
			}
			for (Uml.Package pp : source.getNestedPackages()) {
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
	public void performAndPropagateSourceEdit(Supplier<IEdit<Model>> edit) {
		if (target == null) {
			edit.get();
			sourceToTarget();
		} else {
			propagateForward(edit);
		}
	}

	@Override
	public void performAndPropagateTargetEdit(Supplier<IEdit<CompilationUnit>> edit) {
		if (backwardTransformation == null) {
			backwardTransformation = new Java2Uml(corr);
		}
		if (source == null) {
			edit.get();
			targetToSource();
		} else {
			propagateBackward(edit);
		}
	}

	@Override
	public void performIdleSourceEdit(Supplier<IEdit<Model>> edit) {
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

	@Override
	public Model getSourceModel() {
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
