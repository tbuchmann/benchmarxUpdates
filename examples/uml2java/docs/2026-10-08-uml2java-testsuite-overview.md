# UML2Java Test Suite Overview

This document gives a complete overview of the BenchmarxUmlToJava test suite:
which test case tests what, and which coverage dimensions are addressed.

All functional tests are parameterised over the registered BX tools (currently
`HandwrittenUml2Java`, the hand-written reference implementation) via
`@ParameterizedTest @MethodSource("tools")`. Adding a new tool implementation
to `UmlToJavaTestCase.tools()` automatically runs the whole suite against it.

The synchronisation semantics assumed by the tests (documented in
[2026-10-01-uml2java-transformation-design.md](2026-10-01-uml2java-transformation-design.md)):

- **Attribute** (single, non-derived) → private field; `0..1` → `@Nullable`;
  `readonly` → `final`; `static` → `static`; default value → field initializer.
- **Derived attribute** → public getter returning `null` (no field).
- **Association end** (navigable) → private field + getter + setter (single)
  or getter + add/remove (multi, `List<T>`); non-navigable ends are dropped.
- **Bounds** other than `0..1`/`1..1`/`0..*`/`1..*` → `List<T>` with `@Min`/`@Max`.
- **Generalization** → `extends`; **interface realization** → `implements`
  (encoded via `permits` in the Java metamodel); **enumeration** → enum.
- Deleting one end of a paired association deletes the whole association
  ("option b"); deleting a class removes its association ends everywhere.

---

## 1. Batch Forward (`batch/fwd/BatchForward.java`, 5 tests)

Establishes the agreed-upon starting state and the core forward mapping.

| Test | What it tests |
|---|---|
| `testInitialiseSynchronisation` | Empty UML model → empty compilation unit (agreed starting state). |
| `testClassWithAttributes` | All attribute forms in one class: id (→ readOnly), `0..1` (→ `@Nullable`), multi (→ `List<String>`), derived (→ getter), readonly (→ final), static, default value (→ initializer). |
| `testOperations` | Operations with parameters and return types; abstract operation in abstract class (→ abstract method without body). |
| `testAssociations` | All association shapes: `0..1–0..1`, `0..*–0..1`, `0..*–0..*`, composite aggregation; each end → field + accessors (setter vs add/remove). |
| `testInheritanceInterfacesEnums` | Generalization (→ `extends`), interface realization (→ `implements`), interface with operation, enumeration with literals. |

## 2. Batch Backward (`batch/bwd/BatchBackward.java`, 7 tests)

Target model is seeded wholesale from a Java XMI fixture, one backward
propagation derives the UML model, result compared against the UML fixture.

| Test | What it tests |
|---|---|
| `testEmptyModel` | Empty compilation unit → empty UML model. |
| `testSingleClass` | One class with two attributes → UML class with properties (incl. `0..1` → `lower=0`). |
| `testAttributes` | Attribute forms round-trip backward: field types, `@Nullable` → `0..1`. |
| `testOperations` | Methods with parameters/return → UML operations with parameters. |
| `testAssociations` | Accessor patterns → paired navigable ends in an association. |
| `testInheritanceInterfacesEnums` | `extends`/`implements`/enum → generalization/interface realization/enumeration. |
| `testRoundtrip` | UML fixture → batch forward → batch backward → must equal the original UML (consistency of the two batch directions). |

## 3. Instance-Based Tests (`batch/fwd/InstanceBasedTests.java`, 6 tests)

Fixture-driven batch forward: the UML XMI fixture is seeded as source, batch
forward runs, the target is compared against the Java XMI fixture. Mirrors the
batch backward suite so both directions are covered by the *same* fixture pairs.

| Test | Fixture pair | What it tests |
|---|---|---|
| `testEmptyModel` | `EmptyUml` → `EmptyJava` | Empty model mapping. |
| `testSingleClass` | `SingleClassUml` → `SingleClassJava` | Basic class + attributes. |
| `testAttributes` | `AttributesUml` → `AttributesJava` | Attribute forms. |
| `testOperations` | `OperationsUml` → `OperationsJava` | Operations. |
| `testAssociations` | `AssociationsUml` → `AssociationsJava` | Associations. |
| `testInheritanceInterfacesEnums` | `InheritanceUml` → `InheritanceJava` | Inheritance/interfaces/enums. |

