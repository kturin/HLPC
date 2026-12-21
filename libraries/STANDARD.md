# HLPC Standard Library

*HLPC v0.2.2 · Draft · Reusable behaviour*

The Standard Library collects ordinary [extensions](../EXTENSION-GUIDE.md) that apply across domains. It covers [invocation policies](#choosing-a-policy), [state and effect contracts](#state-and-effect-contracts), and [observation and scenarios](#observation-and-scenarios). The definitions remain open to review. Projects may [supply their own definitions](README.md#substituting-a-library).

## Choosing a policy

Start with what an observer should see when two requests arrive close together. Where requests compete, identify which ones share a scope. For example, `PER folder` lets exports to different folders proceed independently.

| Policy | Intended behaviour | Question to settle in the contract | Parameters to consider |
|---|---|---|---|
| `Latest` | Each accepted invocation supersedes earlier unfinished work in its scope. Superseded work loses permission to publish results. | When does a new request count as accepted? | scope, acceptance time, cancellation boundary |
| `First` | Ignore new attempts while an accepted invocation in the scope remains unfinished. | Does time spent waiting to start count? | scope, what counts as unfinished |
| `Queue` | Start accepted work in order, one invocation at a time in each scope. | Does a job keep its place during a retry delay? | capacity, overflow, admission, fairness |
| `Parallel` | Allow independent invocations to overlap. | Must results appear in submission order? | concurrency limit, result ordering |
| `Debounce(duration)` | Replace the waiting request on each new attempt. Start the survivor after the quiet period. | Can continuous input postpone the start indefinitely? | clock, leading/trailing edge, maximum wait |
| `Throttle(duration)` | Limit how frequently work starts. | Which request, if any, survives a burst? | leading/trailing edge, dropped/coalesced work |
| `Share` | Let equivalent requests use the same work in progress. | What happens when one caller cancels its wait? | equivalence key, cancellation ownership |
| `Cache(duration)` | Reuse a previously obtained result while it remains valid. | What invalidates a result before expiry? | key, expiry, invalidation, failure policy |
| `Timeout(duration)` | Bound the wait or execution at a specified boundary. | Can an external operation still take effect after the timeout? | start point, outcome, external cancellation |
| `Retry` | Repeat eligible unsuccessful attempts up to a stated limit. | Which effects can safely be repeated? | attempts, backoff, identity, eligible failures |

## A search already in progress

Search A is running. The user submits B. A returns 100 ms into B's 300 ms quiet period.

- `Debounce(300ms)` delays B. On its own it leaves A free to publish.
- `Latest` prevents A from publishing once B is accepted. A's provider may still finish the request.
- Together, the outcome depends on when B is accepted. The [search comparison](#when-does-a-new-search-supersede-the-old-one) explores both readings.

If the display must reflect the new input immediately, state that requirement directly.

```hlpc
WHEN search-input CHANGES
    START search(search-input)
        WITH Latest
        WITH Debounce(300ms)
        PER search-session

GUARANTEE previous searches become ineligible to publish
    immediately on input change, including during debounce
```

In the [map example](../EXAMPLES.md#can-an-old-lookup-enable-retry), this protects the Retry button as well as the address. An obsolete failure could otherwise enable Retry for a location that has never been searched.

## A job waiting to retry

The [export desk](../examples/queued-exports.hlpc) queues the whole job per folder and retries only the private rendering step. The first job keeps its place during the delay, and a retry cannot append the same document twice. Queuing each attempt separately would let another job pass during the delay.

See the [composition experiments](../design/proposals/policy-composition.md) for alternative orderings. A timeout may leave an external outcome unknown. Retrying an effectful operation requires preserving its logical identity when the effect must occur only once.

## Definition sketches

Each sketch proposes one reading of the policy in isolation. The table above lists choices a project may need to specify differently.

### Admission and overlap

```hlpc
DEFINE First AS invocation-policy
    WHEN invocation is attempted
        accept invocation IF no accepted invocation is unfinished
        OTHERWISE ignore invocation
    INVARIANT at most one accepted unfinished invocation PER scope

DEFINE Latest AS invocation-policy
    WHEN invocation is accepted
        CANCEL previous unfinished invocations in same scope
    GUARANTEE superseded invocations cannot publish results

DEFINE Queue AS invocation-policy
    WHEN invocation is attempted
        accept invocation into waiting queue
    WHEN no invocation is executing AND waiting queue is not empty
        START earliest accepted waiting invocation
    INVARIANT at most one invocation executing PER scope
    GUARANTEE accepted invocations that start do so in acceptance order
    WHEN a waiting invocation is cancelled
        remove it from the waiting queue

DEFINE Parallel AS invocation-policy
    WHEN invocation is accepted AND capacity is available
        START invocation without waiting for earlier independent work to finish
    UNSPECIFIED concurrency limit and result ordering
```

### Timing

```hlpc
DEFINE Debounce(duration) AS invocation-policy
    WHEN invocation is attempted
        replace waiting invocation with newest invocation
        reset quiet period
    WHEN quiet period reaches duration
        START waiting invocation

DEFINE Throttle(duration) AS invocation-policy
    GUARANTEE consecutive starts are at least duration apart
    UNRESOLVED whether to drop intervening attempts or retain the newest
```

### Sharing work and results

```hlpc
DEFINE Share AS invocation-policy
    WHEN equivalent work is already running for a new caller
        join the caller to that work instead of starting another invocation
    GUARANTEE when the shared work finishes each caller still waiting receives its outcome
    UNRESOLVED when cancellation by a caller can stop the shared work

DEFINE Cache(duration) AS invocation-policy
    WHEN a successful result is stored
        retain it for at most duration
    WHEN an equivalent request finds a valid retained result
        RETURN the retained result
    FORBID reuse after invalidation or expiry
    UNRESOLVED how to identify equivalent requests and whether to retain failures
```

### Waiting and repeating

```hlpc
DEFINE Timeout(duration) AS invocation-policy
    WHEN duration elapses from the declared start of the wait without an outcome
        end the wait and report a timeout
    NOT GUARANTEED the external operation has stopped
    UNRESOLVED how the caller handles the timeout

DEFINE Retry AS invocation-policy
    WHEN an attempt finishes with an eligible unsuccessful outcome
        IF attempts remain AND the invocation is still live
            schedule another attempt after the declared delay
    FORBID starting a scheduled attempt after cancellation
    GUARANTEE attempts never exceed the declared limit
```

These are semantic sketches, not executable implementations. The `invocation-policy` interpretation context, admission and start event vocabulary still need definition. In particular, Latest and Debounce must not be composed by simply concatenating independent rules if that changes when supersession takes effect.

![Invocation policy timelines](../diagrams/policies.svg)

## When does a new search supersede the old one?

**Open proposal.** For `Latest` combined with `Debounce(300ms)` in the [search example](#a-search-already-in-progress), accept each search when the handler submits it. Delay only the start of its body. The previous search would lose permission to publish at submission, even if typing continues indefinitely.

To test the proposal, omit the explicit search guarantee for a moment. Assume one session, no other admission rules and no application checks on publication. Search A is running. At 0 ms the handler submits B. At 100 ms A's provider returns. At 200 ms the handler submits C. No further input arrives.

| Observation | Accept on submission (proposed) | Accept after 300 ms of quiet |
|---|---|---|
| May A publish at 100 ms? | No. B already superseded A. | Yes. A is still the latest accepted search. |
| Does B's body run? | No. C cancels B while it waits. | No. C replaces the waiting request before acceptance. |
| What could an observer learn about B? | B was accepted, so its cancellation falls under [`FINISHES`](../SPECIFICATION.md#63-completion-cancellation-and-cleanup). | There is no accepted B invocation to finish. |
| When can C start? | At 500 ms or later. | At 500 ms or later. |

Both readings can produce the same provider calls. Delayed acceptance suits a preview where the last accepted search may keep updating the screen while the user edits a draft. Early acceptance changes what a cancellation log would show. For ten submissions less than 300 ms apart in an initially idle session, the first nine would count as cancellations. With delayed acceptance, none of those nine would count. A cancellation alone would tell us nothing about whether the provider received a request.

Restoring the [search guarantee](#a-search-already-in-progress) rules out A publishing at 100 ms. It still leaves B's lifecycle open. If the handler runs late, even acceptance on submission leaves a gap between the input change and submission. An application can invalidate old results at the input change itself, independently of when it accepts new work. The [map example](../EXAMPLES.md#can-an-old-lookup-enable-retry) illustrates how to check publication separately. Neither reading requires the provider to stop work.

The [policy composition experiments](../design/proposals/policy-composition.md) try the same delay with `First` and ask whether a queued job keeps its place during a retry.

## State and effect contracts

### Durable

Attach `Durable` to state that must survive a restart. In [building access control](../examples/building-access-control.hlpc), the controller needs its unsent audit entries after a power cycle.

```hlpc
DEFINE Durable
    GUARANTEE committed state survives process termination and machine restart
    UNSPECIFIED persistence mechanism
```

The contract covers committed state. It leaves the commit point to the application and makes no promise about destruction of the storage medium.

### Idempotent(key)

Attach `Idempotent` to an operation whose declared effects must occur at most once for a logical key. In [checkout](../examples/payment-checkout.hlpc), two attempts to fulfil the same order share an order identifier even if they run on different servers.

```hlpc
DEFINE Idempotent(key)
    GUARANTEE repeated accepted invocations with same logical key
        do not duplicate declared observable effects
    UNRESOLVED retention and repeated-result contract unless provided
```

`First` alone cannot protect against a second attempt after the first finishes. Specify which effects the key covers and how long the system recognizes it. A caller may still receive a different response on a later attempt.

## Observation and scenarios

### Monitor

A monitor states what an observer should find at a particular point. For example, the [greenhouse monitor](../examples/greenhouse.hlpc) checks the daily water total when an irrigation run finishes. Recording missing water belongs to the controller.

```hlpc
DEFINE Monitor
    GUARANTEE observation does not alter observed behaviour
    UNSPECIFIED observation mechanism
```

### Scenario

A scenario describes a hypothetical sequence and its expected observations. The [Undo archive scenario](../examples/undo-archive.hlpc) asks what happens when an old timer fires after the same message has been archived again.

```hlpc
DEFINE Scenario
    given: initial conditions
    steps: hypothetical occurrences and operations
    expect: propositions about specified observations
    GUARANTEE hypothetical operations cannot affect live system
    UNSPECIFIED verification mechanism
```

The [extension guide](../EXTENSION-GUIDE.md#5-alternative-interpretation-contexts) shows both forms in use. How tools interpret their contents remains [an open question](../design/proposals/define-bootstrapping.md).
