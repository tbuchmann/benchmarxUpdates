package org.benchmarx.examples.state2impl.implementations.handwritten;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.eclipse.emf.ecore.EObject;

import Statechart.CompositeState;
import Statechart.Pseudostate;
import Statechart.PseudostateKind;
import Statechart.Region;
import Statechart.State;
import Statechart.StateMachine;
import Statechart.Transition;
import Statechart.Vertex;
import Java.Assignment;
import Java.AssignmentOperator;
import Java.Block;
import Java.BreakStatement;
import Java.ClassDeclaration;
import Java.CompilationUnit;
import Java.EnumConstantDeclaration;
import Java.EnumDeclaration;
import Java.Expression;
import Java.ExpressionStatement;
import Java.FieldDeclaration;
import Java.IfStatement;
import Java.JavaFactory;
import Java.MethodCall;
import Java.MethodDeclaration;
import Java.NameExpression;
import Java.Statement;
import Java.SwitchCase;
import Java.SwitchStatement;
import Java.TypeDeclaration;
import Java.VariableDeclarationFragment;
import Java.Visibility;
import Java.VoidType;

/**
 * Forward transformation: statechart -> Java implementation in the fixed
 * enum + switch pattern.
 *
 * <p>Generated code shape (for a machine {@code M} with states, one composite
 * {@code C}):
 * <pre>
 * public class M {
 *     private MState state = S0;          // initial target (if any)
 *     private CState c = C0;              // one variable per composite state
 *
 *     public void onEvent() {             // one dispatch method per event
 *         switch (state) {
 *         case C:
 *             switch (c) { ... }          // sub-state dispatch
 *             if (guard) { exitC(); act(); enterT(); state = T; }
 *             break;
 *         case S:
 *             if (guard) { exitS(); act(); enterT(); state = T; }
 *             break;
 *         }
 *     }
 *
 *     private void enterT() { ... }        // entry/exit action hooks
 *     private void exitS() { ... }
 * }
 * enum MState { S, C, T }
 * enum CState { C0, C1 }
 * </pre>
 *
 * <p>Conventions (the fixed consistency relation):
 * <ul>
 *   <li>state name == enum constant name (verbatim)</li>
 *   <li>composite C -> enum {@code CState} + variable {@code decapitalize(C)};
 *       its sub-states are the constants of {@code CState} (single region)</li>
 *   <li>event {@code e} -> dispatch method {@code on + capitalize(e)}</li>
 *   <li>initial pseudostate -> field initializer (name fixed to "init" on backward)</li>
 *   <li>transition body: {@code exitSrc(); action; enterTgt(); var = Tgt;},
 *       wrapped in {@code if (guard)} iff a guard exists (at most one guardless
 *       transition per state+event)</li>
 *   <li>entry/exit actions -> private hook methods {@code enterS}/{code exitS}
 *       with the action as single expression statement</li>
 *   <li>final states and non-initial pseudostates are outside the core relation</li>
 * </ul>
 */
public class State2Java {

	private final JavaFactory f = JavaFactory.eINSTANCE;
	private final Correspondence corr;

	public State2Java(Correspondence corr) {
		this.corr = corr;
	}

