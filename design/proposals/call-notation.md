# How can readers recognize a call?

**Accepted notation.** [D23](../DESIGN-STATUS.md#d23--indicating-an-extension-category-with-as) recommends showing an extension's category. [D24](../DESIGN-STATUS.md#d24--positional-parameters-and-named-groups) and [D26](../DESIGN-STATUS.md#d26--recognizing-calls-and-data-flow) settle call notation. The [settings merge](../../examples/three-way-merge.hlpc) illustrates the revision. See [tagged values](#tagged-values-and-patterns) and [nested patterns](#nested-patterns) for the corresponding data notation.

## Approved notation for the revision

```hlpc
MODULE search-panel TAKES catalogue
EVENT query-edited CARRIES text

ASYNC ACTION search TAKES query
    LET matches = AWAIT catalogue.find(query)
    display(matches)

WHEN query-edited RECEIVES new-text IF new-text is valid
    START search(new-text)
        WITH Latest
        WITH Debounce USING 300ms
        PER search-panel
```

An editor supplies the payload with `EMIT query-edited SENDS current-text`. The listener binds the value to `new-text`. Only the guard tests it. Streams use the same words for individual emissions. Payloads can use positional values or named mappings.

Use `DEFINE Debounce AS invocation-policy TAKES duration` for the definition. Inline and indented parameter declarations are equivalent. For example, `ACTION create-user TAKES username, {email, language}` accepts `create-user("john", {language: polish, email: address})`. The mapping is one argument.

A declaration without parameters reads `ACTION refresh`. A call reads `refresh()`. Parentheses still group expressions, composite values such as `PER (door, kind)` and dependencies such as `AWAIT ALL OF (a FINISHES, b FINISHES)`.

## Does START still matter?

[Starting and awaiting](../../SPECIFICATION.md#61-starting-versus-awaiting) govern the caller's dependency. A call shape alone cannot settle that dependency.

- `START refresh()` requests work without waiting for its outcome. Admission may be delayed or refused.
- `AWAIT refresh()` requests work and makes the continuation depend on the outcome.
- `START refresh() AFTER 5s` defers the request's execution. Parentheses here identify the operation to invoke when eligible.
- `AWAIT attempt FINISHES` observes existing work. Adding parentheses to `attempt` would suggest a fresh call.

A synchronous call can stand alone. For known asynchronous work, make the waiting choice explicit when it matters. If `show-summary()` follows a bare asynchronous `refresh()`, ask whether the summary depends on completion. Timing left unspecified by the author stays open.

## Tagged values and patterns

**Accepted in [D27](../DESIGN-STATUS.md#d27--tagged-values-and-pattern-matching).** A tag identifies an alternative. In the [door example](../../examples/building-access-control.hlpc), a grant stands alone and a denial carries a reason. The following fragment illustrates the new notation for a simplified decision.

```hlpc
TYPE verdict = grant OR deny CARRIES reason

COMPUTE decide TAKES revoked-badge
    IF revoked-badge
        RETURN deny WITH revoked
    RETURN grant

MATCH decide(badge-is-revoked)
    grant: show-grant()
    deny BINDS why: display-denial(why)
```

The call is `decide(badge-is-revoked)`. The value `deny WITH revoked` supplies the reason. Matching it introduces `why` with the value `revoked`. A reader can recognize where the data comes from and where a new name enters scope. Compare [`WITH` on a call and on a tag](../../SPECIFICATION.md#reading-with).

[D30](../DESIGN-STATUS.md#d30--payload-boundaries-and-completion-handlers) clarifies where a payload ends. In `RETURNS found CARRIES key, value OR missing`, both fields belong to `found`. A completion handler can also match and bind an outcome, as in `WHEN lookup FINISHES WITH failure BINDS error`.

The `verdict` list above is closed, so a branch labelled `denny` should be flagged. Under [D34](../DESIGN-STATUS.md#d34--open-alternatives), a type can also be declared [open to additional alternatives](../../SPECIFICATION.md#open-alternatives).

## Nested patterns

**Accepted in [D28](../DESIGN-STATUS.md#d28--nested-pattern-matching).** In the [settings merge](../../examples/three-way-merge.hlpc), `result` stands for the result of reconciling the current key. Prefer the compact form when the only use of the agreed slot is to inspect its tag.

```hlpc
MATCH result
    agreed MATCH
        present BINDS value: SET merged[key] = value
        absent: CONTINUE
    conflict BINDS b, l, r: SET conflicts[key] = (base = b, left = l, right = r)
```

The explicit form is equivalent. Use it when a name helps the reader or the branch also needs the whole slot.

```hlpc
MATCH result
    agreed BINDS slot-value:
        MATCH slot-value
            present BINDS value: SET merged[key] = value
            absent: CONTINUE
    conflict BINDS b, l, r: SET conflicts[key] = (base = b, left = l, right = r)
```

Both fragments assume the surrounding loop. A stored `none` reaches the assignment. An absent key skips it. The conflict branch binds the original slots explicitly so the author can select any of them for further matching.
