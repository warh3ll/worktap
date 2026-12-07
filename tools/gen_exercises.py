#!/usr/bin/env python3
"""Regenerate app/src/main/assets/exercises.txt, the exercise names suggested while typing a
workout name, from free-exercise-db (Unlicense, public domain).

  curl -LO https://raw.githubusercontent.com/yuhonas/free-exercise-db/main/dist/exercises.json
  python3 tools/gen_exercises.py exercises.json app/src/main/assets/exercises.txt

Source: https://github.com/yuhonas/free-exercise-db
Only the names are kept, one per line, sorted, without duplicates. To add your own, put them
in EXTRA below and re-run.
"""
import json
import sys

EXTRA: list[str] = []


def main(src: str, dst: str) -> None:
    with open(src, encoding="utf-8") as f:
        names = [e["name"].strip() for e in json.load(f)] + EXTRA
    seen: dict[str, str] = {}
    for n in names:
        if n:
            seen.setdefault(n.lower(), n)
    out = sorted(seen.values(), key=str.lower)
    with open(dst, "w", encoding="utf-8", newline="\n") as f:
        f.write("\n".join(out) + "\n")
    print(f"{len(out)} exercises -> {dst}")


if __name__ == "__main__":
    main(*sys.argv[1:3])
