# UML2Java Benchmarx Example — Metamodels Design

Date: 2026-09-30
Status: Approved (in-chat)

## Goal

New benchmarx example `uml2java`: model transformation between UML 2.5 class
diagrams and Java 25 source code, defined at the **AST level** — both sides are
represented as custom Ecore metamodels. The official UML 2.5 Ecore metamodel is
too large (250+ metaclasses); hence a purpose-built subset.

Current step: **only the two `.ecore` files** (plus minimal Eclipse plugin
scaffolding). Genmodel and EMF code generation are done by the user in Eclipse
afterwards.

## Project layout

```
examples/uml2java/
  docs/                       this design doc
  metamodels/
    uml/  model/Uml.ecore     (+ .project, META-INF/MANIFEST.MF,
                               build.properties, pom.xml, text/description.txt)
    java/ model/Java.ecore    (same scaffolding)
```

Conventions follow `examples/familiestopersons/metamodels/*`:
- EPackage `name=Uml`, nsURI `platform:/plugin/Uml/model/Uml.ecore`, nsPrefix `uml`
- EPackage `name=Java`, nsURI `platform:/plugin/Java/model/Java.ecore`, nsPrefix `java`
- Plugin-nature Eclipse projects so eMoflon/IBeX tooling can consume them later.

## Uml.ecore — Extended UML 2.5 class-diagram subset (~25 classes)

- Root: `Model` (subclass of `Package`); `Package` supports nesting via
  `nestedPackages` and holds `packagedElements`.
- Types (abstract `Type`): `Class` (`isAbstract`, `isFinalSpecialization`),
  `Interface`, `Enumeration` (+ `EnumerationLiteral`), `PrimitiveType`,
  `DataType`, `Signal`.
- Members: `Property` (visibility, `isStatic`, `isReadOnly`, `isDerived`,
  aggregation kind, multiplicity `lower`/`upper`, `defaultValue`),
  `Operation` (visibility, `isAbstract`, `isStatic`, `isFinal`, parameters
  with direction/multiplicity/default/type, `raisedExceptions`).
- Relationships: `Association` (`memberEnds`, `navigableOwnedEnds`),
  `Generalization`, `InterfaceRealization`, `Dependency`, `Usage`.
- Extras: `Comment`, `Component`.
- Generics: full UML templates intentionally **out of scope** — generics will
  be represented on the Java side and matched in the transformation.
- Natural bidirectional opposites (Class↔Property, Association↔Property).

## Java.ecore — Full Java 25 AST slice (~60 classes)

- Root: `CompilationUnit` (package decl, imports, type declarations).
- Declarations: class / interface / enum (+ constants) / record (+ components) /
  annotation types, with `typeParameters`, sealed/permits support.
- Members: fields, methods (full modifier set), constructors, initializer blocks.
- Types: primitives, void, parameterized class/interface types with wildcard
  arguments, arrays, type variables with bounds, union types (multi-catch), var.
- Bodies: statements (block, if, all loop forms, switch incl. patterns, try
  with resources, synchronized, etc.) and expressions (literals, names, calls,
  creations, lambdas, method refs, switch expressions, text blocks, patterns).
- Modifiers as attributes (visibility enum) plus `Annotation` nodes attached to
  declarations.

## Out of scope (this step)

- `.genmodel` files and EMF-generated Java code (user generates in Eclipse).
- Instance models / example inputs.
- The transformation itself (later steps).

## Success criteria

Both `.ecore` files load in the Eclipse Sample Ecore Editor without errors and
genmodel + model code can be generated from them.
