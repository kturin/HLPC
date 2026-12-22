# HLPC — Language of Software Intent

HLPC (High Level Pseudo Code) is a language for humans and language models to **express, review, refine and communicate software intent**.

A primary goal is to **make the purpose of each statement easy to recognize at a glance**. Even before you understand the application, you should be able to tell whether a line defines an operation, calls it, or promises something about its behaviour.

You can sketch an application, explain an existing system, describe an algorithm or specify precise behavioural guarantees. You choose how much detail and formality the purpose calls for.

**Founding manifesto and draft language reference · v0.2.3 · 2026-12-22**

> It’s not a specification language (unless you want it to be).
> 
> It’s not really pseudocode (unless you want it to be).
> 
> HLPC is first and foremost a language of expressing software intent.

## Precision where it matters

> **Formal until not formal, but formally obvious when not formal.**

An entire brief can start as [`VIBE`](SPECIFICATION.md#12-vibe).

```hlpc
VIBE Let me look up an address without sharing everywhere I've been.
```

The author can turn that idea into a promise about what the provider may learn.

```hlpc
# Define the lookup and name its input.
ASYNC READ reverse-geocode TAKES location
    RETURN a human-readable address for location
    GUARANTEE only the requested location is disclosed to the provider
    UNSPECIFIED provider selection and address formatting
```

The author leaves the choice of provider and address format to the implementer. Every implementation must respect the privacy guarantee. This is **selective precision**.

## Reading order

Start with [Using HLPC](USAGE.md) to describe or review behaviour. See [Agent integration](AGENT-INTEGRATION.md) to configure a project skill or coordinate implementation and review.

| Document | Purpose |
|---|---|
| [MANIFESTO.md](MANIFESTO.md) | Founding identity, motivation, principles and non-goals |
| [SPECIFICATION.md](SPECIFICATION.md) | Draft language reference: notation, state, effects, control, time, contracts |
| [EXTENSION-GUIDE.md](EXTENSION-GUIDE.md) | How to write, apply and substitute extensions |
| [Built-in libraries](libraries/README.md) | [Standard policies and contracts](libraries/STANDARD.md), [UI controls](libraries/UI.md) and [SQL operations](libraries/SQL.md) |
| [USAGE.md](USAGE.md) | Writing, refining, reviewing and recording intent |
| [AGENT-INTEGRATION.md](AGENT-INTEGRATION.md) | Skill setup, permissions, handoffs and editor feedback |
| [DESIGN-STATUS.md](design/DESIGN-STATUS.md) | Accepted decisions, decision log, working conventions, open questions and next experiments |
| [GLOSSARY.md](GLOSSARY.md) | One-line meaning of every construct, connector and standard extension |
| [EXAMPLES.md](EXAMPLES.md) | Annotated example corpus |
| [CONTRIBUTING.md](CONTRIBUTING.md) | How to propose and review language changes |
| [AGENTS.md](AGENTS.md) | Instructions for agents working in this repository |

## A taste of HLPC

Select a location on a map and display its address. Rapid changes must not allow an older lookup to overwrite the latest result. Here, `Map` supplies the selected location and `Panel` presents the lookup status or address. The project supplies `Map` and uses the [UI library’s Panel](libraries/UI.md#panel).

```hlpc
EXTERNAL geo-api
STATE result = none

Map location-map
Panel lookup-panel
    DERIVE visible = result exists
    DERIVE content = human-readable result (address, progress or failure message)

ASYNC READ reverse-geocode TAKES location
    RETURNS found CARRIES address OR not-found OR unavailable
    RETURN lookup outcome from geo-api, normalized to a declared outcome

WHEN location-map.selected-location CHANGES TO location
    SET result = pending
    # Request a lookup without waiting for it here.
    START resolve-address(location)
        WITH Latest
        WITH Debounce USING 300ms
        PER location-map

# Define what the lookup does when it starts.
ASYNC ACTION resolve-address TAKES location
    SET result = AWAIT reverse-geocode(location)

# Protect the display from the moment the selection changes.
GUARANTEE a new selection immediately supersedes previous lookups,
    including during debounce
GUARANTEE superseded lookups cannot update result
UNSPECIFIED map provider, address formatting and cache implementation
```

The guarantee takes effect when the selection changes. With [`Latest` and `Debounce`](libraries/STANDARD.md#when-does-a-new-search-supersede-the-old-one), the previous lookup loses permission to publish when the handler submits the new one. If the handler can run later, the implementation must also prevent older lookups from updating the panel during that gap.

The sketch specifies what the user must see while leaving the implementation open.

## Participating in language design

Examples, counterexamples, design criticism and tooling experiments are welcome. What intent is difficult to express today? Can existing constructs express it clearly? What ambiguity would a proposed change resolve or introduce?

Explore the [design directory](design/README.md), browse the [open questions](design/DESIGN-STATUS.md#open-design-agenda) and see [how to contribute](CONTRIBUTING.md). The [full map example](examples/reverse-geocoding.hlpc) explores what happens when input is invalid or a lookup needs a retry.

## Status and scope

This is a consolidated design draft derived from the founding conversation and its v0.1 starter artifacts. It is not a released standard. The language reference distinguishes endorsed directions from proposed semantics; examples test the latter without ratifying them. Removed ideas are not included in the active vocabulary. PascalCase policies, explicit policy scopes and several operational conventions are editorial proposals in this draft, not decisions silently attributed to the author.

The guides use Markdown and standalone examples use plain `.hlpc` files. A Markdown preview with Mermaid support draws the flowcharts. See [Maintaining diagrams](diagrams/README.md) to edit the charts and examples.

HLPC is available under the [MIT License](LICENSE).
