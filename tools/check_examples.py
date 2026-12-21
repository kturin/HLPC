#!/usr/bin/env python3
"""Checklist automation for the HLPC example corpus.

Implements the automatable parts of the consistency checklist in
EXAMPLES.md, plus three repo-level invariants (version labels, the kernel
construct count, and link/anchor validity). Stdlib only; Python 3.9+.

Automated (with file:line findings):
  - VIBE bodies are prose and excluded from the following code checks.
  - Checklist 1: every ALL-CAPS token in .hlpc files and fenced ```hlpc
    blocks is a kernel construct (SPECIFICATION.md section 2), a connector
    (GLOSSARY.md), a glossary pending word, or an allowlisted acronym.
    Multi-word constructs resolve as sequences first (FOR EACH,
    NOT GUARANTEED, ONLY IF, ON FAILURE, ANY OF, ...).
  - Checklist 3: PascalCase names are known extension vocabulary or are
    DEFINE'd in the same file (advisory otherwise: "clear from domain
    context" is human judgment).
  - Checklist 6: effect-contract heuristic. SET/EMIT/START/CANCEL inside
    COMPUTE or READ bodies, STATE references inside COMPUTE bodies, and
    calls to operations declared ACTION inside COMPUTE/READ bodies are
    advisory findings.
  - Checklist 7: a START or AWAIT statement that attaches a WITH policy
    but states no PER scope in the same statement block is advisory.
  - Version labels: line 1 of every examples/*.hlpc carries the repo
    draft version (from SPECIFICATION.md).
  - Kernel count: the "N candidate semantic constructs" figure in
    SPECIFICATION.md, the row count of its section 2 tables, the glossary
    heading figure and the glossary kernel row count must all agree.
  - Links: every relative Markdown link and image in tracked .md files
    (repo root, libraries/, diagrams/, design/ and its subdirectories) resolves, and every #anchor
    matches a GitHub slug of a heading in the target file.

Human judgment, deliberately NOT automated:
  - Checklist 2 (no removed constructs): there is no inventory of removed
    constructs in the repo to check against.
  - Checklist 4 (called operations): prose bodies make call detection
    too noisy; "record (kind, current time)" is prose, not a call.
  - Checklist 5 (causal chains), 8 (guarantee derivability), 9 (EXAMPLES.md
    table rows): semantic, not lexical.

Vocabulary sources are parsed from SPECIFICATION.md and GLOSSARY.md at
runtime so the script follows vocabulary changes. If parsing fails (the
document format drifted), the script reports it as an error instead of
guessing. The acronym allowlist is maintained by hand below; add a token
there only after confirming it is an acronym and not a misused construct.

Usage:
    python tools/check_examples.py            # report; exit 1 on errors
    python tools/check_examples.py --strict   # exit 1 on any finding
"""

from __future__ import annotations

import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
STANDARD_LIBRARY = "libraries/STANDARD.md"


def markdown_files() -> list[Path]:
    return sorted([*ROOT.glob("*.md"),
                   *(ROOT / "libraries").glob("*.md"),
                   *(ROOT / "diagrams").glob("*.md"),
                   *(ROOT / "design").rglob("*.md")])


# Acronyms verified against the corpus on 2026-12-18. Anything else that
# looks like an acronym should be reported, reviewed, and only then added.
ACRONYMS = {"HLPC", "FIFO", "WHATWG", "UI", "JS", "API", "AI"}

# Illustrative outcome-handler form (SPECIFICATION.md section 2.1: "ON
# FAILURE is an illustrative outcome-handler form"). Not a kernel entry.
ILLUSTRATIVE_FORMS = {"ON FAILURE"}

WORD_RE = re.compile(r"[A-Z][A-Z0-9]*")          # maximal ALL-CAPS-ish token
PASCAL_RE = re.compile(r"\b[A-Z][a-z0-9]+(?:[A-Z][a-z0-9]+)*\b")
STATE_RE = re.compile(r"^\s*STATE\s+([a-z][a-z0-9-]*)")
DEFINE_RE = re.compile(r"^\s*DEFINE\s+([A-Z][A-Za-z0-9]*)")
OPDECL_RE = re.compile(
    r"^\s*(?:(SYNC|ASYNC)\s+)?(COMPUTE|READ|ACTION)\s+"
    r"([a-z][a-z0-9-]*)\s*(?:\(([^)]*)\))?"
)
EFFECT_KEYWORDS = ("SET", "EMIT", "START", "CANCEL")


