package org.benchmarx.examples.uml2java.testsuite.scalability;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

import org.benchmarx.BXTool;
import org.benchmarx.examples.uml2java.testsuite.BXToolParameterResolver;
import org.benchmarx.examples.uml2java.testsuite.Decisions;
import org.benchmarx.examples.uml2java.testsuite.UmlToJavaTestCase;
import org.benchmarx.examples.uml2java.testsuite.UmlHelper;

import Uml.Model;
import Java.CompilationUnit;

/**
 * Shared infrastructure for the uml2java scalability measurements: result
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

	protected static void recordResult(BXTool<Model, CompilationUnit, Decisions> tool, int size, double timeInS)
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
	 * Builds a class-diagram model with the given number of classes, each with
	 * two attributes and one operation. The builder mutations are applied to
	 * the live model immediately; the returned runnable replays the same
	 * construction on whatever model the supplier hands it (used inside
	 * deferred edits).
	 */
	public static java.util.function.Consumer<UmlHelper> generateClasses(int nrOfClasses) {
		return helper -> {
			org.benchmarx.uml.core.UmlModelBuilder b = helper.getBuilder();
			var pkg = b.package_("scal");
			for (int i = 0; i < nrOfClasses; i++) {
				pkg.klass("Class" + i)
					.attribute("name" + i, b.STRING)
					.attribute("value" + i, b.INTEGER)
					.operation("get" + i).returnType(b.STRING)
				.endClass();
			}
			pkg.done();
		};
	}

	/** An incremental edit: adds one more class to an existing model. */
	public static java.util.function.Consumer<UmlHelper> addOneClass(int index) {
		return helper -> helper.getBuilder()
			.package_("scal")
				.klass("Extra" + index)
					.attribute("name", helper.getBuilder().STRING)
				.endClass()
			.done();
	}
}
