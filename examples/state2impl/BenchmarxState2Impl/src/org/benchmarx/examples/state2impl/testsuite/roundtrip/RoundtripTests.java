package org.benchmarx.examples.state2impl.testsuite.roundtrip;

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

/**
 * Roundtrip tests: alternating target and source propagated edits must keep
 * both models consistent.
 */
@ExtendWith(org.benchmarx.examples.state2impl.testsuite.BXToolParameterResolver.class)
public class RoundtripTests extends State2ImplTestCase {

	public RoundtripTests() {
	}

	public static Collection<BXTool<StateMachine, CompilationUnit, Decisions>> tools() {
		return State2ImplTestCase.tools();
	}

	/**
	 * <b>Test</b> for a source edit followed by a target edit.<br/>
	 * <b>Expect</b> both models reflect both edits.<br/>
	 * <b>Features</b>: roundtrip
	 */
	@ParameterizedTest @MethodSource("tools")
	public void testSourceThenTargetEdit(BXTool<StateMachine, CompilationUnit, Decisions> tool) {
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

		// target edit: rename enum constant green -> amber
		Java.EnumDeclaration stateEnum = tool.getTargetModel().getTypeDeclarations().stream()
				.filter(t -> t instanceof Java.EnumDeclaration e && "TrafficLightState".equals(e.getName()))
				.map(t -> (Java.EnumDeclaration) t)
				.findFirst().orElseThrow();
		tool.performAndPropagateTargetEdit(helperJava.edit(unit ->
			helperJava.renameEnumConstant(stateEnum, constantNamed(stateEnum, "green"), "amber")));

		StateMachine expected = StatechartFactory.eINSTANCE.createStateMachine();
		expected.setName("TrafficLight");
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
	 * <b>Test</b> for a full cycle: forward, backward, forward again.<br/>
	 * <b>Expect</b> models stay consistent after each step.<br/>
	 * <b>Features</b>: roundtrip
	 */
	@ParameterizedTest @MethodSource("tools")
	public void testForwardBackwardForward(BXTool<StateMachine, CompilationUnit, Decisions> tool) {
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

		// backward: rename the class
		Java.ClassDeclaration cls = (Java.ClassDeclaration) tool.getTargetModel().getTypeDeclarations().get(0);
		tool.performAndPropagateTargetEdit(helperJava.edit(unit ->
			helperJava.renameClass(cls, "Crossing")));

		// forward again: add a state
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.getBuilder()
			.region()
				.state("yellow").endState()
			.endRegion()
			.done()));

		StateMachine expected = StatechartFactory.eINSTANCE.createStateMachine();
		expected.setName("Crossing");
		StatechartModelBuilder b = new StatechartModelBuilder(() -> expected, null, null, null);
		b.statechart("Crossing")
			.region()
				.state("green").endState()
				.state("red").endState()
				.state("yellow").endState()
				.initial("init", "red")
				.transition("red", "green").on("switch").endTransition()
			.endRegion()
			.done();
		new StatechartComparator().accept(expected, tool.getSourceModel());
	}
	static Java.EnumConstantDeclaration constantNamed(Java.EnumDeclaration e, String name) {
		for (Java.EnumConstantDeclaration c : e.getConstants()) {
			if (name.equals(c.getName())) return c;
		}
		throw new IllegalStateException("Enum constant '" + name + "' not found");
	}
}

