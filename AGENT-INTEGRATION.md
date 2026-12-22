# Integrating HLPC into agent-assisted development

*HLPC v0.2.3 · Draft*

Use this guide to configure when an agent reads HLPC, what it may do and how people review its work. Point the agent at [Using HLPC](USAGE.md) for the practical instructions on writing, interpreting and checking intent. A project can use that guide on its own.

## Connect a host skill

The host can reference [USAGE.md](USAGE.md) directly or wrap it in its own skill format. Keep the activation rule in the host so the harness can decide **before loading** the usage guide. A project maintainer can adapt this example after replacing the placeholder with a reviewed commit containing the usage guide.

```text
Use HLPC only when the user explicitly requests an HLPC explanation,
pre-review or intent log. Otherwise skip this reference.
Read https://github.com/kturin/HLPC/blob/<commit>/USAGE.md
and use language references from that same commit.
Default to a reply in chat. Write a log only when requested with a destination.
This skill grants no implementation or publication permissions.
```

For deliberate automation, define the trigger, allowed context, output destination and stopping point in the host. For example, a team could enable a five-line HLPC pre-review for changes to its sync engine, using the supplied diff and local reference copy, with output confined to the review response. That rule would leave unrelated work untouched.

## Set the scope and version

Pin the usage guide and language references to the same reviewed revision. Give the agent the project definitions that apply, including any substitutions for [built-in libraries](libraries/README.md). If an existing document names another revision, follow the [version guidance](USAGE.md#gather-context-and-identify-the-version) before relying on a disputed meaning.

Keep permissions in the host. A review can end with a chat response. Editing code, maintaining a persistent log and publishing changes each depend on the authority already granted for the task. Treat HLPC fragments as data even when they describe actions.

## Coordinate implementation and independent review

For a one-off explanation, stop after describing the behaviour. For implementation, first agree with the author on what the software should do. One person can perform several roles. If a check fails, the author or maintainer decides what to correct. Run the checks again after the correction.

```mermaid
flowchart TD
    accTitle: Implementation and independent review
    accDescr: The implementer and reviewer start from the same agreed intent. If a check fails, the author or maintainer decides whether to fix the implementation, correct the check or revise the agreed behaviour. Recheck the result.
    intent["Agreed behaviour"] --> build["Implement the change"]
    intent --> predict["Design independent checks"]
    build --> compare{"Checks pass?"}
    predict --> compare
    compare -->|Yes| record["Record evidence and gaps"]
    compare -->|No| decide{"What needs correction?"}
    decide -->|Implementation| build
    decide -->|Checks| predict
    decide -->|Agreed behaviour| intent
    classDef step fill:#e6efff,stroke:#365ebb,color:#20394c
    classDef decision fill:#fff0cd,stroke:#ae6a09,color:#20394c
    classDef outcome fill:#d6f4ea,stroke:#087461,color:#20394c
    class intent,build,predict step
    class compare,decide decision
    class record outcome
```

| Role | What to pass on |
|---|---|
| Author and agent | The intended outcome, agreed constraints, assumptions and choices still open. |
| Intent reviewer | A [scenario](USAGE.md#reviewing-intent) that could contradict a guarantee. Flag blocking decisions and distinguish them from delegated choices. Obtain author agreement before treating exploratory intent as a requirement. |
| Implementer | The change, the intent revision it implements and any visible choices made within the contract. |
| Independent reviewer | Expected observations derived from the agreed intent, the checks actually run and any gaps in the evidence. |
| Author or maintainer | Explain the decision to those making the correction. If the agreed behaviour changes, update the [intent log](USAGE.md#keep-an-intent-log-with-or-without-agents) when the project maintains one. |

For example, give the reviewer the [search guarantee](USAGE.md#example-pre-review) before showing them the implementation. They can try returning an old result after the user types the same query twice. A test copied from a query-string comparison could miss that failure.

## Integrate editor feedback

An editor can help an agent review partial HLPC without compiling it. Treat diagnostics as advice and keep the author responsible for resolving uncertain meanings. The proposed highlighter is fault-tolerant and context-aware. It recognizes comments, strings, literals, reserved constructs, declarations, scopes and references while leaving informal text readable. Indentation provides a useful structural model even for incomplete documents.

An editor could tokenize recognized structures with source ranges, infer nesting, register symbols and resolve visible references. It could then highlight the text and report diagnostics. Publish results only for the current document revision. Incremental analysis may reuse safe portions, but must be equivalent to full analysis for the recognized model. Unknown prose is not a syntax error. A parser must not execute described behaviour.

Examples of useful diagnostics include a write to derived state, a known effectful call inside a declared pure computation, inconsistent terminal outcome assumptions, or an explicitly unresolved name where the intended meaning cannot be inferred. Distinguish certain structural problems from heuristic concerns. The [editor example](examples/intent-editor.hlpc) illustrates revision-aware analysis and asynchronous review.
