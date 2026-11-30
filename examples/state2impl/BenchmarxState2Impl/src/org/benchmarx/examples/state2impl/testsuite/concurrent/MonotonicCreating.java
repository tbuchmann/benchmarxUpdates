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
 * Concurrent-edit tests where both sides only add elements (monotonic in the
 * creating direction): no genuine conflict, both changes must survive.
 */
@ExtendWith(org.benchmarx.examples.state2impl.testsuite.BXToolParameterResolver.class)
public class MonotonicCreating extends State2ImplTestCase {

	public MonotonicCreating() {
	}

	public static Collection<BXTool<StateMachine, CompilationUnit, Decisions>> tools() {
		return State2ImplTestCase.tools();
	}

	/**
	 * <b>Test</b> for simultaneous additions: the statechart adds a state
	 * while Java adds an enum constant. <br/>
	 * <b>Expect</b> both additions survive (union). <br/>
	 * <b>Features</b>: concurrent, monotonic
	 */
	@ParameterizedTest @MethodSource("tools")
	public void testSimultaneousAdditions(BXTool<StateMachine, CompilationUnit, Decisions> tool) {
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

		// simultaneous: statechart adds yellow, Java adds blue
		tool.performAndPropagateEdit(
				srcEdit(h -> h.getBuilder()
					.region()
						.state("yellow").endState()
					.endRegion()
					.done()),
				helperJava.edit(unit ->
					helperJava.addEnumConstant(stateEnum, "blue")));

		StateMachine expected = StatechartFactory.eINSTANCE.createStateMachine();
		expected.setName("TrafficLight");
		StatechartModelBuilder b = new StatechartModelBuilder(() -> expected, null, null, null);
		b.statechart("TrafficLight")
			.region()
				.state("blue").endState()
				.state("green").endState()
				.state("red").endState()
				.state("yellow").endState()
				.initial("init", "red")
				.transition("red", "green").on("switch").endTransition()
			.endRegion()
			.done();
		new StatechartComparator().accept(expected, tool.getSourceModel());
	}
}
