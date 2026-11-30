package org.benchmarx.examples.state2impl.testsuite;

import java.util.function.Consumer;
import java.util.function.Supplier;

import org.benchmarx.BXTool;
import org.benchmarx.edit.Edit;
import org.benchmarx.edit.IEdit;
import org.junit.jupiter.api.AfterEach;

import Statechart.StateMachine;
import Java.CompilationUnit;

/**
 * Base class for state2impl test cases, following the
 * {@code UmlToJavaTestCase} pattern: helpers mutate the live source model
 * while recording edits.
 */
public abstract class State2ImplTestCase {

	protected BXTool<StateMachine, CompilationUnit, Decisions> tool;
	protected StatechartHelper helperSc;
	protected JavaHelper helperJava;
	protected org.benchmarx.util.BenchmarxUtil<StateMachine, CompilationUnit, Decisions> util;

	public void initialise() {
		// make sure packages are registered
		Statechart.StatechartPackage.eINSTANCE.getName();
		Java.JavaPackage.eINSTANCE.getName();

		tool.initiateSynchronisationDialogue();
		helperSc = new StatechartHelper(() -> tool.getSourceModel(), this::newEdit);
		helperJava = new JavaHelper(() -> tool.getTargetModel());
		util = new org.benchmarx.util.BenchmarxUtil<>(tool);
	}

	private IEdit<StateMachine> newEdit() {
		return new Edit<StateMachine>();
	}

	/**
	 * Builds a source edit: {@code ops} receives a helper bound to a fresh
	 * {@link Edit} that will be returned by the supplier.
	 */
	protected Supplier<IEdit<StateMachine>> srcEdit(Consumer<StatechartHelper> ops) {
		return () -> {
			Edit<StateMachine> edit = new Edit<StateMachine>();
			StatechartHelper helper = new StatechartHelper(() -> tool.getSourceModel(), () -> edit);
			ops.accept(helper);
			return edit;
		};
	}

	@AfterEach
	public void terminate() {
		if (tool != null) {
			tool.terminateSynchronisationDialogue();
			tool = null;
		}
	}

	public static java.util.Collection<BXTool<StateMachine, CompilationUnit, Decisions>> tools() {
		java.util.List<BXTool<StateMachine, CompilationUnit, Decisions>> allTools = java.util.Arrays.asList(
				new org.benchmarx.examples.state2impl.implementations.handwritten.HandwrittenState2Impl());
		String toolName = System.getProperty("benchmarx.tool");
		if (toolName != null && !toolName.isEmpty()) {
			return allTools.stream()
					.filter(t -> t.getClass().getSimpleName().equals(toolName))
					.collect(java.util.stream.Collectors.toList());
		}
		return allTools;
	}
}
