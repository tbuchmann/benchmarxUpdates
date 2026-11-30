package org.benchmarx.examples.state2impl.implementations.handwritten;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.util.EcoreUtil;

import Statechart.CompositeState;
import Statechart.FinalState;
import Statechart.Pseudostate;
import Statechart.PseudostateKind;
import Statechart.Region;
import Statechart.SimpleState;
import Statechart.State;
import Statechart.StateMachine;
import Statechart.StatechartFactory;
import Statechart.Transition;
import Statechart.Vertex;
import Java.Assignment;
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
import Java.MethodDeclaration;
import Java.NameExpression;
import Java.Statement;
import Java.SwitchCase;
import Java.SwitchStatement;
import Java.TypeDeclaration;
import Java.VariableDeclarationFragment;

/**
 * Backward transformation: Java enum+switch implementation -> statechart.
 * Recognises the fixed pattern established by {@link State2Java} and
 * reconstructs the statechart, including the hierarchy encoded in the
 * nested switch statements.
 */
public class Java2State {

	private final StatechartFactory f = StatechartFactory.eINSTANCE;
	private final Correspondence corr;

	public Java2State(Correspondence corr) {
		this.corr = corr;
	}

	public StateMachine transform(CompilationUnit unit) {
		corr.clear();
		StateMachine machine = f.createStateMachine();

		ClassDeclaration cls = mainClass(unit);
		if (cls == null) return machine;
		machine.setName(cls.getName());
		corr.link(machine, cls);

		EnumDeclaration topEnum = enumNamed(unit, cls.getName() + "State");
		if (topEnum == null) return machine;

		Region top = f.createRegion();
		machine.getRegions().add(top);

		// ---- top-level states from the enum constants ----
		for (EnumConstantDeclaration c : topEnum.getConstants()) {
			State s = stateFor(c, unit, cls);
			top.getVertices().add(s);
			corr.link(s, c);
		}

		// ---- composite sub-states ----
		for (TypeDeclaration t : unit.getTypeDeclarations()) {
			if (t instanceof EnumDeclaration e && e.getName().endsWith("State")
					&& !e.getName().equals(topEnum.getName())) {
				String compositeName = e.getName().substring(0, e.getName().length() - "State".length());
				CompositeState composite = findComposite(top, compositeName);
				if (composite == null) {
					// composite not in top enum: create it (defensive)
					composite = f.createCompositeState();
					composite.setName(compositeName);
					top.getVertices().add(composite);
				}
				Region sub = f.createRegion();
				composite.getRegions().add(sub);
				for (EnumConstantDeclaration c : e.getConstants()) {
					State s = stateFor(c, unit, cls);
					sub.getVertices().add(s);
					corr.link(s, c);
				}
				corr.link(composite, e);
			}
		}

		// ---- initial pseudostate from the state field initializer ----
		FieldDeclaration stateField = fieldNamed(cls, "state");
		if (stateField != null && !stateField.getFragments().isEmpty()) {
			VariableDeclarationFragment frag = stateField.getFragments().get(0);
			if (frag.getInitializer() instanceof NameExpression n) {
				Pseudostate init = f.createPseudostate();
				init.setName("init");
				init.setKind(PseudostateKind.INITIAL);
				top.getVertices().add(init);
				Vertex target = vertexNamed(top, n.getIdentifier());
				if (target != null) {
					Transition t = f.createTransition();
					t.setSource(init);
					t.setTarget(target);
					top.getTransitions().add(t);
				}
			}
		}

		// ---- transitions from the dispatch methods ----
		for (EObject member : cls.getBodyDeclarations()) {
			if (member instanceof MethodDeclaration m && m.getName().startsWith("on")) {
				String event = State2Java.decap(m.getName().substring(2));
				if (m.getBody() != null) {
					for (Statement st : m.getBody().getStatements()) {
						if (st instanceof SwitchStatement sw) {
							collectTransitions(sw, top, event, "state");
						}
					}
				}
			}
		}

		return machine;
	}

	/** Recursively collects transitions from a (possibly nested) switch. */
	private void collectTransitions(SwitchStatement sw, Region region, String event, String variable) {
		for (SwitchCase c : sw.getCases()) {
			String stateName = caseLabel(c);
			if (stateName == null) continue;
			Vertex src = vertexNamed(region, stateName);
			if (src == null) continue;
			for (Statement st : c.getBody()) {
				if (st instanceof SwitchStatement inner) {
					// nested dispatch: sub-states of composite src
					if (src instanceof CompositeState comp && !comp.getRegions().isEmpty()) {
						collectTransitions(inner, comp.getRegions().get(0), event, innerVariable(comp));
					}
				} else if (st instanceof IfStatement iff) {
					Transition t = transitionFromIf(iff, src, event);
					if (t != null) region.getTransitions().add(t);
				} else if (st instanceof ExpressionStatement es) {
					Transition t = transitionFromStatements(List.of(es), src, event, null);
					if (t != null) region.getTransitions().add(t);
				}
			}
		}
	}

	private String innerVariable(CompositeState comp) {
		return State2Java.decap(comp.getName());
	}

