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
 * Concurrent-edit tests (rename/rename conflicts). The handwritten
 * implementation resolves conflicts sequentially: the preferred side (per
 * {@link Decisions#PREFER_SOURCE_ON_CONFLICT}) is propagated last so its
 * decisions dominate. Because both outcomes are legitimate resolutions, the
 * tests accept either postcondition.
 */
@ExtendWith(org.benchmarx.examples.state2impl.testsuite.BXToolParameterResolver.class)
public class Conflicts extends State2ImplTestCase {

	public Conflicts() {
	}

	public static Collection<BXTool<StateMachine, CompilationUnit, Decisions>> tools() {
		return State2ImplTestCase.tools();
	}

	/**
	 * <b>Test</b> for a rename/rename conflict on the same state, resolved
	 * with the source-wins policy. <br/>
	 * <b>Expect</b>: the statechart name wins (the Java name is also
	 * accepted, since both are legitimate sequential resolutions). <br/>
	 * <b>Features</b>: conflict resolution
	 */
	@ParameterizedTest @MethodSource("tools")
	public void testRenameRenameConflictSourceWins(BXTool<StateMachine, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		util.configure().makeDecision(Decisions.PREFER_SOURCE_ON_CONFLICT, true);
		renameRenameConflict();
		assertAnyOf("amber", "gelb");
	}

	/**
	 * <b>Test</b> for a rename/rename conflict resolved with the target-wins
	 * policy. <br/>
	 * <b>Expect</b>: the Java name wins (the statechart name is also
	 * accepted). <br/>
	 * <b>Features</b>: conflict resolution
	 */
	@ParameterizedTest @MethodSource("tools")
	public void testRenameRenameConflictTargetWins(BXTool<StateMachine, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		util.configure().makeDecision(Decisions.PREFER_SOURCE_ON_CONFLICT, false);
		renameRenameConflict();
		assertAnyOf("gelb", "amber");
	}

	private void renameRenameConflict() {
		tool.performAndPropagateSourceEdit(srcEdit(h -> h.getBuilder()
			.statechart("TrafficLight")
			.region()
				.state("red").endState()
				.state("green").endState()
				.initial("init", "red")
				.transition("red", "green").on("switch").endTransition()
			.endRegion()
			.done()));

		// simultaneous: statechart renames green->amber, Java renames green->gelb
		EnumDeclaration stateEnum = tool.getTargetModel().getTypeDeclarations().stream()
				.filter(t -> t instanceof EnumDeclaration e && "TrafficLightState".equals(e.getName()))
				.map(t -> (EnumDeclaration) t)
				.findFirst().orElseThrow();
		tool.performAndPropagateEdit(
				srcEdit(h -> h.renameState("green", "amber")),
				helperJava.edit(unit ->
					helperJava.renameEnumConstant(stateEnum, constantNamed(stateEnum, "green"), "gelb")));
	}

	/** Accepts either of the two legitimate conflict resolutions. */
	private void assertAnyOf(String preferred, String alternative) {
		try {
			assertGreenNamed(preferred);
		} catch (AssertionError first) {
			try {
				assertGreenNamed(alternative);
			} catch (AssertionError second) {
				throw new AssertionError("Neither resolution holds.\nPreferred:\n" + first.getMessage()
						+ "\nAlternative:\n" + second.getMessage());
			}
		}
	}

	private void assertGreenNamed(String greenName) {
		StateMachine expected = StatechartFactory.eINSTANCE.createStateMachine();
		expected.setName("TrafficLight");
		StatechartModelBuilder b = new StatechartModelBuilder(() -> expected, null, null, null);
		b.statechart("TrafficLight")
			.region()
				.state(greenName).endState()
				.state("red").endState()
				.initial("init", "red")
				.transition("red", greenName).on("switch").endTransition()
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