## 4. Incremental Forward (`batch/fwd/IncrementalForward.java`, 6 tests)

After the initial batch, recorded source edits are propagated incrementally
(no full re-transformation); expected Java models are hand-written.

| Test | What it tests |
|---|---|
| `testRenameClass` | Renaming a UML class renames the Java class (accessor-consistent). |
| `testRenameAttribute` | Renaming an attribute renames field + accessors; derived getter is renamed too. |
| `testAddAttribute` | Adding an attribute adds the field. |
| `testAddClass` | Adding a class adds the class declaration. |
| `testAddOperation` | Adding an operation adds the method (with body). |
| `testAssociationToExistingClasses` | Adding an association between existing classes adds fields + accessors on both sides. |

## 5. Incremental Backward (`batch/bwd/IncrementalBackward.java`, 3 tests)

After the initial batch, recorded Java edits are propagated incrementally to
the UML source (class-granularity reconciliation); expected UML is hand-written.

| Test | What it tests |
|---|---|
| `testRenameClass` | Renaming a Java class renames the UML class. |
| `testAddField` | Adding a Java field (`int age`) creates a UML property (`age : Integer`). |
| `testAddAccessorSetCreatesEnd` | Adding field + getter + setter typed by another class creates a navigable association end (`employer : Company[0..1]`). |

## 5a. Incremental Forward — Structural Features (`batch/fwd/IncrementalForwardStructural.java`, 10 tests)

Incremental forward tests for inheritance, enumerations, interfaces and
operations — features previously only covered in batch.

| Test | What it tests |
|---|---|
| `testAddGeneralization` | Adding a generalization incrementally: subclass gains `extends`. |
| `testAddInterfaceRealization` | Adding an interface realization incrementally: class gains `implements`. |
| `testAddEnumLiteral` | Adding an enumeration literal incrementally: enum gains the constant. |
| `testDeleteEnumLiteral` | Deleting an enumeration literal incrementally: constant disappears. |
| `testDeleteOperation` | Deleting an operation incrementally: method disappears. |
| `testRenameOperation` | Renaming an operation incrementally: method is renamed. |
| `testAddOperationWithParameter` | Adding an operation with an IN parameter incrementally: method gains the parameter. |
| `testDeleteDerivedProperty` | Deleting a derived property incrementally: getter disappears. |
| `testDeleteInterface` | Deleting a standalone interface incrementally: interface declaration disappears. |
| `testDeleteEnumeration` | Deleting a standalone enumeration incrementally: enum declaration disappears. |

## 5b. Incremental Backward — Operations and Fields (`batch/bwd/IncrementalBackwardOperations.java`, 7 tests)

Incremental backward tests for operations and field-level edits. Backward
reconciliation is class-granular: the affected class is re-derived from its
Java members.

| Test | What it tests |
|---|---|
| `testAddOperation` | Adding a plain method (not an accessor pattern) creates a UML operation. |
| `testRenameOperation` | Renaming a method renames the UML operation. |
| `testDeleteOperation` | Deleting a method removes the UML operation. |
| `testRenameField` | Renaming a field renames the UML property. |
| `testAddAccessorsToExistingField` | Adding getter+setter to an existing plain field typed by another class turns the attribute into a navigable end. |
| `testAddDerivedGetter` | Adding a lone `getX` (no field) creates a derived UML property. |
| `testDeleteDerivedGetter` | Deleting a derived getter removes the derived UML property. |

## 5c. Incremental Forward — Modifier Changes (`batch/fwd/IncrementalForwardModifiers.java`, 3 tests)

| Test | What it tests |
|---|---|
| `testFlipReadonly` | Flipping an attribute to readonly: field becomes `final`. |
| `testFlipStatic` | Flipping an attribute to static: field becomes `static`. |
| `testSetDefaultValue` | Setting a default value: field gains the initializer. |

## 5d. Incremental Backward — Modifier Changes (`batch/bwd/IncrementalBackwardModifiers.java`, 3 tests)

| Test | What it tests |
|---|---|
| `testFlipFieldFinal` | Making a field `final`: UML property becomes readonly. |
| `testFlipFieldStatic` | Making a field `static`: UML property becomes static. |
| `testSetFieldInitializer` | Setting a field initializer: UML property gains the default value. |

