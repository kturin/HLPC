# Which operation owns the wait?

**Open proposal.** When two policies interact, try putting them on separate operations before assigning a meaning to the order of the `WITH` lines. Name the work that occupies a place, the scope it occupies and the observation that releases it.

The [policy sketches](../../libraries/STANDARD.md#invocation-policies) give each policy a job. The [accepted rule for Latest with Debounce](../DESIGN-STATUS.md#d20--early-acceptance-for-latest-with-debounce) is specific to that pairing. The combinations below remain open. The following comparisons test whether the existing vocabulary can express the intended difference.

## Does a retry go to the back of the queue?

In [queued exports](../../examples/queued-exports.hlpc), a report desk accepts A and then B for the same folder. A's first rendering attempt returns `busy` at 0 ms. B arrives at 100 ms. A must wait at least one second before trying again. Suppose B could finish in 50 ms and both remaining calls succeed.

| What the desk queues | Earliest possible behaviour for B | First document appended |
|---|---|---|
| An entire export, including the wait and its retry | B waits for A to publish and finish. | A |
| Individual attempts, with A's retry submitted only after its delay | B can start at 100 ms and publish at 150 ms. | B if it takes that opportunity |

Both schedules can keep renderer calls from overlapping. Counting simultaneous calls would miss the difference. Inspect the folder or the publication order of `delivered` events. The desk explicitly includes publication in settlement. [Atomicity alone](../../SPECIFICATION.md#7-atomicity-and-state-transitions) gives no guarantee that a subscriber processes events in that order.

The example chooses the first row. Its outer `Queue` sees one invocation per job. The inner `Retry` sees one rendering attempt at a time. A busy response can trigger another render without repeating the append. A second folder has its own queue.

To try the second row, move the queue inside the retry boundary. This fragment replaces the request handler and operation structure for the experiment. Keep the same retry limit, cancellation checks and private renderer.

```hlpc
WHEN export-requested RECEIVES folder, job, snapshot
    START export(folder, job, snapshot)

ASYNC ACTION export TAKES folder, job, snapshot
    LET outcome = AWAIT submit-attempt(folder, job, snapshot)
        WITH Retry
        PER job
    settle the live job and publish its final outcome atomically as in the example

ASYNC ACTION submit-attempt TAKES folder, job, snapshot
    RETURN AWAIT render-attempt(job, snapshot)
        WITH Queue
        PER folder
```

In this variant the queue protects rendering only. Even after a successful render, another job could render before the first publishes. If the requirement concerns delivery order alone, a third design could render concurrently and hold completed documents until all earlier jobs have settled. It would need space for those documents and a way to skip failed or cancelled jobs.

### Try to break the promise

Apply each change separately to the original example.

| Change | What must remain observable? |
|---|---|
| Cancel A at 200 ms during the delay. | B can proceed. A's timer cannot resurrect A. |
| Cancel B while it is waiting behind A. | A keeps its place and its retry. B never calls the renderer. Unlike a discarded edit awaiting admission, B was accepted, so its cancellation falls under `FINISHES`. |
| A's second call returns `busy`. | One `failed` event for A precedes B's start. No third attempt runs. |
| Cancellation races with A's successful append. | Either cancellation wins and nothing appears for A, or the document and delivery event stand together. |
| A renderer writes directly to the folder. | The example's assumption fails. Suppressing a late continuation cannot prevent that external write. |

In the [editor](../../examples/intent-editor.hlpc), a similar distinction matters even without cancellation. Manual and periodic saves queue the whole `save-document` operation. The snapshot is captured inside it. If the first save succeeds before the next starts and no edits intervened, the next invocation can stop at `NOT can-save`. Capturing a snapshot on every click would be a different promise.

## Does the first edit win a quiet period?

Use the [search timeline](../../libraries/STANDARD.md#when-does-a-new-search-supersede-the-old-one) with an initially idle session. Replace `Latest` with `First`. Submit “ca” at 0 ms and “cat” at 200 ms. Assume a 300 ms quiet period and no further input.

| Arrangement | Which query can start first? | Why? |
|---|---|---|
| Admit through `First` before the delay. Ignored edits never reach the timer. | “ca” at 300 ms or later | The first waiting invocation already counts as unfinished. |
| Collect edits first. Submit only the survivor to `First`. | “cat” at 500 ms or later | Both edits reach the timer. Only one reaches admission. |

Now put a previous search in progress until 600 ms. Under the second arrangement, if “cat” reaches `First` at 500 ms it is ignored. Finishing the previous search at 600 ms does not replay the ignored attempt. A field that must eventually search the final text needs a different contract.

D20 does not settle this case. `First` can ignore work that `Latest` would accept, so moving the delay changes which edits can even reach the timer.

## What should the author have to specify?

- **Explicit operations.** The export example gives attempts their own identity and a narrower effect boundary. Readers have to follow an extra call.
- **A guarantee on one operation.** “Later exports for this folder cannot start during a retry delay” states the ordering directly. It still leaves open what is repeated and how cancellation releases the place.
- **A reusable definition.** If several modules share the contract, try a definition that takes the queue key, the operation to repeat and the eligible outcomes. Check whether two users agree on the publication boundary before sharing it.

For now, prefer the explicit operations where repeating the wrong action could duplicate an effect. Keep the short guarantee where only the observable order matters. Neither experiment requires a new keyword.

**Review question.** If a writer puts both policies on one call without a guarantee, should reversing the lines change the result? Try predicting the first document and the first query before choosing a rule.
