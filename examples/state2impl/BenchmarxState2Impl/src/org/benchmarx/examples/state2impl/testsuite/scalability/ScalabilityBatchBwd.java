package org.benchmarx.examples.state2impl.testsuite.scalability;

import java.util.Collection;

import org.benchmarx.BXTool;
import org.benchmarx.util.BXToolTimer;
import org.benchmarx.examples.state2impl.testsuite.Decisions;
import org.benchmarx.examples.state2impl.testsuite.JavaHelper;
import org.benchmarx.examples.state2impl.testsuite.State2ImplTestCase;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import Statechart.StateMachine;
import Java.CompilationUnit;
import Java.Visibility;

public class ScalabilityBatchBwd extends ScalabilityTests {
	public ScalabilityBatchBwd() {
		label = "BWD_";
	}

	@BeforeAll
	static void setup() {
		initResults();
	}

	public static Collection<BXTool<StateMachine, CompilationUnit, Decisions>> tools() {
		return State2ImplTestCase.tools();
	}

	private void runBatch(int nrOfStates, BXTool<StateMachine, CompilationUnit, Decisions> tool) {
		assumeNotTimedOut(tool.getName());
		var timer = new BXToolTimer<>(tool, REPEAT);
		try {
			assertTimeoutPreemptively(() -> {
				try {
					JavaHelper helper = new JavaHelper(tool::getTargetModel);
					recordResult(tool, nrOfStates, timer.timeTargetEditFromScratchInS(
							helper.edit(unit -> buildChain(unit, nrOfStates))));
				} catch (java.io.FileNotFoundException e) {
					throw new RuntimeException(e);
				}
			});
		} catch (Throwable t) {
			timedOut.add(tool.getName());
			throw t;
		}
	}

	/** Builds the enum+switch chain implementation directly in the target. */
	static void buildChain(Java.CompilationUnit unit, int nrOfStates) {
		Java.JavaFactory jf = Java.JavaFactory.eINSTANCE;
		unit.getTypeDeclarations().clear();

		Java.ClassDeclaration cls = jf.createClassDeclaration();
		cls.setName("Scal");
		cls.setVisibility(Visibility.PUBLIC);
		unit.getTypeDeclarations().add(cls);

		// private ScalState state = S0;
		Java.FieldDeclaration state = jf.createFieldDeclaration();
		state.setVisibility(Visibility.PRIVATE);
		Java.ClassOrInterfaceType st = jf.createClassOrInterfaceType();
		st.setName("ScalState");
		state.setType(st);
		Java.VariableDeclarationFragment frag = jf.createVariableDeclarationFragment();
		frag.setName("state");
		Java.NameExpression init = jf.createNameExpression();
		init.setIdentifier("S0");
		frag.setInitializer(init);
		state.getFragments().add(frag);
		cls.getBodyDeclarations().add(state);

		// public void onNext() { switch (state) { case S0: state = S1; break; ... } }
		Java.MethodDeclaration on = jf.createMethodDeclaration();
		on.setName("onNext");
		on.setVisibility(Visibility.PUBLIC);
		on.setReturnType(jf.createVoidType());
		Java.Block body = jf.createBlock();
		on.setBody(body);
		cls.getBodyDeclarations().add(on);

		Java.SwitchStatement sw = jf.createSwitchStatement();
		Java.NameExpression sel = jf.createNameExpression();
		sel.setIdentifier("state");
		sw.setSelector(sel);
		body.getStatements().add(sw);

		for (int i = 0; i < nrOfStates; i++) {
			Java.SwitchCase c = jf.createSwitchCase();
			Java.NameExpression l = jf.createNameExpression();
			l.setIdentifier("S" + i);
			c.getLabels().add(l);
			if (i < nrOfStates - 1) {
				Java.ExpressionStatement es = jf.createExpressionStatement();
				Java.Assignment a = jf.createAssignment();
				Java.NameExpression lhs = jf.createNameExpression();
				lhs.setIdentifier("state");
				a.setLeftHandSide(lhs);
				a.setOperator(Java.AssignmentOperator.ASSIGN);
				Java.NameExpression rhs = jf.createNameExpression();
				rhs.setIdentifier("S" + (i + 1));
				a.setRightHandSide(rhs);
				es.setExpression(a);
				c.getBody().add(es);
			}
			Java.BreakStatement br = jf.createBreakStatement();
			c.getBody().add(br);
			sw.getCases().add(c);
		}

		// enum ScalState { S0, ..., Sn-1 }
		Java.EnumDeclaration en = jf.createEnumDeclaration();
		en.setName("ScalState");
		en.setVisibility(Visibility.PUBLIC);
		unit.getTypeDeclarations().add(en);
		for (int i = 0; i < nrOfStates; i++) {
			Java.EnumConstantDeclaration c = jf.createEnumConstantDeclaration();
			c.setName("S" + i);
			en.getConstants().add(c);
		}
	}

	@ParameterizedTest @MethodSource("tools")
	public void testBatch0000003Elements(BXTool<StateMachine, CompilationUnit, Decisions> tool) { runBatch(1, tool); }
	@ParameterizedTest @MethodSource("tools")
	public void testBatch0000005Elements(BXTool<StateMachine, CompilationUnit, Decisions> tool) { runBatch(2, tool); }
	@ParameterizedTest @MethodSource("tools")
	public void testBatch0000010Elements(BXTool<StateMachine, CompilationUnit, Decisions> tool) { runBatch(5, tool); }
	@ParameterizedTest @MethodSource("tools")
	public void testBatch0000050Elements(BXTool<StateMachine, CompilationUnit, Decisions> tool) { runBatch(25, tool); }
	@ParameterizedTest @MethodSource("tools")
	public void testBatch0000100Elements(BXTool<StateMachine, CompilationUnit, Decisions> tool) { runBatch(50, tool); }
	@ParameterizedTest @MethodSource("tools")
	public void testBatch0000300Elements(BXTool<StateMachine, CompilationUnit, Decisions> tool) { runBatch(150, tool); }
	@ParameterizedTest @MethodSource("tools")
	public void testBatch0001000Elements(BXTool<StateMachine, CompilationUnit, Decisions> tool) { runBatch(500, tool); }
	@ParameterizedTest @MethodSource("tools")
	public void testBatch0005000Elements(BXTool<StateMachine, CompilationUnit, Decisions> tool) { runBatch(2500, tool); }
	@ParameterizedTest @MethodSource("tools")
	public void testBatch0010000Elements(BXTool<StateMachine, CompilationUnit, Decisions> tool) { runBatch(5000, tool); }
	@ParameterizedTest @MethodSource("tools")
	public void testBatch0025000Elements(BXTool<StateMachine, CompilationUnit, Decisions> tool) { runBatch(12500, tool); }
}