## 5e. Incremental Backward — Interfaces and Enums (`batch/bwd/IncrementalBackwardClassifiers.java`, 7 tests)

| Test | What it tests |
|---|---|
| `testAddInterface` | Adding an interface declaration creates a UML interface. |
| `testRenameInterface` | Renaming an interface renames the UML interface. |
| `testAddOperationToInterface` | Adding a method to an interface adds the UML operation. |
| `testDeleteInterface` | Deleting an interface removes the UML interface. |
| `testAddEnum` | Adding an enum declaration creates a UML enumeration with literals. |
| `testAddEnumLiteral` | Adding an enum constant adds the UML literal. |
| `testDeleteEnum` | Deleting an enum removes the UML enumeration. |

## 6. Edge Cases Forward (`batch/fwd/EdgeCaseForward.java`, 7 tests)

Nasty incremental forward scenarios around associations and property shape.

| Test | What it tests |
|---|---|
| `testMoveAssociationEnd` | Moving an owned end from class A to class C: field/accessors relocate; opposite end untouched. |
| `testDeletePairedEndRemovesWholeAssociation` | Deleting one end of a paired association removes the whole association ("option b"). |
| `testMultiplicityChange` | Changing `1..1` → `0..1`: field gains `@Nullable`. |
| `testDerivedFlip` | Flipping derived → non-derived: getter disappears, field appears. |
| `testTypeChange` | Changing a property's type from `String` to a class: field type is rebuilt. |
| `testDeleteClassWithAssociation` | Deleting a class removes its Java class and both association ends. |
| `testInterfaceMemberAdd` | Adding an attribute to an interface adds the field to the Java interface. |

## 7. Edge Cases Backward (`batch/bwd/EdgeCaseBackward.java`, 4 tests)

Nasty incremental backward scenarios; backward reconciliation is
class-granular, so these prove the re-derivation degrades ends correctly.

| Test | What it tests |
|---|---|
| `testDeleteGetterDegradesEndToAttribute` | Removing the getter of an end: end degrades (no longer paired as association). |
| `testDeleteBothAccessorsDeletesEnd` | Removing getter AND setter: accessor pattern gone, property remains as plain attribute. |
| `testMoveFieldToOtherClass` | Moving a plain field to another class (with rename): property moves accordingly. |
| `testDeleteClassRemovesAssociationEnds` | Deleting a class in Java: association goes, opposite end degrades. |

## 8. Bound Fixtures (`batch/fwd/BoundFixtures.java`, 2 tests)

Every non-default multiplicity combination round-trips via the `@Min`/`@Max`
encoding: `2..4`, `1..*`, `3..*`, `1..3`, `0..2`.

| Test | What it tests |
|---|---|
| `testForwardBounds` | UML bounds → `List<T>` fields with `@Min`/`@Max` annotations (exact encoding per combination). |
| `testBackwardBounds` | Java `List` fields with `@Min`/`@Max` → UML properties with the exact bounds restored. |

## 8a. Association Corner Cases (`batch/fwd/AssociationCornerCases.java`, 2 tests)

| Test | What it tests |
|---|---|
| `testMultipleAssociationsBetweenSameClasses` | Two associations between the same pair of classes: both pairs of ends become fields + accessors. |
| `testNonNavigableEnd` | A non-navigable end produces no Java member; only the navigable opposite end is rendered. |

## 8b. Field-Only Associations Decision (`batch/fwd/FieldOnlyAssociations.java`, 1 test)

| Test | What it tests |
|---|---|
| `testFieldOnlyEncoding` | With `PREFER_FIELD_ONLY_ASSOCIATIONS=true`, each navigable end becomes a single public field without accessors (also verifies the decision is re-read when it changes after the dialogue started). |

## 8c. Nested Packages (`batch/fwd/NestedPackages.java`, 4 tests)

The UML package hierarchy maps to a dotted Java package name (`model.sub`);
backward splits the qualified name back into nested packages.

