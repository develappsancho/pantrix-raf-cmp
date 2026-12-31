#!/usr/bin/env python3
"""Lays what Raf's three projects share beside each other: `products.json` and `shop.json`, the words, and the automation
tags. It reads alone, and changes nothing in any of them.

This project is the shared files' home. Raf iOS and Raf Android are looked for beside it, or where RAF_IOS and
RAF_ANDROID say; one that is not there is left out, and said so.

What is compared is what this project has: a word or a tag of a page that is not written here yet is no difference.

    compare-siblings.py              both
    compare-siblings.py android      the one named, as its own check asks: ios or android
"""
import json
import os
import pathlib
import re
import sys
import xml.etree.ElementTree as ElementTree

from words import LANGUAGES, ROOT, VALUE, files_in, modules, read

HOME = ROOT / "data/src/commonMain/composeResources/files/shared"
IOS = pathlib.Path(os.environ.get("RAF_IOS", ROOT.parent / "pantrix-raf-ios"))
ANDROID = pathlib.Path(os.environ.get("RAF_ANDROID", ROOT.parent / "pantrix-raf-android"))

# What this project alone has: the way to the cart on a product of a list is for a mouse, as the desktop and the web have.
OWN = (
    "feature/catalog: inCart",
    "feature/catalog: allInCart",
    "the tag add_•",
    # The question for consent. The other two get it with their SDK, and then these lines go.
    "feature/account: ask",
    "feature/account: allow",
    "feature/account: deny",
    "the tag allow",
    "the tag deny",
)

# What is known to differ, and why. It stays so by the owner's word of 2026-12-31: docs/OPEN_ITEMS.md has more of each.
KNOWN = {
    "Raf Android": {
        "core/designsystem: day": "Raf Android has the system write a day",
        "feature/orders: date": "Raf Android has the system write a day",
        "feature/account: asSystemWords": "a computer is no phone",
    },
    "Raf iOS": {
        "core/designsystem: day": "Raf iOS has the system write a day",
        "feature/orders: date": "Raf iOS has the system write a day",
        "feature/account: asSystemWords": "a computer is no phone",
        "core/designsystem: cardTooShort": "Raf iOS has the 16 in the sentence",
        "core/designsystem: cardNoTest": "Raf iOS has the test card's number in the sentence",
        "app/shared: name": "in Raf iOS it is the bundle's display name",
        "feature/product: date": "Raf iOS has the system write a day",
        "feature/product: freeDelivery, Arabic": "Raf iOS has 50 in Latin digits",
        "feature/stockroom: keyNote, English": "Raf iOS names the device's keychain",
        "feature/stockroom: closeApp": "an iOS app may not close itself",
        "the tag close_app": "an iOS app may not close itself",
        "the tag delivery": "Raf iOS has no tag there",
        "the tag photo": "Raf iOS has no tag there",
        "the tag zoom": "Raf iOS has a tag for each of its buttons, zoom_in and zoom_out",
    },
}

PLACEHOLDER = re.compile(r"%(?:\d+\$)?(?:@|lld|s|d)")
TAG = re.compile(r'\b(?:tagKey|tag)\s*[:=]\s*"((?:[^"\\]|\\.)*)"')


def plain(text: str) -> str:
    """A text with each value in it as one sign, however the platform writes it."""
    text = re.sub(r"\\([\"'$])", r"\1", VALUE.sub("•", PLACEHOLDER.sub("•", text)))
    return " ".join(text.replace("\u00a0", " ").split())


def android_words() -> dict:
    found = {language: set() for language in LANGUAGES}
    folders = {"En": "values", "Tr": "values-tr", "Ar": "values-ar"}
    for language, folder in folders.items():
        for file in files_in(ANDROID, f"/res/{folder}/strings.xml"):
            texts = (entry.text or "" for entry in ElementTree.parse(file).getroot().iter())
            found[language] |= {plain(text) for text in texts}
    return found


def ios_words() -> dict:
    found = {language: set() for language in LANGUAGES}

    def values(node):
        if isinstance(node, dict):
            if isinstance(node.get("value"), str):
                yield node["value"]
            for child in node.values():
                yield from values(child)

    for file in files_in(IOS, ".xcstrings"):
        for key, entry in json.loads(file.read_text())["strings"].items():
            for language in LANGUAGES:
                texts = [*values(entry.get("localizations", {}).get(language.lower(), {}))] or [key] * (language == "En")
                # A sentence with a heavier beginning is one text there, and two here.
                parts = [part for text in texts for part in [text, *text.split("**")]]
                found[language] |= {plain(part) for part in parts}
    return found


def tags(files: list) -> set:
    """The tags' own parts, each value in one as one sign."""
    value = re.compile(r"\$\{[^}]*\}|\$\w+|\\\((?:[^()]|\([^()]*\))*\)")
    texts = (tag for file in files for tag in TAG.findall(file.read_text(errors="replace")))
    return {value.sub("•", tag) for tag in texts}


def files_of(sibling: pathlib.Path):
    for name in ("products.json", "shop.json"):
        files = files_in(sibling, f"/{name}")
        if not files:
            yield f"has no {name}"
        for file in files:
            if file.read_bytes() != (HOME / name).read_bytes():
                yield f"{file.relative_to(sibling)} is not the {name} of Raf CMP"


def words_of(known: dict):
    for file, place in modules().items():
        for language, words in read(file).items():
            for name, texts in words.items():
                missing = [text for text in texts if plain(text) not in known[language]]
                yield from (f"{'/'.join(place)}: {name}, {LANGUAGES[language]}: {text}" for text in missing)


def main() -> int:
    asked = sys.argv[1:] or ["android", "ios"]
    if set(asked) - {"android", "ios"}:
        print("compare-siblings.py [ios] [android]")
        return 2
    differences = 0
    own = tags([file for file in files_in(ROOT, ".kt") if "commonMain" in file.parts])
    siblings = {
        "android": ("Raf Android", ANDROID, android_words, ".kt"),
        "ios": ("Raf iOS", IOS, ios_words, ".swift"),
    }
    for title, root, words, kind in (siblings[name] for name in dict.fromkeys(asked)):
        if not root.is_dir():
            print(f"{title}: is not at {root}, and was not read")
            continue
        found = [*files_of(root), *words_of(words())]
        found += [f"the tag {tag}" for tag in sorted(own - tags(files_in(root, kind)))]
        found = [line for line in found if not line.startswith(OWN)]
        known = [line for line in found if line.startswith(tuple(KNOWN.get(title, {})))]
        found = [line for line in found if line not in known]
        differences += len(found)
        print(f"{title}: {len(found) or 'no'} differences, and {len(known)} that are known")
        print("".join(f"  {line}\n" for line in found), end="")
    return 1 if differences else 0


if __name__ == "__main__":
    sys.exit(main())
