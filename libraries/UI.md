# HLPC UI Library

*HLPC v0.2.3 · Draft · Candidate controls*

These [ordinary extensions](README.md) describe what users can observe when they interact with a control. Shape preferences apply only to the visible selection indicator. The label, interactive area and input method remain open.

## Button

A button reports an activation. The [login example](../examples/login.hlpc) derives its enabled state from the form.

```hlpc
DEFINE Button AS archetype
    STATE visible = true
    STATE enabled = true
    EVENT clicked
    WHEN user activates the button IF enabled AND visible
        EMIT clicked
    FORBID emitting clicked WHILE NOT enabled OR NOT visible
    UNSPECIFIED visual representation
```

## Input

The [login form](../examples/login.hlpc) observes changes to a field. The [editor](../examples/intent-editor.hlpc) owns its text and handles proposed edits itself.

```hlpc
DEFINE Input AS archetype
    STATE value = none
    STATE mask-value = false
    EVENT edited CARRIES new-value
    WHEN user edits the field
        IF the application supplies a live content binding
            EMIT edited SENDS new-value
        OTHERWISE
            SET value = new-value
    GUARANTEE a bound input displays the content supplied by its owner
    GUARANTEE when masking is enabled the display conceals the characters without changing the value
    UNSPECIFIED highlighting and other presentation details
```

## Panel

A panel presents content supplied by its owner. Hiding the panel leaves the source data intact.

```hlpc
DEFINE Panel AS archetype
    STATE visible = true
    STATE content = none
    GUARANTEE while visible the panel presents its current content
    FORBID displaying content while hidden
    UNSPECIFIED layout and styling
```

## Alert

An alert draws attention to a condition. The [login form](../examples/login.hlpc) binds each alert’s visibility to a particular problem, so correcting the password can clear its warning without hiding an unrelated error.

```hlpc
DEFINE Alert AS archetype
    STATE visible = false
    GUARANTEE while visible the alert communicates its associated condition
    FORBID presenting the alert while hidden
    UNSPECIFIED wording, styling and announcement mechanism
```

## RadioButton

A group shares one selection. Each button represents a distinct value in that group.

```hlpc
DEFINE RadioButton AS archetype TAKES group, value
    PREFER a circular on-screen selection indicator
    REQUIRE value is unique within group
    DERIVE selected = group.selection equals value
    WHEN user chooses this button
        SET group.selection = value
    INVARIANT at most one button in the group is selected
    UNRESOLVED whether the group may have no selection
```

## Checkbox

This draft treats a mixed state as a summary of several choices. For example, some of the files in a folder may be selected.

```hlpc
DEFINE Checkbox AS archetype
    PREFER a square on-screen selection indicator
    STATE checked = false
    STATE indeterminate = false
    WHEN user toggles the checkbox
        ATOMIC
            SET checked = indeterminate OR NOT checked
            SET indeterminate = false
    UNSPECIFIED how changes propagate to the underlying items
```

## Select

A single selection refers to an option by identity. This draft clears the selection if that option disappears.

```hlpc
DEFINE Select AS archetype
    STATE options = []
    STATE selection = none
    WHEN user chooses option IF option is in options
        SET selection = option
    WHEN options CHANGES
        IF selection is not none AND selection is absent from options
            SET selection = none
    FORBID automatically choosing a replacement when the selected option disappears
```
