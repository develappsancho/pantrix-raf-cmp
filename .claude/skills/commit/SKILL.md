---
name: commit
description: Proposes the commit for finished work in Raf CMP, as one subject line in the repository's [TYPE][Summary] style (DEV, FIX, TEST, DOCS, CI, RELEASE) plus the files that belong in it, without staging or committing, since the owner commits. Use when asked for a commit message ("commit mesajı öner", "commit mesajı ne olsun") or when finished work is handed over.
---

# Commit proposal

The owner commits in this repository. This skill prepares what they need for it: the checks the change needs, the
message, and the files. It never changes the index, the working tree or the history.

## Never

- Run `git add`, `git commit`, `git restore`, `git reset`, `git stash`, `git checkout` or another git command that
  writes. Only `status`, `diff`, `log` and `show`.
- Add a body or trailers. The history has neither: no `Co-Authored-By`, no `Signed-off-by`.
- Suggest a split. A hand-over is one commit.

## 1. Read the state

```bash
git log -5 --format='%h %s'
git status --short --untracked-files=all
git diff --stat
```

The owner commits mid-work: what `git log` has is done. Propose only what is left and what you have seen the diff of.

## 2. Choose the files

- **In:** the finished work, with the documents and the pictures (`screenshots/`) that belong to it.
- **Out, each named with its reason:** scratch files, debug output, `local.properties`, `.idea`, build outputs, and changes
  that are not part of the work.

## 3. Write the message

One line, `[TYPE][Summary]`, with nothing between the two parts and no full stop.

| Type | For |
| :--- | :--- |
| `DEV` | New or changed behaviour: screens, refactors and renames, the project, modules, tooling, skills |
| `FIX` | Behaviour that was wrong and is now right |
| `TEST` | Only tests, their helpers and pictures |
| `DOCS` | Only documentation: `docs/`, the readmes, `CLAUDE.md`, comments on their own |
| `CI` | Only what a CI service runs |
| `RELEASE` | Preparing or marking a release |

- A commit that mixes takes the type of its main purpose; its tests and documents ride along.
- English, imperative, starting with a capitalised verb, saying what changed and not how the work went. It does not
  repeat the type: `[FIX][Fix …]` says it twice.
- Several changes stand in the one line, each beginning with a capitalised verb, with commas and `and` before the last.

```
[DEV][Add the cart with its states, and Keep it on the device]
[FIX][Say how many were put in the cart, and not how many were asked for]
```

## 4. Before handing it over

Run what the change can reach, and say what ran, on which device, and what did not.

| Change in | Run |
| :--- | :--- |
| Code, words, `products.json` | `scripts/check.sh` |
| A screen's look | The same. A picture that differs is looked at; what is meant is kept anew with `./gradlew recordRoborazziJvm` |
| Documents, comments, skills | `scripts/check.sh --read-only` |

## 5. Answer

In the owner's language: the one line, what is left out and why, what was not verified, and the commit ready to run.
New, moved or deleted files take a `git add` before it; where the working tree holds other work, the commit goes by
path. The message is in double quotes, and the command begins in the project's folder, so that it runs from anywhere.

```bash
cd ~/AndroidStudioProjects/pantrix-raf-cmp && git add <new files> && git commit -m "[TYPE][…]" -- <every file>
```
