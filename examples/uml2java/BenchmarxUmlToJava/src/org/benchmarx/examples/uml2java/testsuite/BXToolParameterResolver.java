package org.benchmarx.examples.uml2java.testsuite;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.ParameterContext;
import org.junit.jupiter.api.extension.ParameterResolutionException;
import org.junit.jupiter.api.extension.ParameterResolver;

/**
 * Kept for {@code @ExtendWith} compatibility but intentionally resolves
 * nothing: with {@code @ParameterizedTest @MethodSource("tools")} JUnit 5
 * already provides the tool (same pattern as familiestopersons).
 */
public class BXToolParameterResolver implements ParameterResolver {

	@Override
	public boolean supportsParameter(ParameterContext parameterContext, ExtensionContext extensionContext)
			throws ParameterResolutionException {
		if (parameterContext.getDeclaringExecutable() instanceof Constructor) return false;
		if (parameterContext.getDeclaringExecutable() instanceof Method) return false;
		return false;
	}

	@Override
	public Object resolveParameter(ParameterContext parameterContext, ExtensionContext extensionContext)
			throws ParameterResolutionException {
		throw new ParameterResolutionException("Not supported; tools come from @MethodSource(\"tools\")");
	}
}
