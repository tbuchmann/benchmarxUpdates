# state2impl: Statecharts to Java Implementations

A BenchmarX example benchmarking bidirectional transformations between
hierarchical statecharts and their Java implementations in a fixed
enum + switch pattern.

## Structure

```
state2impl/
├── pom.xml                        # aggregator (state2impl-parent)
├── metamodels/statechart/         # Statechart metamodel (EMF plugin project)
│   ├── model/Statechart.ecore     # flat + composite states, entry/exit actions,
│   │                              # transitions with trigger/guard/action strings
│   └── src/Statechart/            # generated EMF code (default package)
│       └── org/benchmarx/statechart/core/
│           ├── StatechartModelBuilder   # fluent builder (edit-recording)
│           ├── StatechartNormaliser      # canonical ordering
│           └── StatechartComparator      # oracle (canonical string)
└── BenchmarxState2Impl/           # testsuite module
    └── src/org/benchmarx/examples/state2impl/
        ├── implementations/handwritten/
        │   ├── HandwrittenState2Impl   # reference BXTool (batch, both directions)
        │   ├── State2Java              # forward: enum+switch code generation
        │   ├── Java2State              # backward: pattern recognition
        │   ├── ExprParser               # opaque guard/action strings <-> Java AST
        │   └── Correspondence          # bidirectional trace map
        └── testsuite/
            ├── batch/fwd, batch/bwd     # BatchForward/Backward, Incremental*
            ├── roundtrip/RoundtripTests
            ├── concurrent/              # Conflicts, Monotonic*, NonMonotonic
            └── scalability/             # Scalability{Batch,Incr}{Fwd,Bwd}
```

The Java side reuses the `Java` metamodel of the `uml2java` example
(`org.benchmarx:Java`), which covers the full AST slice needed for the
enum + switch pattern (nested enums, switch statements, assignments,
binary expressions, method calls).

## The fixed consistency relation (enum + switch pattern)

For a machine `M` the forward transformation generates:

```java
public class M {
    private MState state = S0;        // initial target (if any)

    public void onEvent() {           // one dispatch method per event
        switch (state) {
        case S: if (guard) { exitS(); act(); enterT(); state = T; } break;
        ...
        }
    }

    private void enterT() { ... }     // entry/exit action hooks
}
enum MState { S, T, ... }
```

Conventions (the fixed forward direction; the backward direction
recognises exactly this pattern):

- state name == enum constant name (verbatim)
- composite state `C` -> enum `CState` + field `decapitalize(C)`; its
  sub-states (single region) are the constants of `CState`; the dispatch
  nests a `switch (c)` inside `case C:`
- event `e` -> dispatch method `on + capitalize(e)`
- initial pseudostate -> `state` field initializer (named "init" backward)
- transition body: `exitSrc(); action; enterTgt(); var = Tgt;`, wrapped in
  `if (guard)` iff a guard exists
- guards/actions are opaque expression strings, parsed/rendered by
  `ExprParser` (a small deterministic expression subset) and preserved
  verbatim across propagations
- final states and non-initial pseudostates are outside the core relation

## Conflict resolution

Simultaneous edits are resolved sequentially: the preferred side (per
`Decisions.PREFER_SOURCE_ON_CONFLICT`) is re-transformed last so its
decisions dominate; the other side's recorded edits are replayed
semantically (matched by name) on the fresh model first, so non-
conflicting changes survive.

## Build & test

```
cd examples/state2impl
mvn install          # builds metamodels + testsuite, runs all tests
mvn test -Dtest=ScalabilityBatchFwd   # single scalability family
mvn test -Dbenchmarx.tool=HandwrittenState2Impl  # single tool
```

Scalability results are written to
`BenchmarxState2Impl/scalability_results/<LABEL>_<ToolName>.txt`
(`size, seconds`; median of 3 runs).

## Scope and extensions

The core benchmark fixes the implementation pattern (enum + switch) to keep
the backward direction deterministic. Deliberate extensions:

- **pattern independence**: recognise/choose among switch, GoF State
  pattern, table-driven maps (the backward direction becomes ambiguous)
- **orthogonal regions**: multiple regions per composite state
- **history states, priorities between conflicting transitions**: semantic
  subtleties that are intentionally kept out of the consistency relation
- **SCXML fixtures**: realistic input models from the W3C SCXML conformance
  set
