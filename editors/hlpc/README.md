# HLPC highlighting

This experimental TextMate bundle highlights standalone `.hlpc` files. It contains a grammar and editor configuration. It runs no extension code.

## WebStorm

1. Open Settings (`Ctrl+Alt+S` on Windows). Search for **TextMate Bundles** under **Editor**. If missing, enable **TextMate Bundles** under **Plugins → Installed**.
2. Click **+** and select the **hlpc** folder containing `package.json`. In the source repository this is `editors/hlpc`. Keep that folder in place.
3. Apply the change and reopen a `.hlpc` file. If the editor still shows plain text, check whether `*.hlpc` is explicitly associated with Plain Text or a different file type in **Editor → File Types**.

To undo the experiment, remove this bundle from the same settings page. Other JetBrains IDEs with TextMate Bundles can try the same import. See [WebStorm's TextMate guide](https://www.jetbrains.com/help/webstorm/textmate.html).

## Visual Studio Code

Run **Extensions: Install from VSIX** from the Command Palette, select the local `.vsix` and open a `.hlpc` file. Check that the language mode says **HLPC**. To inspect a token, run **Developer: Inspect Editor Tokens and Scopes** with the cursor on it. See [installing a local extension](https://code.visualstudio.com/docs/configure/extensions/extension-marketplace#_install-from-a-vsix).

## Try it

Paste this into a new `.hlpc` file or open `examples/intent-editor.hlpc` in the repository.

```hlpc
MODULE lookup
STATE status = idle
ASYNC ACTION search TAKES query
    LET outcome = AWAIT catalogue.find(query)
    MATCH outcome
        found BINDS item: show(item)
        OTHERWISE: SET status = empty

VIBE Make results feel immediate.
    START search() here is only a note.
WHEN edited RECEIVES text
    START search(text) WITH Latest
```

Compare the declaration of `search` with its call on the last line. The indented `START` inside `VIBE` stays prose. The `WHEN` line resumes highlighting. For more cases, open `examples/stylus-stream.hlpc` for tagged samples or `examples/undo-archive.hlpc` for informal passages.

## What to expect

The grammar assigns separate roles to operation declarations, calls, concepts, declared identifiers, parameters, bindings, tags, control flow and constraints. Regular prose keeps the editor foreground. Comments and quoted strings protect their contents. An indented `VIBE` continuation shares the informal style of the opening line, including across blank lines. Use consistent indentation.

The active theme chooses colours and font weights. Different roles can share a colour. The grammar recognizes spelling and nearby syntax. It cannot resolve a name in prose, check types or offer Ctrl-click navigation. Highlighting inside Markdown fences depends on the host editor and is outside this experiment.
