package org.benchmarx.examples.state2impl.testsuite.scalability;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

import org.benchmarx.BXTool;
import org.benchmarx.examples.state2impl.testsuite.BXToolParameterResolver;
import org.benchmarx.examples.state2impl.testsuite.Decisions;
import org.benchmarx.examples.state2impl.testsuite.State2ImplTestCase;
import org.benchmarx.examples.state2impl.testsuite.StatechartHelper;

import Statechart.StateMachine;
import Java.CompilationUnit;

/**
 * Shared infrastructure for the state2impl scalability measurements: result
 * recording (size -> median seconds per tool) and model generators.
 */
public class ScalabilityTests {

	private static final String DELIMITER = "\n";
	protected static final int REPEAT = 3;
	protected static final int TIMEOUT = 180; // seconds
	private static final String RESULT_FOLDER = "scalability_results";

	protected static Map<String, Map<Integer, Double>> results;
	protected static final java.util.Set<String> timedOut = new java.util.HashSet<>();
	protected static String label;

	public static void initResults() {
		results = new HashMap<>();
	}

	protected static void recordResult(BXTool<StateMachine, CompilationUnit, Decisions> tool, int size, double timeInS)
			throws FileNotFoundException {
		results.computeIfAbsent(tool.getName(), k -> new HashMap<>()).put(size, timeInS);
		saveResults();
	}

	private static void saveResults() throws FileNotFoundException {
		if (results.isEmpty())
			return;
		new File(RESULT_FOLDER).mkdirs();
		for (Map.Entry<String, Map<Integer, Double>> e : results.entrySet()) {
			try (PrintWriter out = new PrintWriter(RESULT_FOLDER + "/" + label + e.getKey() + ".txt")) {
				out.println(e.getValue().keySet().stream()//
						.sorted()//
						.map(k -> k + ", " + e.getValue().get(k))//
						.collect(Collectors.joining(DELIMITER)));
			}
		}
	}

	protected void assumeNotTimedOut(String toolName) {
		org.junit.jupiter.api.Assumptions.assumeFalse(timedOut.contains(toolName),
				() -> toolName + " already timed out at a smaller size in this class");
	}

	protected void handleTimeout(String toolName, int size, Runnable measurement) {
		try {
			assertTimeoutPreemptively(measurement);
		} catch (Throwable t) {
			timedOut.add(toolName);
			throw t;
		}
	}

	protected static void assertTimeoutPreemptively(Runnable r) {
		org.junit.jupiter.api.Assertions.assertTimeoutPreemptively(
				java.time.Duration.ofSeconds(TIMEOUT), r::run);
	}

	/**
	 * Builds a statechart with the given number of states in a chain; all
	 * transitions are triggered by the same event (linear output size), plus
	 * entry actions on every third state.
	 */
	public static java.util.function.Consumer<StatechartHelper> generateStates(int nrOfStates) {
		return helper -> {
			var rb = helper.getBuilder()
				.statechart("Scal")
				.region();
			for (int i = 0; i < nrOfStates; i++) {
				var sb = rb.state("S" + i);
				if (i % 3 == 0) sb.entry("log" + i + "()");
				sb.endState();
			}
			rb.initial("init", "S0");
			for (int i = 0; i < nrOfStates - 1; i++) {
				rb.transition("S" + i, "S" + (i + 1)).on("next").endTransition();
			}
			rb.endRegion().done();
		};
	}

	/** An incremental edit: adds one more state (and transition) to the chain. */
	public static java.util.function.Consumer<StatechartHelper> addOneState(int index) {
		return helper -> helper.getBuilder()
			.region()
				.state("Extra" + index).endState()
				.transition("S" + (index - 1), "Extra" + index).on("next").endTransition()
			.endRegion()
			.done();
	}
}
