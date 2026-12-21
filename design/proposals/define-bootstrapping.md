# How does the extension vocabulary bootstrap itself?

**Open proposal for the extension model.** [EXTENSION-GUIDE.md](../../EXTENSION-GUIDE.md)
section 6 opens with the question: "How are extension categories and context
semantics themselves introduced? Is some trusted interpretation necessary to
bootstrap them?" This note audits a selection of `DEFINE` sketches,
classifies what each one needs in order to be interpreted, and proposes a
minimal bootstrap answer for review. It proposes defaults, not adopted
semantics. [SPECIFICATION.md](../../SPECIFICATION.md#9-semantic-ownership) already
says the interpretation model is under design; this note is one candidate to
review.

## The bootstrap gap, stated concretely

Three commitments in the current documents form a loop:

1. `DEFINE` is a kernel construct ([SPECIFICATION.md](../../SPECIFICATION.md)
   section 2, Structure group), but its exact interpretation model is "under
   design" (section 9), and it "is not yet a class system, macro system or
   formal metaprogramming facility" ([EXTENSION-GUIDE.md](../../EXTENSION-GUIDE.md)
   section 1).
2. The Standard Library sketches policies in HLPC, including
   `DEFINE First AS invocation-policy` and the `Latest`, `Queue` and
   `Debounce` sketches in [Standard Library](../../libraries/STANDARD.md#definition-sketches).
3. Those sketches depend on an interpretation context that HLPC does not
   define. The Standard Library says so directly: "The `invocation-policy`
   interpretation context, admission and start event vocabulary still need
   definition."

So the in-language definitions rely on out-of-language context names. To
interpret the sketches you need the contexts; to define the contexts you need
definitions; the question is where the chain stops and what stands at the
bottom.

## What each existing sketch needs to be interpreted

The audit predates the expanded [library drafts](../../libraries/README.md). The
"interpretation need" column says what a reader or tool must already understand
before the sketch means anything.

| Sketch | Location | Kind | Interpretation need |
|---|---|---|---|
| `Button` | [UI library](../../libraries/UI.md#button) and [instance](../../EXTENSION-GUIDE.md#2-domain-abstractions) | Object definition | State, activation and the click event, with instance properties bound by `DERIVE` |
| `HttpEndpoint` | EXTENSION-GUIDE.md section 2 | Object definition | Same object model plus a `GUARANTEE` over request/response |
| `Durable` | EXTENSION-GUIDE.md section 3 | Attached contract | Attaches to a `STATE` declaration (`WITH Durable`) |
| `Idempotent(key)` | EXTENSION-GUIDE.md section 3 | Attached contract | Attaches to an `ACTION` declaration (`WITH Idempotent(...)`) |
| `DurableTransaction` | EXTENSION-GUIDE.md section 3 | Block extension | Encloses statements (`WITHIN`); the block semantics are "working notation" |
| `First`, `Latest`, `Queue`, `Debounce` | the Standard Library | Invocation policies | An `invocation-policy` context: admission events ("invocation is attempted", "is accepted"), start events, a scope key, an "unfinished" predicate |
| `Monitor` | EXTENSION-GUIDE.md section 5 | Interpretation context | Observations are assertions, not instructions; "observation does not alter observed behaviour" |
| `Scenario` | EXTENSION-GUIDE.md section 5 | Interpretation context | `given:`/`steps:`/`expect:` are hypothetical, not live operations |
| `DoorLock` | [building-access-control.hlpc](../../examples/building-access-control.hlpc) in the door lock declaration | Object definition | Full object model: `STATE`, `EVENT`, `SYNC ACTION`, `GUARANTEE`, `NOT GUARANTEED`, `UNSPECIFIED`; instantiated as `DoorLock lock` |

The sketches fall into five kinds: object definitions, attached contracts,
block extensions, invocation policies and interpretation contexts. The
bootstrap question is clearest for policies, monitors and scenarios. Other
sketches also depend on working conventions. For example, `WITH` is a
connector and [`WITHIN` remains open](../../GLOSSARY.md#words-used-in-the-corpus-but-not-yet-in-the-specifications-lists).
Neither belongs to the kernel inventory.

## Three bootstrap options

### Option 1: a trusted kernel floor for contexts

A small fixed set of interpretation contexts is recognized by the reader and
tooling convention rather than defined in HLPC. The floor would be
`invocation-policy`, `monitor` and `scenario`. Definitions stay in-language;
the interpretation of the three context names lives outside the language.

- Cost: the trusted base cannot itself be expressed in HLPC, so part of the
  semantics is always "trust the reader".
- Benefit: no infinite regress, and it matches section 9's statement that the
  interpretation model is under design.

### Option 2: self-describing contexts on a kernel floor (proposed leaning)

`DEFINE` may define interpretation contexts too, as long as the definition uses
only kernel constructs. The policy sketches already almost do this: their
bodies use `WHEN`, `INVARIANT`, `CANCEL`, `GUARANTEE` and `START`, all kernel.
One gap is the meaning of the events and conditions they use ("invocation
is attempted", "invocation is accepted", "waiting queue is not empty").

The proposal: a context definition may introduce informal event vocabulary, but
the definition must declare that vocabulary as context-local, for example by
listing the informal terms in the definition block. Tooling then follows the
[extension guide](../../EXTENSION-GUIDE.md#5-alternative-interpretation-contexts)
by reporting uncertainty about unfamiliar contexts. Under this proposal it
would also report undeclared terms used as context events. Declaring a name
alone still leaves its meaning to be specified.

- Cost: definitions carry a declared-vocabulary list that readers must honor.
- Benefit: the kernel constructs (`WHEN`, `INVARIANT`, `CANCEL`, `GUARANTEE`,
  `PER`, `START`) are the fixed point; everything above them is expressed in
  HLPC and can be checked for undeclared terms. This preserves section 6's
  suggested answer that an extension must not silently alter a kernel keyword's meaning,
  and section 10's rule that tooling must not pretend informal expressions are
  formally checkable.

### Option 3: convention only

Context names are naming conventions that human readers understand, with no
interpretation commitment and no tooling report. This is the weakest option:
it conflicts with section 5's tooling sentence and leaves the policy sketches
permanently uninterpretable by any agreed reading.

### The proposed leaning, stated plainly

Option 2 with a kernel floor: the kernel constructs are the trusted base;
contexts are defined in HLPC on top of that base; context-local event
vocabulary is declared inside the definition; tooling reports anything outside
the declared vocabulary as an uncertainty and never silently interprets it. The
proposal uses the kernel inventory in SPECIFICATION.md section 2 as its base.
The [extension guide](../../EXTENSION-GUIDE.md#6-open-extension-questions)
suggests forbidding silent changes to kernel meanings. That question remains
open. D15 lets projects replace library definitions.

## What this proposal does not decide

- Parameters, properties, local state, defaults and derived bindings stay open
  (EXTENSION-GUIDE.md section 6, third bullet). The `Idempotent(key)` and
  `Debounce(duration)` sketches need parameter binding, but this note does not
  propose it.
- Cross-module name resolution and versioning stay open (section 6, second
  bullet).
- Whether block extensions can constrain enclosed statements stays open
  (section 6, fourth bullet); `DurableTransaction WITHIN` remains working notation.
- The policy-composition algebra stays open (section 6, fifth bullet); see
  [policy-composition.md](policy-composition.md) for the acceptance-versus-
  initiation experiments.
- No example, document or kernel vocabulary is edited by this note.

## Question for review

1. Is a trusted kernel floor (Option 1 or 2) acceptable, or does the author
   want contexts to be fully self-describing with no floor at all?
2. Should context-local event vocabulary be declared inside the definition
   (making undeclared terms a tooling report), or left informal?
3. Does `DoorLock` — a full object definition instantiated in the same file —
   confirm that object-model definitions need no bootstrap beyond the kernel
   `STATE`/`EVENT`/`ACTION` vocabulary?
4. Should the Standard Library policy sketches be marked as using
   context-local event vocabulary, or rewritten to kernel-only terms?
