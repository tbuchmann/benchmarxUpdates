package org.benchmarx.examples.uml2java.testsuite.batch.bwd;

import java.util.Collection;

import org.benchmarx.BXTool;
import org.benchmarx.examples.uml2java.testsuite.Decisions;
import org.benchmarx.examples.uml2java.testsuite.UmlToJavaTestCase;
import org.benchmarx.util.EMFUtil;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import Uml.Model;
import Java.CompilationUnit;

/**
 * Backward batch tests: the target model is set to a fixture's content, one
 * backward propagation derives the UML model, and the result is compared
 * against the expected UML fixture.
 */
@ExtendWith(org.benchmarx.examples.uml2java.testsuite.BXToolParameterResolver.class)
public class BatchBackward extends UmlToJavaTestCase {

	public BatchBackward() {
	}

	public static Collection<BXTool<Model, CompilationUnit, Decisions>> tools() {
		return UmlToJavaTestCase.tools();
	}

	private void seedTargetFrom(BXTool<Model, CompilationUnit, Decisions> tool, String javaFixture) {
		this.tool = tool;
		initialise();
		CompilationUnit expected = EMFUtil.loadExpectedModel(javaFixture);
		CompilationUnit target = tool.getTargetModel();
		target.getImports().addAll(org.eclipse.emf.ecore.util.EcoreUtil.copyAll(expected.getImports()));
		if (expected.getPackageDecl() != null) {
			target.setPackageDecl(org.eclipse.emf.ecore.util.EcoreUtil.copy(expected.getPackageDecl()));
		}
		target.getTypeDeclarations().addAll(org.eclipse.emf.ecore.util.EcoreUtil.copyAll(expected.getTypeDeclarations()));
	}

	private void propagateBackwardAndAssert(BXTool<Model, CompilationUnit, Decisions> tool, String umlFixture) {
		// target was seeded wholesale: run batch backward
		if (tool instanceof org.benchmarx.examples.uml2java.implementations.handwritten.HandwrittenUml2Java h) {
			h.performBatchBackward();
		} else {
			tool.performAndPropagateTargetEdit(() -> org.benchmarx.edit.IEdit.idleEdit());
		}
		Model expectedUml = EMFUtil.loadExpectedModel(umlFixture);
		new org.benchmarx.uml.core.UmlModelComparator().accept(expectedUml, tool.getSourceModel());
	}

	@ParameterizedTest @MethodSource("tools")
	public void testEmptyModel(BXTool<Model, CompilationUnit, Decisions> tool) {
		seedTargetFrom(tool, "EmptyJava");
		propagateBackwardAndAssert(tool, "EmptyUml");
	}

	@ParameterizedTest @MethodSource("tools")
	public void testSingleClass(BXTool<Model, CompilationUnit, Decisions> tool) {
		seedTargetFrom(tool, "SingleClassJava");
		propagateBackwardAndAssert(tool, "SingleClassUml");
	}

	@ParameterizedTest @MethodSource("tools")
	public void testAttributes(BXTool<Model, CompilationUnit, Decisions> tool) {
		seedTargetFrom(tool, "AttributesJava");
		propagateBackwardAndAssert(tool, "AttributesUml");
	}

	@ParameterizedTest @MethodSource("tools")
	public void testOperations(BXTool<Model, CompilationUnit, Decisions> tool) {
		seedTargetFrom(tool, "OperationsJava");
		propagateBackwardAndAssert(tool, "OperationsUml");
	}

	@ParameterizedTest @MethodSource("tools")
	public void testAssociations(BXTool<Model, CompilationUnit, Decisions> tool) {
		seedTargetFrom(tool, "AssociationsJava");
		propagateBackwardAndAssert(tool, "AssociationsUml");
	}

	@ParameterizedTest @MethodSource("tools")
	public void testInheritanceInterfacesEnums(BXTool<Model, CompilationUnit, Decisions> tool) {
		seedTargetFrom(tool, "InheritanceJava");
		propagateBackwardAndAssert(tool, "InheritanceUml");
	}

	/**
	 * Roundtrip: UML fixture -> forward -> backward -> must equal original.
	 */
	@ParameterizedTest @MethodSource("tools")
	public void testRoundtrip(BXTool<Model, CompilationUnit, Decisions> tool) {
		this.tool = tool;
		initialise();
		Model original = EMFUtil.loadExpectedModel("AssociationsUml");

		// seed source from fixture (same as seedSourceFrom in InstanceBasedTests)
		Model source = tool.getSourceModel();
		while (!source.getNestedPackages().isEmpty()) source.getNestedPackages().remove(0);
		while (!source.getPackagedElements().isEmpty()) source.getPackagedElements().remove(0);
		for (Uml.Package p : original.getNestedPackages()) {
			source.getNestedPackages().add(org.eclipse.emf.ecore.util.EcoreUtil.copy(p));
		}
		if (original.getName() != null) source.setName(original.getName());

		// forward (batch, since the source was seeded wholesale) then backward
		if (tool instanceof org.benchmarx.examples.uml2java.implementations.handwritten.HandwrittenUml2Java h) {
			h.performBatchForward();
		} else {
			tool.performAndPropagateSourceEdit(() -> org.benchmarx.edit.IEdit.idleEdit());
		}
		tool.performAndPropagateTargetEdit(() -> org.benchmarx.edit.IEdit.idleEdit());

		new org.benchmarx.uml.core.UmlModelComparator().accept(original, tool.getSourceModel());
	}
}
