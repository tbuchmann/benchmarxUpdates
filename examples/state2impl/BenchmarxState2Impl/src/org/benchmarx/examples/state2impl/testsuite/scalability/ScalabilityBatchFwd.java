package org.benchmarx.examples.state2impl.testsuite.scalability;

import java.util.Collection;
import java.util.function.Supplier;

import org.benchmarx.BXTool;
import org.benchmarx.examples.state2impl.testsuite.StatechartHelper;
import org.benchmarx.util.BXToolTimer;
import org.benchmarx.examples.state2impl.testsuite.Decisions;
import org.benchmarx.examples.state2impl.testsuite.State2ImplTestCase;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import Statechart.StateMachine;
import Java.CompilationUnit;

public class ScalabilityBatchFwd extends ScalabilityTests {
	public ScalabilityBatchFwd() {
		label = "FWD_";
	}

	@BeforeAll
	static void setup() {
		initResults();
	}

	public static Collection<BXTool<StateMachine, CompilationUnit, Decisions>> tools() {
		return State2ImplTestCase.tools();
	}

	private void runBatch(int nrOfStates, BXTool<StateMachine, CompilationUnit, Decisions> tool) {
		assumeNotTimedOut(tool.getName());
		var timer = new BXToolTimer<>(tool, REPEAT);
		try {
			assertTimeoutPreemptively(() -> {
				try {
					StatechartHelper helper = new StatechartHelper(tool::getSourceModel, () -> new org.benchmarx.edit.Edit<StateMachine>());
					recordResult(tool, nrOfStates, timer.timeSourceEditFromScratchInS(
							helper.editSupplier(() -> generateStates(nrOfStates).accept(helper))));
				} catch (java.io.FileNotFoundException e) {
					throw new RuntimeException(e);
				}
			});
		} catch (Throwable t) {
			timedOut.add(tool.getName());
			throw t;
		}
	}

	@ParameterizedTest @MethodSource("tools")
	public void testBatch0000003Elements(BXTool<StateMachine, CompilationUnit, Decisions> tool) { runBatch(1, tool); }
	@ParameterizedTest @MethodSource("tools")
	public void testBatch0000005Elements(BXTool<StateMachine, CompilationUnit, Decisions> tool) { runBatch(2, tool); }
	@ParameterizedTest @MethodSource("tools")
	public void testBatch0000010Elements(BXTool<StateMachine, CompilationUnit, Decisions> tool) { runBatch(5, tool); }
	@ParameterizedTest @MethodSource("tools")
	public void testBatch0000050Elements(BXTool<StateMachine, CompilationUnit, Decisions> tool) { runBatch(25, tool); }
	@ParameterizedTest @MethodSource("tools")
	public void testBatch0000100Elements(BXTool<StateMachine, CompilationUnit, Decisions> tool) { runBatch(50, tool); }
	@ParameterizedTest @MethodSource("tools")
	public void testBatch0000300Elements(BXTool<StateMachine, CompilationUnit, Decisions> tool) { runBatch(150, tool); }
	@ParameterizedTest @MethodSource("tools")
	public void testBatch0001000Elements(BXTool<StateMachine, CompilationUnit, Decisions> tool) { runBatch(500, tool); }
	@ParameterizedTest @MethodSource("tools")
	public void testBatch0005000Elements(BXTool<StateMachine, CompilationUnit, Decisions> tool) { runBatch(2500, tool); }
	@ParameterizedTest @MethodSource("tools")
	public void testBatch0010000Elements(BXTool<StateMachine, CompilationUnit, Decisions> tool) { runBatch(5000, tool); }
	@ParameterizedTest @MethodSource("tools")
	public void testBatch0025000Elements(BXTool<StateMachine, CompilationUnit, Decisions> tool) { runBatch(12500, tool); }
}
