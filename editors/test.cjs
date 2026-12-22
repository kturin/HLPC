// Run from the repository root with Node.js. See README.md for test dependencies.
const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const tm = require('vscode-textmate');
const onig = require('vscode-oniguruma');
const manifest = require('./hlpc/package.json');
const {scopeName, path: file} = manifest.contributes.grammars[0];
const grammarFile = path.resolve(__dirname, 'hlpc', file);
const root = path.dirname(__dirname);
const read = file => fs.readFileSync(file, 'utf8').replace(/\r\n/g, '\n');

async function main() {
  await onig.loadWASM(fs.readFileSync(require.resolve('vscode-oniguruma/release/onig.wasm')).buffer);
  const registry = new tm.Registry({
    onigLib: Promise.resolve(onig),
    loadGrammar: async scope => scope === scopeName ? tm.parseRawGrammar(read(grammarFile), grammarFile) : null
  });
  const grammar = await registry.loadGrammar('source.hlpc');
  assert.ok(grammar);

  function tokenize(text) {
    let state = tm.INITIAL;
    return text.split('\n').map(line => {
      const row = grammar.tokenizeLine(line, state, 1000);
      assert.ok(!row.stoppedEarly, line);
      state = row.ruleStack;
      return row.tokens.map(t => [line.slice(t.startIndex, t.endIndex), t.scopes.at(-1)]);
    });
  }

  function check(text, expected) {
    const tokens = tokenize(text).flat();
    for (const [word, role] of Object.entries(expected)) {
      assert.ok(tokens.some(([value, scope]) => value.trim() === word && scope === role + '.hlpc'),
                word + ' expected ' + role + ' in ' + JSON.stringify(tokens));
    }
  }

  check('DEFINE Retry AS invocation-policy\nASYNC ACTION save TAKES key, value\n    START store.put(key, value) WITH Retry', {
    Retry: 'entity.name.type', save: 'entity.name.function', key: 'variable.parameter',
    START: 'keyword.control', put: 'support.function.call'
  });
  check('Button submit\nSTATE ready = false\nLET result = outer(inner()) WITH Latest', {
    Button: 'support.type', submit: 'variable.other.readwrite', ready: 'variable.other.readwrite',
    result: 'variable.other.readwrite', outer: 'support.function.call', inner: 'support.function.call',
    Latest: 'support.type'
  });
  check('ACTION copy\n    TAKES\n        source-id\n        destination\n    RETURN "START # text" # STOP', {
    'source-id': 'variable.parameter', destination: 'variable.parameter', RETURN: 'keyword.control',
    'START # text': 'string.quoted.double', '# STOP': 'comment.line.number-sign'
  });
  check('TYPE result = found CARRIES address\n    OR absent\nWHEN lookup FINISHES WITH success BINDS item\n    MATCH item\n        found BINDS value: display(value)', {
    result: 'entity.name.type', found: 'constant.other.enum', address: 'variable.parameter',
    absent: 'constant.other.enum', success: 'constant.other.enum', item: 'variable.parameter',
    MATCH: 'keyword.control', value: 'variable.parameter', display: 'support.function.call'
  });
  check('EVENT edited CARRIES text\nWHEN edited RECEIVES input IF valid(input)\n    EMIT saved SENDS input', {
    edited: 'entity.name.tag', saved: 'entity.name.tag', input: 'variable.parameter',
    IF: 'keyword.control', valid: 'support.function.call'
  });
  check('    VIBE START fake()\n\n        STOP # prose\n    START real()', {
    'START fake()': 'markup.italic.vibe', 'STOP # prose': 'markup.italic.vibe', real: 'support.function.call'
  });
  assert.deepEqual(tokenize('keep the draft visible')[0], [['keep the draft visible', 'source.hlpc']]);
  assert.ok(!tokenize('VIBE\n    ACTION pretend\n    call()').flat().some(([,s]) => s.includes('function')));

  let units = 0;
  for (const dir of ['examples', '.', 'libraries', 'design', 'design/proposals', 'design/decisions', 'diagrams']) {
    for (const name of fs.readdirSync(path.join(root, dir))) {
      if (!/\.(hlpc|md)$/.test(name)) continue;
      const source = read(path.join(root, dir, name));
      const blocks = name.endsWith('.hlpc') ? [source] :
        Array.from(source.matchAll(/^\s*\x60{3}hlpc\s*\n([\s\S]*?)^\s*\x60{3}/gm), m => m[1]);
      for (const block of blocks) {
        const rows = tokenize(block);
        let vibeIndent = null;
        block.split('\n').forEach((line, i) => {
          const indent = line.search(/\S/);
          if (indent < 0) return;
          const inVibe = vibeIndent !== null && indent > vibeIndent;
          if (!inVibe) vibeIndent = /^\s*VIBE\b/.test(line) ? indent : null;
          const scope = rows[i].find(([v]) => v.trim())?.[1];
          assert.equal(scope === 'markup.italic.vibe.hlpc', inVibe, name + ': ' + line);
        });
        units++;
      }
    }
  }
  console.log('Scope checks passed. Tokenized ' + units + ' HLPC units.');
}
main().catch(error => { console.error(error); process.exitCode = 1; });
