package org.benchmarx.examples.uml2java.testsuite;

import java.util.function.Consumer;
import java.util.function.Supplier;

import org.benchmarx.BXTool;
import org.benchmarx.edit.Edit;
import org.benchmarx.edit.IEdit;
import org.junit.jupiter.api.AfterEach;

import Uml.Model;
import Java.CompilationUnit;

/**
 * Base class for uml2java test cases, following the
 * {@code FamiliesToPersonsTestCase} pattern: helpers mutate the live source
 * model while recording edits.
 */
public abstract class UmlToJavaTestCase {

	protected BXTool<Model, CompilationUnit, Decisions> tool;
	protected UmlHelper helperUml;
	protected JavaHelper helperJava;
	protected org.benchmarx.util.BenchmarxUtil<Model, CompilationUnit, Decisions> util;

	public void initialise() {
		// make sure packages are registered
		Uml.UmlPackage.eINSTANCE.getName();
		Java.JavaPackage.eINSTANCE.getName();

		tool.initiateSynchronisationDialogue();
		helperUml = new UmlHelper(() -> tool.getSourceModel(), this::newEdit);
		helperJava = new JavaHelper(() -> tool.getTargetModel());
		util = new org.benchmarx.util.BenchmarxUtil<>(tool);
	}

	private IEdit<Model> newEdit() {
		return new Edit<Model>();
	}

	/**
	 * Builds a source edit: {@code ops} receives a helper bound to a fresh
	 * {@link Edit} that will be returned by the supplier.
	 */
	protected Supplier<IEdit<Model>> srcEdit(Consumer<UmlHelper> ops) {
		return () -> {
			Edit<Model> edit = new Edit<Model>();
			UmlHelper helper = new UmlHelper(() -> tool.getSourceModel(), () -> edit);
			ops.accept(helper);
			return edit;
		};
	}

	@AfterEach
	public void terminate() {
		if (tool != null) {
			tool.terminateSynchronisationDialogue();
			tool = null;
		}
	}

	public static java.util.Collection<BXTool<Model, CompilationUnit, Decisions>> tools() {
		java.util.List<BXTool<Model, CompilationUnit, Decisions>> allTools = java.util.Arrays.asList(
				new org.benchmarx.examples.uml2java.implementations.handwritten.HandwrittenUml2Java());
		String toolName = System.getProperty("benchmarx.tool");
		if (toolName != null && !toolName.isEmpty()) {
			return allTools.stream()
					.filter(t -> t.getClass().getSimpleName().equals(toolName))
					.collect(java.util.stream.Collectors.toList());
		}
		return allTools;
	}
}