class Finding:
    def __init__(self, path: str, line: int, severity: str, message: str):
        self.path = path
        self.line = line
        self.severity = severity  # "ERROR" or "ADVISORY"
        self.message = message


# --------------------------------------------------------------------------
# Vocabulary parsing from the authoritative documents
# --------------------------------------------------------------------------

def section(text: str, start_marker: str, end_marker: str) -> str:
    start = text.find(start_marker)
    if start < 0:
        raise ValueError(f"section start not found: {start_marker!r}")
    end = text.find(end_marker, start + len(start_marker))
    if end < 0:
        raise ValueError(f"section end not found: {end_marker!r}")
    return text[start:end]


def section_to_end(text: str, start_marker: str) -> str:
    start = text.find(start_marker)
    if start < 0:
        raise ValueError(f"section start not found: {start_marker!r}")
    return text[start:]


def backtick_tokens(text: str) -> list[str]:
    return re.findall(r"`([^`]+)`", text)


def parse_vocabulary(findings: list[Finding]) -> dict:
    """Parse kernel, connectors, pending words and extension names."""
    vocab: dict = {"kernel": set(), "connectors": set(), "pending": set(),
                   "extensions": set(), "multiword": set(),
                   "scope-policies": set()}
    try:
        spec = (ROOT / "SPECIFICATION.md").read_text(encoding="utf-8")
        glossary = (ROOT / "GLOSSARY.md").read_text(encoding="utf-8")

        kernel_section = section(spec, "## 2. Candidate semantic kernel",
                                 "### 2.1")
        kernel = [t for t in backtick_tokens(kernel_section)
                  if WORD_RE.fullmatch(t.replace(" ", ""))]
        # Only table rows count; filter to tokens that look like constructs.
        kernel = [t for t in kernel
                  if re.fullmatch(r"[A-Z][A-Z ]*", t) and len(t) > 1]
        vocab["kernel"] = set(kernel)

        conn_section = section(glossary, "## Connectors",
                               "## Reusable vocabulary")
        connectors = [t for t in backtick_tokens(conn_section)
                      if re.fullmatch(r"[A-Z][A-Z ]*", t)]
        vocab["connectors"] = set(connectors)

        pending_section = section_to_end(glossary,
                                          "## Words used in the corpus")
        vocab["pending"] = {t for t in backtick_tokens(pending_section)
                            if re.fullmatch(r"[A-Z][A-Z ]*", t)}

        # Policies whose Standard Library row mentions "scope" need
        # an explicit PER scope when attached to a START or AWAIT statement.
        # The rule follows the document: if a policy row later names scope,
        # the advisory follows automatically.
        try:
            library = (ROOT / STANDARD_LIBRARY).read_text(encoding="utf-8")
            pol_section = re.search(
                r"^## Choosing a policy$.*?(?=^## |\Z)", library, re.M | re.S)
            if not pol_section:
                raise ValueError("policy table section not found")
            scope_policies = set()
            for line in pol_section.group(0).splitlines():
                m = re.match(r"^\|\s*`([A-Za-z]+)", line)
                if m and "scope" in line.lower():
                    scope_policies.add(m.group(1))
            vocab["scope-policies"] = scope_policies
        except (OSError, ValueError) as exc:
            findings.append(Finding(STANDARD_LIBRARY, 0, "ERROR",
                                    f"scope-policy parsing failed: {exc}"))

        ext_section = section(glossary, "## Reusable vocabulary",
                              "## Words used in the corpus")
        for t in backtick_tokens(ext_section):
            name = t.split("(")[0].strip()
            if re.fullmatch(r"[A-Z][A-Za-z0-9]*", name):
                vocab["extensions"].add(name)

        # SPECIFICATION.md section 9 names extension vocabulary in prose.
        for line in spec.splitlines():
            if "belong to extension vocabulary" in line:
                for t in backtick_tokens(line):
                    name = t.split("(")[0].strip()
                    if re.fullmatch(r"[A-Z][A-Za-z0-9]*", name):
                        vocab["extensions"].add(name)
    except (OSError, ValueError) as exc:
        findings.append(Finding("SPECIFICATION.md/GLOSSARY.md", 0, "ERROR",
                                f"vocabulary parsing failed: {exc}"))
        return vocab

    vocab["multiword"] = (
        {t for t in vocab["kernel"] | vocab["connectors"] if " " in t}
        | ILLUSTRATIVE_FORMS
    )
    # HttpEndpoint is defined in the EXTENSION-GUIDE.md section 2 example but is
    # not in the glossary table; parsed parsing is too fragile to find it.
    vocab["extensions"].add("HttpEndpoint")
    return vocab


