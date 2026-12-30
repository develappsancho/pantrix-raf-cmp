#!/usr/bin/env python3
"""Reads that every word the app says is written in English, Turkish and Arabic, that a value in it is in all three, and
that no word is left over.

That none is missing is the compiler's to say: a module's words are an interface with an object for each language.
"""
import re
import sys

from words import LANGUAGES, ROOT, VALUE, files_in, modules, read


def faults_of(file, place, used):
    words = read(file)
    for language, name in LANGUAGES.items():
        if language not in words:
            yield f"{'/'.join(place)}: has no words in {name}"
    for word in sorted(set().union(*words.values())):
        where = f"{'/'.join(place)}: {word}"
        texts = {language: known.get(word, []) for language, known in words.items()}
        for language, written in texts.items():
            if not written or any(not text.strip() for text in written):
                yield f"{where} is not written in {LANGUAGES[language]}"
        values = {language: {value for text in written for value in VALUE.findall(text)} for language, written in texts.items()}
        if len({frozenset(found) for found in values.values()}) > 1:
            yield f"{where} has not the same values in each language"
        # A text of more than one word that is the same in two languages was not translated.
        same = [text for text in texts.get("En", []) if " " in VALUE.sub("", text).strip()]
        for language in ("Tr", "Ar"):
            if set(same) & set(texts.get(language, [])):
                yield f"{where} is English in {LANGUAGES[language]}"
        if word not in used:
            yield f"{where} is there and is not said"


def main() -> int:
    files = modules()
    # A file that says words names one of the modules' `…Words`. What it says is `words.name`, or `name` inside a `with`.
    texts = [file.read_text() for file in files_in(ROOT, ".kt") if "Main/" in file.as_posix() and file not in files]
    used = {name for text in texts if re.search(r"\b[a-z]\w*Words\b", text) for name in re.findall(r"\w+", text)}
    faults = [fault for file, place in files.items() for fault in faults_of(file, place, used)]
    print("\n".join(faults))
    return 1 if faults else 0


if __name__ == "__main__":
    sys.exit(main())
