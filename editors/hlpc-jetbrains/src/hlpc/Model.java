package hlpc;

import java.util.*;
import java.util.regex.*;

/** Tolerant, single-document analysis. Offsets are UTF-16, like the editor. */
public final class Model {
    public enum Role {
        PROSE, COMMENT, VIBE, STRING, NUMBER, KEYWORD, CONNECTOR, CONTRACT,
        STRUCTURE, OPERATION, REACTIVITY, VALUE_KEYWORD,
        CONCEPT, FUNCTION, CALL, SIGNAL, VALUE, PARAMETER, TAG, PATTERN
    }

    /** Keep the units in step with constant.numeric in the TextMate grammar. */
    private static final String QUANTITY =
        "\\d+(?:\\.\\d+)?(?:ms|min|h|s|kg|g|ml|%|\\x{B0}C)?(?![\\p{L}\\p{N}_-])";
    private static final Pattern NUMBER = Pattern.compile(QUANTITY);
    /** Digits that do not form a quantity, such as 2-way, stay together as prose. */
    private static final Pattern WORD = Pattern.compile(
        "#.*|\"(?:\\\\.|[^\"\\\\])*+\"?|[\\p{L}_][\\p{L}\\p{N}_-]*|" + QUANTITY + "|\\d[\\p{L}\\p{N}_-]*|\\S");
    private static final Set<String> CONTRACT = words(
        "ASSUME CONSEQUENCE FORBID GUARANTEE GUARANTEED INVARIANT OPTIMIZE PREFER REQUIRE UNRESOLVED UNSPECIFIED");
    private static final Set<String> CONTROL = words(
        "AFTER ATOMIC AWAIT BECOMES BEFORE CANCEL CHANGES CONTINUE EACH EMIT EVERY FINALLY FINISHES FOR IF " +
        "LIFETIME MATCH OTHERWISE PER RETURN RETURNS SET START STOP SYNC ASYNC UNTIL VIBE WHEN WHILE");
    private static final Set<String> CONNECTORS = words(
        "ALL AND ANY AS BINDS CARRIES FIRST FROM NONE NOT OF ON ONLY OPEN OR OVER RECEIVES SENDS TAKES TO UNLESS USING WHERE WITH WITHIN FAILURE");
    private static final Map<String, Role> HEADERS = Map.ofEntries(
        Map.entry("DEFINE", Role.STRUCTURE), Map.entry("MODULE", Role.STRUCTURE),
        Map.entry("TYPE", Role.STRUCTURE), Map.entry("EXTERNAL", Role.STRUCTURE),
        Map.entry("ACTION", Role.OPERATION), Map.entry("READ", Role.OPERATION),
        Map.entry("COMPUTE", Role.OPERATION), Map.entry("STATE", Role.VALUE_KEYWORD),
        Map.entry("CONST", Role.VALUE_KEYWORD), Map.entry("LET", Role.VALUE_KEYWORD),
        Map.entry("DERIVE", Role.VALUE_KEYWORD), Map.entry("EVENT", Role.REACTIVITY),
        Map.entry("STREAM", Role.REACTIVITY));

    private static Set<String> words(String s) { return Set.of(s.split(" ")); }

    public static final class Token {
        public final int start, end;
        public final String text;
        public Role role;
        public int target = -1;
        private Scope scope;
        private boolean declaration, literal, barePattern;
        /** The scope of the declaring line. A value is not visible inside its own initializer. */
        private Scope initializer;
        /** LET hides its name in continuation lines too. */
        private boolean let;
        /** Module and archetype members can be used above their declaration. */
        private boolean unordered;
        private Token owner;
        private String archetype;

        Token(String text, int start, int end, Role role) {
            this.text = text;
            this.start = start;
            this.end = end;
            this.role = role;
        }
        boolean name() { return !text.isEmpty() && Character.isLetter(text.codePointAt(0)); }
    }

    private static final class Scope {
        final Scope parent;
        final Map<String, List<Token>> names = new HashMap<>();
        Scope(Scope parent) { this.parent = parent; }

        void define(Token t, Role role) {
            if (!t.name() || t.role != Role.PROSE || t.literal) return;
            t.role = role;
            t.declaration = true;
            names.computeIfAbsent(t.text, k -> new ArrayList<>()).add(t);
        }

        Token lookup(Token use, String name, Role kind) {
            return lookup(use, name, kind, false);
        }

        Token lookup(Token use, String name, Role kind, boolean memberOnly) {
            Scope inner = null;
            for (Scope s = this; s != null; inner = s, s = memberOnly ? null : s.parent) {
                List<Token> matches = s.names.get(name);
                if (matches == null) continue;
                Token result = null;
                for (Token t : matches) {
                    if (kind != null && kind != t.role) continue;
                    if ((t.role == Role.PARAMETER || t.role == Role.VALUE) && !t.unordered && t.start >= use.start) continue;
                    if (t.initializer != null && t.initializer == (t.let ? inner : use.scope)) continue;
                    if (result != null) return null;
                    result = t;
                }
                if (result != null) return result;
            }
            return null;
        }
    }

