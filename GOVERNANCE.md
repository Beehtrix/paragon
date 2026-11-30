# Project Governance

This document describes how the Paragon project is governed and how decisions
are made. Paragon is a small, early-stage open-source project, so governance is
intentionally lightweight — but explicit, so that contributors know what to
expect.

## Roles

### Users
Anyone who uses Paragon. Users contribute by filing bug reports, requesting
features, and participating in discussions.

### Contributors
Anyone who submits a pull request, improves documentation, triages issues, or
helps others. Contributors are recognised in [CONTRIBUTORS.md](CONTRIBUTORS.md).

### Maintainers
Maintainers are responsible for the overall direction and quality of the
project. Current maintainers are listed in [.github/CODEOWNERS](.github/CODEOWNERS).

Maintainer responsibilities:
- Reviewing and merging pull requests.
- Triaging issues and applying labels.
- Cutting releases and maintaining the [CHANGELOG](CHANGELOG.md).
- Upholding the [Code of Conduct](CODE_OF_CONDUCT.md).

## Decision Making

- **Everyday changes** (bug fixes, docs, tests) are approved by at least one
  maintainer review.
- **Significant changes** (new assertion types, new providers, public API or
  YAML-format changes) should start as a GitHub issue or discussion so the
  design can be agreed before code is written.
- Decisions are made by **lazy consensus**: if no maintainer objects within a
  reasonable time, a proposal is considered accepted.

## Becoming a Maintainer

Contributors who show sustained, high-quality involvement — meaningful pull
requests, helpful reviews, and good judgement — may be invited to become
maintainers by the existing maintainers.

## Releases

Paragon follows [Semantic Versioning](https://semver.org/). Releases are tagged
in Git and recorded in the [CHANGELOG](CHANGELOG.md). Patch releases may happen
at any time for bug or security fixes.

## Changing This Document

Changes to governance are proposed via pull request and require maintainer
approval.
