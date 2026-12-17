# Example corpus

Each file expresses a separate intent. The examples range from sketches to detailed algorithms and safeguards. Where policies appear, they use the draft's provisional PascalCase notation.

## Software

| Example | What it tests | Important limits |
|---|---|---|
| [Login](examples/login.hlpc) | Original motivation: events, derived validation, guarded async actions | Not a complete authentication/security design |
| [Reverse geocoding](examples/reverse-geocoding.hlpc) | Reactive input, latest-only results, debounce and invalidation | Explicit shared scope; provider details delegated |
| [HLPC highlighter](examples/highlighter.hlpc) | Lower-level parsing algorithms mixed with prose and guarantees | Tolerant structure, not a complete grammar |
| [Intent editor](examples/intent-editor.hlpc) | Parallel analysis/review/save concerns, streams, snapshots, version checks | Unresolved conflict UI and recovery details |
| [Browser JavaScript event loop](examples/javascript-event-loop.hlpc) | Explanatory intent, task/microtask sequencing and host boundaries | Simplified browser model, not normative HTML/ECMAScript specification |
| [Marketplace checkout](examples/payment-checkout.hlpc) | Multi-provider payments, refresh, duplicate submissions, durable identity, external outcomes and scenarios | Design sketch, not a production/payment compliance specification |
| [Three-way settings merge](examples/three-way-merge.hlpc) | Pure computation with local scratch maps, explicit conflicts and a distinction between deletion and a stored empty value | Independent scalar settings only. Conflict resolution belongs to the caller. |
| [Greenhouse control](examples/greenhouse.hlpc) | Outcome model with FINISHES, a push safety stream against a pull irrigation scan, an irreversible action with guaranteed cleanup, sensor fail-safe direction and policy scope | One greenhouse, two zones. Plant physiology, control algorithm and hardware delegated. Stream backpressure and reading order unresolved. |
| [Building access control](examples/building-access-control.hlpc) | Time-dependent admission, stale credentials, cancellation and physical effects | One door. Audit failure, conflicting emergency requirements and clock drift need decisions before implementation. |

## Beyond software

| Example | What it tests | Important limits |
|---|---|---|
| [Ragù alla Bolognese](examples/ragu-bolognese-recipe.hlpc) | A minimum simmer time, sensory judgement and the moment dinner can be announced | One cook and one batch. The clock alone cannot tell you when the meat is tender. |
| [Playground relay](examples/relay-race.hlpc) | Events, permission to run and recovery after a dropped baton | House rules for one team. The referee supplies events in order. |

Try changing one detail in each story. If the meat is tender after 90 minutes, may the cook add milk? If the baton falls just after a completed lap, must anyone repeat that lap? Both answers are no. The recipe preserves a minimum duration, while the relay preserves progress through an interruption.

## Why these examples matter

Login distinguishes one-off effects from persistent relationships. Reverse geocoding demonstrates that stale publication must be prevented even during debounce and invalid input. The highlighter tests whether HLPC can describe its own tooling without requiring all documents to be formally parseable. The editor demonstrates several independent concurrency policies in one module. The event loop is evidence that HLPC can describe existing behaviour rather than prescribe new behaviour. Checkout demonstrates that a local scheduling policy cannot replace a system-wide correctness guarantee.

The payment example conservatively prevents new attempts while an earlier outcome is unknown. A timeout, browser refresh or cancellation request is not proof of no charge. Provider status contracts, durable submission identities, inventory coordination, independent confirmation and idempotent fulfillment must be implemented and validated before making the example's guarantees real. The example uses generic provider profiles rather than claiming that any specific provider offers a method in every market.

## Consistency checklist

Run through this list whenever an example, the specification or the extensions change. It is written so that a script can later automate most of it.

1. Each language keyword or phrase (excluding acronyms in contextual prose) is a kernel construct or a connector in [SPECIFICATION.md](SPECIFICATION.md), or is listed in [GLOSSARY.md](GLOSSARY.md) under words that still need a decision.
2. No removed construct is used. Check [design status](DESIGN-STATUS.md) for accepted decisions and open proposals.
3. Every PascalCase name is defined locally, described in [EXTENSIONS.md](EXTENSIONS.md) or clear from its domain context. Spell out any behaviour that affects a guarantee.
4. Every operation that is called is declared in the example, or is clearly an external or ordinary operation whose meaning is obvious from its name.
5. The causal chain is complete with respect to the example's purpose: follow each trigger to its observable outcome and distinguish public entry points from accidentally unused operations.
6. Each operation's effect contract matches its body: a `COMPUTE` does not read mutable state or cause effects, and a `READ` does not cause relevant effects.
7. Every policy (`WITH ...`) states or implies its scope (`PER ...`) where more than one trigger site could share it.
8. Every `GUARANTEE` can follow from the described behaviour and its stated assumptions. If it cannot, the gap is marked with `ASSUME`, `UNRESOLVED` or a note.
9. The table row for the example in this file still describes what the example tests and its limits.

## Expected review practice

Read an example first for intent, then for internal consistency. Ask which details are deliberately delegated and which need refinement. Do not treat an omitted detail as a language defect automatically; distinguish incomplete application design from incomplete language semantics. If a guarantee cannot follow from the described environment, flag the gap rather than assuming it holds.
