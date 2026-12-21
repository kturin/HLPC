# Built-in libraries

*HLPC v0.2.2 · Draft*

HLPC ships reusable vocabulary as ordinary [extensions](../EXTENSION-GUIDE.md). “Built-in” describes who supplies the library. D15 gives project authors the same expressive capabilities as library authors. How to define contexts such as `invocation-policy` [remains open](../design/proposals/define-bootstrapping.md) for both.

| Library | What it describes |
|---|---|
| [Standard](STANDARD.md) | Invocation policies, state and effect contracts, monitors and scenarios |
| [UI](UI.md) | Activation, input, display, alerts, toggling and selection |
| [SQL](SQL.md) | Reading and changing rows, committing a transaction and recovering its outcome |

Each candidate has an HLPC `DEFINE` sketch. The sketches describe draft behaviour. [D20](../design/DESIGN-STATUS.md#d20--early-acceptance-for-latest-with-debounce) settles the default for standard `Latest` combined directly with `Debounce` without other admission constraints. `UNRESOLVED` marks a decision still to make, while `UNSPECIFIED` leaves the choice to whoever implements the definition.

## Substituting a library

A project may replace a whole library or individual definitions with its own. When a difference matters, identify the definition in use and state the observable difference. For example, a project's queue might reject new arrivals at capacity. Readers then need to know how the caller learns that a job was rejected.

The [decision on library ownership](../design/DESIGN-STATUS.md#d15--built-in-libraries-use-ordinary-extensions) leaves imports, name resolution and version selection open. A project can describe its choice in prose today.
