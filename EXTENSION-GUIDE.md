# Writing and using extensions

*v0.2.2 · Experimental semantics*

To use an existing definition, start with the [built-in libraries](libraries/README.md) or your project's definitions. To write one, choose the behaviour readers need to rely on and leave implementation choices open. The sketches below illustrate the extension mechanism.

## 1. Language ownership

![Language ownership](diagrams/ownership.svg)

Projects and built-in libraries can supply extensions at the same level. The diagram groups reusable behaviours broadly. `Latest` and `Queue` govern invocations, while `Idempotent` and `Durable` describe effect and persistence contracts.

The language should be able to describe reusable concepts without turning every useful concept into a reserved keyword. UI controls, transactions, monitoring, scenarios, storage and invocation policies belong to different abstraction layers. The author explicitly endorsed separating domain vocabulary from uppercase language constructs and exploring definitions in HLPC itself.

`DEFINE` is our proposed general-purpose mechanism. It specifies what a reusable concept means, not necessarily how to instantiate or implement it. It is not yet a class system, macro system or formal metaprogramming facility.

The provisional visual convention is uppercase for language semantics, PascalCase for extensions, and kebab-case for application concepts. This draft uses PascalCase even for standard policies to test the strongest version of semantic economy. Standardizing an extension does not require making it a primitive.

To substitute a definition, name the library or project definition in use and describe any difference that affects callers. For example, a queue that rejects excess jobs needs to say how the caller learns of rejection. The [library index](libraries/README.md) describes the current conventions.

## 2. Domain abstractions

Use the [UI library's Button](libraries/UI.md#button) when activation depends on visibility and availability. This instance derives both properties from the login form.

```hlpc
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
DEFINE DurableTransaction
    GUARANTEE all enclosed durable changes commit OR none commit
    GUARANTEE declared conflicting operations are serialized
    GUARANTEE committed changes survive server restart

DurableTransaction WITHIN checkout-storage
    reserve-inventory(order)
    record-payment-attempt(order)
```

The [checkout example](examples/payment-checkout.hlpc) uses this contract. The [SQL library’s Transaction](libraries/SQL.md#transaction) specifies rollback and leaves isolation open. Other transaction abstractions may choose different ones. `ATOMIC` is concerned with observation of a transition, whereas failure atomicity, conflict isolation, durability and compensation are separately expressible. A transaction cannot undo arbitrary external side effects just by enclosing them. The exact semantics of a block extension and `WITHIN` are working notation.

## 4. Attach a policy to an invocation

Use `WITH` to attach a policy. Use `PER` to identify the work that competes under that policy. For example, two export buttons for the same folder can share a queue.

```hlpc
WHEN export-requested(folder, job, snapshot)
    START export(folder, job, snapshot)
        WITH Queue
        PER folder
```

Choose the operation boundary deliberately. In [queued exports](examples/queued-exports.hlpc), the queue surrounds the entire export, including the wait for a retry. Moving it to the rendering attempt would let another job pass during the wait.

When writing a policy, describe what happens on an attempt, on acceptance and when work starts. State what observers may still see after cancellation. Compare the [policy definitions](libraries/STANDARD.md#definition-sketches) and the [search example](libraries/STANDARD.md#when-does-a-new-search-supersede-the-old-one) before relying on a particular ordering of policies.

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

Built-in libraries and project definitions use the same extension mechanism. Projects may substitute their own definitions. How much of that mechanism HLPC can describe in its own terms remains open.
