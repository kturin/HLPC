"""Build locally with the target JetBrains IDE's SDK and bundled JDK."""
import argparse
import os
from pathlib import Path
import subprocess
import tempfile
import zipfile
import xml.etree.ElementTree as ET

ROOT = Path(__file__).resolve().parent
# Light and dark defaults. Each entry remains editable in the IDE.
PALETTE = {
    "COMMENT": ("687377", "89949F"), "VIBE": ("735779", "C4ABCE"),
    "STRING": ("326D28", "9CCB82"), "NUMBER": ("925823", "E6A772"),
    "KEYWORD": ("A44113", "EF996F"), "CONNECTOR": ("695B7B", "B4A6CF"),
    "CONTRACT": ("A62754", "EC86A8"), "STRUCTURE": ("713DB6", "C0A2EF"),
    "OPERATION": ("A44113", "EF996F"), "REACTIVITY": ("A44113", "EF996F"),
    "VALUE_KEYWORD": ("A44113", "EF996F"), "CONCEPT": ("713DB6", "C0A2EF"),
    "FUNCTION": ("135EB3", "70B6FF"), "CALL": ("135EB3", "70B6FF"),
    "SIGNAL": ("885900", "F0C36A"), "VALUE": ("00746F", "52D2C1"),
    "PARAMETER": ("23627F", "9CD5F4"), "TAG": ("974287", "DD91CD"),
    "PATTERN": ("974287", "DD91CD")
}


def scheme(index):
    root = ET.Element("list")
    for role, choices in PALETTE.items():
        value = ET.SubElement(ET.SubElement(root, "option", name="HLPC_" + role), "value")
        ET.SubElement(value, "option", name="FOREGROUND", value=choices[index])
        if role in ("COMMENT", "VIBE"):
            ET.SubElement(value, "option", name="FONT_TYPE", value="2")
    return ET.tostring(root, encoding="utf-8")


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("ide", type=Path, help="WebStorm installation directory")
    parser.add_argument("--out", type=Path, required=True)
    parser.add_argument("--jdk", type=Path, help="JDK 21 or later, defaults to the bundled runtime")
    args = parser.parse_args()
    jdk = args.jdk or args.ide / "jbr"
    cp = os.pathsep.join(str(args.ide / "lib" / suffix) for suffix in ("*", "modules/*"))
    descriptor = ROOT / "resources/META-INF/plugin.xml"
    version = ET.parse(descriptor).findtext("version")
    args.out.mkdir(exist_ok=True, parents=True)
    with tempfile.TemporaryDirectory() as work:
        classes = Path(work) / "classes"
        classes.mkdir()
        sources = list((ROOT / "src").rglob("*.java"))
        tests = list((ROOT / "test").rglob("*.java"))
        subprocess.run([jdk / "bin/javac", "--release", "21", "-encoding", "UTF-8",
                        "-proc:none", "-cp", cp, "-d", classes, *sources, *tests], check=True)
        subprocess.run([jdk / "bin/java", "-ea", "-Didea.home.path=" + str(args.ide.resolve()),
                        "-cp", str(classes) + os.pathsep + cp,
                        "hlpc.Check", ROOT.parents[1] / "examples", ",".join(PALETTE)], check=True)
        jar = Path(work) / "hlpc.jar"
        with zipfile.ZipFile(jar, "w", zipfile.ZIP_DEFLATED) as out:
            out.write(descriptor, "META-INF/plugin.xml")
            for f in sorted(classes.rglob("*.class")):
                if not f.name.startswith("Check"):
                    out.write(f, f.relative_to(classes))
            for i, theme in enumerate(("Light", "Dark")):
                out.writestr("colorSchemes/Hlpc" + theme + ".xml", scheme(i))
        target = args.out / ("hlpc-jetbrains-" + version + ".zip")
        with zipfile.ZipFile(target, "w", zipfile.ZIP_DEFLATED) as out:
            out.write(jar, "hlpc/lib/hlpc.jar")
            out.write(ROOT.parents[1] / "LICENSE", "hlpc/LICENSE")
        print(target)


if __name__ == "__main__":
    main()
