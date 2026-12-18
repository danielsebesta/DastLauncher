#!/usr/bin/env python3
"""Checks every values-<lang> resource folder against the default values folder.

Every ``values/strings*.xml`` file is checked against the ``strings*.xml`` file of the
same name in each ``values-<lang>`` folder, so a module that splits its strings over
several files (``strings_dast_quickpick.xml``) is covered as well.

Usage: python tools/check-translations.py [lang ...]   (default: every values-<lang> folder found)
Fails (exit 1) on: a missing or extra string / plurals / string-array name, a different set of
format placeholders (%1$s, %d, ...), a missing plural quantity the language needs, an empty
translation, a translated strings file without a default, or an XML error. Strings with
translatable="false" are skipped.
"""
import glob
import os
import re
import sys
import xml.etree.ElementTree as ET

# CLDR cardinal plural categories each language needs in <plurals> (other is always required).
PLURALS = {
    "cs": {"one", "few", "many", "other"},
    "sk": {"one", "few", "many", "other"},
    "pl": {"one", "few", "many", "other"},
    "uk": {"one", "few", "many", "other"},
    "ru": {"one", "few", "many", "other"},
    "de": {"one", "other"},
    "en": {"one", "other"},
    "es": {"one", "many", "other"},
    "fr": {"one", "many", "other"},
    "it": {"one", "many", "other"},
    "pt": {"one", "many", "other"},
    "nl": {"one", "other"},
    "ar": {"zero", "one", "two", "few", "many", "other"},
    # Hebrew integers never select "many" (CLDR reserves it for fractions); lint UnusedQuantity agrees.
    "he": {"one", "two", "other"},
    "iw": {"one", "two", "other"},
    "hu": {"one", "other"},
    "ro": {"one", "few", "other"},
    "tr": {"one", "other"},
    "sv": {"one", "other"},
    "da": {"one", "other"},
    "fi": {"one", "other"},
    "nb": {"one", "other"},
    "ja": {"other"},
    "ko": {"other"},
    "zh": {"other"},
    "el": {"one", "other"},
    "bg": {"one", "other"},
    "hr": {"one", "few", "other"},
    "sr": {"one", "few", "other"},
    "ca": {"one", "many", "other"},
    "id": {"other"},
    "vi": {"other"},
    "th": {"other"},
    "hi": {"one", "other"},
    "lt": {"one", "few", "many", "other"},
    "lv": {"zero", "one", "other"},
    "et": {"one", "other"},
    "sl": {"one", "two", "few", "other"},
    "ms": {"other"},
    "fa": {"one", "other"},
    "bn": {"one", "other"},
}
# Android's legacy code for Hebrew is "iw"; accept either spelling when filtering by language.
ALIASES = {"he": "iw", "iw": "he"}
PLACEHOLDER = re.compile(r"%(?:\d+\$)?[-#+ 0,(]*\d*(?:\.\d+)?[a-zA-Z%]")


def text_of(element):
    return "".join(element.itertext())


def placeholders(value):
    return sorted(p for p in PLACEHOLDER.findall(value) if p != "%%")


def load(path):
    entries = {}
    for el in ET.parse(path).getroot():
        name = el.get("name")
        if name is None or el.get("translatable") == "false":
            continue
        if el.tag == "string":
            entries[("string", name)] = [text_of(el)]
        elif el.tag == "plurals":
            entries[("plurals", name)] = {i.get("quantity"): text_of(i) for i in el}
        elif el.tag == "string-array":
            entries[("array", name)] = [text_of(i) for i in el]
    return entries


def lang_of(folder):
    code = os.path.basename(folder)[len("values-"):]
    return code.split("-")[0].lower() if not code.startswith("b+") else code[2:].split("+")[0].lower()


# aapt2 refuses to flatten a string whose apostrophe is neither backslash-escaped nor
# inside a double-quoted span, failing the whole Android build with
# "Invalid unicode escape sequence in string". XML itself is happy with all of these,
# and ElementTree parses them, so the checker has to look at the raw source text.
BODY = re.compile(r"<(string|item)\b([^>]*)>(.*?)</\1>", re.S)
NAME_ATTRIBUTE = re.compile(r'name="([^"]+)"')
CDATA = re.compile(r"<!\[CDATA\[.*?\]\]>", re.S)
CONTAINER = re.compile(r"<(plurals|string-array)\b([^>]*)>")


def _container_name(text, position):
    """The name of the nearest element opened before position, for <item> tags that carry none."""
    name = None
    for container in CONTAINER.finditer(text):
        if container.start() >= position:
            break
        found = NAME_ATTRIBUTE.search(container.group(2))
        if found:
            name = found.group(1)
    return name