	public CompilationUnit transform(StateMachine machine) {
		corr.clear();
		CompilationUnit unit = f.createCompilationUnit();

		ClassDeclaration cls = f.createClassDeclaration();
		cls.setName(machine.getName());
		cls.setVisibility(Visibility.PUBLIC);
		unit.getTypeDeclarations().add(cls);
		corr.link(machine, cls);

		Region top = machine.getRegions().isEmpty() ? null : machine.getRegions().get(0);

		// ---- enums for every region-owning state (machine + composites) ----
		List<CompositeState> composites = allComposites(machine);
		composites.sort(Comparator.comparing(CompositeState::getName));

		EnumDeclaration topEnum = null;
		if (top != null && !states(top).isEmpty()) {
			topEnum = f.createEnumDeclaration();
			topEnum.setName(machine.getName() + "State");
			topEnum.setVisibility(Visibility.PUBLIC);
			unit.getTypeDeclarations().add(topEnum);
			for (State s : states(top)) {
				topEnum.getConstants().add(constant(s));
			}
		}

		for (CompositeState c : composites) {
			EnumDeclaration e = f.createEnumDeclaration();
			e.setName(c.getName() + "State");
			e.setVisibility(Visibility.PUBLIC);
			unit.getTypeDeclarations().add(e);
			corr.link(c, e);
			Region r = c.getRegions().isEmpty() ? null : c.getRegions().get(0);
			if (r != null) {
				for (State s : states(r)) {
					e.getConstants().add(constant(s));
				}
			}
		}

		// ---- fields ----
		if (top != null) {
			Vertex init = initialOf(top);
			Vertex initTarget = init == null ? null : targetOf(init);
			cls.getBodyDeclarations().add(field("state", machine.getName() + "State",
					initTarget == null ? null : initTarget.getName()));
		}
		for (CompositeState c : composites) {
			Vertex init = c.getRegions().isEmpty() ? null : initialOf(c.getRegions().get(0));
			Vertex initTarget = init == null ? null : targetOf(init);
			cls.getBodyDeclarations().add(field(decap(c.getName()), c.getName() + "State",
					initTarget == null ? null : initTarget.getName()));
		}

		// ---- dispatch methods ----
		for (String event : events(machine)) {
			MethodDeclaration m = f.createMethodDeclaration();
			m.setName("on" + cap(event));
			m.setVisibility(Visibility.PUBLIC);
			m.setReturnType(voidType());
			Block body = f.createBlock();
			m.setBody(body);
			cls.getBodyDeclarations().add(m);

			SwitchStatement sw = f.createSwitchStatement();
			sw.setSelector(name("state"));
			body.getStatements().add(sw);

			if (top != null) {
				for (State s : states(top)) {
					sw.getCases().add(caseFor(s, event));
				}
			}
		}

		// ---- entry/exit hook methods ----
		for (State s : allStates(machine)) {
			if (s.getEntryAction() != null && !s.getEntryAction().isEmpty()) {
				cls.getBodyDeclarations().add(hook("enter" + s.getName(), s.getEntryAction()));
			}
			if (s.getExitAction() != null && !s.getExitAction().isEmpty()) {
				cls.getBodyDeclarations().add(hook("exit" + s.getName(), s.getExitAction()));
			}
		}

		return unit;
	}

	// ------------------------------------------------------------------
	// case generation
	// ------------------------------------------------------------------

	private SwitchCase caseFor(State s, String event) {
		SwitchCase c = f.createSwitchCase();
		c.getLabels().add(name(s.getName()));
		corr.link(s, c);

		if (s instanceof CompositeState comp) {
			Region r = comp.getRegions().isEmpty() ? null : comp.getRegions().get(0);
			if (r != null) {
				SwitchStatement inner = f.createSwitchStatement();
				inner.setSelector(name(decap(comp.getName())));
				for (State sub : states(r)) {
					inner.getCases().add(caseFor(sub, event));
				}
				c.getBody().add(inner);
			}
		}

		// own transitions on this event
		List<Transition> ts = s.getOutgoing().stream()
				.filter(t -> event.equals(t.getTrigger()))
				.sorted(Comparator.comparing((Transition t) -> t.getTarget().getName())
						.thenComparing(t -> nullSafe(t.getGuard()))
						.thenComparing(t -> nullSafe(t.getAction())))
				.toList();
		for (Transition t : ts) {
			c.getBody().addAll(transitionStatements(t));
		}

		BreakStatement br = f.createBreakStatement();
		c.getBody().add(br);
		return c;
	}

	private List<Statement> transitionStatements(Transition t) {
		List<Statement> stmts = new ArrayList<>();
		State src = (State) t.getSource();
		State trg = (State) t.getTarget();
		if (src.getExitAction() != null && !src.getExitAction().isEmpty()) {
			stmts.add(exprStmt(call("exit" + src.getName())));
		}
		if (t.getAction() != null && !t.getAction().isEmpty()) {
			Expression parsed = ExprParser.parse(f, t.getAction());
			if (parsed != null) stmts.add(exprStmt(parsed));
		}
		if (trg.getEntryAction() != null && !trg.getEntryAction().isEmpty()) {
			stmts.add(exprStmt(call("enter" + trg.getName())));
		}
		stmts.add(exprStmt(assignment(variableOfRegionContaining(trg), trg.getName())));

		if (t.getGuard() != null && !t.getGuard().isEmpty()) {
			IfStatement iff = f.createIfStatement();
			iff.setCondition(ExprParser.parse(f, t.getGuard()));
			Block then = f.createBlock();
			then.getStatements().addAll(stmts);
			iff.setThenStatement(then);
			return List.of(iff);
		}
		return stmts;
	}

	/** Variable name of the region that contains the given state. */
	private String variableOfRegionContaining(State s) {
		EObject container = s.eContainer();
		if (container instanceof Region r) {
			EObject regionOwner = r.eContainer();
			if (regionOwner instanceof StateMachine) return "state";
			if (regionOwner instanceof CompositeState c) return decap(c.getName());
		}
		return "state";
	}

	// ------------------------------------------------------------------
	// small builders
	// ------------------------------------------------------------------