# --------------------------------------------------------------------------
# Unit extraction
# --------------------------------------------------------------------------

def strip_comment(line: str) -> str:
    """Remove a trailing # comment. HLPC strings in the corpus never
    contain '#'; if that ever changes, this needs a real lexer."""
    idx = line.find("#")
    return line if idx < 0 else line[:idx]


def mask_vibe_prose(lines: list[tuple[int, str]]) -> list[tuple[int, str]]:
    """Keep the marker and source positions, hiding prose from all code checks."""
    result = []
    block_indent = None
    for lineno, line in lines:
        indent = len(line) - len(line.lstrip())
        if block_indent is not None:
            if not line.strip() or indent > block_indent:
                result.append((lineno, ""))
                continue
            block_indent = None
        if re.match(r"^\s*VIBE(?:\s|$)", line):
            block_indent = indent
            line = line[:indent] + "VIBE"
        result.append((lineno, strip_comment(line)))
    return result


def hlpc_units() -> list[dict]:
    """Every .hlpc file and every fenced ```hlpc block in tracked .md.

    Each unit: {path, lines: [(lineno, code_line)], defined: set}.
    """
    units = []
    for path in sorted((ROOT / "examples").glob("*.hlpc")):
        lines = path.read_text(encoding="utf-8").splitlines()
        units.append({"path": str(path.relative_to(ROOT)),
                      "lines": list(enumerate(lines, 1)),
                      "defined": set()})
    md_files = markdown_files()
    for path in md_files:
        lines = path.read_text(encoding="utf-8").splitlines()
        in_block = False
        block: list[tuple[int, str]] = []
        rel = str(path.relative_to(ROOT))
        for i, line in enumerate(lines):
            stripped = line.strip()
            if stripped.startswith("```"):
                if in_block:
                    units.append({"path": f"{rel} (hlpc block)",
                                  "lines": block, "defined": set()})
                    block = []
                    in_block = False
                elif stripped == "```hlpc":
                    in_block = True
                continue
            if in_block:
                block.append((i + 1, line))
        if in_block and block:  # unterminated fence; report what we have
            units.append({"path": f"{rel} (hlpc block, unterminated)",
                          "lines": block, "defined": set()})
    for unit in units:
        unit["lines"] = mask_vibe_prose(unit["lines"])
        unit["defined"] = {m.group(1) for _, code in unit["lines"]
                           for m in [DEFINE_RE.match(code)] if m}
    return units


# --------------------------------------------------------------------------
# Checks
# --------------------------------------------------------------------------

def check_vocabulary(unit: dict, vocab: dict, findings: list[Finding]):
    known = vocab["kernel"] | vocab["connectors"] | vocab["pending"]
    known |= ACRONYMS
    multiword = vocab["multiword"]
    for lineno, code in unit["lines"]:
        words = code.split()
        i = 0
        while i < len(words):
            w = words[i].strip("()[]{}:;,.'\"")
            if i + 1 < len(words):
                w2 = words[i + 1].strip("()[]{}:;,.'\"")
                if WORD_RE.fullmatch(w) and WORD_RE.fullmatch(w2):
                    pair = f"{w} {w2}"
                    if pair in multiword:
                        i += 2
                        continue
            # Single uppercase letters are prose names (badge A, user B),
            # not constructs; only multi-character tokens are checked.
            if WORD_RE.fullmatch(w) and len(w) >= 2:
                if w not in known:
                    findings.append(Finding(
                        unit["path"], lineno, "ERROR",
                        f"unknown ALL-CAPS token {w!r} (checklist 1: "
                        "kernel construct, connector, pending word or "
                        "allowlisted acronym)"))
            i += 1


