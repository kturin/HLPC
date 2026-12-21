# Can Pay become enabled while the answer is still unknown?

**Open proposal for the [checkout sketch](../../examples/payment-checkout.hlpc).** Keep a submission unresolved from before its first possible transmission until the client has evidence about that particular submission. This is a proposed client contract. The server already has its own obligations.

## Reproduce the gap

The current sketch has no trigger that cancels a submission while the tab stays open. For this experiment, add a local stop request that interrupts the wait but leaves the checkout visible. Start with an unpaid checkout, no active attempt in the displayed snapshot, a valid quote and method, and Pay enabled.

1. The customer clicks Pay. `submit-payment` sets `submitting` and persists submission identity S.
2. The server records an attempt for S. Its response is delayed.
3. Cancel the local `submit-payment` invocation while it awaits confirmation. Do not send the business request `request-cancellation`.
4. Suppose `FINALLY` clears `submitting` and starts a refresh. Inspect the button after `First` releases the invocation and **before** the refresh returns.

| Interpretation of the cancelled wait | `uncertain` at step 4 | Pay |
|---|---|---|
| The caller runs `ON FAILURE` before cleanup. | True | Disabled |
| The caller skips the remaining body and runs only cleanup. | False | Enabled |

The second reading exposes a window in which another click can generate a new submission identity. The server can still return the existing active attempt. A second click does not demonstrate a second charge.

The periodic refresh condition is false in the second row, so the client depends on the refresh started by cleanup. The draft leaves [exceptional outcome handling](../../SPECIFICATION.md#21-grammatical-composition-working) open. Making every interruption run `ON FAILURE` would mask this particular gap while leaving recovery after a tab closes unexplained.

## Put the obligation on the submission

Try adding these constraints to the client module. They use the existing durable submission identity and allow either interpretation of the cancelled wait.

```hlpc
GUARANTEE before a confirmation can leave the client, its submission identity
    is recoverable as unresolved and Pay is disabled
GUARANTEE recovery checks for an unresolved submission before enabling Pay
GUARANTEE Pay stays disabled while the submission is unresolved
FORBID replacing an unresolved submission identity with a new one
FORBID clearing uncertainty about a submission on evidence for another submission
UNRESOLVED how to prove a delayed request can no longer create an attempt
```

One implementation could mark S unresolved when persisting it and set `uncertain` before sending. Cleanup could clear `submitting` without clearing `uncertain`. On recovery the client would reconstruct that flag from the durable record. A refresh would need to associate its evidence with S and check that S is still current when applying the update.

The cost is visible if the tab closes after persistence but before transmission. The client may have to recover a submission the server has never seen. A protocol could allow replay of the same identity and original request, or let the server permanently close that identity against future creation. Either option needs an explicit server contract. Waiting indefinitely preserves the restriction but gives the customer no route to completion.

## Change one observation at a time

For each row, begin with S unresolved. Assume the usual quote and method checks still apply.

| New observation | Expected client behaviour under the proposal |
|---|---|
| A fresh snapshot says unpaid and lists no attempt, but S may still be in transit. | Keep Pay disabled. Snapshot freshness alone cannot exclude later acceptance. |
| A delayed response resolves an earlier submission R. | Leave S unresolved even if the order data is newer than the displayed data. |
| The server links S to an active attempt. | Resolve the submission and reflect the active attempt together. Pay stays disabled. |
| The server definitively rejects S because the quote changed. | Resolve S and require acceptance of the new quote before enabling Pay. |
| The customer requests cancellation of an active attempt. | Continue tracking the attempt until there is evidence of its outcome. |

The third row distinguishes knowing *which attempt exists* from knowing *whether it succeeded*. Clearing `uncertain` before the snapshot records that attempt would briefly expose the same button race.

## Where should this rule live?

Compare the [editor](../../examples/intent-editor.hlpc). A save can return `unknown` after storage accepted a write. The editor must reconcile the previous write identity before the next write. It can keep accepting text edits throughout. Checkout can likewise refresh its display while withholding permission to submit again.

Both examples can express the restriction with ordinary state and guarantees. A reusable definition would need each domain to supply the identity, the evidence that resolves it and the actions that must wait. A general rule about which handler runs cannot supply those three facts.

**Question for review.** Should the checkout sketch require the button to remain disabled across this gap, or allow another click and rely on the server to recover the active attempt? The former requires a recovery path for unsent submissions. The latter needs an explanation of how another click preserves access to the first submission's outcome.
