# HLPC agent instructions

Read [CONTRIBUTING.md](CONTRIBUTING.md) before working on HLPC. The project concerns software intent. Execution and compilation are optional.

## Where to look

| Question | Source |
|---|---|
| What is HLPC for? | [Manifesto](MANIFESTO.md) |
| What has the author accepted? | [Design status and decision log](design/DESIGN-STATUS.md) |
| What is under discussion? | [Design directory](design/README.md) |
| How does the draft express it? | [Specification](SPECIFICATION.md) and [extension guide](EXTENSION-GUIDE.md) |
| Which extensions ship with HLPC? | [Built-in libraries](libraries/README.md) |
| How do we test an interpretation? | [Examples and consistency checklist](EXAMPLES.md) |
| Where can I look up a term? | [Glossary](GLOSSARY.md), derived from the draft |

Use the current repository as the baseline. Examples illustrate interpretations. Historical discussions explain rationale. Neither establishes adoption. Flag material conflicts and ask the author to resolve them before changing the disputed meaning.

## How to work

- Avoid restating the size of a changing collection in prose, headings, tables or comments. Refer to the items by name or link to the list that defines them. Keep numbers that carry meaning, such as a retry limit, a measured result or a decision identifier.
- Distinguish accepted decisions, working proposals and open questions. The author decides what to adopt. Keep retired constructs out of active vocabulary.
- Challenge assumptions with a compact example or counterexample. Compare composition, ordinary operations and reusable definitions before proposing a keyword.
- Identify both deliberate freedom and accidental gaps. In particular, check what can still become observable after cancellation or failure.
- Record approved changes in the [decision log](design/DESIGN-STATUS.md#decision-log). Keep the reference, glossary, diagrams and examples consistent. Apply the [example checklist](EXAMPLES.md#consistency-checklist) when relevant.
- Keep edits focused. Preserve other contributors' work. Do not commit, pull, push, merge or publish unless explicitly requested.

## Optional local context

If `local/AGENTS-LOCAL.md` exists, read it for private context and workflow preferences. Developers may create this file in their own ignored local folder. A fresh clone works without it. Keep shared documentation and tools independent of private files.
