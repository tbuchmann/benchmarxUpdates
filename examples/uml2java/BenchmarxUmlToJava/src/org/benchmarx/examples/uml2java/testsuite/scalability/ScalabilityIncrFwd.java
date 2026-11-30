package org.benchmarx.examples.uml2java.testsuite.scalability;

import java.util.Collection;
import java.util.function.Supplier;

import org.benchmarx.BXTool;
import org.benchmarx.examples.uml2java.testsuite.BXToolParameterResolver;
import org.benchmarx.examples.uml2java.testsuite.Decisions;
import org.benchmarx.examples.uml2java.testsuite.UmlToJavaTestCase;
import org.benchmarx.examples.uml2java.testsuite.UmlHelper;
import org.benchmarx.util.BXToolTimer;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import Uml.Model;
import Java.CompilationUnit;

/**
 * Incremental forward scalability: after a batch setup with N classes, the
 * incremental propagation of adding one more class is timed.
 */
@ExtendWith(BXToolParameterResolver.class)
public class ScalabilityIncrFwd extends ScalabilityTests {

	public ScalabilityIncrFwd() {
		label = "INCR_FWD_";
	}

	public static Collection<BXTool<Model, CompilationUnit, Decisions>> tools() {
		return UmlToJavaTestCase.tools();
	}

	private void runIncr(int nrOfClasses, BXTool<Model, CompilationUnit, Decisions> tool) {
		assumeNotTimedOut(tool.getName());
		var timer = new BXToolTimer<>(tool, REPEAT);
		try {
			recordResult(tool, nrOfClasses, timer.timeSourceEditAfterSetUpInS(helperEdit(nrOfClasses, tool), helperEdit(-1, tool)));
		} catch (java.io.FileNotFoundException e) {
			throw new RuntimeException(e);
		}
	}

	private Supplier<org.benchmarx.edit.IEdit<Model>> helperEdit(int nrOfClasses, BXTool<Model, CompilationUnit, Decisions> tool) {
		return () -> {
			UmlHelper helper = new UmlHelper(tool::getSourceModel, () -> new org.benchmarx.edit.Edit<Model>());
			if (nrOfClasses == -1) {
				return helper.editSupplier(() -> addOneClass(0).accept(helper)).get();
			}
			org.benchmarx.edit.Edit<Model> edit = new org.benchmarx.edit.Edit<Model>();
			UmlHelper boundHelper = new UmlHelper(tool::getSourceModel, () -> edit);
			generateClasses(nrOfClasses).accept(boundHelper);
			return edit;
		};
	}




	@ParameterizedTest @MethodSource("tools")
	public void testIncrFwd0000003Elements(BXTool<Model, CompilationUnit, Decisions> tool) { runIncr(1, tool); }
	@ParameterizedTest @MethodSource("tools")
	public void testIncrFwd0000005Elements(BXTool<Model, CompilationUnit, Decisions> tool) { runIncr(1, tool); }
	@ParameterizedTest @MethodSource("tools")
	public void testIncrFwd0000010Elements(BXTool<Model, CompilationUnit, Decisions> tool) { runIncr(2, tool); }
	@ParameterizedTest @MethodSource("tools")
	public void testIncrFwd0000050Elements(BXTool<Model, CompilationUnit, Decisions> tool) { runIncr(12, tool); }
	@ParameterizedTest @MethodSource("tools")
	public void testIncrFwd0000100Elements(BXTool<Model, CompilationUnit, Decisions> tool) { runIncr(25, tool); }
	@ParameterizedTest @MethodSource("tools")
	public void testIncrFwd0000300Elements(BXTool<Model, CompilationUnit, Decisions> tool) { runIncr(75, tool); }
	@ParameterizedTest @MethodSource("tools")
	public void testIncrFwd0001000Elements(BXTool<Model, CompilationUnit, Decisions> tool) { runIncr(250, tool); }
	@ParameterizedTest @MethodSource("tools")
	public void testIncrFwd0005000Elements(BXTool<Model, CompilationUnit, Decisions> tool) { runIncr(1250, tool); }
	@ParameterizedTest @MethodSource("tools")
	public void testIncrFwd0010000Elements(BXTool<Model, CompilationUnit, Decisions> tool) { runIncr(2500, tool); }
	@ParameterizedTest @MethodSource("tools")
	public void testIncrFwd0025000Elements(BXTool<Model, CompilationUnit, Decisions> tool) { runIncr(6250, tool); }
	@ParameterizedTest @MethodSource("tools")
	public void testIncrFwd0050000Elements(BXTool<Model, CompilationUnit, Decisions> tool) { runIncr(12500, tool); }
	@ParameterizedTest @MethodSource("tools")
	public void testIncrFwd0100000Elements(BXTool<Model, CompilationUnit, Decisions> tool) { runIncr(25000, tool); }
}
