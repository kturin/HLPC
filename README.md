# HLPC — Language of Software Intent

HLPC (High Level Pseudo Code) is a non-executable notation for humans and language models to express, review, refine and communicate software intent.

**Founding manifesto and draft language reference · v0.2.0-draft · 2026-12-17**

> It’s not a specification language (unless you want it to be).
> It’s not really pseudocode (unless you want it to be).
> HLPC is first and foremost a language of expressing software intent.

![HLPC concept](diagrams/intent.svg)

## Reading order

| Document | Purpose |
|---|---|
| [MANIFESTO.md](MANIFESTO.md) | Founding identity, motivation, principles and non-goals |
| [SPECIFICATION.md](SPECIFICATION.md) | Draft language reference: notation, state, effects, control, time, contracts |
| [EXTENSIONS.md](EXTENSIONS.md) | `DEFINE`, domain vocabulary, reusable policies and interpretation contexts |
| [AGENTIC-WORKFLOW.md](AGENTIC-WORKFLOW.md) | Human/agent collaboration, review, refinement and tooling |
| [DESIGN-STATUS.md](DESIGN-STATUS.md) | Accepted decisions, working conventions, open questions and next experiments |
| [DIAGRAMS.md](DIAGRAMS.md) | Diagram guide and editable sources |
| [EXAMPLES.md](EXAMPLES.md) | Annotated example corpus |
| [PROJECT-INSTRUCTIONS.md](PROJECT-INSTRUCTIONS.md) | Guidance for contributors and agents |

## A taste of HLPC

Select a location on a map and display its address. Rapid changes must not allow an older lookup to overwrite the latest result.

```hlpc
EXTERNAL geo-api
STATE result = none

Map location-map
Panel lookup-panel
    DERIVE visible = result exists
    DERIVE content = human-readable result (address, progress or failure message)

ASYNC READ reverse-geocode(location)
    RETURNS found(address), not-found, unavailable
    RETURN lookup outcome from geo-api, normalized to a declared outcome

WHEN location-map.selected-location CHANGES TO location
    SET result = pending
    START resolve-address(location)
        WITH Latest
        WITH Debounce(300ms)
        PER location-map

ASYNC ACTION resolve-address(location)
    SET result = AWAIT reverse-geocode(location)

GUARANTEE a new selection immediately supersedes previous lookups,
    including during debounce
GUARANTEE superseded lookups cannot update result
UNSPECIFIED map provider, address formatting and cache implementation
```

This example is complete with respect to its stated intent: selection triggers a lookup, the lookup produces an outcome, and that outcome determines what is presented. The external API and domain concepts are intentionally abstract. Completeness of intent does not require completeness of implementation.

## Status and scope

This is a consolidated design draft derived from the founding conversation and its v0.1 starter artifacts. It is not a released standard. The language reference distinguishes endorsed directions from proposed semantics; examples test the latter without ratifying them. Removed ideas are not included in the active vocabulary. PascalCase policies, explicit policy scopes and several operational conventions are editorial proposals in this draft, not decisions silently attributed to the author.

All documents are plain Markdown; diagrams have standalone SVG and editable Graphviz sources. No compiler, parser or external dependencies are required to read the package.