def _escaped(text, index):
    """True when the character at index is preceded by an odd number of backslashes."""
    count, position = 0, index - 1
    while position >= 0 and text[position] == "\\":
        count += 1
        position -= 1
    return count % 2 == 1


def escaping_errors(path):
    """Report apostrophes aapt2 will reject, so a translation cannot merge and break the build."""
    try:
        with open(path, encoding="utf-8") as handle:
            text = handle.read()
    except OSError as error:
        return [f"{path}: cannot read ({error})"]
    problems = []
    for body in BODY.finditer(text):
        name = NAME_ATTRIBUTE.search(body.group(2))
        label = name.group(1) if name else _container_name(text, body.start()) or "?"
        content = CDATA.sub("", body.group(3))
        quoted = False
        for index, char in enumerate(content):
            if char == '"' and not _escaped(content, index):
                quoted = not quoted
            elif char == "'" and not quoted and not _escaped(content, index):
                problems.append(
                    f"{path}: unescaped apostrophe in {label}; write \\' instead of '"
                )
    return problems


def check(default_path, lang_dir, lang):
    errors = []
    default = load(default_path)
    translated_path = os.path.join(lang_dir, os.path.basename(default_path))
    if not os.path.exists(translated_path):
        return [f"{translated_path}: missing file"]
    try:
        translated = load(translated_path)
    except ET.ParseError as e:
        return [f"{translated_path}: XML error {e}"]
    for key in default:
        if key not in translated:
            errors.append(f"{translated_path}: missing {key[0]} {key[1]}")
    for key in translated:
        if key not in default:
            errors.append(f"{translated_path}: extra {key[0]} {key[1]}")
    for key, source in default.items():
        target = translated.get(key)
        if target is None:
            continue
        if key[0] == "string":
            pairs = [(source[0], target[0])]
        elif key[0] == "array":
            if len(source) != len(target):
                errors.append(f"{translated_path}: array {key[1]} has {len(target)} items, expected {len(source)}")
            pairs = list(zip(source, target))
        else:
            need = PLURALS.get(lang, {"one", "other"})
            missing = need - set(target)
            if missing:
                errors.append(f"{translated_path}: plurals {key[1]} lacks {sorted(missing)} for '{lang}'")
            pairs = [(source.get("other", ""), v) for v in target.values()]
        for src, dst in pairs:
            if not dst.strip():
                errors.append(f"{translated_path}: empty translation in {key[1]}")
            elif key[0] != "plurals" and placeholders(src) != placeholders(dst):
                errors.append(f"{translated_path}: placeholders differ in {key[1]}: {placeholders(src)} vs {placeholders(dst)}")
            elif key[0] == "plurals" and set(placeholders(dst)) - set(placeholders(src)):
                errors.append(f"{translated_path}: unknown placeholder in plurals {key[1]}")
    return errors


def scan(wanted=()):
    errors, checked = [], 0
    escaped = set()
    wanted = set(wanted) | {ALIASES.get(code) for code in wanted} - {None}
    for default_dir in sorted(glob.glob(os.path.join("**", "src", "main", "res", "values"), recursive=True)):
        if "/build/" in default_dir.replace("\\", "/"):
            continue
        res = os.path.dirname(default_dir)
        defaults = sorted(os.path.basename(path) for path in glob.glob(os.path.join(default_dir, "strings*.xml")))
        if not defaults:
            continue
        for name in defaults:
            path = os.path.join(default_dir, name)
            if path not in escaped:
                escaped.add(path)
                errors += escaping_errors(path)
        for lang_dir in sorted(glob.glob(os.path.join(res, "values-*"))):
            base = os.path.basename(lang_dir)
            if base in ("values-night",) or re.match(r"values-(v\d+|sw\d+dp|w\d+dp|h\d+dp|land|port|ldrtl|ldltr|night|notnight|[a-z]*dpi|large|xlarge|small|normal)", base):
                continue
            lang = lang_of(lang_dir)
            if wanted and lang not in wanted and base[len("values-"):] not in wanted:
                continue
            for name in defaults:
                checked += 1
                errors += check(os.path.join(default_dir, name), lang_dir, lang)
            for path in sorted(glob.glob(os.path.join(lang_dir, "strings*.xml"))):
                if os.path.basename(path) not in defaults:
                    errors.append(f"{path}: no default file {os.path.join(default_dir, os.path.basename(path))}")
                if path not in escaped:
                    escaped.add(path)
                    errors += escaping_errors(path)
    return errors, checked


def main():
    errors, checked = scan(set(sys.argv[1:]))
    for line in errors:
        print(line)
    print(f"checked {checked} resource files, {len(errors)} problems")
    sys.exit(1 if errors else 0)


if __name__ == "__main__":
    main()
