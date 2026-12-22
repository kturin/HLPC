// Run from the repository root with Node.js. See ../README.md for test dependencies.
const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const tm = require('vscode-textmate');
const onig = require('vscode-oniguruma');
const manifest = require('./package.json');
const {scopeName, path: file} = manifest.contributes.grammars[0];
const grammarFile = path.resolve(__dirname, file);
const root = path.resolve(__dirname, '../..');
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

  for (const row of read(path.join(__dirname, '../quantities.txt')).trim().split('\n')) {
    const [role, word] = row.split(' ');
    const numbers = tokenize('CONST amount = ' + word).flat()
      .filter(([, scope]) => scope === 'constant.numeric.hlpc').map(([value]) => value);
    assert.deepEqual(numbers, role === 'NUMBER' ? [word] : [], row);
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
    Button: 'support.type', submit: 'variable.other.readwrite', ready: 'markup.bold.variable.other.readwrite.state',
    result: 'markup.bold.variable.other.readonly.local', outer: 'support.function.call', inner: 'support.function.call',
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
    edited: 'entity.name.tag.event', saved: 'entity.name.tag', input: 'variable.parameter',
    IF: 'keyword.control', valid: 'support.function.call'
  });
  check('    VIBE START fake()\n\n        STOP # prose\n    START real()', {
    'START fake()': 'markup.italic.vibe', 'STOP # prose': 'markup.italic.vibe', real: 'support.function.call'
  });
  assert.deepEqual(tokenize('keep the draft visible')[0], [['keep the draft visible', 'source.hlpc']]);
  const prose = 'true false none grant deny';
  const palette = read(path.join(root, 'examples/palette-history.hlpc'));
  check(palette, {
    links: 'markup.bold.variable.other.readwrite.state', ink: 'markup.bold.variable.other.readonly.local',
    sky: 'variable.other.property', lake: 'variable.other.property', paper: 'variable.other.property',
    chalk: 'variable.other.property', given: 'variable.other.property'
  });
  assert.ok(!tokenize(palette).flat().some(([,s]) => s.startsWith('constant.')));
  check('MATCH result\n    agreed MATCH\n        absent: CONTINUE\n    grant: proceed()\nsteps: finish', {
    agreed: 'constant.other.enum', absent: 'constant.other.pattern', grant: 'constant.other.pattern',
    steps: 'variable.other.property'
  });
  assert.deepEqual(tokenize(prose)[0], [[prose, 'source.hlpc']]);
  check(read(path.join(root, 'examples/highlighter.hlpc')), {
    newline: 'constant.other.pattern', 'comment marker outside string': 'constant.other.pattern.prose',
    'opening quote': 'constant.other.pattern.prose', 'numeric literal': 'constant.other.pattern.prose',
    'known operator or punctuation': 'constant.other.pattern.prose', OTHERWISE: 'keyword.control'
  });
  check('OPEN TYPE document = invoice OR receipt\nMATCH item\n    suspicious: flag(item)\n    OTHERWISE: archive(item)', {
    suspicious: 'constant.other.pattern', flag: 'support.function.call', OTHERWISE: 'keyword.control'
  });
  const branches = [
    'MATCH input',
    '    the clock reads "12:30": refresh()',
    '        show this message: try again',
    '    found BINDS item: display(item)',
    '    OTHERWISE: STOP',
    'outside the match: ordinary prose'
  ].join('\n');
  check(branches, {
    'the clock reads "12:30"': 'constant.other.pattern.prose', refresh: 'support.function.call',
    found: 'constant.other.enum', BINDS: 'keyword.operator.word', item: 'variable.parameter',
    OTHERWISE: 'keyword.control', STOP: 'keyword.control'
  });
  assert.equal(tokenize(branches).flat().filter(([,s]) => s === 'constant.other.pattern.prose.hlpc').length, 1);
  check('OPEN TYPE document = invoice CARRIES amount, currency OR receipt', {
    OPEN: 'keyword.operator.word', TYPE: 'storage.type.structure', document: 'entity.name.type',
    invoice: 'constant.other.enum', receipt: 'constant.other.enum'
  });
  for (const declaration of ['TYPE document = ANY', 'TYPE document = receipt OR ANY', 'RETURNS found CARRIES address OR missing OR ANY'])
    check(declaration, {ANY: 'keyword.operator.word'});
  check('TYPE document = invoice CARRIES amount\n    OR receipt\n    OR ANY', {
    receipt: 'constant.other.enum', ANY: 'keyword.operator.word'
  });
  check('OPEN TYPE document', {OPEN: 'keyword.operator.word', document: 'entity.name.type'});
  check('AWAIT ANY OF (a, b)', {'ANY OF': 'keyword.operator.word'});
  check('TYPE verdict = grant OR deny CARRIES reason\nTYPE choice = true OR false OR none', {
    grant: 'constant.other.enum', deny: 'constant.other.enum', true: 'constant.other.enum',
    false: 'constant.other.enum', none: 'constant.other.enum'
  });
  for (const [family, keywords] of Object.entries({
    structure: ['DEFINE', 'TYPE', 'MODULE', 'EXTERNAL'],
    value: ['STATE', 'CONST', 'LET', 'DERIVE'],
    operation: ['COMPUTE', 'READ', 'ACTION'],
    reactivity: ['STREAM', 'EVENT']
  })) {
    for (const keyword of keywords) {
      const name = keyword === 'DEFINE' ? 'Widget' : 'sample';
      check(keyword + ' ' + name, { [keyword]: 'storage.type.' + family });
    }
  }
  check('EXTERNAL backend\nCONST limit = 2\nDERIVE busy = false\nSTREAM edits CARRIES text', {
    backend: 'entity.name.namespace.external', limit: 'constant.other.declared',
    busy: 'markup.bold.variable.other.readonly.derived', edits: 'entity.name.tag.stream'
  });
  check('ASYNC READ fetch\n    RETURNS reading\nWHEN ready\n    SET flag = true\n    EMIT saved', {
    ASYNC: 'storage.modifier', RETURNS: 'keyword.other.result', WHEN: 'keyword.control',
    SET: 'keyword.control', flag: 'variable.other.readwrite.target', EMIT: 'keyword.control'
  });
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