def check_pascalcase(unit: dict, vocab: dict, findings: list[Finding]):
    known = vocab["extensions"] | unit["defined"]
    for lineno, code in unit["lines"]:
        for name in PASCAL_RE.findall(code):
            if name not in known:
                findings.append(Finding(
                    unit["path"], lineno, "ADVISORY",
                    f"PascalCase name {name!r} is not known extension "
                    "vocabulary and not DEFINE'd in this file; confirm it "
                    "is described in a library or the extension guide or clear from domain "
                    "context (checklist 3)"))


def _body_lines(lines: list[tuple[int, str]], start: int, decl_indent: int):
    """Lines after `start` that are indented deeper than the declaration."""
    body = []
    for lineno, code in lines[start + 1:]:
        if not code.strip():
            continue  # blank lines are neutral inside a body
        indent = len(code) - len(code.lstrip())
        if indent <= decl_indent:
            break
        body.append((lineno, code.strip()))
    return body


def check_effect_contracts(unit: dict, findings: list[Finding]):
    lines = unit["lines"]
    state_names = {m.group(1) for _, code in lines
                   for m in [STATE_RE.match(code)] if m}
    action_names = set()
    decls = []
    for idx, (lineno, code) in enumerate(lines):
        m = OPDECL_RE.match(code)
        if m:
            params = {p.strip() for p in (m.group(4) or "").split(",")
                      if p.strip()}
            decls.append((idx, m.group(2), m.group(3), params,
                          len(code) - len(code.lstrip())))
            if m.group(2) == "ACTION":
                action_names.add(m.group(3))
    for idx, kind, name, params, indent in decls:
        if kind == "ACTION":
            continue
        body = _body_lines(lines, idx, indent)
        # A STATE declared inside this body is a local temporary
        # (SPECIFICATION.md section 3: "COMPUTE may use local scratch
        # structures"); it is not mutable environment state here.
        locals_ = {m.group(1) for _, code in body
                   for m in [STATE_RE.match(code)] if m}
        for lineno, body_line in body:
            words = body_line.split()
            first = words[0] if words else ""
            if first == "SET":
                target_m = re.match(r"SET\s+([A-Za-z][A-Za-z0-9-]*)",
                                    body_line)
                target = target_m.group(1) if target_m else "?"
                if target not in locals_:
                    findings.append(Finding(
                        unit["path"], lineno, "ADVISORY",
                        f"SET {target!r} inside {kind} {name!r} body; a "
                        f"{kind} does not cause relevant effects "
                        "(checklist 6). Allowed if this target is a local "
                        "temporary declared in this body."))
                continue
            if first in EFFECT_KEYWORDS:
                findings.append(Finding(
                    unit["path"], lineno, "ADVISORY",
                    f"{first} inside {kind} {name!r} body; a {kind} does "
                    "not cause relevant effects (checklist 6)"))
            # A COMPUTE must not read mutable state. Parameter names,
            # local temporaries and property accesses (something.name)
            # are excluded; a hyphen or dot at the boundary means the
            # token is part of a larger name.
            if kind == "COMPUTE":
                for state in sorted(state_names - locals_ - params):
                    pattern = (rf"(?<![A-Za-z0-9.\-]){re.escape(state)}"
                               rf"(?![A-Za-z0-9\-])")
                    if re.search(pattern, body_line):
                        findings.append(Finding(
                            unit["path"], lineno, "ADVISORY",
                            f"COMPUTE {name!r} body references {state!r}, "
                            "which is also a mutable STATE name; confirm "
                            "it is a parameter, local temporary, property "
                            "or value and not a mutable-state read "
                            "(checklist 6)"))
            for action in sorted(action_names):
                pattern = (rf"(?<![A-Za-z0-9.\-]){re.escape(action)}"
                           r"\s*\(")
                if re.search(pattern, body_line):
                    findings.append(Finding(
                        unit["path"], lineno, "ADVISORY",
                        f"{kind} {name!r} body calls {action!r}, declared "
                        "ACTION elsewhere in this file; nested effects are "
                        "outside the contract (checklist 6)"))


