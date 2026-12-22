package hlpc;

import java.nio.file.*;
import java.util.*;
import hlpc.Model.Role;
import hlpc.Model.Token;

public class Check {
    static Token token(String s, int start) {
        return Model.scan(s).stream().filter(t -> t.start == start).findFirst().orElseThrow();
    }
    static void link(String s, String use, String def) {
        Token t = token(s, s.lastIndexOf(use));
        assert t.target == s.indexOf(def) : use + " -> " + t.target + ", expected " + s.indexOf(def);
    }
    static int nth(String s, String word, int n) {
        int at = -1;
        for (int i = 0; i < n; i++) at = s.indexOf(word, at + 1);
        return at;
    }
    /** Occurrences count from one. A target of zero means the use must stay unresolved. */
    static void target(String s, String word, int use, int target) {
        int expected = target == 0 ? -1 : nth(s, word, target), actual = token(s, nth(s, word, use)).target;
        assert actual == expected : word + " #" + use + " -> " + actual + ", expected " + expected + " in\n" + s;
    }
    /** A value is not visible inside its own declaration. */
    static void initializers() {
        String shadow = "STATE cursor = 0\nACTION step\n    LET cursor = cursor + 1\n    show(cursor)";
        target(shadow, "cursor", 3, 1);
        target(shadow, "cursor", 4, 2);
        String duplicate = "ACTION go TAKES id\n    LET id = parse(id)\n    show(id)";
        target(duplicate, "id", 3, 1);
        target(duplicate, "id", 4, 0);
        target("LET ink = a fresh ink identifier", "ink", 2, 0);
        target("STATE ink = a fresh ink identifier", "ink", 2, 0);
        String continued = "ACTION go\n    LET total =\n        previous total plus one\n    show(total)";
        target(continued, "total", 2, 0);
        target(continued, "total", 3, 1);
        String again = "ACTION go\n    LET n = 1\n    LET n = n + 1";
        assert token(again, again.indexOf("n + 1")).target == again.indexOf("n = 1");
        target("STATE total = 0\n    INVARIANT total is positive", "total", 2, 1);
    }
    /** Module and archetype members resolve in either order. Local names follow the text. */
    static void declarationOrder() {
        for (String keyword : List.of("STATE", "DERIVE", "CONST")) {
            String later = "ACTION go\n    show(phase)\n" + keyword + " phase = idle";
            target(later, "phase", 1, 2);
        }
        target("ACTION go\n    SET phase = loading\nSTATE phase = idle", "phase", 1, 2);
        target("MODULE desk\n    ACTION go\n        SET phase = loading\n    STATE phase = idle", "phase", 1, 2);
        target("DEFINE Lock AS archetype\n    ACTION go\n        SET phase = shut\n    STATE phase = open", "phase", 1, 2);
        target("ACTION go\n    START panel.show()\nDEFINE Panel AS archetype\n    ACTION show\nPanel panel", "panel", 1, 2);
        String local = "STATE outcome = none\nACTION go\n    show(outcome)\n    STATE outcome = busy\n    show(outcome)";
        target(local, "outcome", 2, 1);
        target(local, "outcome", 4, 3);
        target("ACTION go\n    show(x)\n    LET x = 1", "x", 1, 0);
        target("DEFINE Panel AS archetype\n    STATE show = false\nACTION show\nPanel panel\nSTART panel.show()", "show", 3, 0);
    }
    static void quantity(String text, Role role) {
        Token t = token("CONST amount = " + text, 15);
        assert t.text.equals(text) && t.role == role : text + " read as " + t.text + " " + t.role;
    }
    /** Keep the units in step with constant.numeric in the TextMate grammar. */
    static void quantities(Path fixture) throws java.io.IOException {
        for (String row : Files.readAllLines(fixture)) {
            String[] fields = row.split(" ");
            quantity(fields[1], Role.valueOf(fields[0]));
        }
        assert Model.scan("(500g, 5ml)").stream().filter(t -> t.role == Role.NUMBER).count() == 2;
    }
    public static void main(String[] args) throws Exception {
        Set<String> palette = new HashSet<>(List.of(args[1].split(",")));
        assert Hlpc.File.INSTANCE.getDefaultExtension().equals("hlpc");
        assert new Hlpc.Colours().getAttributeDescriptors().length == palette.size();
        assert new Hlpc.Parser().getFileNodeType() != null;
        var highlighter = new Hlpc.Factory().getSyntaxHighlighter(null, null);
        for (Role r : Role.values()) if (r != Role.PROSE) assert palette.remove(r.name()) : r;
        assert palette.isEmpty();
        String calls = "START find(lookup())\nACTION find TAKES id\n    RETURN id\nREAD lookup";
        link(calls, "find(", "find TAKES");
        assert token(calls, calls.indexOf("lookup(")).target == calls.lastIndexOf("lookup");
        String scopes = "STATE item = none\nACTION use TAKES item\n    RETURN item\nSET item = none";
        assert token(scopes,scopes.indexOf("item\nSET")).target == scopes.indexOf("item\n    RETURN");
        link(scopes,"item = none","item = none");
        String block = "ACTION go\n    TAKES\n        a\n        b\n    RETURN sum(a, b)";
        link(block, "b)", "b\n");
        String members = "DEFINE Lock AS archetype\n    ACTION release\nMODULE desk\nLock lock\nSTART lock.release()";
        link(members,"release()","release\n");
        String qualified = "DEFINE Door AS archetype\n    EVENT opened\nMODULE house\nDoor door\nWHEN door.opened";
        link(qualified, "opened", "opened\n");
        link(qualified, "door.opened", "door\n");
        String modules = "MODULE a\nACTION run\nMODULE b\nSTART run()";
        assert token(modules, modules.indexOf("run()")).target == -1;
        String events = "EVENT edited CARRIES id\nWHEN edited RECEIVES local-id IF valid(local-id)\n    send(local-id)";
        link(events,"edited RECEIVES","edited CARRIES");
        link(events,"local-id)","local-id IF");
        String sibling = events + "\nWHEN another\n    show(local-id)";
        assert token(sibling, sibling.lastIndexOf("local-id")).target == -1;
        String open = "OPEN TYPE document = invoice CARRIES amount OR receipt\nMATCH item\n    invoice BINDS price: show(price)";
        assert token(open, 0).role == Role.CONNECTOR;
        assert token(open, open.indexOf("document")).role == Role.CONCEPT;
        link(open, "invoice BINDS", "invoice CARRIES");
        String any = "TYPE document = receipt OR ANY";
        assert token(any, any.indexOf("ANY")).role == Role.CONNECTOR;
        for (String declaration : List.of(
                "OPEN TYPE document = invoice CARRIES amount\n    OR receipt",
                "TYPE document = invoice CARRIES amount\n    OR receipt\n    OR ANY")) {
            String wrapped = declaration + "\nMATCH item\n    receipt: archive()\n    suspicious: flag()";
            target(wrapped, "receipt", 2, 1);
            target(wrapped, "suspicious", 1, 0);
            assert token(wrapped, wrapped.indexOf("suspicious")).role == Role.PATTERN;
            assert token(wrapped, wrapped.indexOf("receipt:")).role == Role.TAG;
        }
        String sketch = "MATCH item\n    suspicious: flag()";
        assert token(sketch, sketch.indexOf("suspicious")).role == Role.PATTERN;
        String refined = "TYPE document = invoice OR suspicious OR ANY\n" + sketch;
        target(refined, "suspicious", 2, 1);
        assert token(refined, refined.indexOf("suspicious:")).role == Role.TAG;
        String match = "TYPE result = found CARRIES address OR missing\nMATCH input\n    found BINDS x: display(x)\n    missing: STOP";
        link(match,"found BINDS","found CARRIES");
        link(match,"x)","x:");
        link(match,"missing:","missing\n");
        String prose = "MATCH input\n    comment marker outside string: consume text\n    OTHERWISE: STOP";
        assert token(prose,prose.indexOf("outside")).role == Role.PATTERN;
        String vibe = "VIBE START fake()\n\n    STATE lost = true\nSET lost = false\n# go()";
        assert token(vibe, vibe.lastIndexOf("lost")).target == -1;
        assert Model.scan(vibe).stream().noneMatch(t -> t.role == Role.CALL);
        assert Model.scan("true false none").stream().allMatch(t -> t.role == Role.PROSE);
        assert token("STATE a\nSTATE a\nSET a",20).target == -1;
        initializers();
        declarationOrder();
        Path examples = Path.of(args[0]);
        quantities(examples.resolveSibling("editors/quantities.txt"));
        String relay = Files.readString(examples.resolve("relay-race.hlpc"));
        link(relay, "whistle IF", "whistle");
        link(relay, "phase = exchanging", "phase = waiting");
        String access = Files.readString(examples.resolve("building-access-control.hlpc"));
        link(access, "release()", "release");
        String editor = Files.readString(examples.resolve("intent-editor.hlpc"));
        link(editor, "refresh-analysis(", "refresh-analysis TAKES");
        int count = 0, links = 0;
        try (var files = Files.list(examples)) {
            for (Path file : files.filter(p -> p.toString().endsWith(".hlpc")).toList()) {
                String s = Files.readString(file).replace("\r\n","\n");
                var lexer = highlighter.getHighlightingLexer();
                lexer.start(s);
                int cursor = 0;
                while (lexer.getTokenType() != null) {
                    assert lexer.getTokenStart() == cursor && lexer.getTokenEnd() > cursor;
                    var keys = highlighter.getTokenHighlights(lexer.getTokenType());
                    if (file.endsWith("relay-race.hlpc") && lexer.getTokenText().equals("phase"))
                        assert keys.length == 1 && keys[0].getExternalName().equals("HLPC_VALUE");
                    cursor = lexer.getTokenEnd();
                    lexer.advance();
                }
                assert cursor == s.length();
                int end = 0;
                for (Token t : Model.scan(s)) {
                    assert t.end > t.start && t.start >= end && s.substring(end,t.start).isBlank() : file;
                    assert s.substring(t.start, t.end).equals(t.text);
                    if (t.target >= 0) {
                        assert t.target != t.start && s.startsWith(t.text, t.target) : file;
                        int row = s.lastIndexOf('\n', t.start) + 1;
                        String before = s.substring(row, t.start);
                        assert !before.strip().startsWith("LET ") || t.target < row || t.target > t.start
                            : file + ": " + before + t.text + " links to its own declaration";
                        links++;
                    }
                    end = t.end;
                }
                assert s.substring(end).isBlank();
                count++;
            }
        }
        assert count > 0;
        System.out.println("Passed model checks on " + count + " examples, " + links + " reference spans.");
    }
}
