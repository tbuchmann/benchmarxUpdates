package org.benchmarx.examples.state2impl.testsuite.batch.fwd;

import java.util.Collection;

import org.benchmarx.BXTool;
import org.benchmarx.examples.state2impl.testsuite.Decisions;
import org.benchmarx.examples.state2impl.testsuite.State2ImplTestCase;
import org.benchmarx.examples.state2impl.testsuite.StatechartHelper;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import Statechart.StateMachine;
import Java.CompilationUnit;

@ExtendWith(org.benchmarx.examples.state2impl.testsuite.BXToolParameterResolver.class)
public class BatchForward extends State2ImplTestCase {

	public BatchForward() {
	}

	public static Collection<BXTool<StateMachine, CompilationUnit, Decisions>> tools() {
		return State2ImplTestCase.tools();
	}

	/**
	 * <b>Test</b> for agreed upon starting state.<br/>
	 * <b>Expect</b> empty compilation unit (class with machine name only).<br/>
	 * <b>Features</b>: fwd, fixed
	 */
	@ParameterizedTest @MethodSource("tools")
	public void testInitialiseSynchronisation(BXTool<StateMachine, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		//------------
		Java.JavaFactory jf = Java.JavaFactory.eINSTANCE;
		CompilationUnit expected = jf.createCompilationUnit();
		Java.ClassDeclaration cls = jf.createClassDeclaration();
		cls.setName("Machine");
		cls.setVisibility(Java.Visibility.PUBLIC);
		expected.getTypeDeclarations().add(cls);
		new org.benchmarx.java.core.JavaComparator().accept(expected, tool.getTargetModel());
	}

	/**
	 * <b>Test</b> for two states with one transition.<br/>
	 * <b>Expect</b> enum with both states, state field, dispatch method with
	 * switch and transition body.<br/>
	 * <b>Features</b>: fwd, fixed
	 */
	@ParameterizedTest @MethodSource("tools")
	public void testTwoStatesOneTransition(BXTool<StateMachine, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		//------------
		tool.performAndPropagateSourceEdit(srcEdit(BatchForward::buildTwoStates));
		assertTwoStates();
	}

	static void buildTwoStates(StatechartHelper helper) {
		helper.getBuilder()
			.statechart("TrafficLight")
			.region()
				.state("red").endState()
				.state("green").endState()
				.initial("init", "red")
				.transition("red", "green").on("switch").endTransition()
			.endRegion()
			.done();
	}

	private void assertTwoStates() {
		Java.JavaFactory jf = Java.JavaFactory.eINSTANCE;
		CompilationUnit expected = jf.createCompilationUnit();

		Java.ClassDeclaration cls = jf.createClassDeclaration();
		cls.setName("TrafficLight");
		cls.setVisibility(Java.Visibility.PUBLIC);
		expected.getTypeDeclarations().add(cls);

		// private TrafficLightState state = red;
		Java.FieldDeclaration state = jf.createFieldDeclaration();
		state.setVisibility(Java.Visibility.PRIVATE);
		Java.ClassOrInterfaceType st = jf.createClassOrInterfaceType();
		st.setName("TrafficLightState");
		state.setType(st);
		Java.VariableDeclarationFragment frag = jf.createVariableDeclarationFragment();
		frag.setName("state");
		Java.NameExpression init = jf.createNameExpression();
		init.setIdentifier("red");
		frag.setInitializer(init);
		state.getFragments().add(frag);
		cls.getBodyDeclarations().add(state);

		// public void onSwitch() { switch (state) { case red: state = green; break; ... } }
		Java.MethodDeclaration on = jf.createMethodDeclaration();
		on.setName("onSwitch");
		on.setVisibility(Java.Visibility.PUBLIC);
		Java.VoidType vt = jf.createVoidType();
		on.setReturnType(vt);
		Java.Block body = jf.createBlock();
		on.setBody(body);
		cls.getBodyDeclarations().add(on);

		Java.SwitchStatement sw = jf.createSwitchStatement();
		Java.NameExpression sel = jf.createNameExpression();
		sel.setIdentifier("state");
		sw.setSelector(sel);
		body.getStatements().add(sw);

		// cases in sorted state order: green, red
		sw.getCases().add(caseBreak(jf, "green"));
		sw.getCases().add(caseAssign(jf, "red", "green"));

		// enum TrafficLightState { green, red } (sorted)
		Java.EnumDeclaration en = jf.createEnumDeclaration();
		en.setName("TrafficLightState");
		en.setVisibility(Java.Visibility.PUBLIC);
		expected.getTypeDeclarations().add(en);
		en.getConstants().add(constant(jf, "green"));
		en.getConstants().add(constant(jf, "red"));

		new org.benchmarx.java.core.JavaComparator().accept(expected, tool.getTargetModel());
	}

	static Java.EnumConstantDeclaration constant(Java.JavaFactory jf, String name) {
		Java.EnumConstantDeclaration c = jf.createEnumConstantDeclaration();
		c.setName(name);
		return c;
	}

	static Java.SwitchCase caseAssign(Java.JavaFactory jf, String label, String target) {
		Java.SwitchCase c = jf.createSwitchCase();
		Java.NameExpression l = jf.createNameExpression();
		l.setIdentifier(label);
		c.getLabels().add(l);
		Java.ExpressionStatement es = jf.createExpressionStatement();
		Java.Assignment a = jf.createAssignment();
		Java.NameExpression lhs = jf.createNameExpression();
		lhs.setIdentifier("state");
		a.setLeftHandSide(lhs);
		a.setOperator(Java.AssignmentOperator.ASSIGN);
		Java.NameExpression rhs = jf.createNameExpression();
		rhs.setIdentifier(target);
		a.setRightHandSide(rhs);
		es.setExpression(a);
		c.getBody().add(es);
		Java.BreakStatement br = jf.createBreakStatement();
		c.getBody().add(br);
		return c;
	}

	static Java.SwitchCase caseBreak(Java.JavaFactory jf, String label) {
		Java.SwitchCase c = jf.createSwitchCase();
		Java.NameExpression l = jf.createNameExpression();
		l.setIdentifier(label);
		c.getLabels().add(l);
		Java.BreakStatement br = jf.createBreakStatement();
		c.getBody().add(br);
		return c;
	}
}
