package org.benchmarx.examples.state2impl.testsuite.scalability;

import java.util.Collection;

import org.benchmarx.BXTool;
import org.benchmarx.util.BXToolTimer;
import org.benchmarx.examples.state2impl.testsuite.Decisions;
import org.benchmarx.examples.state2impl.testsuite.StatechartHelper;
import org.benchmarx.examples.state2impl.testsuite.State2ImplTestCase;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import Statechart.StateMachine;
import Java.CompilationUnit;

public class ScalabilityIncrFwd extends ScalabilityTests {
	public ScalabilityIncrFwd() {
		label = "INCR_FWD_";
	}

	@BeforeAll
	static void setup() {
		initResults();
	}

	public static Collection<BXTool<StateMachine, CompilationUnit, Decisions>> tools() {
		return State2ImplTestCase.tools();
	}

	private void runIncremental(int nrOfStates, BXTool<StateMachine, CompilationUnit, Decisions> tool) {
		assumeNotTimedOut(tool.getName());
		var timer = new BXToolTimer<>(tool, REPEAT);
		try {
			assertTimeoutPreemptively(() -> {
				try {
					StatechartHelper helper = new StatechartHelper(tool::getSourceModel, () -> new org.benchmarx.edit.Edit<StateMachine>());
					recordResult(tool, nrOfStates, timer.timeSourceEditAfterSetUpInS(
							helper.editSupplier(() -> generateStates(nrOfStates).accept(helper)),
							helper.editSupplier(() -> addOneState(nrOfStates).accept(helper))));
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
	public void testIncremental0000003Elements(BXTool<StateMachine, CompilationUnit, Decisions> tool) { runIncremental(2, tool); }
	@ParameterizedTest @MethodSource("tools")
	public void testIncremental0000005Elements(BXTool<StateMachine, CompilationUnit, Decisions> tool) { runIncremental(5, tool); }
	@ParameterizedTest @MethodSource("tools")
	public void testIncremental0000010Elements(BXTool<StateMachine, CompilationUnit, Decisions> tool) { runIncremental(10, tool); }
	@ParameterizedTest @MethodSource("tools")
	public void testIncremental0000050Elements(BXTool<StateMachine, CompilationUnit, Decisions> tool) { runIncremental(50, tool); }
	@ParameterizedTest @MethodSource("tools")
	public void testIncremental0000100Elements(BXTool<StateMachine, CompilationUnit, Decisions> tool) { runIncremental(100, tool); }
	@ParameterizedTest @MethodSource("tools")
	public void testIncremental0000300Elements(BXTool<StateMachine, CompilationUnit, Decisions> tool) { runIncremental(300, tool); }
	@ParameterizedTest @MethodSource("tools")
	public void testIncremental0001000Elements(BXTool<StateMachine, CompilationUnit, Decisions> tool) { runIncremental(1000, tool); }
	@ParameterizedTest @MethodSource("tools")
	public void testIncremental0005000Elements(BXTool<StateMachine, CompilationUnit, Decisions> tool) { runIncremental(5000, tool); }
}
