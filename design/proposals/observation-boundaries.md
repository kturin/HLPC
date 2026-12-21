# What can the next observer see?

**Partially resolved in v0.2.2.** [D21](../DESIGN-STATUS.md#d21--waiting-for-identified-work) settles waiting for identified work. [D22](../DESIGN-STATUS.md#d22--atomic-observations-and-effects) settles atomic observations. The remaining examples explore local contracts. Each example makes a local promise. The questions below ask which promises a reader should be able to infer from HLPC alone. The examples can be reviewed independently.

## Instant build

A build finishes from cache while its results tab is opening. The tab now wants to know whether it can proceed. In this sketch suppose A terminates with failure, the service records that failure and publishes an event, then B succeeds.

```hlpc
START build(source) AS attempt
# The build may already have finished here.
AWAIT attempt FINISHES
```

[Temporal dependencies](../../SPECIFICATION.md#62-temporal-dependencies) distinguish waiting for a future event from waiting until a condition holds. Completion of an accepted invocation is a persistent fact while the invocation remains identifiable. There is no guaranteed pause inside an asynchronous operation.

| What the tab waits for | A failed before the wait began, then B succeeds |
|---|---|
| The next build-finished event | B can wake the tab. |
| The next build-finished event naming A | B is ignored. A will never emit again. |
| A stored outcome for A | The failure is available as soon as the tab checks. |
| A's invocation to finish | The wait is satisfied immediately. A failed. |

**Accepted in D21.** A wait cannot miss completion even if the invocation finishes while the wait is being established. The continuation may run later. This covers [cancellation before the body runs](../DESIGN-STATUS.md#d20--early-acceptance-for-latest-with-debounce) as well as success and failure. A handler activated after completion receives no replay.

The rejected alternative treated completion as a future occurrence. That would keep event-style waiting uniform but require even a caller holding the exact invocation to arrange observation before starting work or keep a separate record. Try a build that never suspends. Registering immediately after `START` can already be too late.

**What authors can write today.** Directly await the operation if the caller starts it and needs its result. For a separate tab, [instant build](../../examples/instant-build.hlpc) stores an immutable outcome by fresh request ID for the session. A local guarantee covers insertion during the wait. Abandonment ends the session's interest in that result. The builder may still finish physically, and its late artifact cannot replace the recorded outcome.

In the example file, the wrapper can finish successfully after recording a failure value returned by the builder. The tab reads that value from history. Likewise, a local `abandoned` entry does not imply cancellation of the invocation. The event reports settlement of a request in the session.

A valid invocation reference preserves the fact of completion and its classification. The example goes further by retaining the artifact or failure details. In a variant with shorter result retention, let the artifact expire while the invocation remains identifiable. The editor can still report success. Reference expiry and general handler activation remain open.

## Live scoreboard

[Transfer a point](../../examples/live-scoreboard.hlpc) from red to blue. The score changes from (4,3) to (3,4). If a speaker announces 8 and then 7, a perfectly stable screen cannot undo what the audience heard.

**Accepted in D22.** [Atomicity](../../SPECIFICATION.md#7-atomicity-and-state-transitions) protects the display and the reactive handlers in the scoreboard boundary. The inner credit brings the temporary total to 8. The outer correction starts and ends at 7. Neither `total CHANGES` nor `milestone-reached BECOMES true` can trigger a reaction to the credit. The later bonus really does reach 8. The example separately requires ordered announcements and no initial delivery.

Try the credit and debit as separate completed edits. Now 8 and 7 are real totals. A slow display may skip a frame, but the example requires both announcements. Conversely, reading red before the transfer and blue afterwards can manufacture 8 without any completed total of 8. The example requires a coherent read per frame.

[Check explicit effects](../../USAGE.md#reviewing-an-atomic-transition) for the same leak. An event or a loudspeaker call carrying the temporary total can compromise the guarantee. General handler reentrancy and how `WITHIN` resolves a boundary name remain open.

## Waveform preview

[Audio panels](../../examples/waveform-preview.hlpc) share expensive work keyed by clip revision, channel and resolution. [Share](../../libraries/STANDARD.md#share) promises the outcome to waiting callers and leaves cancellation authority open. A panel closing, a render ending and a panel losing permission to display a result are distinct events.

**Local solution.** Give the session control of the job. Give each panel opening a fresh ticket and check it together with the display write. Reopen the same clip in the same slot. A key comparison alone would let the old caller publish, even an old error, over the new display.

**Library question.** What if the last viewer leaves just as another arrives? A delayed stop by clip key can kill a replacement job. Even a stop by job identity can strand a viewer who joined the dying job. If the session cancels unused work, make checking for viewers and closing that job to new callers indivisible. A join that wins keeps the job alive. A later join gets fresh work. The old stop names only the old job.

Keep this as guidance for defining a shared operation. A session that always finishes abandoned renders needs no retirement protocol. Consider a reusable policy only if unrelated domains need the same ownership rule.

## Palette history

[Undo an unlink](../../examples/palette-history.hlpc) while all inks are white. The picture alone cannot distinguish a successful undo from doing nothing. Recolour sky blue. Lake must follow sky, while paper stays white.

[Value capture](../../SPECIFICATION.md#3-boundaries-ownership-and-values) deliberately leaves copying and references open. Freezing the outer collection can still expose edits through mutable entries. Copying each swatch independently can destroy intentional sharing. Merging all equal colours would incorrectly link paper.

**Local solution.** Save a coherent mapping from swatches to ink identities and from inks to colours. Require both mappings to survive later edits. Serial editing supplies the capture boundary here. Concurrent editing would need its own rule for selecting a revision. Keep storage strategy open. A useful test for future snapshot definitions is whether subsequent edits behave as they would have before the undone edit.

## Stylus stream

[A slow brush](../../examples/stylus-stream.hlpc) can skip points. Losing pen-up can leave a stroke open. Keeping pen-up alone still loses the endpoint if its coordinate existed only on a discarded move.

[Streams](../../SPECIFICATION.md#51-pull-and-push) deliberately leave buffering and producer slowdown to the application. Try filling a finite queue entirely with taps. There are no interior moves left to discard.

**Local solution.** Reserve capacity for the beginning and end before accepting a stroke. Refuse visibly when full. Deliver the endpoint with pen-up, or explicitly abort. Use fresh stroke identities so a delayed move cannot extend the next line. Let the brush choose which interior points to retain. A recorder that needs every sample may instead need to slow the producer or report an incomplete recording.

For stream reviews, ask what may be lost, how an accepted unit ends and what happens when only indispensable items remain. A universal dropping policy would choose the wrong trade-off for some devices.

## Blind tea tasting

[A judge writes before the call](../../examples/blind-tasting.hlpc), hands in the card after it, and still beats the reveal. A rule about when the guess was made accepts the card. A rule about custody at the call excludes it. Sealing before the reveal alone permits either reading.

**Local solution.** A witness identifies cards wholly inside the box at the call. Preserve their membership and marks through sealing and counting. A card halfway through the slot misses the cutoff. If all judges must participate, an alternative is to delay closing until each has submitted or explicitly abstained.

The [informal intent](../../SPECIFICATION.md#12-vibe) motivates fairness. It cannot determine which evidence counts. Ask the author to choose the observable act when refining intent into a contract. The example leaves prize eligibility with missing cards open.
