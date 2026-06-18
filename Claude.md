# Project Collaboration Rules

## Requirement Handling
- Treat non-technical or unclear requests as product requirements first.
- Before implementation, restate the goal, success criteria, and affected user roles when the request is ambiguous.
- Prefer practical, demo-ready behavior over over-engineered internals unless the user explicitly asks for deep architecture work.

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

## Migration Notes
- Do not copy secrets from reference projects into this repository.
- Keep generated dependency directories, build outputs, logs, and private keys out of migrations unless the user explicitly asks otherwise.
