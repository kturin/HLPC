# HLPC glossary

*v0.2.1 · Draft quick reference*

This glossary gives a one-line meaning for each construct in the draft. It is a lookup aid, not a source of semantics. [SPECIFICATION.md](SPECIFICATION.md) and [EXTENSIONS.md](EXTENSIONS.md) are authoritative. If this file disagrees with them, they win, and the disagreement should be fixed here. [DESIGN-STATUS.md](DESIGN-STATUS.md) records which meanings are accepted and which are still proposals.

When a construct is added, removed or changes meaning, update this file in the same change.

## Kernel constructs (52 candidates)

Status of every row: candidate kernel construct in this draft, not a final reserved word.

### Structure

| Construct | Meaning |
|---|---|
| `MODULE` | Groups related intent inside a named boundary. |
| `DEFINE` | Describes a reusable concept and its contract. Experimental. |
| `TYPE` | Describes the shape or possible alternatives of a value. |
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
| `WHEN` | Reacts to an occurrence. Leading `WHEN` is a lasting handler; trailing `WHEN` on `START` runs once. |
| `CHANGES` | Detects a transition between distinct values. |
| `BECOMES` | Detects entry into a condition or named state. |

### Execution

| Construct | Meaning |
|---|---|
| `START` | Begins work without waiting for its outcome. |
| `AWAIT` | Holds the current continuation until a dependency is satisfied. |
| `CANCEL` | Invalidates logical work within a stated scope. Does not undo external effects. |
| `FINISHES` | Observes the terminal outcome of work: success, failure or cancellation. |
| `FINALLY` | Defines cleanup that runs on termination. |
| `ATOMIC` | Makes a transition indivisible to observers within a stated boundary. Not rollback. |

### Control flow

| Construct | Meaning |
|---|---|
| `IF` | Evaluates a condition at the current point. |
| `OTHERWISE` | Fallback branch or value. |
| `MATCH` | Selects the applicable pattern or outcome. |
| `WHILE` | Repeats, or limits applicability, while a condition holds. |
| `UNTIL` | Names the condition that ends a behaviour or a wait. |
| `FOR EACH` | Applies behaviour to each member of a collection or each emission. |
| `STOP` | Ends the current operation or block without a result. |
| `CONTINUE` | Skips the rest of the current iteration. |
| `RETURN` | Completes an operation with a value or outcome. |
| `RETURNS` | Declares the possible results of an operation. |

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
| `ANY OF`, `ALL OF`, `NONE OF`, `FIRST OF` | Combination over a group of conditions or dependencies. |
| `WHERE` | Narrows or qualifies a reference. |
| `AS` | Names a value or an invocation, for example `START upload(file) AS attempt`. |
| `WITH` | Attaches a policy or an outcome, for example `WITH Latest` or `FINISHES WITH failure(error)`. |
| `FROM`, `TO` | Source and target, for example `CHANGES TO value`. |
| `ON` | Attaches a condition or handler, for example `ON FAILURE`. Outcome semantics are open. |
| `ONLY IF`, `UNLESS` | Conditional applicability. |

## Reusable vocabulary (extensions, PascalCase)

These are not kernel constructs. Their notation, such as `WITH Latest`, is a working choice. See [EXTENSIONS.md](EXTENSIONS.md).

| Name | Meaning |
|---|---|
| `Latest` | New accepted work supersedes unfinished earlier work, which cannot publish. |
| `First` | Ignores overlapping attempts while one accepted invocation is unfinished. |
| `Queue` | Runs accepted work in acceptance order, without overlap. |
| `Parallel` | Lets independent invocations overlap. |
| `Share` | Reuses equivalent work that is already in progress. |
| `Debounce(duration)` | Delays starting until input has been quiet for the duration. |
| `Throttle(duration)` | Limits how often work starts. |
| `Timeout(duration)` | Bounds waiting or execution at a stated boundary. |
| `Retry` | Repeats specified unsuccessful outcomes under a bounded policy. |
| `Cache(duration)` | Reuses earlier results while they remain valid. |
| `Idempotent(key)` | Repeated effects with the same identity have the effect of one. |
| `Durable` | Survives the stated kinds of failure. |
| `Transaction` | A reusable consistency abstraction with separately stated guarantees. |
| `Monitor`, `Scenario` | Predefined extension concepts for observation and hypothetical test cases. |

## Words used in the corpus but not yet in the specification's lists

These appear in examples or other documents but are not in the kernel table or the connector list of SPECIFICATION.md section 2.1. Their status needs a decision.

| Word | Where it appears | Note |
|---|---|---|
| `WITHIN` | `ATOMIC WITHIN`, `Transaction WITHIN` | EXTENSIONS.md calls it working notation. |
| `OVER` | `PREFER ... OVER ...` in SPECIFICATION.md section 8 and preferences in the greenhouse and door examples | Proposed comparison connector for preferences. |