	private EnumConstantDeclaration constant(State s) {
		EnumConstantDeclaration c = f.createEnumConstantDeclaration();
		c.setName(s.getName());
		corr.link(s, c);
		return c;
	}

	private FieldDeclaration field(String name, String typeName, String initConstant) {
		FieldDeclaration fd = f.createFieldDeclaration();
		fd.setVisibility(Visibility.PRIVATE);
		Java.ClassOrInterfaceType t = f.createClassOrInterfaceType();
		t.setName(typeName);
		fd.setType(t);
		VariableDeclarationFragment frag = f.createVariableDeclarationFragment();
		frag.setName(name);
		if (initConstant != null) {
			frag.setInitializer(name(initConstant));
		}
		fd.getFragments().add(frag);
		return fd;
	}

	private MethodDeclaration hook(String name, String action) {
		MethodDeclaration m = f.createMethodDeclaration();
		m.setName(name);
		m.setVisibility(Visibility.PRIVATE);
		m.setReturnType(voidType());
		Block b = f.createBlock();
		Expression parsed = ExprParser.parse(f, action);
		if (parsed != null) b.getStatements().add(exprStmt(parsed));
		m.setBody(b);
		return m;
	}

	private Java.Type voidType() {
		return f.createVoidType();
	}

	private NameExpression name(String identifier) {
		NameExpression n = f.createNameExpression();
		n.setIdentifier(identifier);
		return n;
	}

	private MethodCall call(String methodName) {
		MethodCall c = f.createMethodCall();
		c.setMethodName(methodName);
		return c;
	}

	private ExpressionStatement exprStmt(Expression e) {
		ExpressionStatement s = f.createExpressionStatement();
		s.setExpression(e);
		return s;
	}

	private Assignment assignment(String variable, String targetConstant) {
		Assignment a = f.createAssignment();
		a.setLeftHandSide(name(variable));
		a.setOperator(AssignmentOperator.ASSIGN);
		a.setRightHandSide(name(targetConstant));
		return a;
	}

	// ------------------------------------------------------------------
	// statechart queries
	// ------------------------------------------------------------------

	static String cap(String s) {
		return s == null || s.isEmpty() ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1);
	}

	static String decap(String s) {
		return s == null || s.isEmpty() ? s : Character.toLowerCase(s.charAt(0)) + s.substring(1);
	}

	static String nullSafe(String s) {
		return s == null ? "" : s;
	}

	/** States of a region sorted by name (simple + composite + final). */
	static List<State> states(Region r) {
		return r.getVertices().stream()
				.filter(State.class::isInstance)
				.map(State.class::cast)
				.sorted(Comparator.comparing(s -> nullSafe(s.getName())))
				.collect(Collectors.toCollection(ArrayList::new));
	}

	static List<State> allStates(StateMachine m) {
		List<State> out = new ArrayList<>();
		collectStates(m, out);
		out.sort(Comparator.comparing(s -> nullSafe(s.getName())));
		return out;
	}

	private static void collectStates(EObject e, List<State> out) {
		if (e instanceof State s) out.add(s);
		for (EObject c : e.eContents()) collectStates(c, out);
	}

	static List<CompositeState> allComposites(StateMachine m) {
		List<CompositeState> out = new ArrayList<>();
		collectComposites(m, out);
		return out;
	}

	private static void collectComposites(EObject e, List<CompositeState> out) {
		if (e instanceof CompositeState c) out.add(c);
		for (EObject child : e.eContents()) collectComposites(child, out);
	}

	/** Distinct event triggers of all state-sourced transitions, sorted. */
	static List<String> events(StateMachine m) {
		Set<String> events = new LinkedHashSet<>();
		for (Transition t : allTransitions(m)) {
			if (t.getSource() instanceof State && t.getTrigger() != null && !t.getTrigger().isEmpty()) {
				events.add(t.getTrigger());
			}
		}
		return events.stream().sorted().collect(Collectors.toList());
	}

	static List<Transition> allTransitions(StateMachine m) {
		List<Transition> out = new ArrayList<>();
		collectTransitions(m, out);
		return out;
	}

	private static void collectTransitions(EObject e, List<Transition> out) {
		if (e instanceof Transition t) out.add(t);
		for (EObject c : e.eContents()) collectTransitions(c, out);
	}

	static Pseudostate initialOf(Region r) {
		for (Vertex v : r.getVertices()) {
			if (v instanceof Pseudostate p && p.getKind() == PseudostateKind.INITIAL) return p;
		}
		return null;
	}

	static Vertex targetOf(Vertex v) {
		return v.getOutgoing().isEmpty() ? null : v.getOutgoing().get(0).getTarget();
	}



}
