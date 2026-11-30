package org.benchmarx.examples.state2impl.testsuite.batch.fwd;

import java.util.Collection;

import org.benchmarx.BXTool;
import org.benchmarx.examples.state2impl.testsuite.Decisions;
import org.benchmarx.examples.state2impl.testsuite.State2ImplTestCase;
import org.benchmarx.examples.state2impl.testsuite.StatechartHelper;
import org.benchmarx.statechart.core.StatechartComparator;
import org.benchmarx.statechart.core.StatechartModelBuilder;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import Statechart.StateMachine;
import Statechart.StatechartFactory;
import Java.CompilationUnit;

/**
 * Incremental forward tests: interleaved propagated and idle source edits; the
 * postcondition is asserted after each propagated edit.
 */
@ExtendWith(org.benchmarx.examples.state2impl.testsuite.BXToolParameterResolver.class)
public class IncrementalForward extends State2ImplTestCase {

	public IncrementalForward() {
	}

	public static Collection<BXTool<StateMachine, CompilationUnit, Decisions>> tools() {
		return State2ImplTestCase.tools();
	}

	/**
	 * <b>Test</b> for adding a state after an idle edit.<br/>
	 * <b>Expect</b> new enum constant and empty case.<br/>
	 * <b>Features</b>: fwd, incremental
	 */
	@ParameterizedTest @MethodSource("tools")
	public void testAddStateAfterIdleEdit(BXTool<StateMachine, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		//------------
		tool.performAndPropagateSourceEdit(srcEdit(BatchForward::buildTwoStates));

		// idle edit: not propagated
		tool.performIdleSourceEdit(srcEdit(h -> { /* idle */ }));

		// propagated edit: add a yellow state
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.getBuilder()
			.region()
				.state("yellow").endState()
				.transition("green", "yellow").on("switch").endTransition()
			.endRegion()
			.done()));

		StateMachine expected = expectedMachine("TrafficLight");
		StatechartModelBuilder b = new StatechartModelBuilder(() -> expected, null, null, null);
		b.statechart("TrafficLight")
			.region()
				.state("green").endState()
				.state("red").endState()
				.state("yellow").endState()
				.initial("init", "red")
				.transition("red", "green").on("switch").endTransition()
				.transition("green", "yellow").on("switch").endTransition()
			.endRegion()
			.done();
		new StatechartComparator().accept(expected, tool.getSourceModel());
	}

	/**
	 * <b>Test</b> for renaming a state.<br/>
	 * <b>Expect</b> enum constant and case label renamed.<br/>
	 * <b>Features</b>: fwd, incremental
	 */
	@ParameterizedTest @MethodSource("tools")
	public void testRenameState(BXTool<StateMachine, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		//------------
		tool.performAndPropagateSourceEdit(srcEdit(BatchForward::buildTwoStates));

		tool.performAndPropagateSourceEdit(srcEdit(h -> h.renameState("green", "amber")));

		StateMachine expected = expectedMachine("TrafficLight");
		StatechartModelBuilder b = new StatechartModelBuilder(() -> expected, null, null, null);
		b.statechart("TrafficLight")
			.region()
				.state("amber").endState()
				.state("red").endState()
				.initial("init", "red")
				.transition("red", "amber").on("switch").endTransition()
			.endRegion()
			.done();
		new StatechartComparator().accept(expected, tool.getSourceModel());
	}

	/**
	 * <b>Test</b> for editing a guard and an action.<br/>
	 * <b>Expect</b> if-condition and action statement updated.<br/>
	 * <b>Features</b>: fwd, incremental
	 */
	@ParameterizedTest @MethodSource("tools")
	public void testEditGuardAndAction(BXTool<StateMachine, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		//------------
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.getBuilder()
			.statechart("TrafficLight")
			.region()
				.state("red").endState()
				.state("green").endState()
				.initial("init", "red")
				.transition("red", "green").on("switch").guard("powerOn").action("log()").endTransition()
			.endRegion()
			.done()));

		tool.performAndPropagateSourceEdit(srcEdit(h -> {
			h.setGuard("red", "green", "ready && powerOn");
			h.setAction("red", "green", "log(42)");
		}));

		StateMachine expected = expectedMachine("TrafficLight");
		StatechartModelBuilder b = new StatechartModelBuilder(() -> expected, null, null, null);
		b.statechart("TrafficLight")
			.region()
				.state("green").endState()
				.state("red").endState()
				.initial("init", "red")
				.transition("red", "green").on("switch").guard("ready && powerOn").action("log(42)").endTransition()
			.endRegion()
			.done();
		new StatechartComparator().accept(expected, tool.getSourceModel());
	}

	private StateMachine expectedMachine(String name) {
		StateMachine m = StatechartFactory.eINSTANCE.createStateMachine();
		m.setName(name);
		return m;
	}
}
