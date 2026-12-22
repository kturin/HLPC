# Maintaining diagrams

Edit the example or diagram where the reader encounters it. Keep a single source for each illustration and link to it from other sections. The [documentation decision](../design/DESIGN-STATUS.md#d33--editable-diagrams-and-examples) explains the choice of formats.

| What should the reader see? | Where to edit |
|---|---|
| What a statement means | Add a short comment beside the [HLPC statement](../README.md#a-taste-of-hlpc). |
| How alternatives differ | Align the cases in a [Markdown table](../SPECIFICATION.md#63-completion-cancellation-and-cleanup). |
| What triggers a reaction or who makes a decision | Edit the Mermaid block in [the specification](../SPECIFICATION.md#51-pull-and-push) or [the review workflow](../AGENT-INTEGRATION.md#coordinate-implementation-and-independent-review). |
| When requests start, overlap or lose permission to publish | Edit [policies.svg](policies.svg) directly. Each time unit spans 72 pixels. Keep the ticks, arrivals and bars aligned. |

In Mermaid, use blue for steps, amber for decisions and green for outcomes. In the timeline, colour follows each request across policies.

Use the surrounding heading and state any assumptions that affect the outcome. Keep labels short. Give arrows a clear meaning and use text to distinguish cases even without colour. Describe the behaviour in Mermaid accessibility text or in the SVG title, description and Markdown alternative text.

Preview the changed section at wide and narrow widths. Use a Mermaid preview for flowcharts. Check the [timeline](../libraries/STANDARD.md#what-happens-when-b-and-c-arrive-while-a-is-running) against the policy definitions, including what can continue after cancellation. Run `python tools/check_examples.py` from the repository root to check examples and links.