    private record Frame(int indent, Scope scope, String header) {}
    private final List<Token> tokens = new ArrayList<>();
    private final Map<Token, Scope> members = new HashMap<>();
    private final Scope root = new Scope(null);
    private final Deque<Frame> stack = new ArrayDeque<>();
    private Scope module = root;
    private int vibeIndent = -1;

    public static List<Token> scan(CharSequence source) {
        Model model = new Model();
        String s = source.toString();
        int start = 0;
        while (start < s.length()) {
            int end = s.indexOf('\n', start);
            if (end < 0) end = s.length();
            model.line(s.substring(start, end), start);
            start = end + 1;
        }
        for (Token token : model.tokens) model.resolve(token);
        return model.tokens;
    }

    private static Role classify(String word) {
        if (word.startsWith("#")) return Role.COMMENT;
        if (word.startsWith("\"")) return Role.STRING;
        if (NUMBER.matcher(word).matches()) return Role.NUMBER;
        if (CONTROL.contains(word)) return Role.KEYWORD;
        if (CONNECTORS.contains(word)) return Role.CONNECTOR;
        if (CONTRACT.contains(word)) return Role.CONTRACT;
        return HEADERS.getOrDefault(word, Role.PROSE);
    }

    private static String at(List<Token> row, int i) {
        return i < 0 || i >= row.size() ? "" : row.get(i).text;
    }

    private void line(String line, int offset) {
        if (line.isBlank()) return;
        int indent = 0, pos = 0;
        while (pos < line.length() && Character.isWhitespace(line.charAt(pos)))
            indent += line.charAt(pos++) == '\t' ? 4 - indent % 4 : 1;
        if (vibeIndent >= 0 && indent > vibeIndent) {
            tokens.add(new Token(line, offset, offset + line.length(), Role.VIBE));
            return;
        }
        vibeIndent = -1;
        Matcher m = WORD.matcher(line);
        List<Token> row = new ArrayList<>();
        while (m.find()) {
            String w = m.group();
            Token t = new Token(w, offset + m.start(), offset + m.end(), classify(w));
            tokens.add(t);
            if (t.role == Role.COMMENT) break;
            if (row.isEmpty() && w.equals("VIBE")) {
                vibeIndent = indent;
                if (m.end() < line.length())
                    tokens.add(new Token(line.substring(m.end()), t.end, offset + line.length(), Role.VIBE));
                return;
            }
            row.add(t);
        }
        if (row.isEmpty()) return;
        while (!stack.isEmpty() && stack.peek().indent >= indent) stack.pop();
        // Keep OPEN in the token stream but parse the ordinary TYPE declaration.
        if (at(row, 0).equals("OPEN") && at(row, 1).equals("TYPE")) row = row.subList(1, row.size());
        String head = at(row, 0);
        String parent = stack.isEmpty() ? "" : stack.peek().header;
        Scope outer = stack.isEmpty() ? module : stack.peek().scope;
        if (head.equals("MODULE") && stack.isEmpty()) {
            outer = root;
            module = new Scope(root);
        }
        Scope body = head.equals("MODULE") ? module : new Scope(outer);
        boolean member = stack.isEmpty() || parent.equals("MODULE") || parent.equals("DEFINE") || pascal(parent);
        String op = head.equals("SYNC") || head.equals("ASYNC") ? at(row, 1) : head;
        int nameIndex = head.equals(op) ? 1 : 2;
        if (HEADERS.containsKey(op) && row.size() > nameIndex) {
            Token name = row.get(nameIndex);
            Role role = switch (HEADERS.get(op)) {
                case OPERATION -> Role.FUNCTION;
                case REACTIVITY -> Role.SIGNAL;
                case VALUE_KEYWORD -> Role.VALUE;
                default -> Role.CONCEPT;
            };
            outer.define(name, role);
            if (role == Role.VALUE) {
                name.initializer = body;
                name.let = op.equals("LET");
                name.unordered = member && !name.let;
            }
            if (op.equals("DEFINE") || op.equals("MODULE")) members.put(name, body);
        } else if (!parent.equals("MATCH") && pascal(head) && row.size() > 1
                && row.get(0).role == Role.PROSE && row.get(1).name()) {
            row.get(0).role = Role.CONCEPT;
            Token instance = row.get(1);
            outer.define(instance, Role.VALUE);
            instance.archetype = head;
            instance.unordered = member;
            members.put(instance, body);
        }

        boolean branch = parent.equals("MATCH");
        int colon = -1;
        for (int i = 0; i < row.size(); i++) {
            if (at(row,i).equals(":")) { colon = i; break; }
        }
        if (branch && !head.equals("OTHERWISE")) {
            if (at(row,1).equals("MATCH") || at(row,1).equals("BINDS")) {
                if (row.get(0).role == Role.PROSE) row.get(0).role = Role.TAG;
            } else if (colon == 1 && row.get(0).role == Role.PROSE) {
                Token label = row.get(0);
                label.barePattern = true;
                label.role = Role.PATTERN;
            } else if (colon > 1) {
                for (int i = 0; i < colon; i++) row.get(i).role = Role.PATTERN;
            }
        }
        boolean nested = branch && at(row,1).equals("MATCH");
        boolean takesBlock = head.equals("TAKES") && row.size() == 1;
        stack.push(new Frame(indent, takesBlock ? outer : body, nested ? "MATCH" : head));

        Scope binding = parent.equals("TAKES") ? outer : null;
        boolean variants = head.equals("TYPE") || head.equals("RETURNS")
            || (head.equals("OR") && (parent.equals("TYPE") || parent.equals("RETURNS")));
        for (int i = 0; i < row.size(); i++) {
            Token t = row.get(i);
            String word = t.text, prev = at(row,i-1), next = at(row,i+1);
            t.scope = body;
            if (t.role == Role.PATTERN || t.declaration) continue;
            if (word.equals("TAKES") || word.equals("RECEIVES") || word.equals("BINDS")) {
                binding = word.equals("TAKES") && i == 0 ? outer : body;
                continue;
            }
            if (t.role != Role.PROSE || word.equals(":") || word.equals("=")) binding = null;
            if (!t.name() || t.role != Role.PROSE) continue;
            if (binding != null) {
                binding.define(t, Role.PARAMETER);
            } else if (prev.equals("EACH") && head.equals("FOR")
                       && (next.equals("in") || next.equals("emitted") || next.equals("of"))) {
                body.define(t, Role.VALUE);
            } else if (variants && (prev.equals("=") || prev.equals("OR") || prev.equals("RETURNS"))
                       && (next.equals("CARRIES") || next.equals("OR") || prev.equals("OR"))) {
                // An indented OR declares its tag in the same scope as the first alternative.
                Scope tags = head.equals("OR") ? outer.parent : outer;
                if ((head.equals("RETURNS") || parent.equals("RETURNS")) && tags.parent != null)
                    tags = tags.parent;
                tags.define(t, Role.TAG);
            } else if (next.equals("(") && t.end == row.get(i+1).start) {
                t.role = Role.CALL;
            } else if (isSignal(row, i)) {
                t.role = Role.SIGNAL;
            } else if (prev.equals("SET")) {
                t.role = Role.VALUE;
            } else if (prev.equals("WITH") && pascal(word)) {
                t.role = Role.CONCEPT;
            } else if (prev.equals("TO") && at(row,i-2).equals("CHANGES") && head.equals("WHEN")) {
                // This may also be a fixed value. Avoid inventing a binding.
                t.literal = true;
            } else if (next.equals(":") || prev.equals("CARRIES")) {
                t.literal = true;
            } else if (prev.equals("AS") && !head.equals("DEFINE")) {
                outer.define(t, Role.VALUE);
            }
            if (prev.equals(".") && i >= 2) t.owner = row.get(i-2);
        }
    }

