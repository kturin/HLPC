package hlpc;

import com.intellij.codeInsight.navigation.actions.GotoDeclarationHandler;
import com.intellij.extapi.psi.ASTWrapperPsiElement;
import com.intellij.extapi.psi.PsiFileBase;
import com.intellij.lang.*;
import com.intellij.lexer.Lexer;
import com.intellij.lexer.LexerBase;
import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.editor.colors.TextAttributesKey;
import com.intellij.openapi.fileTypes.*;
import com.intellij.openapi.options.colors.*;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.psi.*;
import com.intellij.psi.tree.*;
import javax.swing.Icon;
import java.util.*;
import hlpc.Model.Role;
import hlpc.Model.Token;

public final class Hlpc extends Language {
    public static final Hlpc INSTANCE = new Hlpc();
    private Hlpc() { super("HLPC"); }

    public static final class File extends LanguageFileType {
        public static final File INSTANCE = new File();
        private File() { super(Hlpc.INSTANCE); }
        public String getName() { return "HLPC"; }
        public String getDescription() { return "HLPC intent description"; }
        public String getDefaultExtension() { return "hlpc"; }
        public Icon getIcon() { return null; }
    }

    private static final class Kind extends IElementType {
        final Role role;
        Kind(Role role) {
            super("HLPC_" + role.name(), INSTANCE);
            this.role = role;
        }
    }

    private static final Map<Role,Kind> KINDS = new EnumMap<>(Role.class);
    static { for (Role role : Role.values()) KINDS.put(role, new Kind(role)); }

    /** Forward references and indentation require restarting analysis at the file boundary. */
    public static final class Tokens extends LexerBase {
        private CharSequence buffer;
        private List<Token> tokens;
        private int index, start, end;

        public void start(CharSequence text, int from, int to, int initialState) {
            buffer = text;
            start = from;
            end = to;
            tokens = Model.scan(text.subSequence(0, to));
            index = 0;
            skipPast();
        }
        private void skipPast() {
            while (index < tokens.size() && tokens.get(index).end <= start) index++;
        }
        private Token current() { return index < tokens.size() ? tokens.get(index) : null; }
        public IElementType getTokenType() {
            if (start >= end) return null;
            Token token = current();
            return token == null || start < token.start ? TokenType.WHITE_SPACE : KINDS.get(token.role);
        }
        public int getTokenStart() { return start; }
        public int getTokenEnd() {
            Token token = current();
            return token == null ? end : start < token.start ? token.start : token.end;
        }
        public void advance() { start = getTokenEnd(); skipPast(); }
        public int getState() { return start == 0 ? 0 : 1; }
        public CharSequence getBufferSequence() { return buffer; }
        public int getBufferEnd() { return end; }
    }

    /** Keep prose and incomplete statements as ordinary leaves without syntax errors. */
    public static final class Parser implements ParserDefinition {
        private static final IFileElementType ROOT = new IFileElementType(INSTANCE);
        public Lexer createLexer(Project project) { return new Tokens(); }
        public PsiParser createParser(Project project) {
            return (type, builder) -> {
                PsiBuilder.Marker root = builder.mark();
                while (!builder.eof()) builder.advanceLexer();
                root.done(type);
                return builder.getTreeBuilt();
            };
        }
        public IFileElementType getFileNodeType() { return ROOT; }
        public TokenSet getCommentTokens() { return TokenSet.create(KINDS.get(Role.COMMENT)); }
        public TokenSet getStringLiteralElements() { return TokenSet.create(KINDS.get(Role.STRING)); }
        public PsiElement createElement(ASTNode node) { return new ASTWrapperPsiElement(node); }
        public PsiFile createFile(FileViewProvider provider) { return new Document(provider); }
    }

    public static final class Document extends PsiFileBase {
        Document(FileViewProvider provider) { super(provider, INSTANCE); }
        public FileType getFileType() { return File.INSTANCE; }
        public String toString() { return "HLPC file"; }
    }

    public static final class Navigation implements GotoDeclarationHandler {
        public PsiElement[] getGotoDeclarationTargets(PsiElement source, int offset, Editor editor) {
            if (source == null || !(source.getContainingFile() instanceof Document file)) return null;
            for (Token token : Model.scan(file.getText())) {
                if (token.start > offset) break;
                if (token.end <= offset || token.target < 0) continue;
                PsiElement target = file.findElementAt(token.target);
                return target == null ? null : new PsiElement[]{target};
            }
            return null;
        }
    }

    public static final class Highlight extends SyntaxHighlighterBase {
        static final Map<Role, TextAttributesKey> KEYS = new EnumMap<>(Role.class);
        static {
            for (Role r : Role.values()) {
                if (r != Role.PROSE) KEYS.put(r, TextAttributesKey.createTextAttributesKey("HLPC_" + r.name()));
            }
        }
        public Lexer getHighlightingLexer() { return new Tokens(); }
        public TextAttributesKey[] getTokenHighlights(IElementType type) {
            if (type instanceof Kind k && k.role != Role.PROSE) return pack(KEYS.get(k.role));
            return TextAttributesKey.EMPTY_ARRAY;
        }
    }

    public static final class Factory extends SyntaxHighlighterFactory {
        public SyntaxHighlighter getSyntaxHighlighter(Project project, VirtualFile file) { return new Highlight(); }
    }

    public static final class Colours implements ColorSettingsPage {
        public String getDisplayName() { return "HLPC"; }
        public Icon getIcon() { return null; }
        public SyntaxHighlighter getHighlighter() { return new Highlight(); }
        public Map<String, TextAttributesKey> getAdditionalHighlightingTagToDescriptorMap() { return Map.of(); }
        public ColorDescriptor[] getColorDescriptors() { return ColorDescriptor.EMPTY_ARRAY; }
        public AttributesDescriptor[] getAttributeDescriptors() {
            return Highlight.KEYS.entrySet().stream().map(e -> {
                String s = e.getKey().name().toLowerCase(Locale.ROOT).replace('_',' ');
                return new AttributesDescriptor(Character.toUpperCase(s.charAt(0)) + s.substring(1), e.getValue());
            }).toArray(AttributesDescriptor[]::new);
        }
        public String getDemoText() {
            return """
                # A relay race
                MODULE relay TAKES team
                TYPE result = finished OR waiting
                CONST laps = 4
                STATE leg = 1
                DERIVE final-leg = leg is laps
                EVENT passed CARRIES runner
                ASYNC ACTION advance TAKES runner
                    SET leg = leg + 1
                    MATCH result
                        runner is ready: display("Ready")
                        waiting: STOP
                WHEN passed RECEIVES next-runner
                    START advance(next-runner)
                GUARANTEE each runner has a turn
                VIBE Make the finish feel exciting.
                """;
        }
    }
}
