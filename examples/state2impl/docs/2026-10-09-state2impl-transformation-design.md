# state2impl Transformation Design

Date: 2026-10-09

## Fixed implementation pattern

The core benchmark fixes the implementation pattern to enum + switch (see
the README for the generated code shape). This makes the forward direction
deterministic and the backward direction a pattern-recognition problem
rather than a search problem. Pattern independence (switch vs. GoF State
vs. table-driven) is a documented extension.

## Forward: State2Java

- One `EnumDeclaration` per region-owning state: `<Machine>State` for the
  top region, `<C>State` per composite state. Constants are the region's
  states sorted by name (deterministic output).
- One private field per region: `state` (top), `decapitalize(C)` per
  composite; initialised to the initial pseudostate's target if present.
- One dispatch method `on + capitalize(event)` per distinct trigger, with
  a `switch (state)` over all top-level states. A composite state's case
  nests `switch (c)` over its sub-states.
- Transition body: `exitSrc(); action; enterTgt(); var = Tgt;` wrapped in
  `if (guard)` iff a guard exists. Multiple transitions per state+event
  become consecutive (guarded) statements.
- Entry/exit actions become private hook methods `enterS`/`exitS` with the
  action as a single expression statement.
- Guards/actions are parsed from their opaque strings by `ExprParser`
  into Java AST expressions (identifiers, literals, method calls, unary/
  binary operators, assignments, parentheses).

## Backward: Java2State

Recognises exactly the forward pattern:

- The main class name becomes the machine name; the `<Machine>State` enum
  constants become the top-level states (a constant with a matching
  `<C>State` enum yields a composite state).
- The `state` field initializer yields the initial pseudostate ("init")
  and its transition.
- Each `onX` dispatch method yields event `x` (decapitalised); the switch
  cases yield the transitions: an `if (guard)` wrapping yields the guard,
  the non-hook expression statement yields the action, the state
  assignment yields the target. Nested switches reconstruct the composite
  hierarchy.
- `ExprParser.render` converts the recognised guard/action ASTs back to
  the canonical string form (round-trip stable with `parse`).

## Conflict resolution (concurrent edits)

`HandwrittenState2Impl.performAndPropagateEdit` resolves simultaneous
edits sequentially:

1. Re-transform from the preferred side (per
   `PREFER_SOURCE_ON_CONFLICT`), discarding the other side's live
   mutation.
2. Replay the other side's recorded `AtomicEdit` steps semantically on the
   fresh model: `ChangeAttribute` on `name` is matched by old value,
   `DeleteNode` by name, `CreateNode` of a state by re-creating a
   same-named state in the top region.
3. Re-transform so the preferred side dominates.

Non-conflicting changes from both sides survive; genuine conflicts resolve
in favour of the preferred side. Both outcomes are legitimate, so the
conflict tests accept either resolution.

## Test scenarios covered

- batch forward/backward (empty, two states + transition)
- incremental forward: add state after idle edit, rename state, edit
  guard + action
- incremental backward: rename/add enum constant
- roundtrip: source-then-target edit; forward-backward-forward cycle
- concurrent: rename/rename conflict (both policies), monotonic
  creating/deleting, non-monotonic add-vs-delete
- scalability: batch fwd/bwd and incremental fwd/bwd over state chains
  (1..12500 states), results in `scalability_results/`
