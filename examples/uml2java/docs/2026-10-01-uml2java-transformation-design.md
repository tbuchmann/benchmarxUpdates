# UML2Java — Step 2: AST-to-AST Transformation Design

Date: 2026-10-01
Status: Approved (decisions confirmed in chat)

## Goal

A forward transformation from UML class-diagram models (`Uml.Model`) to Java
ASTs (`Java.CompilationUnit`), implemented as a benchmarx `BXTool` so it can
be tested and later benchmarked. Incremental/backward synchronisation is a
follow-up step; this step delivers correct batch forward synchronisation with
a correspondence map prepared for incremental extensions.

## Module layout

```
examples/uml2java/
  BenchmarxUmlToJava/                  new test module (parent pom includes it)
    src/org/benchmarx/examples/uml2java/
      testsuite/
        Decisions.java
        UmlToJavaTestCase.java
        batch/fwd/BatchForward.java
      implementations/handwritten/
        HandwrittenUml2Java.java       BXTool implementation
    pom.xml
```

The transformation engine itself lives with the implementation:
`src/org/benchmarx/examples/uml2java/implementations/handwritten/Uml2Java.java`
— a plain-Java recursive mapping keeping a `Map<EObject, EObject>`
correspondence between UML and Java elements.

## Tool mechanics

- `HandwrittenUml2Java extends BXToolForEMF<Model, CompilationUnit, Decisions>`
  with `UmlModelComparator` / `JavaComparator`.
- `initiateSynchronisationDialogue()` creates empty root models and runs the
  initial batch (`sourceToTarget()`).
- `performAndPropagateSourceEdit(edit)` applies the recorded edit, then re-runs
  the batch forward transformation (full re-transform in this first version;
  incremental delta propagation is the follow-up).
- Correspondence map: `Map<Uml.Element, Java.EObject>` (UML→Java direction).

## Mapping rules (batch forward)

| UML | Java |
|---|---|
| `Model` | `CompilationUnit`; package declaration from nested package path |
| `Package` (nested) | contributes to package name (`a.b.c`) |
| `Class` | `ClassDeclaration`; visibility, isAbstract→abstract, isFinalSpecialization→final |
| `Interface` | `InterfaceDeclaration` |
| `Enumeration` | `EnumDeclaration` + constants as `EnumConstantDeclaration` |
| `PrimitiveType` | referenced by simple name (no declaration emitted for the standard PrimitiveTypes package) |
| `Property` single (upper ≤ 1) | `FieldDeclaration` with one `VariableDeclarationFragment`; visibility; isReadOnly→final; isStatic→static |
| `Property` multi (upper > 1 or -1) | `FieldDeclaration` typed `java.util.List<T>` with type argument `T` |
| `Property` isDerived | no field; generated `public abstract T getXxx()` (or non-abstract with empty body returning null in concrete classes) |
| `Operation` | `MethodDeclaration`; parameters (in/inout) → `SingleVariableDeclaration`; return parameter → return type; raisedExceptions → `throws` |
| `Reception` | skipped |
| `Signal` | skipped (decided); raisedExceptions referencing signals are dropped |
| Association end (navigable, owned by class C, type X) | private field `name : X` or `List<X>` + `public X getName()` / `public void setName(X)` (`List<X>`: `get`, `add`, `remove`; composite: same, plus remove cascades are out of scope) |
| Association end (non-navigable) | nothing on that class |
| `Generalization` (Class→Class) | `superclass` |
| `Generalization` (Interface→Interface) | `extendedInterfaces` |
| `Class`→`Interface` via `Generalization` | `implements` (UML permits classifiers realize interfaces via isSubstitutableFor / realization — modelled as implements) |
| `InterfaceRealization` | `implements` |
| `Dependency`/`Usage` | skipped |
| `Comment` | skipped |

## Decisions enum

- `PREFER_FIELD_ONLY_ASSOCIATIONS` (default false): if true, generate bare
  public fields instead of private field + accessors.

## Naming

- Getters/setters: `getXxx`/`setXxx` with capitalized property name; for
  multi-valued: `getXxx` returning the list, `addXxx(X)`, `removeXxx(X)`.
- Derived getter: `getXxx` (same convention; no setter).
- Name collisions (attribute vs association end with same name) → transformation
  throws `IllegalStateException` (invalid input model).

## Testing

`BatchForward` tests using the step-1 builders to construct expected models:
1. Initial synchronisation (empty models).
2. Single class with attributes: id, derived, multi-valued, readonly, static.
3. Operations with parameters, return type, exceptions.
4. All association multiplicity/decorator combinations (0..1–0..1, 0..1–0..*,
   0..*–0..* × none/shared/composite), incl. non-navigable ends and
   self-associations.
5. Inheritance & interfaces: extends, implements, interface extends.
6. Enumerations.
7. Packages/nesting.
Success = `assertPostcondition` with comparator output.

## Out of scope (later steps)

- Backward synchronisation, incremental (edit-based) propagation.
- Generics mapping (UML side has none).
- Method bodies beyond trivial accessor patterns.
