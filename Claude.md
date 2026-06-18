# Project Collaboration Rules

## Requirement Handling
- Treat casual, unclear, or blunt requests as product requirements first.
- Translate the request into goal, scope, success criteria, and affected user roles before implementation when it is ambiguous.
- Prefer practical, demo-ready behavior over over-engineered internals unless the user explicitly asks for deep architecture work.
- When the request touches data or files, choose the smallest safe change that still solves the user problem.

## Deletion Safety
- Do not batch delete files or directories.
- Never use these commands:
  - `del /s`
  - `rd /s`
  - `rmdir /s`
  - `Remove-Item -Recurse`
  - `rm -rf`
- If a file must be deleted, delete exactly one explicit file path at a time, for example:
  - `Remove-Item "C:\path\to\file.txt"`
- If many files need to be deleted, stop and ask the user to delete them manually.
- Never delete by wildcard, folder sweep, or recursive cleanup command.

## Migration Notes
- Do not copy secrets from reference projects into this repository.
- Keep generated dependency directories, build outputs, logs, and private keys out of migrations unless the user explicitly asks otherwise.