    private static boolean isSignal(List<Token> row, int i) {
        String next = at(row, i + 1);
        if (next.equals(".")) return false;
        int first = i;
        while (first >= 2 && at(row, first - 1).equals(".")) first -= 2;
        String action = at(row, first - 1);
        return action.equals("EMIT") || (action.equals("WHEN") &&
            (next.isEmpty() || next.equals("IF") || next.equals("RECEIVES")));
    }

    private static boolean pascal(String word) {
        return !word.isEmpty() && Character.isUpperCase(word.charAt(0)) &&
            word.chars().anyMatch(Character::isLowerCase);
    }

    private void resolve(Token t) {
        if (t.scope == null || t.declaration || t.literal || !t.name()) return;
        Role expected = t.barePattern ? Role.TAG : switch (t.role) {
            case CALL -> Role.FUNCTION;
            case SIGNAL, CONCEPT, TAG -> t.role;
            case PROSE, VALUE -> null;
            default -> null;
        };
        if (expected == null && t.role != Role.PROSE && t.role != Role.VALUE) return;
        Scope from = t.scope;
        if (t.owner != null) {
            Token owner = from.lookup(t, t.owner.text, null);
            if (owner == null) return;
            Scope member = members.get(owner);
            if (owner.archetype != null && (member == null || !member.names.containsKey(t.text)))
                member = members.get(from.lookup(t, owner.archetype, Role.CONCEPT));
            if (member == null || !member.names.containsKey(t.text)) return;
            from = member;
        }
        Token def = from.lookup(t, t.text, expected, t.owner != null);
        if (def == null || def == t) return;
        if (t.role == Role.PROSE && def.role == Role.FUNCTION) return;
        if (t.role == Role.VALUE && def.role != Role.VALUE && def.role != Role.PARAMETER) return;
        if (t.role == Role.PROSE || t.barePattern) t.role = def.role;
        t.target = def.start;
    }
}
