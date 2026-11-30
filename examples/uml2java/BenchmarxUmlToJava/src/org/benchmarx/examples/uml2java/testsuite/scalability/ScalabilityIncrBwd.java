package org.benchmarx.examples.uml2java.testsuite.scalability;

import java.util.Collection;
import java.util.function.Supplier;

import org.benchmarx.BXTool;
import org.benchmarx.examples.uml2java.testsuite.BXToolParameterResolver;
import org.benchmarx.examples.uml2java.testsuite.Decisions;
import org.benchmarx.examples.uml2java.testsuite.UmlToJavaTestCase;
import org.benchmarx.util.BXToolTimer;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import Uml.Model;
import Java.CompilationUnit;

/**
 * Incremental backward scalability: after establishing a Java target with N
 * classes, the incremental reconciliation of renaming one class is timed.
 */
@ExtendWith(BXToolParameterResolver.class)
public class ScalabilityIncrBwd extends ScalabilityTests {

	public ScalabilityIncrBwd() {
		label = "INCR_BWD_";
	}

	public static Collection<BXTool<Model, CompilationUnit, Decisions>> tools() {
		return UmlToJavaTestCase.tools();
	}

	@BeforeAll
	static void setup() {
		initResults();
	}

	private void runIncr(int nrOfClasses, BXTool<Model, CompilationUnit, Decisions> tool) {
		assumeNotTimedOut(tool.getName());
		// establish starting point: empty forward, populate target, batch backward (untimed)
		if (tool instanceof org.benchmarx.examples.uml2java.implementations.handwritten.HandwrittenUml2Java h) {
			h.performBatchForward();
		}
		tool.performAndPropagateTargetEdit(populateEdit(nrOfClasses, tool));
		var timer = new BXToolTimer<>(tool, REPEAT);
		try {
			recordResult(tool, nrOfClasses, timer.timeTargetEditAfterSetUpInS(
					// setUp runs after the timer re-initiates the dialogue:
					// populate the target with N classes (untimed)
					populateEdit(nrOfClasses, tool),
					() -> {
						Java.JavaFactory jf = Java.JavaFactory.eINSTANCE;
						CompilationUnit target = tool.getTargetModel();
						Java.ClassDeclaration last = (Java.ClassDeclaration)
								target.getTypeDeclarations().get(target.getTypeDeclarations().size() - 1);
						helperJavaRename(target, last);
						return org.benchmarx.edit.IEdit.idleEdit();
					}));
		} catch (java.io.FileNotFoundException e) {
			throw new RuntimeException(e);
		}
	}

	private void helperJavaRename(CompilationUnit target, Java.ClassDeclaration c) {
		// direct mutation; the recorded edit is idle because backward
		// reconciliation re-derives from the live target state
		c.setName(c.getName() + "X");
	}





	private Supplier<org.benchmarx.edit.IEdit<CompilationUnit>> populateEdit(int nrOfClasses,
			BXTool<Model, CompilationUnit, Decisions> tool) {
		return () -> {
			Java.JavaFactory jf = Java.JavaFactory.eINSTANCE;
			CompilationUnit target = tool.getTargetModel();
			Java.PackageDeclaration pd = jf.createPackageDeclaration();
			pd.setName("scal");
			target.setPackageDecl(pd);
			ScalabilityBatchBwd.populate(pd, target, jf, nrOfClasses);
			return org.benchmarx.edit.IEdit.idleEdit();
		};
	}
	@ParameterizedTest @MethodSource("tools")
	public void testIncrBwd0000003Elements(BXTool<Model, CompilationUnit, Decisions> tool) { runIncr(1, tool); }
	@ParameterizedTest @MethodSource("tools")
	public void testIncrBwd0000005Elements(BXTool<Model, CompilationUnit, Decisions> tool) { runIncr(1, tool); }
	@ParameterizedTest @MethodSource("tools")
	public void testIncrBwd0000010Elements(BXTool<Model, CompilationUnit, Decisions> tool) { runIncr(2, tool); }
	@ParameterizedTest @MethodSource("tools")
	public void testIncrBwd0000050Elements(BXTool<Model, CompilationUnit, Decisions> tool) { runIncr(12, tool); }
	@ParameterizedTest @MethodSource("tools")
	public void testIncrBwd0000100Elements(BXTool<Model, CompilationUnit, Decisions> tool) { runIncr(25, tool); }
	@ParameterizedTest @MethodSource("tools")
	public void testIncrBwd0000300Elements(BXTool<Model, CompilationUnit, Decisions> tool) { runIncr(75, tool); }
	@ParameterizedTest @MethodSource("tools")
	public void testIncrBwd0001000Elements(BXTool<Model, CompilationUnit, Decisions> tool) { runIncr(250, tool); }
	@ParameterizedTest @MethodSource("tools")
	public void testIncrBwd0005000Elements(BXTool<Model, CompilationUnit, Decisions> tool) { runIncr(1250, tool); }
	@ParameterizedTest @MethodSource("tools")
	public void testIncrBwd0010000Elements(BXTool<Model, CompilationUnit, Decisions> tool) { runIncr(2500, tool); }
	@ParameterizedTest @MethodSource("tools")
	public void testIncrBwd0025000Elements(BXTool<Model, CompilationUnit, Decisions> tool) { runIncr(6250, tool); }
	@ParameterizedTest @MethodSource("tools")
	public void testIncrBwd0050000Elements(BXTool<Model, CompilationUnit, Decisions> tool) { runIncr(12500, tool); }
	@ParameterizedTest @MethodSource("tools")
	public void testIncrBwd0100000Elements(BXTool<Model, CompilationUnit, Decisions> tool) { runIncr(25000, tool); }
}
