# state2impl Metamodels Design

Date: 2026-10-09

## Source side: Statechart

`metamodels/statechart/model/Statechart.ecore` — a pragmatic subset of the
UML state machine metamodel, following the conventions of the `Uml`
metamodel of the uml2java example (EPackage name = project name =
`Statechart`, nsURI `platform:/plugin/Statechart/model/Statechart.ecore`,
generated code in the default package `Statechart` under `src/`).

Classes:

- `StateMachine` (root): `regions`
- `Region`: `vertices`, `transitions` (containment), `statechart` (opposite)
- `Vertex` (abstract): `region`, `outgoing`, `incoming`
  - `State` (abstract): `entryAction`, `exitAction` (opaque strings)
    - `SimpleState`
    - `CompositeState`: `regions` (hierarchy)
    - `FinalState`
  - `Pseudostate`: `kind` (initial | choice | junction)
- `Transition`: `trigger`, `guard`, `action` (opaque strings), `source`,
  `target`, `region` (containment)
- `NamedElement` (abstract): `name`

Design decisions:

- **Transitions are contained in their region** (`Region.transitions`), not
  in their source vertex. This keeps the model tree navigable in both
  directions and makes the oracle's canonical ordering straightforward
  (sort regions, vertices, transitions independently).
- **Guards/actions/entry/exit actions are opaque strings** — mirroring how
  code generators treat them. The bx preserves them verbatim while
  synchronising the structure around them (the "protected region" problem
  relocated into the transition logic).
- **Composite states have a single region** in the core benchmark
  (orthogonal regions are a documented extension). The sub-states of a
  composite are the constants of its generated `<C>State` enum.
- **Final states and non-initial pseudostates are outside the core
  consistency relation** — they have no dedicated encoding in the fixed
  enum + switch pattern.

## Target side: Java (reused)

The example depends on `org.benchmarx:Java` from the uml2java example. The
enum + switch pattern needs: nested `EnumDeclaration`/`EnumConstantDeclaration`,
`SwitchStatement`/`SwitchCase`, `IfStatement`, `Assignment`,
`BinaryExpression` (guards), `MethodCall` (actions/hooks),
`ExpressionStatement`, `BreakStatement`, `FieldDeclaration` — all present
in the Java metamodel. No changes to the metamodel were required; the
shared `JavaComparator` was extended to render switch/if statements
(previously "unhandled statement") so it can serve as the oracle for
generated dispatch methods.

## Generated code

EMF code is generated headless (no Eclipse) with the generator setup in
`/tmp` (GenModel + `GenModelGeneratorAdapterFactory` + platform-resource
URI mapping); the generated code is committed under
`metamodels/statechart/src/Statechart/` like in uml2java. The genmodel
uses `complianceLevel="22.0"` (the headless generator's maximum; the
generated code is identical for this metamodel and compiles under the
project's release 17).
