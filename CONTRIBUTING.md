# Contributing to HLPC

HLPC helps humans and language models express software intent. A sketch, an explanation of an existing system and a precise behavioural contract are all useful contributions. No compiler or runtime is required.

> Formal until not formal, but formally obvious when not formal.

Start with the [manifesto](MANIFESTO.md) and [design status](design/DESIGN-STATUS.md). Check the relevant [draft semantics](SPECIFICATION.md), [extension guide](EXTENSION-GUIDE.md) and [built-in libraries](libraries/README.md). See [Using HLPC](USAGE.md) for practical guidance and [Agent integration](AGENT-INTEGRATION.md) for skill setup and coordination.

## Start with a concrete question

A short example where two readers predict different outcomes is enough to start a discussion. Describe the intended outcome and the choices left to the implementer. Mark assumptions and unresolved questions. Keep the example small enough to review.

For instance, suppose lookup A is running when the user selects B. A finishes during the 300 ms delay before B starts. Can A still update the display? The [map example](examples/reverse-geocoding.hlpc) explicitly forbids this. The [standard combination](libraries/STANDARD.md#when-does-a-new-search-supersede-the-old-one) prevents publication once B is submitted. Try delaying the input handler. What protects the interval before submission?

## Evaluate a proposed change

1. **Selective precision.** What must observers be able to rely on? Which details can remain open?
2. **Independence.** Can one property change without changing another? For example, an asynchronous computation can still be pure. Keep `COMPUTE`, `READ` and `ACTION` independent of `SYNC` and `ASYNC`.
3. **Economy.** Try an ordinary operation, composition or reusable definition. What meaning would be lost without a new primitive?
4. **[Ease of recognition](MANIFESTO.md#vi-the-test-of-a-language-decision).** Compare the same example side by side with unfamiliar names. Can a reader identify each statement's role on the first pass? Which clues come from the language and which require surrounding context? For equivalent behaviour, recommend the form that takes less effort to recognize. Explain any trade-off with brevity.
5. **Consequences.** Try a counterexample involving concurrent work, failure or a hidden effect. Does the guarantee still follow? Does the proposal force an unnecessary implementation choice?

Use uppercase for language constructs and connectors. PascalCase for extensions and kebab-case for application identifiers are working conventions. Keep unverified claims about prior art tentative.

## Prepare a change

- Use Markdown and plain-text `.hlpc` files. Keep examples complete for their stated purpose. Check the [example checklist](EXAMPLES.md#consistency-checklist).
- Distinguish a proposal from an approved decision. Raise conflicts with the author. A historical suggestion, a sample or agreement among reviewers cannot settle a design question.
- Put longer proposals in [design/proposals/](design/proposals/) and mark their status. Track unresolved proposals in the [open agenda](design/DESIGN-STATUS.md#open-design-agenda). After author approval, record the decision in the [log](design/DESIGN-STATUS.md#decision-log). See [decision notes](design/decisions/README.md) for longer arguments.
- Update affected reference sections, [glossary](GLOSSARY.md), examples and [diagrams](diagrams/README.md) together. Summarize changed behaviour, checks performed and remaining uncertainty.
