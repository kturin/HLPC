# Writing and using extensions

*v0.2.3 · Experimental semantics*

To use an existing definition, start with the [built-in libraries](libraries/README.md) or your project's definitions. To write one, choose the behaviour readers need to rely on and leave implementation choices open. The sketches below illustrate the extension mechanism.

## 1. Language ownership

A project can define its own extensions or use [built-in libraries](libraries/README.md). Both have the same standing. An application can also use core constructs directly.

| Who supplies the meaning? | Example | What it describes |
|---|---|---|
| HLPC | `STATE` | A value that can change |
| An application | `resolve-address(location)` | A call to an operation the project defines |
| A project extension | `DurableTransaction` | A transaction with [project-specific guarantees](#3-persistence-repeatability-and-transactions) |
| The UI library | [`Button`](libraries/UI.md#button) | A control the user can activate |
| The Standard Library | [`Latest`](libraries/STANDARD.md#latest) | Which invocations may still publish |
| The Standard Library | [`Idempotent`](libraries/STANDARD.md#idempotent) | Which effects may occur at most once per key |
| The Standard Library | [`Durable`](libraries/STANDARD.md#durable) | Which state must survive a restart |

`DEFINE` is our proposed general-purpose mechanism. It specifies what a reusable concept means, not necessarily how to instantiate or implement it. It is not yet a class system, macro system or formal metaprogramming facility.

[Recommended practice](design/DESIGN-STATUS.md#d23--indicating-an-extension-category-with-as) is to write `DEFINE Name AS category` when the category helps readers understand how to use the definition. For example, [`DEFINE Latest AS invocation-policy`](libraries/STANDARD.md#latest) tells readers to apply the policy to an invocation. Explain unfamiliar categories and show a use alongside the definition. Omitting the category remains valid. The label alone cannot define how a reader should interpret the body.

The library sketches use `archetype` for an instance with members, `block` for a group of statements, and `interpretation-context` for observations or scenarios. `state-contract` and `operation-contract` describe where a contract attaches. These are descriptive labels. Their interpretation still depends on the definition and its context.

For example, `DEFINE RadioButton AS archetype TAKES group, value` declares the inputs. `RadioButton card-option USING payment-methods, card` supplies them when introducing an instance. A policy uses the same argument convention in `WITH Debounce USING 300ms`.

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

This distinguishes persistent property relationships from imperative effects. `show(alert)` is a domain operation; `DERIVE visible = condition` is a persistent relationship. A plain `=` in an instance is provisionally an initial/configuration value; use `DERIVE` when continuous dependency is intended. Property overrides, default values, ownership and binding across scopes need more design.

For a project-specific example, define an HTTP endpoint and then bind its path and method.

```hlpc
DEFINE HttpEndpoint AS archetype
    CONST path
    CONST method
    EVENT request-received CARRIES request
    GUARANTEE every accepted request receives a response
        OR an explicit connection failure

HttpEndpoint user-endpoint
    path = "/users"
    method = get
```

No framework or runtime is implied. Extensions can also be contracts attached to an existing operation or state.

## 3. Persistence, repeatability and transactions

Use the Standard Library’s [Durable](libraries/STANDARD.md#durable) on state and [Idempotent](libraries/STANDARD.md#idempotent) on an operation. The contracts answer different questions. Can the application recover a record after restart? Can it repeat a request without duplicating an effect?

```hlpc
STATE payment-attempts = []
    WITH Durable
```

The illustrated durability boundary does not promise survival of storage destruction or other unspecified failures.

```hlpc
ASYNC ACTION fulfill-order TAKES order-id
    WITH Idempotent USING order-id
    perform fulfillment
```

Idempotency differs from local overlap protection: repeated invocations can happen days later, on different servers, or after a crash. A key, durable identity retention, concurrency behaviour, failure handling and the precise effect must be defined when significant. Equal return values are not automatically implied.

A project can define a more specific contract for a block of operations. This one belongs to checkout.

```hlpc
DEFINE DurableTransaction AS block
    GUARANTEE all enclosed durable changes commit OR none commit
    GUARANTEE declared conflicting operations are serialized
    GUARANTEE committed changes survive server restart

DurableTransaction WITHIN checkout-storage
    reserve-inventory(order)
    record-payment-attempt(order)
```

The [checkout example](examples/payment-checkout.hlpc) uses this contract. The [SQL library’s Transaction](libraries/SQL.md#transaction) specifies rollback and leaves isolation open. Other transaction abstractions may choose different ones. `ATOMIC` is concerned with observation of a transition, whereas failure atomicity, conflict isolation, durability and compensation are separately expressible. A transaction cannot undo arbitrary external side effects just by enclosing them. The block syntax and [how `WITHIN` identifies a boundary](GLOSSARY.md#within) remain provisional.

## 4. Attach a policy to an invocation

In `START export(job) WITH Queue`, `WITH` attaches a policy to the call. In `RETURN deny WITH revoked`, the tag `deny` takes a reason as data. See [Reading WITH](SPECIFICATION.md#reading-with). Use `PER` to identify the work that competes under that policy. For example, two export buttons for the same folder can share a queue.

```hlpc
WHEN export-requested RECEIVES folder, job, snapshot
    START export(folder, job, snapshot)
        WITH Queue
        PER folder
```

Choose the operation boundary deliberately. In [queued exports](examples/queued-exports.hlpc), the queue surrounds the entire export, including the wait for a retry. Moving it to the rendering attempt would let another job pass during the wait.

When writing a policy, describe what happens on an attempt, on acceptance and when work starts. State what observers may still see after cancellation. Compare the [policy definitions](libraries/STANDARD.md#invocation-policies) and the [search example](libraries/STANDARD.md#when-does-a-new-search-supersede-the-old-one) before relying on a particular ordering of policies.

## 5. Alternative interpretation contexts

The Standard Library sketches [Monitor and Scenario](libraries/STANDARD.md#observation-and-scenarios). D13 establishes both as extension concepts. They suggest that a definition may describe not just an object but the semantic role of its contents.

```hlpc
Monitor lookup-consistency
    WHEN address-published RECEIVES result
        expect: result.location is current-location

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