| Test | What it tests |
|---|---|
| `testBatchForwardNestedPackage` | Classes in nested packages land in one compilation unit with the qualified package declaration. |
| `testIncrementalForwardAddNestedPackage` | Adding a nested package incrementally recomputes the qualified package name. |
| `testBatchBackwardNestedPackage` | A dotted package declaration is split back into nested UML packages. |
| `testRoundtripNestedPackages` | Forward → batch backward → batch forward is stable for nested packages. |

## 9. Concurrent — Monotonic Creating (`concurrent/MonotonicCreating.java`, 2 tests)

Both sides create independently; no overlapping elements, single consistent
postcondition.

| Test | What it tests |
|---|---|
| `testConcurrentDisjointClassCreation` (MC-Disjoint) | UML creates `Person`, Java creates `Company` simultaneously → both exist on both sides afterwards. |
| `testConcurrentSourceCreateTargetIdle` (MC-FwdIdle) | UML creates two classes while Java is idle → both appear in the target. |

## 10. Concurrent — Monotonic Deleting (`concurrent/MonotonicDeleting.java`, 3 tests)

One side deletes while the other is idle or edits an unrelated element.

| Test | What it tests |
|---|---|
| `testConcurrentSourceDeleteTargetIdle` (MD-FwdDelete) | UML deletes a class, Java idle → class gone on both sides. |
| `testConcurrentTargetDeleteSourceIdle` (MD-BwdDelete) | Java deletes a class, UML idle → class gone on both sides. |
| `testConcurrentDeleteUnrelatedEdit` (MD-DelOther) | UML deletes one class while Java renames the other → deletion propagates, unrelated rename preserved. |

## 11. Concurrent — Non-Monotonic (`concurrent/NonMonotonic.java`, 3 tests)

One side deletes while the other independently changes a *related* element
(mixed delete+change scenarios).

| Test | What it tests |
|---|---|
| `testConcurrentSourceDeleteTargetRenameOther` (NM-DelSrcRenameTrg) | UML deletes Company while Java renames Person → both effects preserved. |
| `testConcurrentTargetDeleteSourceRenameOther` (NM-RenameSrcDelTrg) | Java deletes Company while UML renames Person → both effects preserved. |
| `testConcurrentSourceDeleteTargetChangeFieldType` (NM-DelSrcChangeTrg) | UML deletes Company while Java retypes a field → deletion propagates; the type change persists (dangling type accepted). |

## 12. Concurrent — Conflicts (`concurrent/Conflicts.java`, 6 tests)

Simultaneous edits to the *same* element. The handwritten implementation
resolves conflicts sequentially, so several outcomes are legitimate; tests
accept multiple postconditions (cf. familiestopersons Conflicts).

| Test | What it tests |
|---|---|
| `testRenameRenameConflictSourceWins` | UML renames Person→Employee, Java renames Person→Worker, `PREFER_SOURCE_ON_CONFLICT=true`. Accepted: source wins / target wins / each side keeps its own rename. |
| `testRenameRenameConflictTargetWins` | Same conflict with `PREFER_SOURCE_ON_CONFLICT=false`. Same accepted set. |
| `testDeleteRenameConflict` | UML deletes the class while Java renames it. Accepted: deletion wins entirely / rename wins / deletion propagates with the renamed class surviving in the source. |
| `testAttributeRenameRenameConflict` | UML renames property `name`→`fullName`, Java renames field→`completeName`. Accepted: either name wins consistently on both sides. |
| `testAttributeTypeTypeConflict` | UML retypes `Person.name` to `Company`, Java retypes the field to `int`. Accepted: either type wins consistently (the `Company` class and `String` primitive survive in both outcomes). |
| `testAttributeDeleteRenameConflict` | UML deletes the property while Java renames the field. Accepted: deletion wins entirely / renamed attribute is resurrected. |

## 13. Roundtrip (`roundtrip/RoundtripTests.java`, 4 tests)

Alternating forward and backward edits; after each roundtrip a consistent
pair of models is asserted against XMI fixtures (`Roundtrip*Uml.xmi` /
`Roundtrip*Java.xmi`).

| Test | What it tests |
|---|---|
| `testRoundtripEdit` | fwd add class → bwd add field → fwd rename class: all three edits present on both sides. |
| `testRoundtripAdd` | fwd add class → bwd add class → fwd add class: three classes on both sides. |
| `testRoundtripDelete` | bwd delete class → fwd delete class: both gone (leftover `PrimitiveTypes` package remains). |
| `testRoundtripRenames` | bwd rename class → fwd rename other class: both renames preserved. |

