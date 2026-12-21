# The HLPC manifesto

*Founding draft · v0.2.3*

## I. The subject is intent

Software development involves deciding what a system is, what it should do, what it must never do, how its parts relate, what matters, and what may be left to the implementer. Source code is one expression of those decisions, but not the only one.

As language models take on more implementation work, the cost of expressing, reviewing and preserving intent becomes increasingly important. A human should be able to review the intended behaviour of a system without having to reconstruct it from framework conventions, incidental implementation details and thousands of lines of generated code. An agent should be able to identify the actual commitments of the author without guessing which details are significant.

HLPC exists to express software intent. A primary goal is to reduce the mental effort it takes to recognize what each statement is doing. A reader should be able to spot a definition, a request to start work or a guarantee before they understand the details of the work itself.

It is not a specification language unless the author wants it to be. It is not really pseudocode unless the author wants it to be. It may be a design sketch, an explanation of an existing system, a behavioural contract, an architectural model, a precise algorithm, or a mixture of all of these. No particular document form is compulsory.

![Intent and interpretation](diagrams/intent.svg)

## II. The language of what matters

> Selective precision — being extremely precise about what matters and deliberately imprecise about what doesn't.

A developer should be free to specify the exact algorithm for one operation and delegate the implementation of its neighbour. Precision is not a global property of a document. It is a choice made at each meaningful statement.

```hlpc
ASYNC READ reverse-geocode TAKES location
    RETURN a human-readable address
    GUARANTEE only the requested location is disclosed to the provider
    UNSPECIFIED provider selection and address formatting
```

The contract can be meaningful even if the algorithm and format are not defined. Conversely, when the algorithm is the intent, describing it explicitly is entirely legitimate.

The desired outcome is not maximal formalism. It is maximal clarity about what the author is communicating.

> Formal until not formal, but formally obvious when not formal.

An informal statement may be mandatory, optional, exploratory or explanatory. The semantic role of its container can be defined even when the words inside require human or LLM interpretation. The language should make this difference visible, not pretend that natural-language meaning has become mathematically decidable.

```hlpc
COMPUTE distribute-resources TAKES resources, recipients
    RETURN a fair distribution of resources
    GUARANTEE total allocated resources <= available resources
    FORBID negative allocations
    UNRESOLVED definition of fairness
    UNSPECIFIED allocation algorithm
```

An unresolved decision is not delegated permission. A preference is not a requirement. A contextual phrase is not automatically a machine-checkable assertion.

## III. Design principles

The author expressly adopted selective precision and semantic orthogonality in the founding discussion and identifies intent as the primary concern. The author also adopted [ease of recognition](design/DESIGN-STATUS.md#d25--ease-of-recognition) as a primary design goal. The remaining principles are a working synthesis, with detailed wording subject to review.

| # | Principle | Formulation |
|---|---|---|
| 0 | Primacy of intent | Express software intent without prescribing its form, completeness, precision or implementation. |
| I | Selective precision | Be extremely precise about what matters and deliberately imprecise about what doesn't. |
| II | Semantic orthogonality | Independent behavioural characteristics should be independently expressible. |
| III | Semantic locality | Put behavioural information as close as possible to the statement it affects. |
| IV | Progressive refinement | Add precision without requiring a different notation or abstraction model. |
| V | Explicit incompleteness | Distinguish delegated freedom, unresolved decisions, assumptions, preferences and requirements. |
| VI | Behavioural equivalence | Judge implementations by their expressed intent and contracts, not incidental implementation similarity. |
| VII | Explicit informality | Permit informal content while making its scope and semantic role apparent. |
| VIII | Semantic economy | Introduce a primitive only when existing constructs cannot express its distinction equally clearly. |
| IX | Semantic transparency | Abstraction may hide mechanisms, but must not hide behaviourally significant consequences. |
| X | Ease of recognition | Make the purpose of a statement apparent from its wording and shape, with as little context as possible. |

### Consequences of the principles

- Express intent, not the machinery used to implement it, unless that machinery itself matters.
- A more precise statement should clarify or strengthen the expressed commitment, not merely add implementation noise.
- Timing, effects, concurrency, ownership, durability and failure semantics are independent dimensions.
- Prefer a small semantic kernel and reusable concepts defined at the lowest necessary level of language ownership.
- Give distinct roles recognizable forms. An extra word earns its place when it saves the reader a second pass.
- Preserve the ability to question an assertion, expose an assumption and leave a decision unresolved.

## IV. Human and agent, not human or agent

HLPC is an intermediary between the author's reasoning and the implementation. It must remain readable to a human who wants to verify that an agent understood the task. It must also convey sufficiently stable semantic distinctions for an agent to reason about effects, temporal dependencies, causality and guarantees.

A useful agent does not merely translate text into code. It can interpret partial intent, identify contradictions, expose missing decisions, propose refinements and test the resulting behaviour against the original intent. It must not mistake the freedom to choose an implementation for the freedom to invent new product behaviour.

The artifact can be maintained as software evolves, but HLPC does not mandate that every use become a persistent source of truth. A small educational fragment is just as valid as a versioned design contract.

## V. What HLPC is not trying to be

HLPC does not require execution, compilation, exhaustive typing, a closed grammar, a formal proof, or a complete implementation-ready specification. It does not prescribe a framework, runtime, architecture, development process or toolchain. It does not claim that an LLM can interpret arbitrary prose infallibly or verify every expressed property.

A parser, editor, verifier or translator can help with structured portions of the language, but such tools serve the author rather than dictate what the author is allowed to express.

## VI. The test of a language decision

Compare the same intent in each proposed notation. Cover the application-specific names. Can a reader still tell who sends information, who receives it and which work must finish before the next step? When alternatives express the same commitments, favour the one that takes less effort to recognize, even if it is longer.

When considering a new construct, ask whether it expresses a meaningful distinction, whether the same intent can be expressed equally clearly with existing concepts, whether its meaning is local and visible, and whether it belongs to all software or just one domain. Reject unnecessary machinery, not useful expressiveness.

We want to make the implementation invisible without making its consequences invisible.

**HLPC is a language of expressing software intent. Everything else is a possible use of it.**
