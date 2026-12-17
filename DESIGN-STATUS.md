# Design status and open questions

*v0.2.1 · Draft design status*

## Accepted foundation

| ID | Decision |
|---|---|
| D01 | HLPC expresses software intent; specifications and pseudocode are optional uses. |
| D02 | No execution or compilation is required; human and LLM readability are central. |
| D03 | Selective precision and semantic orthogonality are core principles. |
| D04 | `COMPUTE`, `READ`, `ACTION` distinguish effect contracts; `SYNC` and `ASYNC` are independent. |
| D05 | Domain concepts do not occupy the uppercase keyword namespace. |
| D06 | `START` composes with temporal conditions; `AWAIT` expresses a continuation's dependency. |
| D07 | `FINISHES` covers terminal logical outcomes. |
| D08 | Imperative changes and declarative relationships are both valuable; use operations and `DERIVE` rather than UI-specific keywords. |
| D09 | `REQUIRE`, `GUARANTEE`, `INVARIANT` carry distinct roles; temporal guarantees can express postconditions. |
| D10 | `ATOMIC` describes observable indivisibility; `Transaction` is a domain abstraction. |
| D11 | `WHILE` and `UNTIL` are useful temporal/control relationships. |
| D12 | Ordinary collection/data manipulations are operations, not reserved language concepts. |
| D13 | Ordinary modules and reactive handlers express system behaviour; `Monitor` and `Scenario` are extension concepts. |
| D14 | Explore `DEFINE` for in-language reusable semantic concepts. The direction is endorsed; its semantics are not settled. |

The motto “Formal until not formal, but formally obvious when not formal” and language-of-intent framing come directly from the project author. The ten principles in the manifesto are a working synthesis; they have not all been separately ratified. Removed keyword alternatives are deliberately excluded from the active documents.

## Working conventions selected for this draft

| Choice | Reason / status |
|---|---|
| Version v0.2.1 | Identifies this draft revision. Its proposals remain provisional. |
| PascalCase extensions and `WITH Latest`, `WITH Debounce(...)` | Distinct ownership and composability; final policy notation open. |
| Indentation, kebab-case identifiers, contextual prose | Readable convention; formal/informal delimiters and parsing rules open. |
| `DERIVE` explicitly for live bindings | Avoid ambiguity with initial/configuration assignment. |
| Leading versus trailing `WHEN` | Persistent handler versus one-shot deferred invocation; provisional. |
| `AWAIT` event versus `AWAIT UNTIL` | Subsequent occurrence versus current-or-future condition; provisional details. |
| Logical cancellation | Invalidates ordinary continuations, does not imply reversal of external effects; cleanup semantics open. |
| Unspecified omitted timing | No implied synchronous contract; context may refine it. |
| Candidate kernel of 52 constructs | Working inventory excluding connectors, policies and unresolved `FLOW`. Not final vocabulary. |
| `WITH Durable`, `Idempotent(key)`, `Transaction WITHIN boundary` | Reusable effect/lifetime/consistency contracts; syntax experimental. |

## Open design agenda

| Priority | Question | Suggested experiment |
|---|---|---|
| High | Explicit boundaries of informal text, identifiers, contextual connectors, and multiline expressions | Annotate a mixed-formality document and compare human/agent interpretations. |
| High | Temporal model: handler lifetime, initial delivery, equality, event ordering, reentrancy, argument capture, cleanup | Reverse geocoding with rapid changes, same-value updates and cancellation. |
| High | Policy identity and composition: `PER` scope, acceptance vs initiation, timeout/retry, overlapping invocations | Compose Latest + Debounce and Queue + Retry; explicitly test stale publication. |
| High | Extension bootstrapping: `DEFINE` categories, contexts, binding, resolution, versioning | Define Button, Transaction, Monitor, Scenario and one policy without special syntax. |
| High | Effect boundaries and outcome model: hidden reads, local mutation, failure, cancellation, incidental external effects | Contrast pure analysis, snapshot reads, and external payment calls. |
| Medium | `FLOW` as process instance with lifetime and state versus ordinary modules and operations | Model a multi-step checkout process both ways; retain only if distinction matters. |
| Medium | Contract semantics: ownership of requirements, observation scope, postconditions, safety/liveness, exceptions | Model an atomic state transition and concurrent withdrawals. |
| Medium | Scope and data model: aliasing, mutable locals, deep immutability, derived dependency cycles | Construct a small editor model with shared state and snapshots. |
| Medium | Tooling: lexical vs semantic classification, tolerant parsing, incremental equivalence | Build a highlighter prototype that does not reject prose. |
| Later | Intent-to-implementation traceability and reconciliation | Compare two independent implementations against the same fragment and scenarios. |

## Decision log

Record each new design decision here, newest last, using the next free ID after the accepted foundation (D15, D16, and so on). A decision is recorded only when the author has made or approved it. A proposal that is not yet approved belongs in the open design agenda above, not here. Before reopening a question that has an entry, read the entry and its reasoning; reopen it only with a new argument, and record the outcome as a new entry that names the one it replaces.

When a decision changes the meaning of a construct, update [SPECIFICATION.md](SPECIFICATION.md) or [EXTENSIONS.md](EXTENSIONS.md), [GLOSSARY.md](GLOSSARY.md) and the affected examples in the same change.

### Template

```markdown
### Dnn — Short title

- **Date:** YYYY-MM-DD
- **Status:** accepted | replaced by Dnn | withdrawn
- **Question:** What had to be decided.
- **Options considered:** Each option in one line, with its main cost.
- **Decision:** What was chosen, in one or two sentences.
- **Reasoning:** Why this option, and why not the others.
- **Affects:** Documents, constructs and examples that had to change.
- **Decided by:** The author, or the person who approved it.
```

### Entries

No entries yet. Decisions D01 to D14 above predate this log.

## Change discipline

Record consequential decisions with their rationale and adoption status. Update examples when semantics change, but do not use an example alone as proof that a feature is adopted. Review language changes by meaningful distinction, composability, cognitive cost and language ownership. Preserve author choice about abstraction and document purpose. No release milestones or implementation commitments are implied by this agenda.
