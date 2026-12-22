# HLPC for JetBrains

This experimental plugin targets WebStorm 2026.3 (platform build 263). It uses the IntelliJ Platform directly. The package includes no language server and requires no network connection. Other JetBrains products on the same platform build are untested.

## Install

1. Under **Settings → Editor → TextMate Bundles**, disable any HLPC or HLPC Colour entry and apply. Leave the TextMate plugin itself enabled.
2. Open **Settings → Plugins → ⚙ → Install Plugin from Disk** and choose the generated `hlpc-jetbrains-0.1.1.zip` without extracting it. Restart if requested. See [WebStorm's plugin instructions](https://www.jetbrains.com/help/webstorm/managing-plugins.html#install_plugin_from_disk).
3. Reopen a standalone `.hlpc` file. Check **Settings → Editor → Color Scheme → HLPC** for the editable palette. If a file still opens as plain text, inspect the `*.hlpc` association under **Editor → File Types**.

To revert, disable or uninstall the native HLPC plugin and re-enable the previous TextMate bundle.

## Acceptance checks

Use Ctrl-click or **Go to Declaration** on a reference. These checks cover separate features so you can report a problem precisely.

| File | Check |
|---|---|
| [Relay race](../../examples/relay-race.hlpc) | Compare `STATE phase` with `SET phase` and `WHEN whistle` with `EVENT whistle`. Each name keeps its colour across uses. Navigate from the uses to their declarations. Numbers have a separate colour. |
| [Intent editor](../../examples/intent-editor.hlpc) | Navigate from `START refresh-analysis(...)` to its later declaration. Change the call colour independently of the function declaration colour. |
| [Building access](../../examples/building-access-control.hlpc) | Follow `DoorLock` from the instance declaration to `DEFINE DoorLock`. Look for navigation on members of the local archetype. |
| [Highlighter](../../examples/highlighter.hlpc) | The whole phrase `comment marker outside string` is a pattern. The branch instruction has ordinary styling. |
| [Undo archive](../../examples/undo-archive.hlpc) | Informal passages stay prose until dedent. A keyword inside one should have no declaration target. |

## Boundaries

In `MATCH`, a bare label such as `suspicious:` starts as a pattern. A unique visible tag with the same spelling gives the editor a navigation target. The editor cannot establish which type the subject has, so a link can point to a tag from another type. A missing link alone says nothing about validity. Tags and patterns share a default colour.

The document model uses indentation, explicit declarations and local spelling. It handles forward operation references, parameters, local bindings, named variants, signals and direct members of known instances. Overlapping declarations can be ambiguous. A word in ordinary prose can coincide with a visible identifier. Module and archetype members declared with `STATE`, `DERIVE` or `CONST`, as well as named instances, can resolve in either order. Local values and `LET` bindings follow declaration order. A name on the right of its own `LET` refers to an earlier declaration, if there is one. If a parameter and a later `LET` share a name in the same scope, subsequent uses stay unresolved. A qualified call such as `panel.show()` cannot jump to an unrelated global action. These are editor heuristics. HLPC does not yet define declaration order. An unresolved name produces no error. No cross-file lookup, Markdown injection, completion or rename support is supplied.

The lexer currently scans the document from the start to account for scope and forward references. This trade-off favours small design documents. The parser keeps a flat tree so informal or unfinished lines remain editable. The navigation handler resolves the clicked token to a source offset in the same file. The editor-independent [model](src/hlpc/Model.java) can be tested without an IDE project.

## Build and test

From the repository root on Windows with Python 3 and WebStorm 2026.3 installed, run

```powershell
$ide = Join-Path $env:LOCALAPPDATA 'Programs/WebStorm'
$out = Join-Path ([System.IO.Path]::GetTempPath()) 'hlpc-editors'
python editors/hlpc-jetbrains/build.py $ide --out $out
```

Pass `--jdk` with a JDK directory if the IDE runtime lacks a compiler. The script compiles for Java 21 against the installed platform, runs [checks](test/hlpc/Check.java) and packages the plugin. The [palette](build.py) supplies light and dark scheme defaults. The build checks do not drive the live editor.
