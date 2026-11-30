package org.benchmarx.examples.state2impl.testsuite.batch.bwd;

import java.util.Collection;

import org.benchmarx.BXTool;
import org.benchmarx.examples.state2impl.testsuite.Decisions;
import org.benchmarx.examples.state2impl.testsuite.JavaHelper;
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
import Java.TypeDeclaration;

/**
 * Incremental backward tests: Java edits are propagated back into the
 * statechart.
 */
@ExtendWith(org.benchmarx.examples.state2impl.testsuite.BXToolParameterResolver.class)
public class IncrementalBackward extends State2ImplTestCase {

	public IncrementalBackward() {
	}

	public static Collection<BXTool<StateMachine, CompilationUnit, Decisions>> tools() {
		return State2ImplTestCase.tools();
	}

	/**
	 * <b>Test</b> for renaming an enum constant in Java.<br/>
	 * <b>Expect</b> state renamed in the statechart.<br/>
	 * <b>Features</b>: bwd, incremental
	 */
	@ParameterizedTest @MethodSource("tools")
	public void testRenameEnumConstant(BXTool<StateMachine, CompilationUnit, Decisions> tool) {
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

		EnumDeclaration stateEnum = findEnum("TrafficLightState");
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
	 * <b>Test</b> for adding an enum constant in Java.<br/>
	 * <b>Expect</b> new state in the statechart.<br/>
	 * <b>Features</b>: bwd, incremental
	 */
	@ParameterizedTest @MethodSource("tools")
	public void testAddEnumConstant(BXTool<StateMachine, CompilationUnit, Decisions> tool) {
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

		EnumDeclaration stateEnum = findEnum("TrafficLightState");
		tool.performAndPropagateTargetEdit(helperJava.edit(unit ->
			helperJava.addEnumConstant(stateEnum, "yellow")));

		StateMachine expected = StatechartFactory.eINSTANCE.createStateMachine();
		expected.setName("TrafficLight");
		StatechartModelBuilder b = new StatechartModelBuilder(() -> expected, null, null, null);
		b.statechart("TrafficLight")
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

	private EnumDeclaration findEnum(String name) {
		for (TypeDeclaration t : tool.getTargetModel().getTypeDeclarations()) {
			if (t instanceof EnumDeclaration e && name.equals(e.getName())) return e;
		}
		throw new IllegalStateException("Enum '" + name + "' not found");
	}
	static Java.EnumConstantDeclaration constantNamed(Java.EnumDeclaration e, String name) {
		for (Java.EnumConstantDeclaration c : e.getConstants()) {
			if (name.equals(c.getName())) return c;
		}
		throw new IllegalStateException("Enum constant '" + name + "' not found");
	}
}

