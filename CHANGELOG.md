# Changelog

All notable changes to Paragon will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Added
- HTML reporter (`HtmlReporter`) that renders a self-contained, styled results
  page; new `-o` / `--html` CLI option to generate it
- HTML report now shows each test's prompt, the AI's actual output, a donut
  chart and per-rule results
- Configurable endpoint (`-u` / `--base-url`) and model (`-m` / `--model`)
  options, so Paragon can target OpenAI-compatible corporate gateways/proxies
- Example real-provider test suite (`sample-tests/real-ai-tests.yaml`)
- Governance and community docs: `SECURITY.md`, `GOVERNANCE.md`, `SUPPORT.md`,
  `CONTRIBUTORS.md`, and `.github/CODEOWNERS`
- Developer Certificate of Origin (DCO) sign-off policy in `CONTRIBUTING.md`
- Apache 2.0 licence headers on all source files
- Tests for the console, JUnit-XML and HTML reporters and the domain models
  (total now 139, up from 123)

### Changed
- Raised instruction coverage from ~40% to ~74%
- Updated default provider models to current versions (`gpt-4o`,
  `claude-sonnet-5-5`) and the Anthropic API version header
- Upgraded JaCoCo to 0.8.12 (no longer errors on newer JDKs)
- Docs: README badges, CLI options, provider models and test count updated

### Fixed
- `CachedLlmProvider` now keys the cache with a SHA-256 digest (was
  `String.hashCode()`, which can collide), and `withTtl()` now takes effect
- Removed unused dependencies (Picocli, Typesafe Config) from `pom.xml`

## [0.1.0] - 2026-11-30

### Added
- CLI tool for running prompt regression tests (`-f`, `-p`, `-k`, `-c` options)
- YAML-based test suite format
- Core domain models: `TestSuite`, `TestCase`, `Assertion`
- 5 assertion types:
  - `equals` — exact string match
  - `contains` — substring check
  - `regex` — regular expression match
  - `isValidJson` — JSON validation
  - `jsonSchema` — JSON Schema validation
- LLM providers:
  - Mock provider (deterministic, free)
  - OpenAI provider (Chat Completions API)
  - Anthropic provider (Messages API)
- Response caching (`CachedLlmProvider`, Guava Cache)
- `ProviderFactory` for selecting providers by name
- Console reporter with boxed panels, progress bars and summary
- JUnit-XML reporter for CI tools
- Exit-code contract: `0` on success, `1` on any failure
- 123 automated tests (unit and end-to-end integration)
- JaCoCo coverage report with a custom theme
- GitHub Actions CI pipeline
- Issue and pull request templates
- Apache 2.0 licence, README, CONTRIBUTING, CODE_OF_CONDUCT

### Known Limitations
- Instruction coverage is about 40%; the CLI entry point and console output are lightly tested
- Real providers require an API key and network access

---

## Future Roadmap

### [0.2.0] - Planned
- More providers (Google, Cohere, local models)
- More assertion types
- Higher test coverage
- Environment-variable support for API keys

### [0.3.0] - Planned
- Web dashboard for test results
- Test run history and trends
- Docker image

### [0.4.0+] - Planned
- Maven Central release
- Parallel test execution
- Plugin system for custom assertions
