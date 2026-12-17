# Example corpus

Each file is an independent expression of intent, not an executable program. These examples use the draft's provisional PascalCase policy syntax, do not assume a universal runtime and deliberately omit implementation machinery. They range from initial sketches to more detailed algorithms and safeguards.

| Example | What it tests | Important limits |
|---|---|---|
| [Login](examples/login.hlpc) | Original motivation: events, derived validation, guarded async actions | Not a complete authentication/security design |
| [Reverse geocoding](examples/reverse-geocoding.hlpc) | Reactive input, latest-only results, debounce and invalidation | Explicit shared scope; provider details delegated |
| [HLPC highlighter](examples/highlighter.hlpc) | Lower-level parsing algorithms mixed with prose and guarantees | Tolerant structure, not a complete grammar |
| [Intent editor](examples/intent-editor.hlpc) | Parallel analysis/review/save concerns, streams, snapshots, version checks | Unresolved conflict UI and recovery details |
| [Browser JavaScript event loop](examples/javascript-event-loop.hlpc) | Explanatory intent, task/microtask sequencing and host boundaries | Simplified browser model, not normative HTML/ECMAScript specification |
| [Marketplace checkout](examples/payment-checkout.hlpc) | Multi-provider payments, refresh, duplicate submissions, durable identity, external outcomes and scenarios | Design sketch, not a production/payment compliance specification |

## Why these examples matter

Login distinguishes one-off effects from persistent relationships. Reverse geocoding demonstrates that stale publication must be prevented even during debounce and invalid input. The highlighter tests whether HLPC can describe its own tooling without requiring all documents to be formally parseable. The editor demonstrates several independent concurrency policies in one module. The event loop is evidence that HLPC can describe existing behaviour rather than prescribe new behaviour. Checkout demonstrates that a local scheduling policy cannot replace a system-wide correctness guarantee.

The payment example conservatively prevents new attempts while an earlier outcome is unknown. A timeout, browser refresh or cancellation request is not proof of no charge. Provider status contracts, durable submission identities, inventory coordination, independent confirmation and idempotent fulfillment must be implemented and validated before making the example's guarantees real. The example uses generic provider profiles rather than claiming that any specific provider offers a method in every market.

## Expected review practice

Read an example first for intent, then for internal consistency. Ask which details are deliberately delegated and which need refinement. Do not treat an omitted detail as a language defect automatically; distinguish incomplete application design from incomplete language semantics. If a guarantee cannot follow from the described environment, flag the gap rather than assuming it holds.
