# HLPC glossary

*v0.2.3 · Draft quick reference*

This glossary gives a one-line meaning for each construct in the draft. It is a lookup aid, not a source of semantics. [SPECIFICATION.md](SPECIFICATION.md), the [extension guide](EXTENSION-GUIDE.md) and the [library references](libraries/README.md) take precedence over this glossary. [DESIGN-STATUS.md](design/DESIGN-STATUS.md) records which meanings are accepted and which are still proposals.

When a construct is added, removed or changes meaning, update this file in the same change.

## Kernel constructs

Status of every row: candidate kernel construct in this draft, not a final reserved word.

### Structure

| Construct | Meaning |
|---|---|
| `MODULE` | Groups related intent inside a named boundary. |
| `DEFINE` | Describes a reusable concept and its contract. Experimental. |
| `TYPE` | Describes the shape or possible alternatives of a value. A list of alternatives is closed unless [marked as open](SPECIFICATION.md#open-alternatives). |
| `EXTERNAL` | Names a dependency outside the current boundary. |
| `LIFETIME` | States how long state, handlers and operations live. |
| `PER` | Gives state, a policy or a guarantee an independent scope for each key. |

### Values

| Construct | Meaning |
|---|---|
| `CONST` | Declares an immutable value or binding. |
| `STATE` | Declares mutable state that persists within its lifetime. |
| `LET` | Captures a local value at one point of execution. |
| `SET` | Updates a mutable value. |
| `DERIVE` | Declares a lasting relationship between values. |

### Operations

| Construct | Meaning |
|---|---|
| `COMPUTE` | Deterministic computation with no relevant observable effects or hidden reads. |
| `READ` | Obtains information without relevant observable change. |
| `ACTION` | May cause observable effects. |
| `SYNC` | Completes within the initiating execution before control continues. |
| `ASYNC` | Completion may be observed separately from initiation. Says nothing about effects. |

### Reactivity

| Construct | Meaning |
|---|---|
| `EVENT` | A discrete occurrence, optionally with a payload. |
| `STREAM` | A sequence of emissions over time. |
| `EMIT` | Produces an event or a stream value. |
| `WHEN` | A leading handler can react repeatedly during its lifetime. A trailing condition on `START` allows at most one start. |
| `CHANGES` | Detects a transition between distinct values. |
| `BECOMES` | Detects entry into a condition or named state. |

### Execution

| Construct | Meaning |
|---|---|
| `START` | Requests work without waiting for its outcome. A condition or policy can delay or prevent its start. |
| `AWAIT` | Holds the current continuation until a dependency is satisfied. |
| `CANCEL` | Invalidates logical work within a stated scope. Does not undo external effects. |
| `FINISHES` | Marks success, failure or cancellation of accepted work, even cancellation before the body starts. [A late wait is satisfied immediately](SPECIFICATION.md#62-temporal-dependencies). A newly active handler gets no replay. |
| `FINALLY` | Defines cleanup that runs on termination. |
| `ATOMIC` | Makes a transition indivisible to covered observers, including reactions through derived values. [Nested blocks preserve outer guarantees](SPECIFICATION.md#7-atomicity-and-state-transitions). |

### Control flow

| Construct | Meaning |
|---|---|
| `IF` | Evaluates a condition at the current point. |
| `OTHERWISE` | Fallback branch or value. |
| `MATCH` | Selects an applicable [pattern or outcome](SPECIFICATION.md#tags-and-descriptions). On a closed type, flag an undeclared bare label. On an open type, read it as prose unless context identifies a tag. [`tag MATCH`](SPECIFICATION.md#nested-patterns) continues matching against the selected tag's single payload. |
| `WHILE` | Repeats, or limits applicability, while a condition holds. |
| `UNTIL` | Names the condition that ends a behaviour or a wait. |
| `FOR EACH` | Applies behaviour to each member of a collection or each emission. |
| `STOP` | Ends the current operation or block without a result. |
| `CONTINUE` | Skips the rest of the current iteration. |
| `RETURN` | Completes an operation with a value or outcome. |
| `RETURNS` | Declares possible results inline or by naming a `TYPE`. For example, `RETURNS reading` reuses the [greenhouse](examples/greenhouse.hlpc) reading alternatives. |

### Time

| Construct | Meaning |
|---|---|
| `BEFORE` | States temporal precedence. |
| `AFTER` | States succession or delay. |
| `EVERY` | States periodic behaviour. |

### Contracts

| Construct | Meaning |
|---|---|
| `REQUIRE` | A mandatory condition or prerequisite. Does not say how violations are handled. |
| `GUARANTEE` | An obligation the component must fulfil, including postconditions. |
| `INVARIANT` | A property that holds throughout a stated observation scope. |
| `FORBID` | Explicitly excludes a behaviour or state. |

### Intent and knowledge

| Construct | Meaning |
|---|---|
| `VIBE` | [Unrefined intent](SPECIFICATION.md#12-vibe) that guides interpretation wherever it appears. |
| `ASSUME` | A proposition relied on, which still needs validation. |
| `PREFER` | A desirable but optional choice. |
| `UNSPECIFIED` | A decision deliberately delegated, within the other constraints. |
| `UNRESOLVED` | A decision that has not been made yet. |
| `NOT GUARANTEED` | Consumers must not rely on this property. |
| `CONSEQUENCE` | Something claimed to follow from the rest of the intent. Not a separate obligation. |
| `OPTIMIZE` | An optimization goal or permitted strategy, below mandatory guarantees. |

## Connectors (working, not counted in the kernel)

| Connector | Meaning |
|---|---|
| `AND`, `OR`, `NOT` | Logical combination. |
| `OPEN`, `ANY` | [Openness descriptors](SPECIFICATION.md#open-alternatives). `OPEN TYPE` and `OR ANY` mark a type as work in progress. More alternatives may arrive, while every declared tag keeps its payload requirements. |
| `ANY OF`, `ALL OF`, `NONE OF`, `FIRST OF` | Combination over a group of conditions or dependencies. |
| `WHERE` | Narrows or qualifies a reference. |
| `AS` | Names a value or invocation, as in `START upload(file) AS attempt`. In a definition, [`AS` can indicate the recommended usage category](EXTENSION-GUIDE.md#1-language-ownership), as in `DEFINE Latest AS invocation-policy`. |
| `WITH` | [Read the expression on the left](SPECIFICATION.md#reading-with). A call or declaration takes an extension (`WITH Latest`, `WITH Durable`). A tag takes a payload (`deny WITH revoked`). The phrase `FINISHES WITH cancelled` selects an outcome. |
| `TAKES` | Declares positional inputs or named groups for an operation, module or extension. See [declarations and calls](SPECIFICATION.md#declarations-and-calls). |
| `USING` | Supplies extension arguments, as in `WITH Debounce USING 300ms`. |
| `CARRIES` | Declares the data associated with an event, stream emission or tagged alternative. In a tagged declaration, commas separate payload fields. `OR` ends the field list and introduces another alternative or the openness descriptor `ANY`. In `invoice CARRIES amount, currency OR ANY`, `ANY` allows other alternatives. An invoice still requires both fields. |
| `SENDS` | Supplies the payload of an emission, as in `EMIT edited SENDS current-text`. |
| `RECEIVES` | Binds incoming data to local names. In `WHEN edited RECEIVES text`, the handler can use `text`. Use `IF` for filtering. |
| `BINDS` | Extracts a matched payload into local names in a `MATCH` branch or a `FINISHES WITH` handler. In `deny BINDS why`, the branch can use `why` for the supplied reason. |
| `FROM`, `TO` | Source and target, for example `CHANGES TO value`. |
| `ON` | Attaches a condition or handler, for example `ON FAILURE`. Outcome semantics are open. |
| `ONLY IF`, `UNLESS` | Conditional applicability. |

## Reusable vocabulary (extensions, PascalCase)

A **built-in library** is a collection of ordinary extensions supplied with HLPC. Projects may substitute their own definitions. The [Standard Library](libraries/STANDARD.md) covers invocation policies, state and effect contracts, monitors and scenarios.

These are not kernel constructs. Attach a policy with `WITH Latest` or supply arguments with `WITH Debounce USING 300ms`. See [EXTENSION-GUIDE.md](EXTENSION-GUIDE.md).

| Name | Meaning |
|---|---|
| `Latest` | Accepted work supersedes earlier unfinished work in the same scope. [With Debounce](libraries/STANDARD.md#when-does-a-new-search-supersede-the-old-one) and no other admission rule, acceptance occurs at submission. |
| `First` | Ignores overlapping attempts while one accepted invocation is unfinished. |
| `Queue` | Runs accepted work in acceptance order, without overlap. |
| `Parallel` | Lets independent invocations overlap. |
| `Share` | Reuses equivalent work that is already in progress. |
| `Debounce` | Delays the body until input has been quiet for the duration. With `Latest` and no other admission rule, acceptance happens before the wait. |
| `Throttle` | Limits how often work starts. |
| `Timeout` | Bounds waiting or execution at a stated boundary. |
| `Retry` | Repeats specified unsuccessful outcomes under a bounded policy. |
| `Cache` | Reuses earlier results while they remain valid. |
| `Idempotent` | [Repeated invocations](libraries/STANDARD.md#idempotent) with the same logical key cannot duplicate declared effects. |
| `Durable` | [Committed state](libraries/STANDARD.md#durable) survives process termination and machine restart. |
| `DurableTransaction` | [Checkout contract](EXTENSION-GUIDE.md#3-persistence-repeatability-and-transactions) for all-or-nothing durable changes, serialization of declared conflicts and restart durability. |
| `Monitor` | [Observes behaviour](libraries/STANDARD.md#monitor) without altering it. |
| `Scenario` | [Describes hypothetical steps](libraries/STANDARD.md#scenario) and expected observations without affecting the live system. |

The [UI](libraries/UI.md) and [SQL](libraries/SQL.md) libraries propose these domain definitions.

| Name | Meaning |
|---|---|
| `Input` | Accepts edits into a local value or reports them to the owner of bound content. |
| `Panel` | Presents its current content while visible. |
| `Alert` | Communicates a condition while visible. |
| `Button` | Reports activation while visible and enabled. |
| `RadioButton` | Represents one option in a group with at most one selection. |
| `Checkbox` | Toggles a choice and can display a mixed state. |
| `Select` | Tracks a single option and clears the selection if that option disappears. |
| `Query`, `ResultSet` | A read and its successful result, which may contain zero rows. |
| `Insert`, `Update`, `Delete` | Add, change or remove rows within a transaction. |
| `Transaction` | Groups database changes for an all-or-nothing commit in the SQL draft. |
| `Commit`, `RecoverCommit` | Request a commit or look up its outcome using the transaction identity. |

## Words used in the corpus but not yet in the specification's lists

The following readings explain current examples. Each entry marks the author decision still pending. Neither word belongs to the [kernel or working connector list](SPECIFICATION.md#2-candidate-semantic-kernel).

### WITHIN

**Pending author decision.** Should `WITHIN` be a shared connector? Must its target be a declared name, or may the reader infer the boundary from a description? How does the author specify who or what belongs to it?

**Working assumption.** Read the phrase after the word as the boundary for the preceding construct. The construct supplies the promise.

- In `ATOMIC WITHIN scoreboard`, the [quiz](examples/live-scoreboard.hlpc) includes the display and reactive handlers. They cannot observe a partial correction, even when an inner block finishes. [D22](design/DESIGN-STATUS.md#d22--atomic-observations-and-effects) settles the protection once the observers are known. It leaves the method of identifying them open.
- In `DurableTransaction WITHIN checkout-storage`, the [checkout](examples/payment-checkout.hlpc) groups order, reservation and outbox changes under the [project transaction contract](EXTENSION-GUIDE.md#3-persistence-repeatability-and-transactions). The extension supplies durability and serialization of declared conflicts. Naming the boundary alone gives no such guarantees and cannot reverse a payment provider's actions.

Where membership matters, name the affected observers or resources explicitly. Compare `PER folder`, which groups competing export jobs, with `ATOMIC WITHIN folder`, which describes what folder observers may see during settlement.

### OVER

**Pending author decision.** Should `OVER` be a comparison connector in a preference, or should the comparison remain ordinary prose? How should a reader handle competing preferences if their relative priority matters?

**Working assumption.** In `PREFER first-choice OVER alternative`, favour the first choice when both are available and compatible with mandatory constraints. The alternative remains permitted. The comparison supplies no ranking for other choices, numerical weight or rule for breaking ties.

The [door controller](examples/building-access-control.hlpc) favours a fresh answer over cached rules. Its fallback can use an eligible cached entry when the authority times out. A known revocation still prevents a grant. The [greenhouse](examples/greenhouse.hlpc) favours suitable outside air over running the heater. That preference alone imposes no duty to heat.

Context matters. In the [draft recovery brief](USAGE.md#from-vibe-to-a-proposal), `START OVER sounds scary` is informal text about a label. It expresses no preference comparison.
