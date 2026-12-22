# HLPC for Notepad++

Import [HLPC.xml](HLPC.xml) using **Language → User Defined Language → Define your language → Import**. Reopen Notepad++ if necessary, open a standalone `.hlpc` file and select **Language → HLPC**. Check [the relay example](../../examples/relay-race.hlpc) for different keyword colours, numbers and comments. To undo, select HLPC in the language definition dialog and remove it.

The [User Defined Language format](https://github.com/notepad-plus-plus/npp-usermanual/blob/master/content/docs/user-defined-language-system.md) offers a lightweight vocabulary profile. It matches words by case and handles quoted strings and line comments. It cannot track declarations, identify multi-word patterns, suppress highlighting throughout indented VIBE passages or navigate to definitions. Its keyword groups are editor styling choices.
