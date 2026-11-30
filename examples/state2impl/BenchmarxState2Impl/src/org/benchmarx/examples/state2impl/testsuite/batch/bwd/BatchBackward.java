package org.benchmarx.examples.state2impl.testsuite.batch.bwd;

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
 * Backward batch tests: the target model is set to a hand-built enum+switch
 * implementation, one backward propagation derives the statechart, and the
 * result is compared against the expected statechart.
 */
@ExtendWith(org.benchmarx.examples.state2impl.testsuite.BXToolParameterResolver.class)
public class BatchBackward extends State2ImplTestCase {

	public BatchBackward() {
	}

	public static Collection<BXTool<StateMachine, CompilationUnit, Decisions>> tools() {
		return State2ImplTestCase.tools();
	}

	/**
	 * <b>Test</b> for an empty implementation (class only).<br/>
	 * <b>Expect</b> empty state machine.<br/>
	 * <b>Features</b>: bwd, fixed
	 */
	@ParameterizedTest @MethodSource("tools")
	public void testEmpty(BXTool<StateMachine, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		//------------
		Java.JavaFactory jf = Java.JavaFactory.eINSTANCE;
		CompilationUnit target = tool.getTargetModel();
		target.getTypeDeclarations().clear();
		Java.ClassDeclaration cls = jf.createClassDeclaration();
		cls.setName("Machine");
		cls.setVisibility(Java.Visibility.PUBLIC);
		target.getTypeDeclarations().add(cls);

		tool.performAndPropagateTargetEdit(() -> org.benchmarx.edit.IEdit.idleEdit());

		StateMachine expected = StatechartFactory.eINSTANCE.createStateMachine();
		expected.setName("Machine");
		new StatechartComparator().accept(expected, tool.getSourceModel());
	}

	/**
	 * <b>Test</b> for a two-state implementation with one transition.<br/>
	 * <b>Expect</b> statechart with red/green and a switch transition.<br/>
	 * <b>Features</b>: bwd, fixed
	 */
	@ParameterizedTest @MethodSource("tools")
	public void testTwoStatesOneTransition(BXTool<StateMachine, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		//------------
		seedTwoStates(tool.getTargetModel());

		tool.performAndPropagateTargetEdit(() -> org.benchmarx.edit.IEdit.idleEdit());

		StateMachine expected = StatechartFactory.eINSTANCE.createStateMachine();
		expected.setName("TrafficLight");
		StatechartModelBuilder b = new StatechartModelBuilder(() -> expected, null, null, null);
		b.statechart("TrafficLight")
			.region()
				.state("green").endState()
				.state("red").endState()
				.initial("init", "red")
				.transition("red", "green").on("switch").endTransition()
			.endRegion()
			.done();
		new StatechartComparator().accept(expected, tool.getSourceModel());
	}

	public static void seedTwoStates(CompilationUnit target) {
		// replace the target's content wholesale (the initial forward run
		// created an empty Machine class)
		target.getTypeDeclarations().clear();
		Java.JavaFactory jf = Java.JavaFactory.eINSTANCE;
		Java.ClassDeclaration cls = jf.createClassDeclaration();
		cls.setName("TrafficLight");
		cls.setVisibility(Java.Visibility.PUBLIC);
		target.getTypeDeclarations().add(cls);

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

		// public void onSwitch() { switch (state) { case red: state = green; break; case green: break; } }
		Java.MethodDeclaration on = jf.createMethodDeclaration();
		on.setName("onSwitch");
		on.setVisibility(Java.Visibility.PUBLIC);
		on.setReturnType(jf.createVoidType());
		Java.Block body = jf.createBlock();
		on.setBody(body);
		cls.getBodyDeclarations().add(on);

		Java.SwitchStatement sw = jf.createSwitchStatement();
		Java.NameExpression sel = jf.createNameExpression();
		sel.setIdentifier("state");
		sw.setSelector(sel);
		body.getStatements().add(sw);

		Java.SwitchCase red = jf.createSwitchCase();
		Java.NameExpression rl = jf.createNameExpression();
		rl.setIdentifier("red");
		red.getLabels().add(rl);
		Java.ExpressionStatement es = jf.createExpressionStatement();
		Java.Assignment a = jf.createAssignment();
		Java.NameExpression lhs = jf.createNameExpression();
		lhs.setIdentifier("state");
		a.setLeftHandSide(lhs);
		a.setOperator(Java.AssignmentOperator.ASSIGN);
		Java.NameExpression rhs = jf.createNameExpression();
		rhs.setIdentifier("green");
		a.setRightHandSide(rhs);
		es.setExpression(a);
		red.getBody().add(es);
		Java.BreakStatement br = jf.createBreakStatement();
		red.getBody().add(br);
		sw.getCases().add(red);

		Java.SwitchCase green = jf.createSwitchCase();
		Java.NameExpression gl = jf.createNameExpression();
		gl.setIdentifier("green");
		green.getLabels().add(gl);
		Java.BreakStatement gbr = jf.createBreakStatement();
		green.getBody().add(gbr);
		sw.getCases().add(green);

		// enum TrafficLightState { red, green }
		Java.EnumDeclaration en = jf.createEnumDeclaration();
		en.setName("TrafficLightState");
		en.setVisibility(Java.Visibility.PUBLIC);
		target.getTypeDeclarations().add(en);
		for (String n : new String[] { "red", "green" }) {
			Java.EnumConstantDeclaration c = jf.createEnumConstantDeclaration();
			c.setName(n);
			en.getConstants().add(c);
		}
	}
}