## 14. Scalability (`scalability/`, 4 × 12 tests, excluded from default run)

Performance measurements, not correctness tests. Sizes 1 … 25000 classes
(3/5/10/50/100/300/1k/5k/10k/25k/50k/100k elements), 3 repetitions each,
180 s timeout, results written to `scalability_results/`.

| Class | What it measures |
|---|---|
| `ScalabilityBatchFwd` | Batch forward: time to transform a generated model of N classes from scratch. |
| `ScalabilityBatchBwd` | Batch backward: time to re-derive UML from a generated Java model. |
| `ScalabilityIncrFwd` | Incremental forward: time to propagate one added class into an existing model of N classes. |
| `ScalabilityIncrBwd` | Incremental backward: time to propagate one added Java class into an existing UML model. |

---

## Coverage Matrix

Dimensions: **F** = forward, **B** = backward, **batch** vs **incr**emental,
**concurrent** edits, **conflict** resolution, **roundtrip**.

| Feature | Batch F | Batch B | Incr F | Incr B | Conc | Roundtrip |
|---|:--:|:--:|:--:|:--:|:--:|:--:|
| Empty model | ✅ | ✅ | — | — | — | — |
| Class create/delete | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| Class rename | — | — | ✅ | ✅ | ✅ (conflict) | ✅ |
| Attribute add/rename | ✅ | ✅ | ✅ | ✅ | ✅ (conflict) | ✅ |
| Attribute modifiers (id/readonly/static/default) | ✅ | ✅ | ✅ (flip) | ✅ (flip) | — | — |
| `0..1` / `@Nullable` | ✅ | ✅ | ✅ | ✅ | — | — |
| Non-default bounds (`@Min`/`@Max`) | ✅ | ✅ | — | — | — | — |
| Derived property (getter) | ✅ | ✅ | ✅ (rename) | ✅ (add/del) | — | — |
| Derived flip (derived ↔ field) | — | — | ✅ | — | — | — |
| Type change | — | — | ✅ | — | ✅ (conflict) | — |
| Multiplicity change | — | — | ✅ | — | — | — |
| Operations (params, return, abstract) | ✅ | ✅ | ✅ (add/rename/del) | ✅ (add/rename/del) | — | — |
| Associations (all multiplicities, aggregation) | ✅ | ✅ | ✅ (add) | ✅ (create end) | — | — |
| Association end move | — | — | ✅ | — | — | — |
| Association delete via end ("option b") | — | — | ✅ | ✅ (degrade) | — | — |
| Multiple associations between same classes | ✅ | — | — | — | — | — |
| Non-navigable ends | ✅ | — | — | — | — | — |
| Inheritance / interface realization | ✅ | ✅ | ✅ (add) | — | — | — |
| Enumerations | ✅ | ✅ | ✅ (literal add/del) | ✅ (add/del) | — | — |
| Interfaces | ✅ | ✅ | ✅ (add/del/member) | ✅ (add/rename/del/member) | — | — |
| Interface member add | — | — | ✅ | ✅ | — | — |
| Nested packages | ✅ | ✅ | ✅ (add) | ✅ (batch) | — | ✅ |
| `PREFER_FIELD_ONLY_ASSOCIATIONS` decision | ✅ | — | — | — | — | — |
| Concurrent disjoint create | — | — | — | — | ✅ | — |
| Concurrent delete + idle | — | — | — | — | ✅ (both dirs) | — |
| Concurrent delete + unrelated edit | — | — | — | — | ✅ (both dirs) | — |
| Rename/rename conflict | — | — | — | — | ✅ (both policies) | — |
| Delete/rename conflict | — | — | — | — | ✅ (class + attribute) | — |
| Type/type conflict | — | — | — | — | ✅ | — |
| Mixed fwd/bwd edit sequences | — | — | — | — | — | ✅ |

## Remaining Coverage Gaps (potential future work)

- **Package-declaration renames** are not reconciled backward (the Java
  package declaration is not linked to a class, so the affected-package
  handling would need dedicated support in the reference implementation).
- **Scalability** results exist only for the handwritten tool; other tools
  would need to be registered in `UmlToJavaTestCase.tools()`.
