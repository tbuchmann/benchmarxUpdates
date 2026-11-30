package org.benchmarx.examples.state2impl.testsuite.concurrent;

import java.util.Collection;

import org.benchmarx.BXTool;
import org.benchmarx.examples.state2impl.testsuite.Decisions;
import org.benchmarx.examples.state2impl.testsuite.State2ImplTestCase;
import org.benchmarx.statechart.core.StatechartComparator;
import org.benchmarx.statechart.core.StatechartModelBuilder;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import Statechart.StateMachine;
import Statechart.StatechartFactory;
import Java.CompilationUnit;
import Java.EnumDeclaration;

/**
 * Concurrent-edit tests with non-monotonic changes (add on one side, delete
 * on the other): the outcome depends on the resolution policy; the tests
 * accept the legitimate outcomes.
 */
@ExtendWith(org.benchmarx.examples.state2impl.testsuite.BXToolParameterResolver.class)
public class NonMonotonic extends State2ImplTestCase {

	public NonMonotonic() {
	}

	public static Collection<BXTool<StateMachine, CompilationUnit, Decisions>> tools() {
		return State2ImplTestCase.tools();
	}

	/**
	 * <b>Test</b> for a non-monotonic conflict: the statechart adds a state
	 * while Java deletes an existing enum constant. <br/>
	 * <b>Expect</b> a consistent pair (either resolution). <br/>
	 * <b>Features</b>: concurrent, non-monotonic
	 */
	@ParameterizedTest @MethodSource("tools")
	public void testAddVsDelete(BXTool<StateMachine, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		//------------
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.getBuilder()
			.statechart("TrafficLight")
			.region()
				.state("red").endState()
				.state("green").endState()
				.initial("init", "red")
				.transition("red", "green").on("switch").endTransition()
			.endRegion()
			.done()));

		EnumDeclaration stateEnum = tool.getTargetModel().getTypeDeclarations().stream()
				.filter(t -> t instanceof EnumDeclaration e && "TrafficLightState".equals(e.getName()))
				.map(t -> (EnumDeclaration) t)
				.findFirst().orElseThrow();

		// simultaneous: statechart adds yellow, Java deletes green
		tool.performAndPropagateEdit(
				srcEdit(h -> h.getBuilder()
					.region()
						.state("yellow").endState()
					.endRegion()
					.done()),
				helperJava.edit(unit ->
					helperJava.deleteEnumConstant(stateEnum, "green")));

		// accepted outcomes: {red, yellow} (deletion wins) or {red, green, yellow} (addition wins)
		try {
			assertStates("red", "yellow");
		} catch (AssertionError first) {
			try {
				assertStates("green", "red", "yellow");
			} catch (AssertionError second) {
				throw new AssertionError("Neither resolution holds.\nFirst:\n" + first.getMessage()
						+ "\nSecond:\n" + second.getMessage());
			}
		}
	}

	private void assertStates(String... names) {
		StateMachine expected = StatechartFactory.eINSTANCE.createStateMachine();
		expected.setName("TrafficLight");
		StatechartModelBuilder b = new StatechartModelBuilder(() -> expected, null, null, null);
		var rb = b.statechart("TrafficLight").region();
		for (String n : names) {
			rb.state(n).endState();
		}
		rb.initial("init", "red");
		if (names.length > 1 && java.util.Arrays.asList(names).contains("green")) {
			rb.transition("red", "green").on("switch").endTransition();
		}
		rb.endRegion().done();
		new StatechartComparator().accept(expected, tool.getSourceModel());
	}
}
