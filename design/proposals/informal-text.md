# Where does informal text end and formal text begin?

**Open proposal for the draft language reference.** This note proposes working
boundaries for informal text: where an informal span starts, whether it may
contain construct-looking tokens, and how a statement continues across lines.
It proposes defaults for readers and tooling. It does not adopt new semantics,
add constructs or close the lexical gaps listed in
[SPECIFICATION.md section 1.1](../../SPECIFICATION.md#11-formality-is-local).

The [highlighter example](../../examples/highlighter.hlpc) ends with `UNRESOLVED formal prose boundary and expression-continuation
grammar`. This note is one attempt to give that unresolved line a concrete
working answer to review.

## Scope after D16 and D17

The rules below concern prose within ordinary statements. [`VIBE`](../../SPECIFICATION.md#12-vibe) explicitly marks interpretive intent anywhere in a document. Indented lines continue the passage even when the marker line already contains text. Its entire body is prose, even when a line starts with a construct. For example, `START OVER` in the [draft recovery brief](../../USAGE.md#from-vibe-to-a-proposal) names a possible button label. The checker resumes ordinary checks after the passage.

## What the draft already commits to

Any boundary rule must respect the following commitments in the reference.

1. **Prose is legitimate.** Section 1 of [SPECIFICATION.md](../../SPECIFICATION.md)
   lists `lowercase prose` as a form whose working convention is "contextual
   expression or informal description", and says lowercase words such as `is`,
   `exists`, `pending`, `none` or `success` "are not uppercase reserved
   constructs merely by appearing frequently".
2. **Formality is local.** Section 1.1 shows one operation that mixes
   structured logic with contextual expressions and one that delegates an
   entire algorithm, and calls both legitimate. It states that "the semantics
   of `RETURN` do not turn an informal description into a formal algorithm"
   and that "unknown prose is not a syntax error".
3. **Connectors are contextual.** Section 2.1 lists the connectors and says a
   full grammar is not yet fixed.
4. **Tooling must stay honest.** Section 10 says tooling "may check recognized
   structural or semantic claims, flag contradictions and identify missing
   detail; it must not pretend that every natural-language expression can be
   checked formally".

## What the corpus actually does

The mixed-formality spots in the current documents are summarised below. Each
is cited so the boundary rule can be tested against real text rather than
hypothetical text.

| Spot | Form | Why it is a boundary case |
|---|---|---|
| [SPECIFICATION.md](../../SPECIFICATION.md#11-formality-is-local) `is-valid-location` | `RETURN` plus an `AND` connector plus prose (`is between -90 and 90`) | Formal keyword, contextual predicate in the same line |
| [SPECIFICATION.md](../../SPECIFICATION.md#11-formality-is-local) `reverse-geocode` | `RETURN a human-readable address for location` | Entire body is one informal delegation |
| [Standard Library search guarantee](../../libraries/STANDARD.md#a-search-already-in-progress) | A `GUARANTEE` whose body is prose and continues onto a second line (`immediately on input change, including during debounce`) | Prose contract spans lines; the continuation is not a new statement |
| [EXTENSION-GUIDE.md](../../EXTENSION-GUIDE.md#5-alternative-interpretation-contexts) `Scenario stale-result` | `given:` / `steps:` / `expect:` with hypothetical prose steps (`user selects B`) | Lowercase labels structure informal content inside a definition |
| [unresolved-submissions.md](unresolved-submissions.md) guarantee block | `GUARANTEE Pay stays disabled while the submission is unresolved` | Prose body contains a PascalCase domain name (`Pay`) that no vocabulary lists |
| [highlighter.hlpc](../../examples/highlighter.hlpc) final line | `UNRESOLVED formal prose boundary and expression-continuation grammar` | The corpus flags its own boundary gap |

## Proposed working rules

### Rule 1: an informal span starts after a descriptive keyword

An informal span starts after a keyword that licenses description and continues
until the next line-leading construct keyword at the same or lower indentation,
or until the enclosing block ends. The licensing keywords are the contract and
intent constructs (`RETURN`, `RETURNS`, `GUARANTEE`, `INVARIANT`, `UNSPECIFIED`,
`UNRESOLVED`, `NOT GUARANTEED`, `CONSEQUENCE`, `ASSUME`, `OPTIMIZE`, `REQUIRE`,
`FORBID`), the body of a `WHEN` header, and the informal sections of a
definition (`given:`, `steps:`, `expect:`).

Rationale: this matches how the corpus already reads. `RETURN a human-readable
address` is one span. `GUARANTEE Pay stays disabled while the submission is
unresolved` is one span. A less-indented line-leading keyword starts a new
statement and ends the previous span.

### Rule 2: construct-looking tokens inside prose are flagged, not forbidden

An ALL-CAPS or PascalCase token inside an informal span is not a syntax error,
but tooling reports it as a review item rather than silently interpreting it.
The proposed and alternative readings differ in how tooling handles unfamiliar words.

- **Permissive (proposed).** Tooling flags unknown ALL-CAPS and PascalCase
  tokens in ordinary statements, including their prose. A human confirms or
  dismisses each item. Outside `VIBE`, the [checker](../../tools/check_examples.py)
  currently treats unknown uppercase words as errors and unknown PascalCase
  names as advisories. A name such as `JavaScript` can simply be a proper noun.
- **Strict.** Prose spans may not contain ALL-CAPS tokens unless quoted, and
  PascalCase instance types must appear in a vocabulary document or a
  `DEFINE`. This would require classifying domain names before accepting the examples.

The permissive reading fits section 10's review-based conformance model. The
strict reading would require a rule for local domain terms. [The UI library](../../libraries/UI.md) now
describes `Input` and `Panel`. The map example supplies `Map` locally and
`Pay` is the name of a checkout button.

### Rule 3: quoting is recommended for code-like literals in prose

When prose must contain something that looks like code, quoting it is
recommended so readers and tooling can tell intent apart. The corpus already
does this informally: [unresolved-submissions.md](unresolved-submissions.md)
writes `` `submitting` `` and `` `First` `` in backticks inside prose. No new
escaping syntax is proposed; section 1.1's list of unspecified lexical features
(escaping, general prose boundaries, line continuation, operator precedence)
stays open.

### Rule 4: continuation is indentation plus no line-leading keyword

A statement continues onto the next line when that line is more deeply indented
than the keyword that opened the statement and does not begin with a
line-leading construct keyword. A less-indented line-leading keyword ends the
span. `AND` or `OR` at a continuation position joins the expression rather than
starting a new statement. This matches the form table's "Indentation | Nested
scope or continuation of a statement" and the multiline `GUARANTEE` in
[the Standard Library](../../libraries/STANDARD.md#a-search-already-in-progress). Whether a continuation may begin with an `AND` connector is a
grammar question that section 2.1 leaves open; the proposal only states a
working default.

## What this proposal does not change

- No new constructs, keywords or connectors are added.
- No escaping or explicit informal-span syntax is introduced; section 1.1's
  lexical gaps remain open.
- No example or document is edited. The rules are defaults for readers and
  tooling, not adopted semantics.
- The status of `WITHIN` and `OVER` is unaffected.

## Question for review

1. Is the keyword-licensed span model (Rule 1) an acceptable default reading
   for where informal text begins and ends?
2. Permissive or strict for construct-looking tokens in prose (Rule 2)? If
   strict, how should tooling recognize local names like `Map` and button labels like `Pay`?
3. Is backtick quoting sufficient for code-like literals in prose (Rule 3), or
   should ordinary statements support an explicit marker for embedded prose?
4. Does the continuation default (Rule 4) match the author's intent, or should
   continuation remain entirely open until a grammar is fixed?
