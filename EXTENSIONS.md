# Extension model and reusable behavioural vocabulary

*v0.2.0-draft · Experimental semantics*

## 1. Language ownership

![Language ownership](diagrams/ownership.svg)

The language should be able to describe reusable concepts without turning every useful concept into a reserved keyword. UI controls, transactions, monitoring, scenarios, storage and invocation policies belong to different abstraction layers. The author explicitly endorsed separating domain vocabulary from uppercase language constructs and exploring definitions in HLPC itself.

`DEFINE` is our proposed general-purpose mechanism. It specifies what a reusable concept means, not necessarily how to instantiate or implement it. It is not yet a class system, macro system or formal metaprogramming facility.

The provisional visual convention is uppercase for language semantics, PascalCase for extensions, and kebab-case for application concepts. This draft uses PascalCase even for standard policies to test the strongest version of semantic economy. Standardizing an extension does not require making it a primitive.

## 2. Domain abstractions

```hlpc
DEFINE Button
    STATE visible = true
    STATE enabled = true
    EVENT clicked
    FORBID emitting clicked WHILE NOT enabled OR NOT visible
    UNSPECIFIED visual representation

Button login-button
    DERIVE enabled = credentials-valid
    DERIVE visible = NOT authenticated

WHEN login-button.clicked
    START authenticate(credentials)
```

This distinguishes persistent property relationships from imperative effects. `show(alert)` is a domain operation; `DERIVE visible = condition` is a persistent relationship. A plain `=` in an instance is provisionally an initial/configuration value; use `DERIVE` when continuous dependency is intended. Property overrides, default values, ownership and parameter binding need more design.

A different domain:

```hlpc
DEFINE HttpEndpoint
    CONST path
    CONST method
    EVENT request-received(request)
    GUARANTEE every accepted request receives a response
        OR an explicit connection failure

HttpEndpoint user-endpoint
    path = "/users"
    method = get
```

No framework or runtime is implied. Extensions can also be contracts attached to an existing operation or state.

## 3. Persistence, repeatability and transactions

```hlpc
DEFINE Durable
    GUARANTEE committed state survives process termination and machine restart
    UNSPECIFIED persistence mechanism

STATE payment-attempts = []
    WITH Durable
```

The illustrated durability boundary does not promise survival of storage destruction or other unspecified failures.

```hlpc
DEFINE Idempotent(key)
    GUARANTEE repeated accepted invocations with same logical key
        do not duplicate declared observable effects
    UNRESOLVED retention and repeated-result contract unless provided

ASYNC ACTION fulfill-order(order-id)
    WITH Idempotent(order-id)
    perform fulfillment
```

Idempotency differs from local overlap protection: repeated invocations can happen days later, on different servers, or after a crash. A key, durable identity retention, concurrency behaviour, failure handling and the precise effect must be defined when significant. Equal return values are not automatically implied.

```hlpc
DEFINE Transaction
    GUARANTEE all enclosed durable changes commit OR none commit
    GUARANTEE declared conflicting operations are serialized
    GUARANTEE committed changes survive server restart

Transaction WITHIN checkout-storage
    reserve-inventory(order)
    record-payment-attempt(order)
```

This example chooses particular isolation and durability guarantees. Other transaction abstractions may choose different ones. `ATOMIC` is concerned with observation of a transition, whereas failure atomicity, conflict isolation, durability and compensation are separately expressible. A transaction cannot undo arbitrary external side effects just by enclosing them. The exact semantics of a block extension and `WITHIN` are working notation.

## 4. Standard invocation policies (candidate library)

| Concept | Proposed behavioural contract | Significant parameters |
|---|---|---|
| `Latest` | New accepted work supersedes previous unfinished work; obsolete continuations cannot publish. | scope, acceptance time, cancellation boundary |
| `First` | Ignore overlapping attempts while accepted invocation is unfinished. | scope, what counts as unfinished |
| `Queue` | Accept work and begin in acceptance order, without overlap in scope. | capacity, overflow, admission, fairness |
| `Parallel` | Permit independent invocations to overlap. | concurrency limit, result ordering |
| `Share` | Reuse equivalent in-progress work. | equivalence key, cancellation ownership |
| `Debounce(duration)` | Delay initiation until input has remained quiet for duration. | clock, leading/trailing edge, maximum wait |
| `Throttle(duration)` | Limit initiation frequency. | leading/trailing edge, dropped/coalesced work |
| `Timeout(duration)` | Bound waiting or execution at a declared boundary. | start point, outcome, external cancellation |
| `Retry` | Repeat specified unsuccessful outcomes under a bounded policy. | attempts, backoff, identity, eligible failures |
| `Cache(duration)` | Reuse retained results within declared validity constraints. | key, expiry, invalidation, failure policy |

These policies are not a complete formal library. The following definitions illustrate an in-language route towards one.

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
    GUARANTEE accepted invocations start in acceptance order

DEFINE Debounce(duration) AS invocation-policy
    WHEN invocation is attempted
        replace waiting invocation with newest invocation
        reset quiet period
    WHEN quiet period reaches duration
        START waiting invocation
```

These are semantic sketches, not executable implementations. The `invocation-policy` interpretation context, admission and start event vocabulary still need definition. In particular, Latest and Debounce must not be composed by simply concatenating independent rules if that changes when supersession takes effect.

```hlpc
WHEN search-input CHANGES
    START search(search-input)
        WITH Latest
        WITH Debounce(300ms)
        PER search-session

GUARANTEE previous searches become ineligible to publish
    immediately on input change, including during debounce
```

The final guarantee disambiguates a real policy-composition question. Physical cancellation is not promised. A `Timeout` may leave an external outcome unknown; a `Retry` of an effectful operation must preserve its required logical identity and must not equate transport failure with absence of effect.

![Invocation policy timelines](diagrams/policies.svg)

## 5. Alternative interpretation contexts

`Monitor` and `Scenario` are accepted as extension concepts rather than reserved constructs. They suggest that a definition may describe not just an object but the semantic role of its contents.

```hlpc
DEFINE Monitor
    GUARANTEE observation does not alter observed behaviour
    UNSPECIFIED observation mechanism

Monitor lookup-consistency
    WHEN address-published(result)
        expect: result.location is current-location

DEFINE Scenario
    given: initial conditions
    steps: hypothetical occurrences and operations
    expect: propositions about specified observations
    GUARANTEE hypothetical operations cannot affect live system
    UNSPECIFIED verification mechanism

Scenario stale-result
    given:
        location A is being resolved
    steps:
        user selects B
        lookup B completes before lookup A
    expect:
        displayed address belongs to B
```

The monitor's observations are assertions rather than instructions that change the observed system. A scenario's contents are hypothetical, not live operations. The extension cannot guarantee formal verification merely by naming it. Tooling must understand or explicitly report uncertainty about these contexts.

## 6. Open extension questions

- How are extension categories and context semantics themselves introduced? Is some trusted interpretation necessary to bootstrap them?
- How do names resolve across modules? How are reusable concepts versioned and discovered?
- How do parameters, properties, local state, defaults and derived bindings work?
- Can block extensions constrain the enclosed statements? Can modifiers attach to declarations and invocations using the same model?
- What is the algebra of policy composition, especially acceptance versus initiation, shared key identity and cancellation?
- Can an extension redefine a kernel construct? The suggested answer is no: a reusable concept must not silently alter the established meaning of a kernel keyword.

A small semantic kernel with an expressive, potentially self-describing standard library is the design direction, not yet an implemented feature.
