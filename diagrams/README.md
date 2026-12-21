# Maintaining diagrams

The diagrams illustrate HLPC concepts. The surrounding text explains which behaviour readers can rely on. Each diagram has an editable Graphviz source (`.dot`) and a matching image (`.svg`). Only regeneration requires Graphviz.

## Update a diagram

1. Find the source in the table below, read the linked sections and edit the matching `.dot` file.
2. From the repository root, regenerate the SVG with Graphviz. For example, to update the lifecycle diagram, run

   ```sh
   dot -Tsvg diagrams/lifecycle.dot -o diagrams/lifecycle.svg
   ```

3. Open the SVG and check labels, arrows and spacing. Preview it in each document that uses it. Keep the source, image and any changes to the explanation together.

## Where to check the result

| Source | Related sections |
|---|---|
| [intent.dot](intent.dot) | [Project overview](../README.md) and [the subject of HLPC](../MANIFESTO.md#i-the-subject-is-intent) |
| [effects.dot](effects.dot) | [Effects and time](../SPECIFICATION.md#4-operations-effects-and-time) |
| [reactivity.dot](reactivity.dot) | [Relationships and events](../SPECIFICATION.md#5-control-relationships-and-events) |
| [lifecycle.dot](lifecycle.dot) | [Completion, cancellation and cleanup](../SPECIFICATION.md#63-completion-cancellation-and-cleanup) |
| [policies.dot](policies.dot) | [Invocation policies](../SPECIFICATION.md#64-invocation-policies) and [Standard Library sketches](../libraries/STANDARD.md#definition-sketches) |
| [ownership.dot](ownership.dot) | [Semantic ownership](../SPECIFICATION.md#9-semantic-ownership) and [extension guide](../EXTENSION-GUIDE.md#1-language-ownership) |
| [precision.dot](precision.dot) | [Contracts and incomplete knowledge](../SPECIFICATION.md#8-contracts-intent-and-incomplete-knowledge) |
| [workflow.dot](workflow.dot) | [Implementation and independent review](../AGENT-INTEGRATION.md#coordinate-implementation-and-independent-review) |
