package org.benchmarx.examples.uml2java.testsuite.scalability;

import org.junit.jupiter.api.BeforeAll;
import java.util.Collection;
import java.util.function.Supplier;

import org.benchmarx.BXTool;
import org.benchmarx.examples.uml2java.testsuite.UmlHelper;
import org.benchmarx.util.BXToolTimer;
import org.benchmarx.examples.uml2java.testsuite.Decisions;
import org.benchmarx.examples.uml2java.testsuite.UmlToJavaTestCase;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import Uml.Model;
import Java.CompilationUnit;

public class ScalabilityBatchFwd extends ScalabilityTests {
	public ScalabilityBatchFwd() {
		label = "FWD_";
	}

	@BeforeAll
	static void setup() {
		initResults();
	}

	public static Collection<BXTool<Model, CompilationUnit, Decisions>> tools() {
		return UmlToJavaTestCase.tools();
	}

	private void runBatch(int nrOfClasses, BXTool<Model, CompilationUnit, Decisions> tool) {
		assumeNotTimedOut(tool.getName());
		var timer = new BXToolTimer<>(tool, REPEAT);
		try {
			assertTimeoutPreemptively(() -> {
				try {
					UmlHelper helper = new UmlHelper(tool::getSourceModel, () -> new org.benchmarx.edit.Edit<Model>());
					// BXToolTimer materializes the edit itself after starting the
					// dialogue; no pre-materialization here
					recordResult(tool, nrOfClasses, timer.timeSourceEditFromScratchInS(
							helper.editSupplier(() -> generateClasses(nrOfClasses).accept(helper))));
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
	public void testBatch0000003Elements(BXTool<Model, CompilationUnit, Decisions> tool) { runBatch(1, tool); }
	@ParameterizedTest @MethodSource("tools")
	public void testBatch0000005Elements(BXTool<Model, CompilationUnit, Decisions> tool) { runBatch(1, tool); }
	@ParameterizedTest @MethodSource("tools")
	public void testBatch0000010Elements(BXTool<Model, CompilationUnit, Decisions> tool) { runBatch(2, tool); }
	@ParameterizedTest @MethodSource("tools")
	public void testBatch0000050Elements(BXTool<Model, CompilationUnit, Decisions> tool) { runBatch(12, tool); }
	@ParameterizedTest @MethodSource("tools")
	public void testBatch0000100Elements(BXTool<Model, CompilationUnit, Decisions> tool) { runBatch(25, tool); }
	@ParameterizedTest @MethodSource("tools")
	public void testBatch0000300Elements(BXTool<Model, CompilationUnit, Decisions> tool) { runBatch(75, tool); }
	@ParameterizedTest @MethodSource("tools")
	public void testBatch0001000Elements(BXTool<Model, CompilationUnit, Decisions> tool) { runBatch(250, tool); }
	@ParameterizedTest @MethodSource("tools")
	public void testBatch0005000Elements(BXTool<Model, CompilationUnit, Decisions> tool) { runBatch(1250, tool); }
	@ParameterizedTest @MethodSource("tools")
	public void testBatch0010000Elements(BXTool<Model, CompilationUnit, Decisions> tool) { runBatch(2500, tool); }
	@ParameterizedTest @MethodSource("tools")
	public void testBatch0025000Elements(BXTool<Model, CompilationUnit, Decisions> tool) { runBatch(6250, tool); }
	@ParameterizedTest @MethodSource("tools")
	public void testBatch0050000Elements(BXTool<Model, CompilationUnit, Decisions> tool) { runBatch(12500, tool); }
	@ParameterizedTest @MethodSource("tools")
	public void testBatch0100000Elements(BXTool<Model, CompilationUnit, Decisions> tool) { runBatch(25000, tool); }
}