def check_policy_scope(unit: dict, vocab: dict, findings: list[Finding]):
    scope_policies = vocab["scope-policies"]
    lines = unit["lines"]
    for idx, (lineno, code) in enumerate(lines):
        if not re.search(r"\b(START|AWAIT)\b", code):
            continue
        indent = len(code) - len(code.lstrip())
        block = [code]
        for _, cont in lines[idx + 1:]:
            if not cont.strip():
                continue
            cont_indent = len(cont) - len(cont.lstrip())
            if cont_indent <= indent:
                break
            block.append(cont.strip())
        block_text = " ".join(block)
        if re.search(r"\bPER\s", block_text):
            continue
        attached = [m.group(1) for m in re.finditer(r"\bWITH\s+([A-Z]\w*)",
                                                    block_text)]
        unscoped = [p for p in attached if p in scope_policies]
        if unscoped:
            findings.append(Finding(
                unit["path"], lineno, "ADVISORY",
                f"statement attaches {', '.join(sorted(set(unscoped)))}, "
                "whose Standard Library entry names scope, but states no PER "
                "scope in the same statement block; state or imply the "
                "scope where more than one trigger site could share it "
                "(checklist 7)"))


def check_version_labels(findings: list[Finding]):
    spec = (ROOT / "SPECIFICATION.md").read_text(encoding="utf-8")
    m = re.search(r"v(\d+\.\d+\.\d+)", spec.splitlines()[2])
    if not m:
        findings.append(Finding("SPECIFICATION.md", 3, "ERROR",
                                "cannot parse repo draft version"))
        return
    version = f"v{m.group(1)}"
    for path in sorted((ROOT / "examples").glob("*.hlpc")):
        rel = str(path.relative_to(ROOT))
        first = path.read_text(encoding="utf-8").splitlines()[0]
        if first.strip() != f"# HLPC {version}":
            findings.append(Finding(
                rel, 1, "ERROR",
                f"line 1 is {first.strip()!r}, expected "
                f"'# HLPC {version}' (standalone examples carry the "
                "version label)"))


def check_kernel_count(findings: list[Finding]):
    spec = (ROOT / "SPECIFICATION.md").read_text(encoding="utf-8")
    glossary = (ROOT / "GLOSSARY.md").read_text(encoding="utf-8")
    counts = {}
    m = re.search(r"\*\*(\d+) candidate semantic constructs\*\*", spec)
    if m:
        counts["SPECIFICATION intro figure"] = int(m.group(1))
    kernel_section = section(spec, "## 2. Candidate semantic kernel",
                             "### 2.1")
    counts["SPECIFICATION section 2 rows"] = len(
        re.findall(r"^\|\s*`[A-Z][A-Z ]*`\s*\|", kernel_section, re.M))
    m = re.search(r"## Kernel constructs \((\d+) candidates\)", glossary)
    if m:
        counts["GLOSSARY heading figure"] = int(m.group(1))
    glossary_section = section(glossary, "## Kernel constructs",
                               "## Connectors")
    counts["GLOSSARY kernel rows"] = len(
        re.findall(r"^\|\s*`[A-Z][A-Z ]*`\s*\|", glossary_section, re.M))
    values = set(counts.values())
    if len(values) > 1 or not values:
        detail = ", ".join(f"{k}: {v}" for k, v in counts.items())
        findings.append(Finding("SPECIFICATION.md/GLOSSARY.md", 0, "ERROR",
                                f"kernel construct count disagreement "
                                f"({detail})"))


# --------------------------------------------------------------------------
# Link and anchor check
# --------------------------------------------------------------------------

def github_slug(heading: str) -> str:
    slug = heading.strip().lower()
    slug = re.sub(r"[^a-z0-9 \-_]", "", slug)  # drop punctuation
    return re.sub(r"\s", "-", slug)


def headings_of(path: Path) -> set[str]:
    slugs = set()
    try:
        text = path.read_text(encoding="utf-8")
    except OSError:
        return slugs
    in_fence = False
    for line in text.splitlines():
        if line.strip().startswith("```"):
            in_fence = not in_fence
            continue
        if in_fence:
            continue
        m = re.match(r"^(#{1,6})\s+(.*)", line)
        if m:
            slugs.add(github_slug(m.group(2)))
    return slugs


