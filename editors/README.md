# Editor experiments

[Install and try the HLPC bundle](hlpc/README.md). WebStorm reads the VS Code manifest in `hlpc/` directly. Both editors use `hlpc/syntaxes/hlpc.tmLanguage.json`. Keep the scope `source.hlpc` and language identifier `hlpc` consistent across the manifest and grammar.

## Check the grammar

Run from the repository root with Node.js and npm. The tokenizer dependencies are only needed for development. This PowerShell example uses a temporary folder outside the extension.

```powershell
$deps = Join-Path ([System.IO.Path]::GetTempPath()) "hlpc-grammar-tests"
npm.cmd install --prefix $deps --ignore-scripts --no-audit --no-fund vscode-textmate@9.4.1 vscode-oniguruma@2.0.1
$env:NODE_PATH = Join-Path $deps "node_modules"
node editors/test.cjs
```

The tests check scope assignments, scan standalone examples and fenced snippets, and compare informal passage boundaries against indentation. The snippets are tested as isolated HLPC. This does not test Markdown integration. For a visual check, repeat the [editor walkthrough](hlpc/README.md#try-it) with the target theme.

## Build a local installer

WebStorm needs no build. For VS Code, run the following from the repository root with a recent Node.js and npm. Package a temporary copy so the repository license travels with it.

```powershell
$build = New-Item -ItemType Directory -Path (Join-Path ([System.IO.Path]::GetTempPath()) ([guid]::NewGuid().ToString()))
Copy-Item -Path editors/hlpc/* -Destination $build.FullName -Recurse
Copy-Item -LiteralPath LICENSE -Destination $build.FullName
Push-Location $build.FullName
try {
    npx.cmd --yes @vscode/vsce@3.9.2 package --no-dependencies --allow-missing-repository
    Get-ChildItem -Filter *.vsix
} finally {
    Pop-Location
}
```

The [packaging command](https://code.visualstudio.com/api/working-with-extensions/publishing-extension#_packaging-extensions) builds a local file. The publisher name `hlpc-local` is for testing only.
