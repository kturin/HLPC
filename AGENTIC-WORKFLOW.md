# Working with HLPC: humans, agents and tools

*v0.2.1 · Draft*

For a guide you can reference from another project's skill, see [Using HLPC in another project](USAGE.md). It covers activation, version selection and the scope of authorized work.

## 1. A possible workflow, not a requirement

![Agentic workflow](diagrams/workflow.svg)

HLPC may be used for a one-off conversation, a design review or a persistent intent artifact associated with a codebase. The latter is particularly interesting for agentic development:

1. Human and agent express a design at the useful level of precision.
2. A review identifies contradictions, uncertainty, unintended effects and missing decisions.
3. An implementation agent translates the relevant intent into the target stack, preserving existing decisions and contracts.
4. A testing or review agent derives independent scenarios and checks relevant observable behaviour against the intent rather than copying the implementation's assumptions.
5. Changes to implementation and intent are reconciled. A change in desired behaviour is an intent revision, not an unannounced side effect of refactoring.

The specification is not assumed to be complete. An agent should distinguish a question that blocks requested work from a choice that is safely delegated. It can propose a decision, label its assumptions and produce a partial result where appropriate. It should not claim formal verification from a natural-language review.

## 2. Progressive refinement

The same declaration can be refined within one notation:

```hlpc
ASYNC READ reverse-geocode(location)
    RETURN a human-readable address
```

```hlpc
ASYNC READ reverse-geocode(location)
    REQUIRE valid geographic coordinates
    RETURNS found(address), not-found, unavailable
    WITH Timeout(5s)
```

```hlpc
ASYNC READ reverse-geocode(location)
    REQUIRE valid geographic coordinates
    LET response = AWAIT geo-api.resolve(location)
        WITH Timeout(5s)
        WITH Retry(transient-network-failure, up to 2 retries)
    RETURN normalize-response(response)
    GUARANTEE only the requested location is disclosed
```

These fragments represent successive proposed commitments; changing the outcomes or timeout is an intent revision, not just a formatting change. The agent need not expose the HTTP client, framework, error type, dependency injection or caching mechanism unless they become part of the intent.

## 3. Reviewing intent

A review should ask:

- Are the relevant effects visible? Does a computation depend on an undeclared clock, random source or shared mutable state?
- Are concurrency policies scoped correctly? Can older work publish after supersession? Can a local guard be bypassed by another device or process?
- Are cancellation, timeout, failure and external outcome being conflated?
- Is a mandatory property actually supported by the described operation and its environmental assumptions?
- Are informal portions recognizable? Do unresolved decisions block the requested implementation?
- Is a proposed abstraction hiding a consequential difference rather than incidental machinery?

Review may derive scenarios from guarantees. It should not turn exploratory intent into mandatory requirements without author approval.

## 4. Tooling direction

An editor can provide considerable value without compiling HLPC. The proposed highlighter is fault-tolerant and context-aware. It recognizes comments, strings, literals, reserved constructs, declarations, scopes and references while leaving informal text readable. Indentation provides a useful structural model even for incomplete documents.

Potential analysis pipeline: tokenize recognized structures with source ranges; infer statement nesting; register symbols and resolve visible references; classify semantic highlights; issue conservative diagnostics; publish only results belonging to the current document revision. Incremental analysis may reuse safe portions, but must be equivalent to full analysis for the recognized model. Unknown prose is not a syntax error. A parser must not execute described behaviour.

Examples of useful diagnostics include a write to derived state, a known effectful call inside a declared pure computation, inconsistent terminal outcome assumptions, or an explicitly unresolved name where the intended meaning cannot be inferred. Distinguish certain structural problems from heuristic concerns. The [editor example](examples/intent-editor.hlpc) illustrates revision-aware analysis and asynchronous review.

## 5. Research directions

The founding conversation explored historical program design languages (PDL), PlusCal/TLA+, abstract state machines, design by contract, behavioural programming, reactive libraries, EARS and AI-oriented specification projects. The most useful connections were variable-detail structured prose, invariants and liveness, independent effects, explicit gaps, behavioural composition and persistent intent/code synchronization. HLPC borrows these ideas without requiring a mathematically complete model or an executable notation.

Suggested starting points for future primary-source research: [historical PDL paper](https://www.cfg.com/pdl81/pdlpaper.html), [TLA+](https://lamport.azurewebsites.net/tla/high-level-view.html), [P](https://p-org.github.io/P/), [Eiffel contracts](https://www.eiffel.org/doc/eiffel/Design_by_Contract_and_Assertions), [RxJS](https://rxjs.dev/), [EARS](https://alistairmavin.com/ears/), [hz](https://github.com/danielvaughn/hz), [Topos](https://github.com/rand/topos), and [Spec Kit](https://github.com/github/spec-kit). These links carry forward the discussion; project status, comparison claims and novelty have not been independently reverified for this draft. HLPC makes no claim to being the first language to combine any individual features.
