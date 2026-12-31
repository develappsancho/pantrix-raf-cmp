#!/usr/bin/env python3
"""Copies the two files Raf's three projects share, `products.json` and `shop.json`, from here to where they stand in Raf
iOS and Raf Android, and the products' words to this project's own backend. This project is their home: a change to one of
them begins here.

It writes over these files alone, and over none that is the same already. A sibling is looked for where
compare-siblings.py looks. What it has written is theirs to look at and to commit.

    copy-to-siblings.py              says what would be written
    copy-to-siblings.py --write      writes it
"""
import importlib
import sys

from words import ROOT, files_in

siblings = importlib.import_module("compare-siblings")


def places():
    """Each copy there is, with the file here that it is a copy of."""
    for sibling in (siblings.IOS, siblings.ANDROID, ROOT / "backend"):
        if not sibling.is_dir():
            print(f"{sibling} is not there, and was left out")
            continue
        for name in ("products.json", "shop.json"):
            yield from ((siblings.HOME / name, copy) for copy in files_in(sibling, f"/{name}"))


def main() -> int:
    if set(sys.argv[1:]) - {"--write"}:
        print(__doc__)
        return 2
    writes = "--write" in sys.argv
    other = [(home, copy) for home, copy in places() if home.read_bytes() != copy.read_bytes()]
    for home, copy in other:
        if writes:
            copy.write_bytes(home.read_bytes())
        print(f"{'written' if writes else 'differs'}  {copy}")
    if not other:
        print("Every copy is the same")
    return 0


if __name__ == "__main__":
    sys.exit(main())
