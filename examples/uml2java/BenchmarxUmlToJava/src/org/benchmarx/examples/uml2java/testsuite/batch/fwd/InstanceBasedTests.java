package org.benchmarx.examples.uml2java.testsuite.batch.fwd;

import java.util.Collection;

import org.benchmarx.BXTool;
import org.benchmarx.examples.uml2java.testsuite.Decisions;
import org.benchmarx.examples.uml2java.testsuite.UmlToJavaTestCase;
import org.benchmarx.util.BenchmarxUtil;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import Uml.Model;
import Java.CompilationUnit;

/**
 * Instance-based tests: expected UML and Java models are loaded from XMI
 * fixtures in resources/ (following the familiestopersons pattern). The UML
 * fixture is used as the source edit target (seed model); the Java fixture is
 * the expected postcondition.
 */
@ExtendWith(org.benchmarx.examples.uml2java.testsuite.BXToolParameterResolver.class)
public class InstanceBasedTests extends UmlToJavaTestCase {

	public InstanceBasedTests() {
	}

	public static Collection<BXTool<Model, CompilationUnit, Decisions>> tools() {
		return UmlToJavaTestCase.tools();
	}

	private void seedFrom(BXTool<Model, CompilationUnit, Decisions> tool, String umlFixture) {
		this.tool = tool;
		initialise();
		// replace the empty tool model with the fixture content, then propagate
		Uml.Model expected = org.benchmarx.util.EMFUtil.loadExpectedModel(umlFixture);
		Model source = tool.getSourceModel();
		// clear current source content and copy fixture in
		while (!source.getNestedPackages().isEmpty()) {
			source.getNestedPackages().remove(0);
		}
		while (!source.getPackagedElements().isEmpty()) {
			source.getPackagedElements().remove(0);
		}
		for (Uml.Package p : expected.getNestedPackages()) {
			source.getNestedPackages().add(org.eclipse.emf.ecore.util.EcoreUtil.copy(p));
		}
		for (org.eclipse.emf.ecore.EObject el : expected.getPackagedElements()) {
			source.getPackagedElements().add((Uml.PackageableElement) org.eclipse.emf.ecore.util.EcoreUtil.copy(el));
		}
		if (expected.getName() != null) source.setName(expected.getName());
	}

	private void assertAgainst(BXTool<Model, CompilationUnit, Decisions> tool, String javaFixture) {
		// batch forward re-transformation with the current source state
		if (tool instanceof org.benchmarx.examples.uml2java.implementations.handwritten.HandwrittenUml2Java h) {
			h.performBatchForward();
		} else {
			tool.performAndPropagateSourceEdit(() -> org.benchmarx.edit.IEdit.idleEdit());
		}
		Java.CompilationUnit expectedJava = org.benchmarx.util.EMFUtil.loadExpectedModel(javaFixture);
		new org.benchmarx.java.core.JavaComparator().accept(expectedJava, tool.getTargetModel());
	}

	private BenchmarxUtil<Model, CompilationUnit, Decisions> util() {
		return new BenchmarxUtil<>(tool);
	}

	@ParameterizedTest @MethodSource("tools")
	public void testEmptyModel(BXTool<Model, CompilationUnit, Decisions> tool) {
		seedFrom(tool, "EmptyUml");
		assertAgainst(tool, "EmptyJava");
	}

	@ParameterizedTest @MethodSource("tools")
	public void testSingleClass(BXTool<Model, CompilationUnit, Decisions> tool) {
		seedFrom(tool, "SingleClassUml");
		assertAgainst(tool, "SingleClassJava");
	}

	@ParameterizedTest @MethodSource("tools")
	public void testAttributes(BXTool<Model, CompilationUnit, Decisions> tool) {
		seedFrom(tool, "AttributesUml");
		assertAgainst(tool, "AttributesJava");
	}

	@ParameterizedTest @MethodSource("tools")
	public void testOperations(BXTool<Model, CompilationUnit, Decisions> tool) {
		seedFrom(tool, "OperationsUml");
		assertAgainst(tool, "OperationsJava");
	}

	@ParameterizedTest @MethodSource("tools")
	public void testAssociations(BXTool<Model, CompilationUnit, Decisions> tool) {
		seedFrom(tool, "AssociationsUml");
		assertAgainst(tool, "AssociationsJava");
	}

	@ParameterizedTest @MethodSource("tools")
	public void testInheritanceInterfacesEnums(BXTool<Model, CompilationUnit, Decisions> tool) {
		seedFrom(tool, "InheritanceUml");
		assertAgainst(tool, "InheritanceJava");
	}
}
