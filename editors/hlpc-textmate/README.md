# HLPC highlighting

This experimental TextMate bundle highlights standalone `.hlpc` files. It contains a grammar and editor configuration. It runs no extension code.

## WebStorm

1. Open Settings (`Ctrl+Alt+S` on Windows). Search for **TextMate Bundles** under **Editor**. If missing, enable **TextMate Bundles** under **Plugins → Installed**.
2. Click **+** and select the **hlpc-textmate** folder containing `package.json`. In the source repository this is `editors/hlpc-textmate`. Keep that folder in place.
3. Apply the change and reopen a `.hlpc` file. If the editor still shows plain text, check whether `*.hlpc` is explicitly associated with Plain Text or a different file type in **Editor → File Types**.

To undo the experiment, remove this bundle from the same settings page. Other JetBrains IDEs with TextMate Bundles can try the same import. See [WebStorm's TextMate guide](https://www.jetbrains.com/help/webstorm/textmate.html).

For a quick version check, open `examples/palette-history.hlpc`. In `STATE saved = none`, the name `saved` requests bold and `none` is plain. In the mapping above it, `sky`, `lake` and `paper` should look alike. If the old styles persist, remove the old bundle, apply the removal, then add a freshly extracted copy from a different directory.

## Visual Studio Code

Run **Extensions: Install from VSIX** from the Command Palette, select the local `.vsix` and open a `.hlpc` file. Check that the language mode says **HLPC**. To inspect a token, run **Developer: Inspect Editor Tokens and Scopes** with the cursor on it. See [installing a local extension](https://code.visualstudio.com/docs/configure/extensions/extension-marketplace#_install-from-a-vsix).

## Try it

Paste this into a new `.hlpc` file or open `examples/intent-editor.hlpc` in the repository.

```hlpc
MODULE lookup
EXTERNAL catalogue
CONST minimum-length = 2
STATE status = idle
DERIVE busy = status is pending
STREAM edits CARRIES text
EVENT selected CARRIES item

ASYNC ACTION search TAKES query
    STOP IF query.length < minimum-length
    SET status = pending
    LET outcome = AWAIT catalogue.find(query)
    MATCH outcome
        found BINDS item:
            SET status = ready
            EMIT selected SENDS item
        OTHERWISE: SET status = empty

VIBE Make results feel immediate.
    START search() here is only a note.
WHEN edits RECEIVES text
    START search(text) WITH Latest
```

Compare the declaration of `search` with its call on the last line. The indented `START` inside `VIBE` stays prose. The `WHEN` line resumes highlighting. For more cases, open `examples/stylus-stream.hlpc` for tagged samples or `examples/undo-archive.hlpc` for informal passages.

## What to expect

Inside `MATCH`, compare `newline: recognize line-break` with `opening quote: consume string respecting escapes` in `examples/highlighter.hlpc`. The grammar highlights each full pattern up to the colon. The following instruction keeps its own styling. A bare label such as `newline:` gets a neutral pattern scope. The grammar cannot tell whether the subject declares a matching tag. Explicit `BINDS` and nested `tag MATCH` retain tag highlighting.

Highlight a word for the role it plays in HLPC. For example, `true`, `false`, `none`, `grant` and `deny` are ordinary words in prose. In `TYPE verdict = grant OR deny CARRIES reason`, the declaration makes `grant` and `deny` tags.

| Declaration family | Keywords | TextMate scope |
|---|---|---|
| Structure | `MODULE`, `DEFINE`, `TYPE`, `EXTERNAL` | `storage.type.structure.hlpc` |
| Values | `CONST`, `STATE`, `LET`, `DERIVE` | `storage.type.value.hlpc` |
| Operations | `COMPUTE`, `READ`, `ACTION` | `storage.type.operation.hlpc` |
| Reactivity | `EVENT`, `STREAM` | `storage.type.reactivity.hlpc` |

These groups cover keywords that introduce names. In `ASYNC ACTION search`, `ASYNC` modifies the operation, `ACTION` declares it and `search` names it. Likewise, `STATE status` declares a name and `SET status` updates it. `RETURNS` describes a result contract. `WHEN` and `EMIT` use signals.

WebStorm maps the declaration families to one keyword style. Look at the name following the keyword. The grammar requests bold for names introduced by `STATE`, `DERIVE` and `LET`, and the theme's constant style for names introduced by `CONST`. In the sample above, compare `status` in `STATE status` with its later use in `SET status`. Words on the right such as `idle` keep their ordinary style.

The grammar assigns separate roles to operation declarations, calls, concepts, declared identifiers, parameters, bindings, tags, control flow and constraints. Regular prose keeps the editor foreground. Comments and quoted strings protect their contents. An indented `VIBE` continuation shares the informal style of the opening line, including across blank lines. Use consistent indentation.

The active theme chooses colours and font weights. Different roles can share a colour. The grammar recognizes spelling and nearby syntax. It cannot resolve a name in prose, check types or offer Ctrl-click navigation. Highlighting inside Markdown fences depends on the host editor and is outside this experiment.