def check_links(findings: list[Finding]):
    md_files = markdown_files()
    link_re = re.compile(r"!?\[[^\]]*\]\(([^)\s]+)\)")
    for path in md_files:
        rel = str(path.relative_to(ROOT))
        text = path.read_text(encoding="utf-8")
        in_fence = False
        heading_cache: dict[Path, set[str]] = {}
        for lineno, line in enumerate(text.splitlines(), 1):
            if line.strip().startswith("```"):
                in_fence = not in_fence
                continue
            if in_fence:
                continue
            for target in link_re.findall(line):
                if re.match(r"^(https?:|mailto:)", target):
                    continue
                file_part, _, anchor = target.partition("#")
                if not file_part:
                    # same-file anchor
                    if anchor:
                        slugs = heading_cache.setdefault(path,
                                                         headings_of(path))
                        if anchor not in slugs:
                            findings.append(Finding(
                                rel, lineno, "ERROR",
                                f"link anchor #{anchor!r} not found in "
                                "this file"))
                    continue
                resolved = (path.parent / file_part).resolve()
                try:
                    resolved.relative_to(ROOT)
                except ValueError:
                    findings.append(Finding(
                        rel, lineno, "ERROR",
                        f"link target {target!r} escapes the repository"))
                    continue
                if not resolved.exists():
                    findings.append(Finding(
                        rel, lineno, "ERROR",
                        f"link target {target!r} does not exist"))
                    continue
                try:
                    in_local = resolved.relative_to(ROOT / "local")
                    if in_local:
                        findings.append(Finding(
                            rel, lineno, "ADVISORY",
                            f"link target {target!r} points into gitignored "
                            "local/; it will break on a fresh clone"))
                except ValueError:
                    pass
                if anchor and resolved.suffix == ".md":
                    slugs = heading_cache.setdefault(resolved,
                                                     headings_of(resolved))
                    if anchor not in slugs:
                        findings.append(Finding(
                            rel, lineno, "ERROR",
                            f"link anchor #{anchor!r} not found in "
                            f"{file_part}"))


# --------------------------------------------------------------------------
# Main
# --------------------------------------------------------------------------

def main() -> int:
    strict = "--strict" in sys.argv
    findings: list[Finding] = []

    vocab = parse_vocabulary(findings)
    units = hlpc_units()
    for unit in units:
        check_vocabulary(unit, vocab, findings)
        check_pascalcase(unit, vocab, findings)
        check_effect_contracts(unit, findings)
        check_policy_scope(unit, vocab, findings)
    check_version_labels(findings)
    check_kernel_count(findings)
    check_links(findings)

    findings.sort(key=lambda f: (f.path, f.line, f.severity))
    n_examples = len(list((ROOT / "examples").glob("*.hlpc")))
    n_md = len(markdown_files())
    print("HLPC example-corpus checklist automation")
    print(f"root: {ROOT}")
    print(f"scanned: {n_examples} examples, {len(units)} hlpc units "
          f"(files + fenced md blocks), {n_md} markdown docs\n")

    if not findings:
        print("No findings.")
    else:
        current = None
        for f in findings:
            if f.path != current:
                current = f.path
                print(f"\n{current}")
            print(f"  line {f.line}: {f.message}")
        errors = sum(1 for f in findings if f.severity == "ERROR")
        advisories = len(findings) - errors
        print(f"\nSummary: {errors} error(s), {advisories} advisory "
              f"findings.")

    print("\nAutomated: checklist 1 (vocabulary), 3 (PascalCase), "
          "6 (effect contracts), 7 (policy scope); version labels; "
          "kernel count; links and anchors.")
    print("Human judgment: checklist 2 (removed constructs: no inventory), "
          "4 (called operations: prose noise), 5 (causal chains), "
          "8 (guarantee derivability), 9 (EXAMPLES.md rows).")

    if findings and (strict or any(f.severity == "ERROR" for f in findings)):
        return 1
    return 0


if __name__ == "__main__":
    sys.exit(main())
