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
 * Concurrent-edit tests where both sides only delete elements (monotonic in
 * the deleting direction): no genuine conflict, both deletions are applied.
 */
@ExtendWith(org.benchmarx.examples.state2impl.testsuite.BXToolParameterResolver.class)
public class MonotonicDeleting extends State2ImplTestCase {

	public MonotonicDeleting() {
	}

	public static Collection<BXTool<StateMachine, CompilationUnit, Decisions>> tools() {
		return State2ImplTestCase.tools();
	}

	/**
	 * <b>Test</b> for simultaneous deletions: the statechart deletes one
	 * state while Java deletes another enum constant. <br/>
	 * <b>Expect</b> both deletions are applied. <br/>
	 * <b>Features</b>: concurrent, monotonic
	 */
	@ParameterizedTest @MethodSource("tools")
	public void testSimultaneousDeletions(BXTool<StateMachine, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		//------------
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.getBuilder()
			.statechart("TrafficLight")
			.region()
				.state("red").endState()
				.state("green").endState()
				.state("yellow").endState()
				.initial("init", "red")
				.transition("red", "green").on("switch").endTransition()
			.endRegion()
			.done()));

		EnumDeclaration stateEnum = tool.getTargetModel().getTypeDeclarations().stream()
				.filter(t -> t instanceof EnumDeclaration e && "TrafficLightState".equals(e.getName()))
				.map(t -> (EnumDeclaration) t)
				.findFirst().orElseThrow();

		// simultaneous: statechart deletes yellow, Java deletes green
		tool.performAndPropagateEdit(
				srcEdit(h -> h.deleteState("yellow")),
				helperJava.edit(unit ->
					helperJava.deleteEnumConstant(stateEnum, "green")));

		StateMachine expected = StatechartFactory.eINSTANCE.createStateMachine();
		expected.setName("TrafficLight");
		StatechartModelBuilder b = new StatechartModelBuilder(() -> expected, null, null, null);
		b.statechart("TrafficLight")
			.region()
				.state("red").endState()
				.initial("init", "red")
			.endRegion()
			.done();
		new StatechartComparator().accept(expected, tool.getSourceModel());
	}
}
