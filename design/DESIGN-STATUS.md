# Design status and open questions

*v0.2.3 · Draft design status*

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

The motto “Formal until not formal, but formally obvious when not formal” and language-of-intent framing come directly from the project author. The [manifesto’s design principles](../MANIFESTO.md#iii-design-principles) include a working synthesis of the discussions. See the accepted foundation above and [D25 on ease of recognition](#d25--ease-of-recognition) for their status. Removed keyword alternatives are deliberately excluded from the active documents.

## Working conventions selected for this draft

| Choice | Reason / status |
|---|---|
| Version v0.2.3 | Identifies this draft revision. Its proposals remain provisional. |
| PascalCase extensions and `WITH Latest`, `WITH Debounce USING duration` | D26 distinguishes extension configuration from calls. General policy composition remains open. |
| Indentation, kebab-case identifiers, contextual prose | Readable convention; formal/informal delimiters and parsing rules open. |
| `DERIVE` explicitly for live bindings | Avoid ambiguity with initial/configuration assignment. |
| Leading versus trailing `WHEN` | Persistent handler versus one-shot deferred invocation; provisional. |
| `AWAIT` event versus `AWAIT UNTIL` | Subsequent occurrence versus current-or-future condition; provisional details. |
| Logical cancellation | Invalidates ordinary continuations, does not imply reversal of external effects; cleanup semantics open. |
| Unspecified omitted timing | No implied synchronous contract; context may refine it. |
| [Candidate kernel](../SPECIFICATION.md#2-candidate-semantic-kernel) | Working inventory excluding connectors, policies and unresolved `FLOW`. Not final vocabulary. |
| `VIBE` on one line or with an indented body | Indented prose continues the passage under D17. |
| `WITH Durable`, `Idempotent`, `DurableTransaction WITHIN boundary` | Reusable effect/lifetime/consistency contracts; syntax experimental. |

## Open design agenda

| Priority | Question | Suggested experiment |
|---|---|---|
| High | Explicit boundaries of informal text, identifiers, contextual connectors, and multiline expressions | Test [prose boundaries](proposals/informal-text.md). Decide whether [`WITHIN`](../GLOSSARY.md#within) needs a declared boundary and whether [`OVER`](../GLOSSARY.md#over) belongs in preference syntax. |
| High | Prose patterns in [`MATCH`](../SPECIFICATION.md#5-control-relationships-and-events) branches: the role of `IF` before the colon and priority when patterns overlap | Try `text is IF valid: go()` and swap overlapping whitespace and newline branches in the [highlighter](../examples/highlighter.hlpc). |
| High | Undeclared labels with `BINDS` on an [open type](../SPECIFICATION.md#tags-and-descriptions) | The recommendation is to read the label as an undeclared tag because only a tag has a payload to extract. Try `report BINDS total` on the open `document` type. Compare this with flagging every such label. Decide whether `tag MATCH` should follow the same rule. |
| High | Incomplete matches | A match on `grant OR deny` handles only `grant`. When should a reviewer flag the omission? What happens if no branch applies? Compare an open type with and without `OTHERWISE`. |
| High | A single tag or a reference to a named type | Compare `OPEN TYPE document = invoice` with `TYPE document = invoice OR ANY` when `invoice` also names a type. How should editors resolve the name? Keep named results such as `RETURNS reading` in mind. |
| High | Temporal model: handler lifetime, initial delivery, equality, event ordering, reentrancy, argument capture, cleanup | Try reverse geocoding with rapid changes. Try separate [score updates](proposals/observation-boundaries.md#live-scoreboard) with a slow listener. Which notifications must arrive? |
| High | Policy composition beyond D20, shared scope, timeout and retry | [Compare First with Debounce and Queue with Retry](proposals/policy-composition.md). Check which work occupies a place while it waits. |
| High | Extension bootstrapping: `DEFINE` categories, contexts, binding, resolution, versioning | Test the [bootstrapping proposal](proposals/define-bootstrapping.md) by defining Button, Transaction, Monitor, Scenario and one policy without special syntax. |
| High | Effect boundaries and outcome model: hidden reads, local mutation, failure, cancellation, incidental external effects | Contrast pure analysis and snapshot reads. Test [cleanup before completion](proposals/cancellation.md) and [an interrupted checkout](proposals/unresolved-submissions.md). |
| Medium | `FLOW` as process instance with lifetime and state versus ordinary modules and operations | Model a multi-step checkout process both ways; retain only if distinction matters. |
| Medium | Contract semantics: ownership of requirements, observation scope, postconditions, safety/liveness, exceptions | Model an atomic state transition and concurrent withdrawals. |
| Medium | Scope and data model: aliasing, mutable locals, deep immutability, derived dependency cycles | Try [undoing a change to linked swatches](proposals/observation-boundaries.md#palette-history), then recolour one. |
| Medium | Tooling: lexical vs semantic classification, tolerant parsing, incremental equivalence | Build a highlighter prototype that does not reject prose. |
| Later | Intent-to-implementation traceability and reconciliation | Compare two independent implementations against the same fragment and scenarios. |

### Research directions

Topics for comparison include historical program design languages (PDL), PlusCal/TLA+, abstract state machines, design by contract, behavioural programming, reactive libraries, EARS and AI-oriented specification projects. Connections worth examining include variable-detail structured prose, invariants and liveness, independent effects, explicit gaps, behavioural composition and persistent intent/code synchronization. HLPC borrows these ideas without requiring a mathematically complete model or an executable notation.

Suggested starting points for future primary-source research: [historical PDL paper](https://www.cfg.com/pdl81/pdlpaper.html), [TLA+](https://lamport.azurewebsites.net/tla/high-level-view.html), [P](https://p-org.github.io/P/), [Eiffel contracts](https://www.eiffel.org/doc/eiffel/Design_by_Contract_and_Assertions), [RxJS](https://rxjs.dev/), [EARS](https://alistairmavin.com/ears/), [hz](https://github.com/danielvaughn/hz), [Topos](https://github.com/rand/topos), and [Spec Kit](https://github.com/github/spec-kit). Project status, comparison claims and novelty have not been independently reverified for this draft. HLPC makes no claim to being the first language to combine any individual features.

## Decision log

Record each new design decision here, newest last, using the next free ID after the accepted foundation (D15, D16, and so on). A decision is recorded only when the author has made or approved it. A proposal that is not yet approved belongs in the open design agenda above, not here. Before reopening a question that has an entry, read the entry and its reasoning; reopen it only with a new argument, and record the outcome as a new entry that names the one it replaces.

When a decision changes the meaning of a construct, update [SPECIFICATION.md](../SPECIFICATION.md) or [EXTENSION-GUIDE.md](../EXTENSION-GUIDE.md), [GLOSSARY.md](../GLOSSARY.md) and the affected examples in the same change.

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

Decisions D01 to D14 above predate this log.

### D15 — Built-in libraries use ordinary extensions

- **Date:** 2026-12-21
- **Status:** accepted
- **Question:** Do libraries supplied with HLPC need special expressive privileges?
- **Options considered:** Privileged definitions could rely on behaviour unavailable to project authors. Ordinary extensions require a shared mechanism for expressing the same behaviour.
- **Decision:** HLPC supplies [built-in libraries](../libraries/README.md) as ordinary extensions. Authors can substitute their own definitions for individual concepts or entire libraries.
- **Reasoning:** A common mechanism lets authors adapt shared vocabulary while keeping the kernel independent of library membership.
- **Affects:** The [extension guide](../EXTENSION-GUIDE.md), [semantic ownership](../SPECIFICATION.md#9-semantic-ownership) and the Standard, UI and SQL libraries. Individual policy contracts, import syntax, name resolution and version selection remain open.
- **Decided by:** The author.

### D16 — VIBE expresses interpretive intent

- **Date:** 2026-12-21
- **Status:** accepted
- **Question:** How can an author express a purpose before identifying particular decisions or commitments?
- **Options considered:** A comment can lose the intent during review. A binding reading risks inventing commitments. An interpretive reading lets the purpose guide refinement.
- **Decision:** Allow `VIBE` anywhere as a kernel construct. Infer its subject from context. If that fails, readers may ignore the passage, preferably with feedback. Refinement normally replaces the wording unless the context or content suggests keeping it.
- **Reasoning:** Authors can supply an entire rough sketch or add context to precise statements without deciding in advance what to formalize.
- **Affects:** [Notation and interpretation](../SPECIFICATION.md#12-vibe), [usage](../USAGE.md#from-vibe-to-a-proposal), the glossary, highlighter and example checker. Single-line and indented forms remain working syntax.
- **Decided by:** The author.

### D17 — VIBE continuation in v0.2.2

- **Date:** 2026-12-21
- **Status:** accepted
- **Question:** Does a passage continue when its first line already contains prose?
- **Options considered:** Limiting blocks to bare markers would make readers reclassify the next line when text moves onto the marker line.
- **Decision:** Include all deeper lines in the passage in either form. This refines D16 and leaves its interpretive role unchanged. The draft containing the expanded kernel is v0.2.2.
- **Reasoning:** A line break should preserve the author's meaning. A new draft label distinguishes the kernel with `VIBE` from the previous snapshot.
- **Affects:** [VIBE notation](../SPECIFICATION.md#12-vibe), [highlighter](../examples/highlighter.hlpc), [checker](../tools/check_examples.py) and version labels.
- **Decided by:** The author.

### D18 — Names and scope of the draft libraries

- **Date:** 2026-12-21
- **Status:** accepted
- **Question:** Which definitions should examples share?
- **Options considered:** Local definitions avoid expanding the library but can leave common controls ambiguous. Sharing a name across different transaction contracts obscures the guarantees a caller relies on.
- **Decision:** Add `Input` and `Panel` to the UI drafts. Keep `Map` and `Pay` local. Use `DurableTransaction` in the guide and checkout, reserving `Transaction` for the SQL sketch in these examples.
- **Reasoning:** The controls recur across examples. Checkout relies on serialization and restart durability, while the SQL draft leaves isolation open.
- **Affects:** [UI](../libraries/UI.md), [SQL](../libraries/SQL.md), [extension guide](../EXTENSION-GUIDE.md#3-persistence-repeatability-and-transactions), glossary and checkout. Individual definition bodies remain proposals.
- **Decided by:** The author.

### D19 — Preferred shapes for on-screen selection indicators

- **Date:** 2026-12-21
- **Status:** accepted
- **Decision:** Use `PREFER a circular on-screen selection indicator` for [RadioButton](../libraries/UI.md#radiobutton) and `PREFER a square on-screen selection indicator` for [Checkbox](../libraries/UI.md#checkbox).
- **Reasoning:** A preference communicates the intended appearance while leaving the final rendering to the implementer.
- **Decided by:** The author.

### D20 — Early acceptance for Latest with Debounce

- **Date:** 2026-12-21
- **Status:** accepted
- **Question:** May an earlier search still publish while a newly submitted search waits for quiet?
- **Options considered:** Accept at submission, accept after the quiet period, or leave acceptance to each application.
- **Decision:** When the standard `Latest` and `Debounce USING duration` apply directly to the same invocation without additional admission constraints, accept it on submission. Supersede earlier unfinished invocations in the same scope immediately and delay only the new body's start. An accepted invocation cancelled while waiting has an observable `FINISHES WITH cancelled` outcome. Physical termination is not guaranteed.
- **Reasoning:** A new submission makes previous work obsolete even while input continues. Authors who want the previous work to remain eligible can [debounce submission separately](../libraries/STANDARD.md#delayed-acceptance).
- **Affects:** [Standard Library](../libraries/STANDARD.md#when-does-a-new-search-supersede-the-old-one), [invocation policies](../SPECIFICATION.md#64-invocation-policies), glossary and [search example](../examples/search-acceptance.hlpc). This settles neither the general order of policy composition nor acceptance for other combinations.
- **Decided by:** The author.

### D21 — Waiting for identified work

- **Date:** 2026-12-21
- **Status:** accepted
- **Question:** What can a caller observe if an accepted invocation finishes before the caller starts waiting?
- **Options considered:** Await a future occurrence, recognize prior completion, or require explicit completion tracking. Retain the completion fact alone, its classification or the complete result. Replay completion to late handlers or restrict reactions to their active lifetime.
- **Decision:** `AWAIT attempt FINISHES` is immediately satisfied if the identified invocation has finished and cannot miss completion during registration. Completion and its classification as success, failure or cancellation remain observable while the invocation is valid and identifiable. Retaining payloads requires a separate contract. `WHEN attempt FINISHES` observes completion during the handler's active lifetime without replay.
- **Reasoning:** A fast operation can finish before the next instruction. Authors may start independent work and join it later or use event-driven coordination. An already completed dependency permits progress without repeating earlier notifications.
- **Affects:** [Temporal dependencies](../SPECIFICATION.md#62-temporal-dependencies), [usage](../USAGE.md#waiting-and-notification), glossary and [instant build](../examples/instant-build.hlpc). Reference lifetime and general handler activation rules remain open.
- **Decided by:** The author.

### D22 — Atomic observations and effects

- **Date:** 2026-12-21
- **Status:** accepted
- **Question:** Can a correction that preserves a score total trigger an announcement of a temporary total?
- **Options considered:** Protect only direct reads, include reactive observers, prescribe deferred calculation or leave protection to local contracts. For explicit effects, flag every `EMIT`, check observable conflicts or ban external effects.
- **Decision:** Under D10, covered observers see a single transition. `CHANGES` and `BECOMES` compare its endpoints through all derived relationships. Inner blocks preserve every enclosing guarantee. Flag any effect that could compromise indivisibility, including events and calls to other operations. Delivery across distinct transitions remains a separate contract.
- **Reasoning:** A speaker can reveal an intermediate total even when the display stays correct. Observability determines the conflict. Internal calculations remain free to serve reads inside the block.
- **Affects:** [Atomicity](../SPECIFICATION.md#7-atomicity-and-state-transitions), glossary, [review guidance](../USAGE.md#reviewing-an-atomic-transition) and [scoreboard](../examples/live-scoreboard.hlpc). General resolution of boundary names remains open.
- **Decided by:** The author.

### D23 — Indicating an extension category with AS

- **Date:** 2026-12-21
- **Status:** accepted as recommended practice
- **Question:** How can a definition tell readers what kind of use to expect?
- **Options considered:** Infer the category from the body, recommend an explicit category or require one.
- **Decision:** Recommend `DEFINE Name AS category` when it helps readers understand the intended use. A definition may omit the category.
- **Reasoning:** A policy, a control and a block can otherwise have identical headers despite different uses. The existing `AS` convention gives readers a clue without requiring a fixed set of categories.
- **Affects:** [Extension guide](../EXTENSION-GUIDE.md#1-language-ownership), [semantic ownership](../SPECIFICATION.md#9-semantic-ownership) and glossary. Category interpretation remains open. D24 and D26 cover parameter notation.
- **Decided by:** The author.

### D24 — Positional parameters and named groups

- **Date:** 2026-12-21
- **Status:** accepted for the call notation revision
- **Question:** Do braces merely format a parameter list or group inputs by name?
- **Options considered:** Treat braced and unbraced lists as equivalent, or reserve braces for a mapping.
- **Decision:** In operation declarations, `TAKES source, target` declares positional parameters. `TAKES {source, target}` accepts a mapping with named fields in any order. A mapping can occupy a position alongside ordinary arguments. Allow inline and indented parameter declarations.
- **Reasoning:** Readers can tell where order matters and pass related values together.
- **Affects:** [Call notation](proposals/call-notation.md). See [D26](#d26--recognizing-calls-and-data-flow) for the subsequent decisions on modules, extensions and events.
- **Decided by:** The author.

### D25 — Ease of recognition

- **Date:** 2026-12-21
- **Status:** accepted
- **Question:** What should guide a recommendation when different forms express the same intent?
- **Options considered:** Treat recognition as an incidental readability benefit or make it a primary design goal.
- **Decision:** Minimize the effort required to recognize a statement's purpose. Prefer the form that makes its role clear with less surrounding context, even when that takes more words.
- **Reasoning:** A reader reviewing unfamiliar work should be able to distinguish a declaration, a call and a reaction before learning the domain vocabulary.
- **Affects:** [Manifesto](../MANIFESTO.md#iii-design-principles), [README](../README.md) and [proposal review](../CONTRIBUTING.md#evaluate-a-proposed-change). Individual notation choices remain separate decisions.
- **Decided by:** The author.

### D26 — Recognizing calls and data flow

- **Date:** 2026-12-21
- **Status:** accepted for the call notation revision
- **Question:** How can readers recognize calls and follow data flow without first learning the domain vocabulary?
- **Options considered:** Share parentheses across roles or reserve them after a name for calls. Infer the waiting choice or make it explicit. Use a generic connector or distinguish payload directions.
- **Decision:** In structured notation, reserve `name(...)` for operation calls and require parentheses even for `name()`. Keep grouping parentheses for expressions, composite values and grouped dependencies. Extend D24's `TAKES` to modules and parameterized extensions. Supply extension arguments with `USING`, as in `WITH Debounce USING 300ms`.
- **Execution:** When the waiting choice matters for a known asynchronous operation, express it with `START` or `AWAIT`. Flag an ambiguous bare call. Synchronous calls can stand alone. Unspecified timing stays open.
- **Events and streams:** Use `CARRIES` to declare payloads, `SENDS` to supply values and `RECEIVES` to bind local names. Support positional values and named mappings. Allow local renaming and use `IF` for filtering. Apply the same vocabulary to individual stream emissions where the roles correspond.
- **Reasoning:** A reader can distinguish a request for work from a declaration, a configured policy or a listener receiving data. The choice to wait remains visible independently of the call shape.
- **Affects:** [Call notation](proposals/call-notation.md). The reference, glossary, libraries, tools and examples follow this convention. No change to D20 or D21.
- **Decided by:** The author.

### D27 — Tagged values and pattern matching

- **Date:** 2026-12-21
- **Status:** accepted for the call notation revision
- **Question:** How can a reader distinguish declaring a variant, supplying data and extracting that data without using call syntax?
- **Options considered:** Reuse event vocabulary, distinguish binding explicitly, use named mappings throughout or reuse `TAKES` for matching.
- **Decision:** A tag declares its payload with `CARRIES`. Construct the tagged value with `WITH`. In a matching branch, `BINDS` introduces local names for the payload. A tag without a payload stands alone.
- **Reasoning:** `deny WITH revoked` supplies a reason. `deny BINDS why` gives the matched reason a local name. The surrounding construct distinguishes a tag carrying data from an extension attached to work or state.
- **Affects:** [Reading WITH](../SPECIFICATION.md#reading-with), [glossary](../GLOSSARY.md#connectors-working-not-counted-in-the-kernel), [extension guide](../EXTENSION-GUIDE.md#4-attach-a-policy-to-an-invocation) and [call notation](proposals/call-notation.md#tagged-values-and-patterns). See [D28](#d28--nested-pattern-matching) for nesting.
- **Decided by:** The author.

### D28 — Nested pattern matching

- **Date:** 2026-12-22
- **Status:** accepted for the call notation revision
- **Question:** How can a branch inspect a tagged payload without introducing an unnecessary local name?
- **Options considered:** Explicit binding and another match, grouped patterns, a new connector, implicit nesting or a trailing `MATCH`.
- **Decision:** Prefer `tag MATCH` when the tag carries a single value and the branch only needs to match that value. Keep `tag BINDS name:` followed by `MATCH name` available. For multiple payload fields, bind them explicitly and select the field to inspect.
- **Reasoning:** The trailing keyword signals that the indented lines continue matching. An explicit name helps when another instruction also uses the intermediate value.
- **Affects:** [Reference](../SPECIFICATION.md#nested-patterns), [glossary](../GLOSSARY.md), [notation comparison](proposals/call-notation.md#nested-patterns) and [settings merge](../examples/three-way-merge.hlpc).
- **Decided by:** The author.

### D29 — Draft v0.2.3

- **Date:** 2026-12-22
- **Status:** accepted
- **Decision:** Label the [call notation revision](proposals/call-notation.md) v0.2.3.
- **Reasoning:** Readers can now distinguish calls from declarations, payloads and patterns by their notation. The version identifies which conventions an example follows.
- **Decided by:** The author.

### D30 — Payload boundaries and completion handlers

- **Date:** 2026-12-22
- **Status:** accepted
- **Decision:** In tagged declarations, `OR` starts another alternative and commas separate fields after `CARRIES`. Declare alternatives within a field separately. A `FINISHES WITH` handler can use `BINDS` to name the selected payload locally.
- **Later clarification:** [D34](#d34--open-alternatives) also permits `OR ANY` after the payload to leave the declaration open.
- **Reasoning:** Readers can tell which fields belong to a tag and recognize the same binding operation in a branch and a completion handler.
- **Affects:** [Reading WITH](../SPECIFICATION.md#reading-with) and [tagged values](proposals/call-notation.md#tagged-values-and-patterns).
- **Decided by:** The author.

### D31 — Checkout submission outcomes

- **Date:** 2026-12-22
- **Status:** accepted for the [checkout example](../examples/payment-checkout.hlpc)
- **Decision:** Report both a new and an existing active attempt as `accepted WITH attempt`. Preserve the recorded outcome on replay. A paid order has a distinct `already-paid` outcome.
- **Reasoning:** Both tabs should show payment in progress for the same attempt. Acceptance alone says nothing about whether payment succeeded.
- **Decided by:** The author.

### D32 — Named return types

- **Date:** 2026-12-22
- **Status:** accepted
- **Decision:** An operation can use `RETURNS` with a named `TYPE` or declare its results inline. Callers match the declared alternatives directly.
- **Reasoning:** A shared declaration keeps the result shape visible in one place when several operations or callers use it.
- **Affects:** [Specification](../SPECIFICATION.md), [greenhouse](../examples/greenhouse.hlpc) and [settings merge](../examples/three-way-merge.hlpc).
- **Decided by:** The author.

### D33 — Editable diagrams and examples

- **Date:** 2026-12-22
- **Status:** accepted for project documentation
- **Decision:** Use Mermaid for flows, custom SVG for charts that need precise layout, annotated HLPC for notation and Markdown tables for comparisons. Preserve a useful visual when a table would obscure the behaviour.
- **Reasoning:** Readers can edit the source directly. A shared time axis makes overlap and cancellation easy to compare.
- **Application:** The [review workflow](../AGENT-INTEGRATION.md#coordinate-implementation-and-independent-review) shows how a failed check can lead back to the implementation, the checks or the agreed behaviour. The [manifesto](../MANIFESTO.md#ii-the-language-of-what-matters) uses resource allocation to illustrate both selective precision and incomplete knowledge.
- **Affects:** [Maintaining diagrams](../diagrams/README.md).
- **Decided by:** The author.

### D34 — Open alternatives

- **Date:** 2026-12-22
- **Status:** accepted for tagged declarations and the interpretation of bare `MATCH` labels
- **Decision:** A tagged list is closed by default. `OPEN TYPE` and `OR ANY` express the same permission to add alternatives. Every guarantee on a known alternative still applies. `ANY` is a descriptor, so it adds no kernel construct or matchable tag.
- **Matching:** A sketch can use untyped descriptions. A bare label matching a declared tag selects it. On a closed type, flag an unknown bare identifier. When refining a type, check that each branch still matches the intended cases. On an open type, [read an undeclared bare label](../SPECIFICATION.md#tags-and-descriptions) as prose by default. Context may establish an additional tag. Clarify ambiguity that affects the required behaviour.
- **Meaning of openness:** More alternatives may arrive, whether the author is still refining the list or others can add kinds later. In general, read an open type as work in progress that may change rapidly. `UNRESOLVED` can mark the list itself as unfinished.
- **Reasoning:** Authors can add or remove `OR ANY` during refinement without erasing known alternatives. The declaration controls openness wherever the type is used. Relaxing the check on undeclared labels is deliberate. It supports progressive refinement and relies on the judgement of human and model readers.
- **Not decided here:** The reading of an undeclared label with `BINDS` is a recommendation on the [open agenda](#open-design-agenda).
- **Affects:** Specification on [open alternatives](../SPECIFICATION.md#open-alternatives) and [branch labels](../SPECIFICATION.md#tags-and-descriptions), [glossary](../GLOSSARY.md), [example checklist](../EXAMPLES.md#consistency-checklist), [call notation](proposals/call-notation.md#tagged-values-and-patterns) and the [editor integrations](../editors/README.md).
- **Decided by:** The author.

## Change discipline

Record consequential decisions with their rationale and adoption status. Update examples when semantics change, but do not use an example alone as proof that a feature is adopted. Review language changes by meaningful distinction, composability, cognitive cost and language ownership. Preserve author choice about abstraction and document purpose. No release milestones or implementation commitments are implied by this agenda.
