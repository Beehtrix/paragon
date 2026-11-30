# Security Policy

## Supported Versions

Paragon is an early-stage project. Security fixes are applied to the latest
release line only.

| Version | Supported          |
| ------- | ------------------ |
| 0.1.x   | :white_check_mark: |
| < 0.1   | :x:                |

## Reporting a Vulnerability

**Please do not report security vulnerabilities through public GitHub issues,
discussions, or pull requests.**

Instead, report them privately using GitHub's
[private vulnerability reporting](https://docs.github.com/en/code-security/security-advisories/guidance-on-reporting-and-writing-information-about-vulnerabilities/privately-reporting-a-security-vulnerability):

1. Go to the repository's **Security** tab.
2. Click **Report a vulnerability**.
3. Provide a clear description of the issue and steps to reproduce it.

If you cannot use private reporting, open a minimal issue asking a maintainer to
contact you — **without** disclosing the vulnerability details.

### What to Include

- A description of the vulnerability and its impact.
- Steps to reproduce (a proof of concept if possible).
- Affected version(s) and environment (Java / Maven version, OS).
- Any suggested remediation.

## Response Process

| Stage               | Target                                   |
| ------------------- | ---------------------------------------- |
| Acknowledgement     | Within 3 business days                   |
| Initial assessment  | Within 7 business days                   |
| Fix or mitigation   | Prioritised by severity                  |
| Public disclosure   | After a fix is released, crediting you if you wish |

## Scope

Paragon executes locally and, when configured with a real provider, sends
prompts to third-party LLM APIs over HTTPS. Relevant security considerations
include:

- **API key handling** — keys are passed via the `-k` flag or environment and
  are never logged or cached to disk.
- **Dependency vulnerabilities** — reports about transitive dependencies
  (Jackson, OkHttp, Guava, etc.) are in scope.
- **YAML/JSON parsing** — issues arising from parsing untrusted test files are
  in scope.

Thank you for helping keep Paragon and its users safe.