	private Transition transitionFromIf(IfStatement iff, Vertex src, String event) {
		String guard = ExprParser.render(iff.getCondition());
		if (iff.getThenStatement() instanceof Block b) {
			return transitionFromStatements(b.getStatements(), src, event, guard);
		}
		return null;
	}

	private Transition transitionFromStatements(List<Statement> stmts, Vertex src, String event, String guard) {
		String action = null;
		String targetName = null;
		for (Statement st : stmts) {
			if (st instanceof ExpressionStatement es && es.getExpression() instanceof Assignment a
					&& a.getLeftHandSide() instanceof NameExpression n
					&& (n.getIdentifier().equals("state") || isCompositeVariable(n.getIdentifier()))) {
				if (a.getRightHandSide() instanceof NameExpression rhs) {
					targetName = rhs.getIdentifier();
				}
			} else if (st instanceof ExpressionStatement es) {
				String rendered = ExprParser.render(es.getExpression());
				if (isHookCall(rendered, "enter") || isHookCall(rendered, "exit")) continue;
				action = rendered;
			}
		}
		if (targetName == null) return null;
		Vertex trg = findVertexDeep(src);
		trg = findVertexByName(src, targetName);
		if (trg == null) return null;
		Transition t = f.createTransition();
		t.setSource(src);
		t.setTarget(trg);
		t.setTrigger(event);
		t.setGuard(guard);
		t.setAction(action);
		return t;
	}

	private Vertex findVertexDeep(Vertex v) {
		return v;
	}

	/** Finds a vertex by name in the region of src, then in sibling regions. */
	private Vertex findVertexByName(Vertex anyInRegion, String name) {
		Region region = containingRegion(anyInRegion);
		if (region != null) {
			Vertex v = vertexNamed(region, name);
			if (v != null) return v;
		}
		// fall back to global search
		EObject root = org.eclipse.emf.ecore.util.EcoreUtil.getRootContainer(anyInRegion);
		List<Vertex> all = new ArrayList<>();
		collectVertices(root, all);
		for (Vertex v : all) {
			if (name.equals(v.getName())) return v;
		}
		return null;
	}

	private Region containingRegion(Vertex v) {
		EObject c = v.eContainer();
		return c instanceof Region r ? r : null;
	}

	private void collectVertices(EObject e, List<Vertex> out) {
		if (e instanceof Vertex v) out.add(v);
		for (EObject c : e.eContents()) collectVertices(c, out);
	}

	private boolean isCompositeVariable(String identifier) {
		// composite variables are decapitalized composite names; recognised via enum names later
		return !identifier.equals("state") && Character.isLowerCase(identifier.charAt(0));
	}

	private boolean isHookCall(String expr, String prefix) {
		return expr.startsWith(prefix) && expr.endsWith("()")
				&& (expr.length() > prefix.length() + 2)
				&& Character.isUpperCase(expr.charAt(prefix.length()));
	}

	// ------------------------------------------------------------------
	// Java pattern queries
	// ------------------------------------------------------------------

	private ClassDeclaration mainClass(CompilationUnit unit) {
		for (TypeDeclaration t : unit.getTypeDeclarations()) {
			if (t instanceof ClassDeclaration c) return c;
		}
		return null;
	}

	private EnumDeclaration enumNamed(CompilationUnit unit, String name) {
		for (TypeDeclaration t : unit.getTypeDeclarations()) {
			if (t instanceof EnumDeclaration e && name.equals(e.getName())) return e;
		}
		return null;
	}

	private FieldDeclaration fieldNamed(ClassDeclaration cls, String name) {
		for (EObject m : cls.getBodyDeclarations()) {
			if (m instanceof FieldDeclaration fd && !fd.getFragments().isEmpty()
					&& name.equals(fd.getFragments().get(0).getName())) {
				return fd;
			}
		}
		return null;
	}

	private String caseLabel(SwitchCase c) {
		if (c.getLabels().isEmpty()) return null;
		Expression e = c.getLabels().get(0);
		return e instanceof NameExpression n ? n.getIdentifier() : null;
	}

	/** Creates the state for an enum constant; composite if a matching sub-enum exists. */
	private State stateFor(EnumConstantDeclaration constant, CompilationUnit unit, ClassDeclaration cls) {
		EnumDeclaration subEnum = enumNamed(unit, constant.getName() + "State");
		if (subEnum != null) {
			CompositeState c = f.createCompositeState();
			c.setName(constant.getName());
			return c;
		}
		if (constant.getName().startsWith("Final")) {
			FinalState fs = f.createFinalState();
			fs.setName(constant.getName());
			return fs;
		}
		SimpleState s = f.createSimpleState();
		s.setName(constant.getName());
		return s;
	}

	private CompositeState findComposite(Region region, String name) {
		for (Vertex v : region.getVertices()) {
			if (v instanceof CompositeState c && name.equals(c.getName())) return c;
		}
		return null;
	}

	private Vertex vertexNamed(Region region, String name) {
		for (Vertex v : region.getVertices()) {
			if (name.equals(v.getName())) return v;
		}
		return null;
	}
}
