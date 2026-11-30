package org.benchmarx.examples.uml2java.testsuite.scalability;

import java.util.Collection;
import java.util.function.Supplier;

import org.benchmarx.BXTool;
import org.benchmarx.examples.uml2java.testsuite.BXToolParameterResolver;
import org.benchmarx.examples.uml2java.testsuite.Decisions;
import org.benchmarx.examples.uml2java.testsuite.UmlToJavaTestCase;
import org.benchmarx.examples.uml2java.testsuite.UmlToJavaTestCase;
import org.benchmarx.util.BXToolTimer;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import Uml.Model;
import Java.CompilationUnit;
import Java.FieldDeclaration;
import Java.JavaFactory;
import Java.Visibility;

/**
 * Batch backward scalability: initial (from-scratch) backward transformation
 * of compilation units with growing numbers of classes.
 */
@ExtendWith(BXToolParameterResolver.class)
public class ScalabilityBatchBwd extends ScalabilityTests {

	public ScalabilityBatchBwd() {
		label = "BWD_";
	}

	public static Collection<BXTool<Model, CompilationUnit, Decisions>> tools() {
		return UmlToJavaTestCase.tools();
	}

	@BeforeAll
	static void setup() {
		initResults();
	}

	private void runBatch(int nrOfClasses, BXTool<Model, CompilationUnit, Decisions> tool) {
		assumeNotTimedOut(tool.getName());
		var timer = new BXToolTimer<>(tool, REPEAT);
		try {
			assertTimeoutPreemptively(() -> {
				try {
					// The target edit populates the tool's target with N classes;
					// the backward transform then runs inside the tool (timed).
					recordResult(tool, nrOfClasses, timer.timeTargetEditFromScratchInS(
							populateTargetEdit(nrOfClasses, tool)));
				} catch (java.io.FileNotFoundException e) {
					throw new RuntimeException(e);
				}
			});
		} catch (Throwable t) {
			timedOut.add(tool.getName());
			throw t;
		}
	}

	/** Edit that populates the tool's target with N classes. */
	private Supplier<org.benchmarx.edit.IEdit<CompilationUnit>> populateTargetEdit(int nrOfClasses,
			BXTool<Model, CompilationUnit, Decisions> tool) {
		return () -> {
			Java.JavaFactory jf = Java.JavaFactory.eINSTANCE;
			CompilationUnit target = tool.getTargetModel();
			Java.PackageDeclaration pd = jf.createPackageDeclaration();
			pd.setName("scal");
			target.setPackageDecl(pd);
			populate(pd, target, jf, nrOfClasses);
			return org.benchmarx.edit.IEdit.idleEdit();
		};
	}

	static void populate(Java.PackageDeclaration pd, CompilationUnit unit, Java.JavaFactory jf, int nrOfClasses) {
		for (int i = 0; i < nrOfClasses; i++) {
			Java.ClassDeclaration c = jf.createClassDeclaration();
			c.setName("Class" + i);
			c.setVisibility(Visibility.PUBLIC);
			unit.getTypeDeclarations().add(c);
			c.getBodyDeclarations().add(field(jf, "name" + i, "String"));
			c.getBodyDeclarations().add(field(jf, "value" + i, "int"));
			Java.MethodDeclaration m = jf.createMethodDeclaration();
			m.setName("get" + i);
			m.setVisibility(Visibility.PUBLIC);
			Java.ClassOrInterfaceType rt = jf.createClassOrInterfaceType();
			rt.setName("String");
			m.setReturnType(rt);
			m.setBody(jf.createBlock());
			c.getBodyDeclarations().add(m);
		}
	}





	static FieldDeclaration field(Java.JavaFactory jf, String name, String typeName) {
		Java.FieldDeclaration f = jf.createFieldDeclaration();
		f.setVisibility(Visibility.PRIVATE);
		if (typeName.equals("int")) {
			Java.PrimitiveType pt = jf.createPrimitiveType();
			pt.setKind(Java.PrimitiveKind.INT);
			f.setType(pt);
		} else {
			Java.ClassOrInterfaceType t = jf.createClassOrInterfaceType();
			t.setName(typeName);
			f.setType(t);
		}
		Java.VariableDeclarationFragment frag = jf.createVariableDeclarationFragment();
		frag.setName(name);
		f.getFragments().add(frag);
		return f;
	}
	@ParameterizedTest @MethodSource("tools")
	public void testBwd0000003Elements(BXTool<Model, CompilationUnit, Decisions> tool) { runBatch(1, tool); }
	@ParameterizedTest @MethodSource("tools")
	public void testBwd0000005Elements(BXTool<Model, CompilationUnit, Decisions> tool) { runBatch(1, tool); }
	@ParameterizedTest @MethodSource("tools")
	public void testBwd0000010Elements(BXTool<Model, CompilationUnit, Decisions> tool) { runBatch(2, tool); }
	@ParameterizedTest @MethodSource("tools")
	public void testBwd0000050Elements(BXTool<Model, CompilationUnit, Decisions> tool) { runBatch(12, tool); }
	@ParameterizedTest @MethodSource("tools")
	public void testBwd0000100Elements(BXTool<Model, CompilationUnit, Decisions> tool) { runBatch(25, tool); }
	@ParameterizedTest @MethodSource("tools")
	public void testBwd0000300Elements(BXTool<Model, CompilationUnit, Decisions> tool) { runBatch(75, tool); }
	@ParameterizedTest @MethodSource("tools")
	public void testBwd0001000Elements(BXTool<Model, CompilationUnit, Decisions> tool) { runBatch(250, tool); }
	@ParameterizedTest @MethodSource("tools")
	public void testBwd0005000Elements(BXTool<Model, CompilationUnit, Decisions> tool) { runBatch(1250, tool); }
	@ParameterizedTest @MethodSource("tools")
	public void testBwd0010000Elements(BXTool<Model, CompilationUnit, Decisions> tool) { runBatch(2500, tool); }
	@ParameterizedTest @MethodSource("tools")
	public void testBwd0025000Elements(BXTool<Model, CompilationUnit, Decisions> tool) { runBatch(6250, tool); }
	@ParameterizedTest @MethodSource("tools")
	public void testBwd0050000Elements(BXTool<Model, CompilationUnit, Decisions> tool) { runBatch(12500, tool); }
	@ParameterizedTest @MethodSource("tools")
	public void testBwd0100000Elements(BXTool<Model, CompilationUnit, Decisions> tool) { runBatch(25000, tool); }
}
