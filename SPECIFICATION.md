# HLPC draft language reference

**v0.2.3 · Semantic reference, not a mandatory formal grammar**

This document describes a working interpretation of HLPC. The operation family, separation of domain vocabulary, and main consolidation decisions are endorsed. Detailed semantics below are provisional where not already settled. Normative-sounding sentences define the proposed interpretation of this draft, not a released standard. An HLPC document need not use any particular subset of these constructs.

## 1. Notation and boundaries

| Form | Working convention |
|---|---|
| `UPPERCASE` | Language-owned construct or grammatical connector outside `VIBE` prose |
| `PascalCase` | User-defined or reusable extension concept |
| `kebab-case` | Application identifier: operation, property, event, module |
| `lowercase prose` | Contextual expression or informal description |
| `# comment` | Commentary outside intended operational semantics |
| Indentation | Nested scope or continuation of a statement |
| `operation(args)` | Operation call. Use `refresh()` even with no arguments. A bare name can refer to an operation without calling it. |
| `object.property` | Reference to a member of an abstraction |

Use familiar numbers, durations, quoted strings, tuples, collection literals and comparison operators. Do not require syntactic detail that adds no meaning. Lowercase words such as `is`, `exists`, `pending`, `none` or `success` may be ordinary contextual expressions or values; they are not uppercase reserved constructs merely by appearing frequently.

### 1.1 Formality is local

```hlpc
SYNC COMPUTE is-valid-location TAKES location
    RETURN location exists AND latitude is between -90 and 90
        AND longitude is between -180 and 180

ASYNC READ reverse-geocode TAKES location
    RETURN a human-readable address for location
```

The first declaration combines structured logic with contextual expressions. The second delegates an entire algorithm. Both are legitimate. The semantics of `RETURN` do not turn an informal description into a formal algorithm. Unknown prose is not a syntax error. Escaping, general prose boundaries, line continuation and operator precedence remain open. A reader must flag material ambiguity in a commitment.

### 1.2 VIBE

`VIBE` marks unrefined intent. It can appear anywhere, including at the document root, inside a definition or between statements. A whole document can consist of a single `VIBE`.

```hlpc
VIBE
    Let me pick up where I left off.
    START OVER sounds scary. Will I lose my work?
```

A passage can also begin on the marker line and continue below it.

```hlpc
Button resume
    VIBE I want to feel sure I am opening the right draft.
        SHOW PREVIEW might be a reassuring label.
    DERIVE enabled = a saved draft is available
```

Everything after the marker on its line and all following lines indented more deeply than the marker are prose. Blank lines may separate paragraphs. The first nonblank line at the marker’s indentation or shallower ends the passage. Even a line beginning with `START` inside that block carries no instruction. In the button example, `DERIVE` is a separate statement.

Readers infer the subject from context. Placement is a clue. If the subject remains unclear, a reader may set the passage aside and should ideally explain what was unclear. Where the subject is clear, use the passage to interpret choices and raise questions. It creates no obligation by itself and cannot override an explicit contract.

