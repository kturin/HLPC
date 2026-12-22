# Example corpus

Each file expresses a separate intent. The examples range from sketches to detailed algorithms and safeguards. See [call notation](design/proposals/call-notation.md) for declarations, invocations and payloads.

## Software

| Example | What it tests | Important limits |
|---|---|---|
| [Login](examples/login.hlpc) | Original motivation: events, derived validation, guarded async actions | Not a complete authentication/security design |
| [Reverse geocoding](examples/reverse-geocoding.hlpc) | Reactive input, latest-only results, debounce and invalidation | Explicit shared scope; provider details delegated |
| [Search acceptance](examples/search-acceptance.hlpc) | Compare debouncing the search with debouncing its submission. Check what appears and which search finishes cancelled. | Prompt handlers, captured text and successful provider responses. Timer ties remain open. |
| [Queued exports](examples/queued-exports.hlpc) | [Does an export keep its place during a retry?](design/proposals/policy-composition.md) Cancellation while queued, waiting or rendering | One session, two attempts at most. Settlement includes event publication. Subscriber processing may follow later. |
| [Instant build](examples/instant-build.hlpc) | A late wait sees completion. A tab with only the request ID can read the stored outcome after missing the notification. | Session-local history. Abandoning a result leaves external work free to finish. |
| [Live scoreboard](examples/live-scoreboard.hlpc) | A nested credit temporarily reaches a milestone. Only a later bonus triggers the celebration. | The display and handlers share a boundary. Ordered announcements are a local requirement. |
| [Waveform preview](examples/waveform-preview.hlpc) | Share a render across panels while keeping permission to display it separate. | Immutable audio revision. Last-viewer cancellation left open. |
| [Palette history](examples/palette-history.hlpc) | Undo an invisible change to linked swatches, then edit again to reveal the difference. | Serial edits, single-level undo. |
| [Stylus stream](examples/stylus-stream.hlpc) | A slow brush may skip interior samples but must finish each accepted stroke. | Single pen. A full buffer can refuse a stroke before it starts. |
| [Draft recovery](USAGE.md#from-vibe-to-a-proposal) (in the usage guide) | Refine a standalone `VIBE` into a proposed guarantee and open questions | The author still decides what to adopt |
| [Undo archive](examples/undo-archive.hlpc) | Work in progress with standalone and inline `VIBE`. A stale timer or tap must leave the latest offer alone. | One local inbox. Timer argument capture is explicit here and [open in general](SPECIFICATION.md#61-starting-versus-awaiting). The five-second delay is provisional. |
| [HLPC highlighter](examples/highlighter.hlpc) | Lower-level parsing mixed with prose, including keywords inside `VIBE` | Tolerant structure, not a complete grammar |
| [Intent editor](examples/intent-editor.hlpc) | Parallel analysis/review/save concerns, streams, snapshots, version checks | Unresolved conflict UI and recovery details |
| [Browser JavaScript event loop](examples/javascript-event-loop.hlpc) | Explanatory intent, task/microtask sequencing and host boundaries | Simplified browser model, not normative HTML/ECMAScript specification |
| [Marketplace checkout](examples/payment-checkout.hlpc) | Multi-provider payments, refresh, duplicate submissions, durable identity, external outcomes and scenarios | Design sketch, not a production/payment compliance specification |
| [Three-way settings merge](examples/three-way-merge.hlpc) | Pure computation with local scratch maps, explicit conflicts and a distinction between deletion and a stored empty value | Independent scalar settings only. Conflict resolution belongs to the caller. |
| [Greenhouse control](examples/greenhouse.hlpc) | Active completion handlers, a safety stream and a periodic irrigation scan | Cleanup is required before pump reuse. [Accounting at completion](design/proposals/cancellation.md) remains under review. Stream backpressure and reading order are open. |
| [Building access control](examples/building-access-control.hlpc) | Time-dependent admission, stale credentials, cancellation and physical effects | One door. Audit failure, conflicting emergency requirements and clock drift need decisions before implementation. |

## Beyond software

| Example | What it tests | Important limits |
|---|---|---|
| [Ragù alla Bolognese](examples/ragu-bolognese-recipe.hlpc) | A minimum simmer time, sensory judgement and the moment dinner can be announced | One cook and one batch. The clock alone cannot tell you when the meat is tender. |
| [Playground relay](examples/relay-race.hlpc) | Events, permission to run and recovery after a dropped baton | House rules for one team. The referee supplies events in order. |
| [Blind tea tasting](examples/blind-tasting.hlpc) | Does a card marked before the call but delivered afterwards count? | House rules use witnessed deposit. Prize eligibility remains open. |

Try changing one detail in each story. If the meat is tender after 90 minutes, may the cook add milk? If the baton falls just after a completed lap, must anyone repeat that lap? Both answers are no. The recipe preserves a minimum duration, while the relay preserves progress through an interruption.

## Why these examples matter

The [observation experiments](design/proposals/observation-boundaries.md) compare what the draft already promises with the local rules in these examples. Try removing a local guarantee and asking what the next observer can still infer.

Try [Undo archive](examples/undo-archive.hlpc) with two messages. Archive A, then B. When A's timer fires, B's offer must remain visible. In a separate run, archive A, undo it and archive A again. Comparing message identifiers alone would let the first timer dismiss the second offer. A fresh ticket distinguishes the two actions. The opening `VIBE` explains why undo matters, while the guarantees say which outcomes to check.

Login distinguishes one-off effects from persistent relationships. Reverse geocoding demonstrates that stale publication must be prevented even during debounce and invalid input. The highlighter tests whether HLPC can describe its own tooling without requiring all documents to be formally parseable. The editor demonstrates several independent concurrency policies in one module. The event loop is evidence that HLPC can describe existing behaviour rather than prescribe new behaviour. Checkout demonstrates that a local scheduling policy cannot replace a system-wide correctness guarantee.

The payment example forbids new attempts while an earlier outcome is unknown. The [interrupted checkout proposal](design/proposals/unresolved-submissions.md) tests whether the client could still enable Pay too early. A timeout, browser refresh or cancellation request cannot establish that no charge occurred. Provider status contracts, durable submission identities, inventory coordination, independent confirmation and idempotent fulfillment must be implemented and validated before making the example's guarantees real. The example uses generic provider profiles.

### Can an old lookup enable retry?

In [reverse geocoding](examples/reverse-geocoding.hlpc), lookup A is pending. The handler for new coordinates B has just advanced the revision, cleared the result and set the status to `idle`. No other input arrives. Try each row separately, 100 ms into B's 300 ms delay.

| B | What A's provider returns | Required observation |
|---|---|---|
| Valid | An address | The address stays absent and the status stays `idle`. |
| Valid | An ordinary outcome that would take the `OTHERWISE` branch | Retry stays disabled. A stale `failure` would enable it for B. |
| Invalid | Either outcome | The status stays `idle`. Even after the delay, B must never set `pending` or call the provider. |

Checking the address alone misses the second case. The derived address filters old revisions, but the retry button reads the status. The atomic check after `AWAIT` protects the result and status updates. These cases use returned values and leave open how a timeout reaches the caller.

Now let a current lookup fail and enable retry. Suppose two click handlers pass the enabled check before either retry sets `pending`. The first starts a provider call. The second then submits a retry that supersedes the first. Both carry the same revision, so the revision check alone would let a late success from the first overwrite the second's state. The supersession guarantee forbids that write. An implementation that serializes the handlers through the first `pending` update avoids this race.

The [standard combination](libraries/STANDARD.md#when-does-a-new-search-supersede-the-old-one) invalidates older searches at submission. The map goes further by requiring invalidation at input change, even if the handler runs late.

## Consistency checklist

Run through this list whenever an example, the specification or the extensions change. Run `python tools/check_examples.py` for vocabulary, notation, naming, effect and policy checks, version labels, agreement between the specification and glossary and links. Review the remaining questions by hand, especially whether each guarantee follows from the sketch.

1. Each language keyword or phrase (excluding acronyms in contextual prose) is a kernel construct or a connector in [SPECIFICATION.md](SPECIFICATION.md), or has a [documented working assumption pending an author decision](GLOSSARY.md#words-used-in-the-corpus-but-not-yet-in-the-specifications-lists).
2. No removed construct is used. Check [design status](design/DESIGN-STATUS.md) for accepted decisions and open proposals.
3. Every PascalCase name is defined locally, described in the [extension guide](EXTENSION-GUIDE.md) or a [library](libraries/README.md), or clear from its domain context. Spell out any behaviour that affects a guarantee.
4. Reserve `name(...)` for calls, including `name()`. Check [parameter, payload and pattern roles](design/proposals/call-notation.md) in both code and inline text. Compare each bare `MATCH` label with the declared alternatives and [flag an undeclared label on a closed type](SPECIFICATION.md#tags-and-descriptions). Every operation that is called is declared in the example, or is clearly an external or ordinary operation whose meaning is obvious from its name.
5. The causal chain is complete with respect to the example's purpose: follow each trigger to its observable outcome and distinguish public entry points from accidentally unused operations.
6. Each operation's effect contract matches its body: a `COMPUTE` does not read mutable state or cause effects, and a `READ` does not cause relevant effects.
7. Every policy (`WITH ...`) states or implies its scope (`PER ...`) where more than one trigger site could share it.
8. Every `GUARANTEE` can follow from the described behaviour and its stated assumptions. If it cannot, the gap is marked with `ASSUME`, `UNRESOLVED` or a note. For a late observer, distinguish a wait on identified work from an event subscription. Check whether a result or resource must still be available. For atomic blocks, follow derived reactions and external effects through nested transitions. Identify what each observer could learn and which delivery guarantees are local.
9. The table row for the example in this file still describes what the example tests and its limits.

## Expected review practice

Read an example first for intent, then for internal consistency. Ask which details are deliberately delegated and which need refinement. Do not treat an omitted detail as a language defect automatically; distinguish incomplete application design from incomplete language semantics. If a guarantee cannot follow from the described environment, flag the gap rather than assuming it holds.
