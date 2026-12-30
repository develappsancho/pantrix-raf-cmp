"""Reads a module's words out of its `…Words.kt`: an object for each language, with a value or a function for each word."""
import os
import pathlib
import re

ROOT = pathlib.Path(__file__).resolve().parent.parent
LANGUAGES = {"En": "English", "Tr": "Turkish", "Ar": "Arabic"}

OBJECT = re.compile(r"^private object (En|Tr|Ar)(\w*Words) : \w+ \{\n(.*?)^\}", re.M | re.S)
MEMBER = re.compile(r"^    override (?:val|fun) (\w+)(.*?)(?=^    override |\Z)", re.M | re.S)
JOINED = re.compile(r'"\s*\+\s*"')
TEXT = re.compile(r'"((?:[^"\\]|\\.)*)"')
VALUE = re.compile(r"\$\{[^}]*\}|\$[A-Za-z_]\w*")


NOT_SOURCES = {"build", ".build", ".git", ".gradle", ".kotlin", "DerivedData", "Tests", "node_modules"}


def files_in(root: pathlib.Path, *endings: str) -> list:
    """The files under [root] whose path ends in one of [endings], without what a build has written."""
    found = []
    for folder, folders, names in os.walk(root):
        folders[:] = [name for name in folders if name not in NOT_SOURCES]
        found += [pathlib.Path(folder, name) for name in names if f"{folder}/{name}".endswith(endings)]
    return sorted(found)


def modules() -> dict:
    """The files of words by their module."""
    files = [file for file in files_in(ROOT, "Words.kt") if "commonMain" in file.parts and OBJECT.search(file.read_text())]
    return {file: file.relative_to(ROOT).parts[: file.relative_to(ROOT).parts.index("src")] for file in files}


def read(file: pathlib.Path) -> dict:
    """The words of [file]: for each language, a word's name and the texts it is written with."""
    found = {}
    for language, _, body in OBJECT.findall(file.read_text()):
        found[language] = {name: TEXT.findall(JOINED.sub("", rest)) for name, rest in MEMBER.findall(body)}
    return found