Refinement normally replaces the original wording. Carry forward the meaning, including open questions, and keep the original words when they matter, for example as interface copy, a research quotation or an explanation of a still-open question. See [a worked refinement](USAGE.md#from-vibe-to-a-proposal).

## 2. Candidate semantic kernel

The inventory below describes the working kernel. Compound constructs appear under their full names. Connectors, library policies and domain concepts have separate roles. The vocabulary remains provisional.

### Structure

| Construct | Intended meaning |
|---|---|
| `MODULE` | Group related intent in a named boundary. |
| `DEFINE` | Describe a reusable concept and its semantic contract; experimental. |
| `TYPE` | Describe a value's shape or possible alternatives. A list of alternatives can be [closed or open](#open-alternatives). |
| `EXTERNAL` | Identify a dependency outside the current boundary. |
| `LIFETIME` | Specify temporal ownership of state, handlers and operations. |
| `PER` | Scope state, a policy or a guarantee independently by a key. |

### Values

| Construct | Intended meaning |
|---|---|
| `CONST` | Declare an immutable value or binding. |
| `STATE` | Declare mutable state persistent within its lifetime. |
| `LET` | Capture a local value at an execution point. |
| `SET` | Update a mutable value. |
| `DERIVE` | Establish a persistent relationship between values. |

### Operations

| Construct | Intended meaning |
|---|---|
| `COMPUTE` | Deterministic, effect-free computation relative to its boundary. |
| `READ` | Obtain information without relevant observable mutation. |
| `ACTION` | Operation permitted to cause observable effects. |
| `SYNC` | Synchronous completion contract. |
| `ASYNC` | Asynchronous completion contract, independent of effects. |

### Reactivity

| Construct | Intended meaning |
|---|---|
| `EVENT` | Discrete occurrence with optional payload. |
| `STREAM` | Sequence of emissions over time. |
| `EMIT` | Produce an event or stream value. |
| `WHEN` | React to an occurrence, with lifetime determined by context. |
| `CHANGES` | Detect a transition between distinct values. |
| `BECOMES` | Detect entry into a condition or named state. |

### Execution

| Construct | Intended meaning |
|---|---|
| `START` | Request work without awaiting its outcome. A condition or policy may defer or prevent initiation. |
| `AWAIT` | Hold the current continuation until a temporal dependency is satisfied. |
| `CANCEL` | Invalidate logical work within a stated scope. |
| `FINISHES` | Observe a terminal logical outcome. |
| `FINALLY` | Define cleanup associated with termination. |
| `ATOMIC` | Establish observable indivisibility within a stated boundary. |

### Control flow

| Construct | Intended meaning |
|---|---|
| `IF` | Evaluate a condition at the current execution point. |
| `OTHERWISE` | Fallback branch or value. |
| `MATCH` | Select an applicable pattern or outcome. |
| `WHILE` | Repeat or maintain applicability while a condition holds. |
| `UNTIL` | Establish a condition terminating a behaviour or wait. |
| `FOR EACH` | Apply behaviour to successive collection members or emissions. |
| `STOP` | Terminate the current operation or execution block without a result. |
| `CONTINUE` | Skip the rest of the current iteration. |
| `RETURN` | Complete an operation with a value or outcome. |
| `RETURNS` | Declare a result contract. |

### Time

| Construct | Intended meaning |
|---|---|
| `BEFORE` | Establish temporal precedence. |
| `AFTER` | Establish succession or delay. |
| `EVERY` | Establish periodic behaviour. |

### Contracts

| Construct | Intended meaning |
|---|---|
| `REQUIRE` | Establish a mandatory condition or prerequisite. |
| `GUARANTEE` | Impose a behavioural obligation on the specified component. |
| `INVARIANT` | Require a property to hold throughout a defined observation scope. |
| `FORBID` | Explicitly exclude a behaviour or state. |

### Intent and knowledge

| Construct | Intended meaning |
|---|---|
| `VIBE` | Express unrefined intent that guides interpretation without imposing a commitment. |
| `ASSUME` | Identify a proposition relied on, subject to validation. |
| `PREFER` | Express a desirable but nonmandatory choice. |
| `UNSPECIFIED` | Explicitly delegate a decision within other constraints. |
| `UNRESOLVED` | Identify a decision that has not been made. |
| `NOT GUARANTEED` | Establish that consumers must not rely on a property. |
| `CONSEQUENCE` | Assert something intended to follow from expressed behaviour. |
| `OPTIMIZE` | Express an optimization objective or permissible strategy. |

### 2.1 Grammatical composition (working)

`AND`, `OR`, `NOT`, `ANY OF`, `ALL OF`, `NONE OF`, `FIRST OF`, `WHERE`, `AS`, `TAKES`, `USING`, `CARRIES`, `SENDS`, `RECEIVES`, `BINDS`, `WITH`, `FROM`, `TO`, `ON`, `ONLY IF`, `UNLESS` are useful connectors, not separate fundamental behavioural concepts. Equality, membership and ranges may be expressed through familiar mathematical notation or readable prose. Connectors with natural-language overlap are contextual; a full grammar is not yet fixed. `ON FAILURE` is an illustrative outcome-handler form, with exact exceptional-outcome semantics open.

`OPEN` and `ANY` describe [open alternatives](#open-alternatives) in declarations.

The examples also use [`WITHIN`](GLOSSARY.md#within) to indicate a boundary and [`OVER`](GLOSSARY.md#over) to compare preferences. Their readings are working assumptions pending an author decision on connector status.

#### Declarations and calls

Use `TAKES` to declare inputs to an operation, module or parameterized extension. A declaration with no inputs needs only its name. In structured notation, parentheses attached to a name always indicate a call. Standalone parentheses still group arithmetic, composite values and dependencies. A call inside a declaration remains a call.

```hlpc
ACTION create-user
    TAKES username
    TAKES {email, language}
    register(username, email, language)

create-user("john", {language: polish, email: address})
```

The inline form `ACTION create-user TAKES username, {email, language}` declares the same inputs. Commas separate positional parameters. A braced group occupies one position and takes a mapping whose fields may appear in any order. `DEFINE Debounce AS invocation-policy TAKES duration` declares an extension parameter. Apply it with `WITH Debounce USING 300ms`. See [call notation](design/proposals/call-notation.md) for worked comparisons.

#### Reading WITH

To distinguish an extension from a [tagged value](design/DESIGN-STATUS.md#d27--tagged-values-and-pattern-matching), read what precedes `WITH`.

| What comes before `WITH`? | Example | What the reader should infer |
|---|---|---|
| A call or declaration | `START search(query) WITH Latest PER panel` | Apply the named extension to the work. On state, `STATE orders = [] WITH Durable` attaches a persistence contract. |
| A tag in a value expression | `RETURN deny WITH revoked` | Build a value tagged `deny` whose reason is `revoked`. Here `revoked` supplies data. Constructing the denial invokes no operation. |

The extension's PascalCase name is a useful clue. The role of the expression to the left determines the reading. If a call with a policy supplies a payload, give its result a name first.

```hlpc
LET reason = AWAIT lookup-reason(badge)
    WITH Timeout USING 5s
RETURN deny WITH reason
```

`FINISHES WITH` is an existing outcome selector. In `WHEN attempt FINISHES WITH cancelled`, the handler selects an observed cancellation. It neither requests cancellation nor constructs a new outcome. A completion handler can bind the selected payload just like a `MATCH` branch. In `WHEN upload-attempt FINISHES WITH success BINDS result`, only success triggers the handler and `result` is local to it.

In a tagged `TYPE` or `RETURNS` declaration, `OR` introduces another alternative or the openness descriptor `ANY`. Commas after `CARRIES` separate fields of the current alternative. For example, `RETURNS rendered CARRIES document OR busy` gives only `rendered` a payload. If the payload itself has alternatives, name them separately.

```hlpc
TYPE reason = timeout OR refused
TYPE result = failed CARRIES reason OR succeeded
```

For a declaration such as `TYPE verdict = grant OR deny CARRIES reason`, `CARRIES` describes the data a denial contains. In a `MATCH` branch, `deny BINDS why` selects a denial and makes its reason available locally as `why`. The name can differ from the declared field. The `grant` branch needs no binding. See the [worked example](design/proposals/call-notation.md#tagged-values-and-patterns).

#### Open alternatives

A tagged declaration lists all permitted alternatives by default. To allow additional alternatives, write `OPEN TYPE` or include `OR ANY`. These declarations have the same meaning under [D34](design/DESIGN-STATUS.md#d34--open-alternatives).

```hlpc
OPEN TYPE document = invoice CARRIES amount, currency OR receipt
```

```hlpc
TYPE document = invoice CARRIES amount, currency OR receipt OR ANY
```

A new kind of document such as `report` is permitted. Every `invoice` still requires both `amount` and `currency`. An invoice missing its currency violates the declaration. `ANY` describes openness and introduces no tag of its own.

Read an open type as work in progress. More alternatives may arrive, either because the author is still refining the list or because others can add kinds later. Expect the type to change, perhaps often. To point out that the list itself is unfinished, add an `UNRESOLVED` statement.

```hlpc
OPEN TYPE document = invoice CARRIES amount, currency OR receipt
UNRESOLVED which other kinds of document we accept
```

Start with `OPEN TYPE document` or `TYPE document = ANY` when no alternatives are known. As the design develops, keep the known tags and their guarantees visible. Remove the openness descriptor when the list is complete, then check whether existing uses still fit. A type may also remain open indefinitely.

Use `OPEN` before `TYPE`. For inline results, put `OR ANY` in the list of alternatives, as in `RETURNS found CARRIES address OR missing OR ANY`. A `MATCH` that handles only the named tags can still encounter another alternative. Use `OTHERWISE` when those cases share a response. Openness also affects how to read an undeclared label in a branch. See [tags and descriptions](#tags-and-descriptions).

## 3. Boundaries, ownership and values

```hlpc
MODULE checkout-session TAKES checkout-id
LIFETIME browser-session
EXTERNAL checkout-server
TYPE quote = (id, total, currency)
CONST refresh-interval = 3s
STATE checkout = none
STATE submitting = false
DERIVE can-submit = checkout exists AND NOT submitting
```

A module is a semantic grouping, not a deployment unit or runtime class. Lifetimes may be lexical, logical or environmental. `PER` establishes independent keys, not a particular storage mechanism. State persistence across a process or machine failure is an additional contract, not implied by `STATE`.

```hlpc
LET snapshot = capture-snapshot()
SET revision = revision + 1
DERIVE dirty = revision != saved-revision
```

`LET` captures a value; `SET` changes one; `DERIVE` declares a continuously applicable relationship without specifying when or how it is evaluated. Whether a captured object is copied, referenced or immutable is not inferred when that distinction matters. `CONST` deep immutability and reference aliasing are open. Local mutable temporaries can be declared with `STATE` or explicitly described; the exact lexical rules are open. A derived property is not independently writable in this draft. Cyclic dependencies require explicit resolution or a diagnostic.

## 4. Operations: effects and time

Choose the effect contract and timing independently. For example, a calculation can finish asynchronously and still depend only on its inputs and fixed context.

| Contract | May read state that can change? | May cause observable effects? | Same inputs and fixed context |
|---|---|---|---|
| `COMPUTE` | No | No | Same declared outcome |
| `READ` | Yes | No, within the relevant boundary | The outcome may vary |
| `ACTION` | Yes | Yes, but effects are optional | The outcome may vary |

With `SYNC`, the operation finishes in the initiating execution before control proceeds. With `ASYNC`, the caller can observe completion separately from initiation. The operation may finish immediately. It need not run in parallel, use a worker or keep the caller responsive. Omitting the modifier leaves timing open unless the context specifies it. These modifiers describe observable behaviour. Each implementation language can use its own calling conventions.

```hlpc
SYNC COMPUTE calculate-total TAKES items
    RETURN sum of item totals

SYNC READ capture-cart
    RETURN atomic snapshot of shopping-cart

ASYNC READ fetch-cart TAKES id
    RETURN AWAIT storage.read(id)

SYNC ACTION replace-cart TAKES items
    SET shopping-cart = items

ASYNC ACTION persist-cart TAKES cart
    RETURN AWAIT storage.write(cart)
```

Purity concerns externally observable semantics, not the use of local mutation. A `COMPUTE` may use local scratch structures. It may not read mutable environmental state or cause relevant effects through a nested call. A `READ` may consult mutable state; incidental logging, quota consumption or cache updates are only outside its contract if explicitly irrelevant to the abstraction. If those effects matter, expose them or use `ACTION`. Computations with hidden clocks or randomness are not deterministic unless these inputs are supplied or the intent states a different contract.

`RETURNS` declares possible results. It can describe them inline or refer to a named `TYPE`. `RETURN` supplies an actual result.

```hlpc
TYPE reading = plausible CARRIES value OR implausible CARRIES raw OR sensor-unavailable

ASYNC READ read-zone-moisture TAKES zone
    RETURNS reading
    RETURN AWAIT soil-sensor.read(zone)
```

In the [greenhouse](examples/greenhouse.hlpc), `RETURNS reading` gives callers the alternatives above. They match `plausible BINDS value` directly. The type name adds no enclosing tag.

Domain outcomes such as invalid credentials are distinct from transport errors, unexpected failure and cancellation. A contract should identify which distinctions matter. The complete outcome algebra remains open.

## 5. Control, relationships and events

```hlpc
IF credentials-valid
    START authenticate(credentials)
OTHERWISE
    show-invalid-credentials()

MATCH result
    found BINDS address: SET current-address = address
    not-found: SET current-address = none
    OTHERWISE: display-failure(result)

WHILE queue is not empty
    LET item = queue.remove-first()
    process(item)
```

Ordinary collection and domain operations are expressed as named calls. A block `WHILE` repeats; a temporal modifier `WHILE` limits applicability. Neither implies polling, automatic yielding or cancellation of already running operations. `UNTIL` terminates the indicated behaviour; whether a loop tests before its first iteration is a remaining grammar question when not obvious.

#### Tags and descriptions

A branch can describe a pattern in prose. In the [highlighter](examples/highlighter.hlpc), `newline` and `comment marker outside string` both describe text at the cursor. Neither introduces a local name. A sketch may deliberately leave the subject untyped, then add a type as the design develops.

A bare label is a single identifier directly before the colon, such as `newline` or `sensor-unavailable`. How to read it depends on the type of the matched value.

| Type of the matched value | Bare label | Reading |
|---|---|---|
| Open or closed | Declared tag | Select that alternative. |
| Closed | Undeclared | Flag the label for clarification. In a match on `grant OR deny`, `denny` may be a typo. |
| [Open](#open-alternatives) | Undeclared | Read it as a description by default. Context can establish that it names an additional tag. The branch alone does not declare one. |
| Not declared | Any | Infer the meaning from the surrounding intent. |

To flag a label, point it out to the author and ask what it means. Opening a type deliberately relaxes this check to allow [progressive refinement](#10-progressive-refinement-and-conformance). On `grant OR deny OR ANY`, an undeclared label alone gives no reason to flag it. Still flag likely typos. For example, `denny: refuse-access()` resembles `deny` and the action suggests the same intent. Closing the type restores the check for every undeclared bare label.

The following fragment matches an undeclared label on an open type.

```hlpc
OPEN TYPE document = invoice CARRIES amount, currency OR receipt

# Here item is a document.
MATCH item
    suspicious: flag-for-review(item)
    OTHERWISE: archive(item)
```

By default, a suspicious invoice qualifies for review. If the sender's protocol defines `suspicious` as a distinct tag, the branch selects that tag instead. An item tagged `invoice` then goes to the fallback even if it looks suspicious.

A sketch may leave the distinction open. If the readings lead to different behaviour that matters, ask the author to clarify. To make the property explicit, write `document showing signs of fraud`. To make the tag explicit, add it to the type. When opening or closing a type or adding a tag, check whether each branch still means what the author intended.

**Recommendation, pending the author's decision.** On an open type, read an undeclared label followed by `BINDS` as a tag that has not been declared yet. Consider `report BINDS total: show(total)` in the match above. `BINDS` extracts a payload, and a description has none to extract. The branch shows that the author expects a `report` with data, while the type is still catching up. Ask what `report` carries only when that matters, and add the tag to the type as the design settles. The branch alone still declares nothing. On a closed type, flag the label as usual.

The [open agenda](design/DESIGN-STATUS.md#open-design-agenda) tracks the role of `IF` before the colon and the choice between overlapping patterns.

#### Nested patterns

Under [D28](design/DESIGN-STATUS.md#d28--nested-pattern-matching), `tag MATCH` selects the outer tag and continues matching against its single payload. The indented branches inspect that payload. A sibling at the outer indentation still matches the original value.

```hlpc
MATCH result
    agreed MATCH
        present BINDS value: SET merged[key] = value
        absent: CONTINUE
    conflict BINDS b, l, r: SET conflicts[key] = (base = b, left = l, right = r)
```

In the [settings merge loop](examples/three-way-merge.hlpc), `present WITH none` stores `none`. Only `absent` skips the key. Prefer the compact form when the intermediate value needs no name. [Explicit binding followed by another match](design/proposals/call-notation.md#nested-patterns) remains valid. When a tag carries several fields, bind them explicitly before matching a particular field.

### 5.1 Pull and push

`STATE`, `DERIVE`, `COMPUTE` and `READ` express values and their relationships. A value can be inspected whenever needed. `EVENT`, `STREAM`, `EMIT` and `WHEN` express occurrences and their consequences. A state may persist; an event is an occurrence, not a boolean latch. An event does not imply replay or buffering.

```hlpc
EVENT location-selected CARRIES location
STREAM gps-positions CARRIES location
STATE location = none
DERIVE location-valid = is-valid-location(location)

WHEN location-selected RECEIVES value
    SET location = value

WHEN gps-positions RECEIVES value
    EMIT location-selected SENDS value

WHEN location CHANGES
    START resolve-address(location)
```

```mermaid
flowchart TD
    accTitle: When a location selection starts a lookup
    accDescr: The selection handler sets location. Only a distinct change in location triggers the lookup, even if the old and new locations are both valid.
    sample["GPS handler emits a selection"] --> store["Selection handler sets location"]
    store --> changed{"Did location change?"}
    changed -->|Yes| lookup["Start address lookup"]
    changed -->|No| skip["No new lookup"]
    classDef step fill:#e6efff,stroke:#365ebb,color:#20394c
    classDef decision fill:#fff0cd,stroke:#ae6a09,color:#20394c
    classDef outcome fill:#d6f4ea,stroke:#087461,color:#20394c
    class sample,store step
    class changed decision
    class lookup,skip outcome
```

Moving between valid locations starts a lookup even though `location-valid` stays true. Selecting the same location again can trigger the selection handler without triggering a lookup.

`CARRIES` declares a payload. `SENDS` supplies its values and `RECEIVES` binds them to local names. Use `IF` to filter after binding, as in `WHEN access-decided RECEIVES badge, outcome IF outcome is grant`. Events and individual stream emissions admit positional values and named mappings. A signal without data needs no payload clause. In the [stylus example](examples/stylus-stream.hlpc), a handler receives a whole sample before `MATCH` inspects its tag.

`WHEN value CHANGES` observes a distinct transition; `WHEN condition BECOMES true` observes a false-to-true transition. For observers covered by an [atomic transition](#7-atomicity-and-state-transitions), compare its endpoints. Initial delivery, equality, event order, buffering and reentrancy are not implied. `FOR EACH value emitted by stream` is a working prose composition for stream consumption. Backpressure, replay, error and completion policies must be specified when relevant.

## 6. Temporal and concurrent behaviour

### 6.1 Starting versus awaiting

```hlpc
START synchronize()
LET result = AWAIT synchronize()
START synchronize() AFTER 5s
START synchronize() WHEN connected BECOMES true

WHEN connected BECOMES true
    START synchronize()

EVERY 30s WHILE connected
    START synchronize()
```

For a known asynchronous call, use `START` or `AWAIT` when the waiting choice matters. Flag an ambiguous bare call. A synchronous call can stand alone. Unspecified timing remains open. See [D26](design/DESIGN-STATUS.md#d26--recognizing-calls-and-data-flow).

Working distinction: a leading `WHEN` establishes a handler active for its declared lifetime; a trailing `WHEN` on `START` registers a one-shot deferred invocation. A handler can run again; a registered invocation runs at most once. Argument capture, clock origin, simultaneous triggers and precise periodic scheduling remain open. No implicit overlap policy is assumed by this draft. `START` alone leaves acceptance time open. A [Standard Library combination](#64-invocation-policies) can specify when acceptance occurs.

### 6.2 Temporal dependencies

| Expression | Working meaning |
|---|---|
| `AWAIT operation(args)` | Initiate and await the operation's outcome. |
| `AWAIT event` | Await a subsequent occurrence; no implicit replay. |
| `AWAIT UNTIL condition` | Proceed when the condition is true, immediately if already true. |
| `AWAIT 500ms` | Proceed no earlier than the indicated elapsed duration. |
| `AWAIT ALL OF (...)` | Await all specified dependencies. |
| `AWAIT ANY OF (...)` | Await at least one dependency; losing work is not implicitly cancelled. |
| `AWAIT invocation FINISHES` | Wait for the identified accepted invocation to finish. Already finished work satisfies the wait immediately. |

Under [D21](design/DESIGN-STATUS.md#d21--waiting-for-identified-work), a wait on a valid reference to an accepted invocation cannot miss completion, even if it happens while the wait is being established. Each waiter can observe the same completion. Immediate satisfaction removes the dependency. Scheduling determines when the continuation runs.

`AWAIT` constrains a continuation, not a physical thread. Blocking or nonblocking execution, fairness, time accuracy and cancellation propagation are independent promises. Race handling between registering an event wait and event delivery is not yet defined.

### 6.3 Completion, cancellation and cleanup

`FINISHES` covers success, failure and cancellation of an accepted logical invocation. An accepted invocation can finish cancelled before its body starts. While the invocation remains valid and identifiable, observers can determine whether it finished and, if so, whether it succeeded, failed or was cancelled. Result values, error details and external resources have their own retention contracts. A successful build can remain identifiable after its artifact expires.

Suppose `upload-attempt` identifies an accepted upload and the reference stays valid.

| Observer | Active when the upload finishes | Activated later |
|---|---|---|
| `AWAIT upload-attempt FINISHES` | Completion satisfies the wait. | The wait is satisfied immediately. |
| `WHEN upload-attempt FINISHES` | Completion triggers the handler. | The handler misses this completion. |

State when a handler becomes active if timing matters. In this example, the handlers are active at acceptance and the matching handler can access the result or error. Textual order alone guarantees neither.

```hlpc
START upload(file) AS upload-attempt

WHEN upload-attempt FINISHES WITH success BINDS result
    display-result(result)

WHEN upload-attempt FINISHES WITH failure BINDS error
    display-error(error)

WHEN upload-attempt FINISHES WITH cancelled
    display-cancelled()
```

`CANCEL` invalidates ordinary future continuation/publication within its stated scope. It does not automatically terminate physical work, roll back already committed state, revoke an external request or reverse payment. A business cancellation is a domain action. `FINALLY` expresses termination cleanup; exact cleanup rights after cancellation need refinement. Until then, explicitly constrain cleanup to invocation-owned resources and forbid stale updates to shared state when necessary.

### 6.4 Invocation policies

Policies describe acceptance, ordering, overlap, timing, reuse and identity. The [Standard Library timeline](libraries/STANDARD.md#what-happens-when-b-and-c-arrive-while-a-is-running) compares overlapping requests under different policies. Policies are separate from the operation's own effect and timing contract. The draft provisionally uses extension notation for policies.

```hlpc
WHEN search-input CHANGES
    START search(search-input)
        WITH Latest
        WITH Debounce USING 300ms
        PER search-session
```

Under [D20](design/DESIGN-STATUS.md#d20--early-acceptance-for-latest-with-debounce), the standard `Latest` and `Debounce` on this call accept the search at submission when there are no other admission constraints. Previous unfinished searches in the same scope immediately lose permission to publish. The body waits for quiet. To keep earlier work eligible during the wait, [debounce the submission operation instead](libraries/STANDARD.md#delayed-acceptance).

`PER` names the grouping key. Name the shared scope when multiple trigger sites must cooperate. General composition order and identity rules remain experimental.

## 7. Atomicity and state transitions

```hlpc
ATOMIC WITHIN editor-session
    SET text = new-text
    SET revision = revision + 1
```

`ATOMIC` makes a transition indivisible to the observers covered by its boundary. These include reactive handlers. An inner atomic block cannot weaken any enclosing guarantee. An observer covered by the outer boundary cannot observe a partial transition when the inner block completes, even if the blocks name different boundaries.

For each covered observer, `CHANGES` and `BECOMES` compare the values immediately before and after the atomic transition. This applies through the entire chain of `DERIVE` relationships. An intermediate value alone cannot trigger an observable reaction. Implementations may compute intermediate values or defer evaluation as long as they respect dependencies, including reads inside the block. Separate completed transitions remain distinct. Delivery, buffering and ordering require their own contracts.

Flag a potential conflict when an observable effect could compromise that guarantee. Check what a covered observer could learn from `EMIT` or an ordinary operation such as sending a message. Even deferred delivery can expose an intermediate value captured earlier. Identify the effect and the observer, then clarify the contract if compatibility is uncertain. Atomicity alone neither forbids all effects nor automatically defers publication.

Rollback, durability, distributed transactions and isolation mechanisms require separate commitments. Specify conflicting operations and failure outcomes when material. `Transaction` is a reusable extension. See [D22](design/DESIGN-STATUS.md#d22--atomic-observations-and-effects) and [reviewing effects](USAGE.md#reviewing-an-atomic-transition).

## 8. Contracts, intent and incomplete knowledge

The keyword tells the reader how to treat the statement. Its content can still require judgement.

```hlpc
# Count the suggestions to check this promise.
GUARANTEE the list contains at most ten suggestions

# Agree on what makes a suggestion relevant before testing this one.
GUARANTEE every suggestion is relevant to the query
```

Both promises are mandatory. A [`VIBE` passage](#12-vibe) about helpful suggestions would guide interpretation without making either promise.

```hlpc
ASYNC ACTION withdraw TAKES account, amount
    REQUIRE amount > 0
    GUARANTEE balance decreases by amount ON successful completion
    INVARIANT account.balance >= 0
    FORBID duplicate debits for same withdrawal identity
```

`REQUIRE` inside an operation is normally a prerequisite imposed on caller/environment; in a module it may state a mandatory system or design condition. This is contextual in the draft. It does not automatically specify how violations are handled. `IF invalid-input ...` defines a response; a prerequisite alone does not. `GUARANTEE` specifies a property the component must supply, including postconditions and temporal obligations. `INVARIANT` is a persistent property over its declared observation scope; `FORBID` explicitly prohibits a state or behaviour. State the boundary and any environmental assumptions on which a guarantee depends.

Safety (nothing prohibited happens) and liveness (something required eventually happens) are distinct. A liveness claim requires appropriate assumptions about availability, termination and fairness.

```hlpc
ASSUME provider eventually becomes available
PREFER cached results OVER external reads
UNSPECIFIED cache data structure
UNRESOLVED whether stale results may be shown offline
NOT GUARANTEED ordering between independent requests
OPTIMIZE for frequent small edits
    ONLY IF incremental result equals full analysis
CONSEQUENCE continuous input may postpone a debounced lookup
```

`NOT GUARANTEED` neither prohibits a behaviour nor delegates a choice: it denies the consumer a reliance right. `CONSEQUENCE` is an assertion intended to follow from other intent, not an additional independent obligation. An agent may challenge it. `OPTIMIZE` may express a goal or permissible strategy, subordinate to mandatory guarantees. `UNSPECIFIED` delegates; `UNRESOLVED` demands a decision when the gap materially affects a requested implementation. Silence is neither automatically delegated freedom nor automatically an error.

## 9. Semantic ownership

HLPC supplies [built-in libraries](libraries/README.md) as ordinary extensions. Project authors have the same expressive capabilities and may substitute their own definitions. See the [ownership examples](EXTENSION-GUIDE.md#1-language-ownership) for the distinction between core constructs, application calls and extensions.

Prefer ordinary calls for ordinary operations. Use a reusable concept for domain vocabulary; use standardized policies where shared behavioural interpretation is beneficial. Add kernel semantics only when existing constructs cannot express the distinction equally clearly.

The draft proposes `DEFINE` for extension definitions. The [recommended practice](design/DESIGN-STATUS.md#d23--indicating-an-extension-category-with-as) is to include `AS` when the category helps the reader. The interpretation model remains under design.

## 10. Progressive refinement and conformance

The same operation can be expressed as a prose outcome, a contract, a detailed algorithm or a mixture. Refinement should preserve prior commitments unless the author explicitly revises them. Two implementations are equivalent **with respect to** a stated intent and abstraction boundary if their relevant observable behaviour satisfies those commitments. They need not be identical or behave equivalently outside those commitments.

An HLPC document can be valid as an expression of intent without being complete, implementable, decidable or internally fully resolved. Tooling may check recognized structural or semantic claims, flag contradictions and identify missing detail; it must not pretend that every natural-language expression can be checked formally. No runtime or compiler conformance is defined here.

See [DESIGN-STATUS.md](design/DESIGN-STATUS.md) for unresolved semantics and [EXAMPLES.md](EXAMPLES.md) for stress tests.
