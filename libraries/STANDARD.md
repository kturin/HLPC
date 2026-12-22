# HLPC Standard Library

*HLPC v0.2.3 · Draft · Reusable behaviour*

Choose an [invocation policy](#invocation-policies) to control when work starts or overlaps, a [state or effect contract](#state-and-effect-contracts) to describe what survives or repeats, or a [monitor or scenario](#observation-and-scenarios) to check an expectation.

These [ordinary extensions](../EXTENSION-GUIDE.md) are draft definitions. [D20](../design/DESIGN-STATUS.md#d20--early-acceptance-for-latest-with-debounce) settles [how Latest and Debounce work together](#when-does-a-new-search-supersede-the-old-one). Projects may [supply their own definitions](README.md#substituting-a-library).

## Invocation policies

An **attempt** requests work. **Acceptance** means the system has taken responsibility for that invocation. **Initiation** is when its body starts. An accepted invocation can finish by cancellation before its body starts.

A **scope** identifies which invocations compete. For example, `PER folder` lets exports to different folders proceed independently. The `invocation-policy` interpretation context, admission and start event vocabulary still need definition.

### What happens when B and C arrive while A is running?

A, B and C arrive in the same scope at times 0, 1 and 2. Without interruption, A takes 3 time units and B and C take 2 each. Requests publish results only on successful completion. The queue has room and there is enough capacity for independent requests to overlap.

Each row shows a possible schedule under one policy.

[![Latest cancels A and B, though their providers may keep working. First runs only A. Queue runs A, B and C in order. Parallel lets them overlap.](../diagrams/policies.svg)](../diagrams/policies.svg)

### Latest

An accepted invocation immediately supersedes earlier unfinished invocations in the same scope. They lose permission to publish results, including errors and status updates. A provider may still finish its physical work. With [Debounce](#debounce) on the same invocation and no other admission rule, acceptance occurs at submission.

```hlpc
DEFINE Latest AS invocation-policy
    GUARANTEE acceptance occurs on submission when combined directly with Debounce
        on the same invocation without other admission constraints
    WHEN invocation is accepted
        CANCEL previous unfinished invocations in same scope
    GUARANTEE superseded invocations cannot publish results
```

### Debounce

Wait for a quiet period of `duration` before starting the body. Each new attempt replaces the waiting request and resets the timer. Continuous input can postpone the start indefinitely. On its own this policy leaves running work free to publish. With [Latest](#latest), replacing an accepted waiting invocation cancels it.

```hlpc
DEFINE Debounce AS invocation-policy TAKES duration
    WHEN invocation is attempted
        replace waiting invocation with newest invocation
        reset quiet period
    WHEN quiet period reaches duration AND a live invocation is waiting
        START the body of the waiting invocation
```

### First

Keep the first accepted invocation in a scope and ignore competing attempts until it finishes. Ignored attempts do not run later. Whether an edit enters this scope before a quiet period depends on [where the delay occurs](../design/proposals/policy-composition.md#does-the-first-edit-win-a-quiet-period).

```hlpc
DEFINE First AS invocation-policy
    WHEN invocation is attempted
        accept invocation IF no accepted invocation is unfinished
        OTHERWISE ignore invocation
    INVARIANT at most one accepted unfinished invocation PER scope
```

### Queue

Start accepted work in order without overlap in the same scope. Choose capacity, overflow handling and fairness where they matter. The [export desk](../examples/queued-exports.hlpc) queues the whole job per folder, including its retry delay. [Queuing individual attempts](../design/proposals/policy-composition.md#does-a-retry-go-to-the-back-of-the-queue) lets another job pass.

```hlpc
DEFINE Queue AS invocation-policy
    WHEN invocation is attempted
        accept invocation into waiting queue
    WHEN no invocation is executing AND waiting queue is not empty
        START earliest accepted waiting invocation
    INVARIANT at most one invocation executing PER scope
    GUARANTEE accepted invocations that start do so in acceptance order
    WHEN a waiting invocation is cancelled
        remove it from the waiting queue
```

### Parallel

Allow independent work to overlap when capacity permits. Specify a concurrency limit or delivery order if callers rely on either.

```hlpc
DEFINE Parallel AS invocation-policy
    WHEN invocation is accepted AND capacity is available
        START invocation without waiting for earlier independent work to finish
    UNSPECIFIED concurrency limit and result ordering
```

### Throttle

Space starts at least `duration` apart. Unlike a quiet period, this limit can allow work to start during continuous input. Specify which request survives a burst if the distinction matters.

```hlpc
DEFINE Throttle AS invocation-policy TAKES duration
    GUARANTEE consecutive starts are at least duration apart
    UNRESOLVED whether to drop intervening attempts or retain the newest
```

### Share

Let callers with equivalent requests join work already in progress. Identify the key that makes requests equivalent and decide who can cancel the underlying work.

```hlpc
DEFINE Share AS invocation-policy
    WHEN equivalent work is already running for a new caller
        join the caller to that work instead of starting another invocation
    GUARANTEE when the shared work finishes each caller still waiting receives its outcome
    UNRESOLVED when cancellation by a caller can stop the shared work
```

### Cache

Reuse a valid result for up to `duration` after storage. Specify the lookup key and what invalidates a result before expiry. [Share](#share) covers work still in progress.

```hlpc
DEFINE Cache AS invocation-policy TAKES duration
    WHEN a successful result is stored
        retain it for at most duration
    WHEN an equivalent request finds a valid retained result
        RETURN the retained result
    FORBID reuse after invalidation or expiry
    UNRESOLVED how to identify equivalent requests and whether to retain failures
```

### Timeout

Limit a wait to `duration` from a declared starting point. Timing out can leave the external outcome unknown. When combining with [Retry](#retry), specify whether the deadline covers each attempt or the whole operation.

```hlpc
DEFINE Timeout AS invocation-policy TAKES duration
    WHEN duration elapses from the declared start of the wait without an outcome
        end the wait and report a timeout
    NOT GUARANTEED the external operation has stopped
    UNRESOLVED how the caller handles the timeout
```

### Retry

Repeat only eligible unsuccessful attempts. State the attempt limit and the delay before each retry. The [export desk](../examples/queued-exports.hlpc) specifies eligible outcomes and timing in local guarantees. A lost response can conceal a completed effect. Preserve the logical identity of work that must be [idempotent](#idempotent).

```hlpc
DEFINE Retry AS invocation-policy
    WHEN an attempt finishes with an eligible unsuccessful outcome
        IF attempts remain AND the invocation is still live
            schedule another attempt after the declared delay
    FORBID starting a scheduled attempt after cancellation
    GUARANTEE attempts never exceed the declared limit
```

## State and effect contracts

### Durable

Attach `Durable` to state that must survive a restart. In [building access control](../examples/building-access-control.hlpc), the controller needs its unsent audit entries after a power cycle.

```hlpc
DEFINE Durable AS state-contract
    GUARANTEE committed state survives process termination and machine restart
    UNSPECIFIED persistence mechanism
```

The contract covers committed state. It leaves the commit point to the application and makes no promise about destruction of the storage medium.

### Idempotent

Attach `Idempotent` to an operation whose declared effects must occur at most once for a logical key. In [checkout](../examples/payment-checkout.hlpc), two attempts to fulfil the same order share an order identifier even if they run on different servers.

```hlpc
DEFINE Idempotent AS operation-contract TAKES key
    GUARANTEE repeated accepted invocations with same logical key
        do not duplicate declared observable effects
    UNRESOLVED retention and repeated-result contract unless provided
```

`First` alone cannot protect against a second attempt after the first finishes. Specify which effects the key covers and how long the system recognizes it. A caller may still receive a different response on a later attempt.

## Observation and scenarios

### Monitor

A monitor states what an observer should find at a particular point. For example, the [greenhouse monitor](../examples/greenhouse.hlpc) checks the daily water total when an irrigation run finishes. Recording missing water belongs to the controller.

```hlpc
DEFINE Monitor AS interpretation-context
    GUARANTEE observation does not alter observed behaviour
    UNSPECIFIED observation mechanism
```

### Scenario

A scenario describes a hypothetical sequence and its expected observations. The [Undo archive scenario](../examples/undo-archive.hlpc) asks what happens when an old timer fires after the same message has been archived again.

```hlpc
DEFINE Scenario AS interpretation-context
    given: initial conditions
    steps: hypothetical occurrences and operations
    expect: propositions about specified observations
    GUARANTEE hypothetical operations cannot affect live system
    UNSPECIFIED verification mechanism
```

The [extension guide](../EXTENSION-GUIDE.md#5-alternative-interpretation-contexts) shows both forms in use. How tools interpret their contents remains [an open question](../design/proposals/define-bootstrapping.md).

## Combining policies

### When does a new search supersede the old one?

**Accepted default ([D20](../design/DESIGN-STATUS.md#d20--early-acceptance-for-latest-with-debounce)).** When the standard `Latest` and `Debounce USING duration` apply directly to the same invocation with no other admission constraints, accept it on submission. Supersede previous unfinished work immediately. Only the start of the new body waits for quiet.

```hlpc
WHEN query CHANGES TO value
    START search(value)
        WITH Latest
        WITH Debounce USING 300ms
        PER search-session
```

If another edit replaces the waiting search, its [`FINISHES WITH cancelled`](../SPECIFICATION.md#63-completion-cancellation-and-cleanup) is observable even if the body never ran. A cancellation tells us nothing about whether a provider received a request. Previously displayed results remain a separate presentation choice.

### Delayed acceptance

To let an existing search keep publishing while the user types, debounce the operation that submits searches. Only a surviving edit reaches `search`. The quiet period belongs to `submit-search`.

```hlpc
WHEN query CHANGES TO value
    START submit-search(value)
        WITH Debounce USING 300ms
        PER search-input

SYNC ACTION submit-search TAKES value
    START search(value)
        WITH Latest
        PER search-session

GUARANTEE each search is accepted when submit-search submits it
```

The explicit guarantee fixes acceptance for this example. An edit replaced before submission has no `search` invocation to finish. Observers of `submit-search` are observing different work. This arrangement needs no rule about the order of `WITH` lines.

### A search already in progress

In the [worked example](../examples/search-acceptance.hlpc), A is searching for “car”. The handler receives B (“cart”) at 0 ms and C (“carts”) at 200 ms. Assume prompt handling and no further edits.

| Observation | Debounce the search | Debounce submission |
|---|---|---|
| A returns at 100 ms. May it publish? | No. B superseded A at 0 ms. | Yes. A is still the latest accepted search. |
| What happens to B at 200 ms? | B finishes cancelled without starting its body. | Its pending submission is replaced. No search for B exists. |
| When is C accepted as a search? | At 200 ms. | When the helper submits it, at 500 ms or later. |
| When can C's search body start? | At 500 ms or later. | At 500 ms or later. |

The provider can receive identical requests in either design. Inspect the published results and the **search** cancellation history to tell them apart.

If the input changes before the handler runs, there is a gap before submission. The [map example](../EXAMPLES.md#can-an-old-lookup-enable-retry) closes it with an application guarantee that also protects the Retry button.

```hlpc
GUARANTEE previous searches become ineligible to publish
    immediately on input change, including during debounce
```

Other combinations remain [open for review](../design/proposals/policy-composition.md), including `First` with `Debounce` and `Queue` with `Retry`.
