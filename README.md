# Paragon — Regression Testing for LLM Prompts

[![CI](https://github.com/agrawalisha1703-spec/paragon/actions/workflows/ci.yml/badge.svg)](https://github.com/agrawalisha1703-spec/paragon/actions/workflows/ci.yml)
[![License: Apache 2.0](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](https://www.apache.org/licenses/LICENSE-2.0)
[![Java 17+](https://img.shields.io/badge/Java-17+-green.svg)]()
[![Tests](https://img.shields.io/badge/tests-139%20passing-brightgreen.svg)]()
[![Coverage](https://img.shields.io/badge/coverage-74%25-green.svg)]()

## What is Paragon?

Paragon is an open-source regression-testing framework for LLM (Large Language Model) prompts. It brings automated testing discipline to prompt engineering, catching silent failures in production before they happen.

### The Problem

When you use ChatGPT, Claude, or other LLMs in production:
- You write a prompt that generates JSON, emails, or other structured data
- The LLM gives you the expected output
- **Then:** The model upgrades, you tweak the prompt, or the provider changes behavior
- **Result:** Output breaks (JSON becomes text, required fields disappear)
- **Nobody notices** until customers complain — silent failure in production ❌

### The Solution

Paragon lets you write **automated tests in simple YAML** to catch these breaks in CI/CD before they reach production.

```yaml
# tests.yaml
provider: mock
tests:
  - name: "Generate invoice JSON"
    prompt: "Generate invoice JSON with fields: id, total, date"
    assertions:
      - type: isValidJson
      - type: contains
        value: "id"
```

Run in CI/CD:
```bash
$ java -jar target/paragon-cli-0.1.0-jar-with-dependencies.jar -f tests.yaml
✓ Generate invoice JSON  (2/2 assertions)
✓ ALL TESTS PASSED
Exit code: 0
```

---

## Installation

### Prerequisites
- Java 17 or higher
- Maven 3.8+

### Build from Source

```bash
git clone https://github.com/agrawalisha1703-spec/paragon.git
cd paragon
mvn clean package
```

### Run Tests

```bash
# Run all 139 tests (unit + integration)
mvn clean test

# View code coverage report
open target/site/jacoco/index.html
```

### Run

```bash
# Runs sample-tests/invoice-generation.yaml by default
java -jar target/paragon-cli-0.1.0-jar-with-dependencies.jar

# Run a specific test file
java -jar target/paragon-cli-0.1.0-jar-with-dependencies.jar -f tests.yaml
```

### CLI Options

| Option | Description |
|---|---|
| `-f`, `--file` | Path to the YAML test file (default: `sample-tests/invoice-generation.yaml`) |
| `-p`, `--provider` | Override the provider in the file: `mock`, `openai`, `anthropic` |
| `-k`, `--api-key` | API key for a real provider (falls back to `OPENAI_API_KEY` / `ANTHROPIC_API_KEY` when omitted) |
| `-m`, `--model` | Model name to use (e.g. `gpt-4o`, `claude-sonnet-5-5`) |
| `-u`, `--base-url` | Custom endpoint URL (for OpenAI/Anthropic-compatible gateways or proxies) |
| `-c`, `--cache` | Cache responses so repeated prompts are not sent again |
| `-o`, `--html` | Write an HTML report (optional path; default `paragon-report.html`) |

The process exits with code `0` when all tests pass and `1` when any test fails, so CI pipelines can block a release automatically.

### Using a corporate / custom AI gateway

Many organisations expose LLMs through an internal, OpenAI-compatible gateway
rather than the public API. Point Paragon at it with `--base-url` and pick a
model the gateway supports with `--model`:

```bash
java -jar target/paragon-cli-0.1.0-jar-with-dependencies.jar \
  -f tests.yaml -p openai \
  -u "https://your-gateway.example.com/openai/v1/chat/completions" \
  -m "gpt-4.1" \
  -k "$GATEWAY_API_KEY"
```

> Never commit your API key. Pass it via `-k` from an environment variable, and
> keep it out of your test files and reports.

### HTML Report

Pass `--html` to generate a self-contained, styled results page you can open in
a browser or publish as a CI artifact:

```bash
java -jar target/paragon-cli-0.1.0-jar-with-dependencies.jar -f tests.yaml --html report.html
open report.html
```

The report shows summary stat cards, an overall pass-rate bar, and a colour-coded
card for every test with its individual assertions.

---

## Quick Start

### 1. Create a test file (`tests.yaml`)

```yaml
provider: mock

tests:
  - name: "Test JSON generation"
    prompt: "Generate a greeting message as JSON with fields: message, timestamp"
    assertions:
      - type: isValidJson
      - type: contains
        value: "message"
      - type: contains
        value: "timestamp"

  - name: "Test text generation"
    prompt: "Generate a short greeting"
    assertions:
      - type: contains
        value: "hello"
```

### 2. Run tests

```bash
java -jar target/paragon-cli-0.1.0-jar-with-dependencies.jar -f tests.yaml
```

### 3. View results

Each test shows its assertions and a progress bar, followed by a summary panel with totals, an overall pass rate and the exit code.

---

## Assertion Types

Paragon supports the following assertion types:

| Type | Description | Parameter |
|---|---|---|
| `equals` | Exact string match | `value` |
| `contains` | Substring check | `value` |
| `regex` | Regular expression match | `value` |
| `isValidJson` | Output is valid JSON | none |
| `jsonSchema` | Output matches a JSON Schema | `schema` |

Example:

```yaml
assertions:
  - type: contains
    value: "total"
  - type: regex
    value: "\\d{4}-\\d{2}-\\d{2}"
  - type: isValidJson
```

---

## Providers

| Provider | Description | Needs API key |
|---|---|---|
| `mock` | Deterministic local responses, free and repeatable | No |
| `openai` | OpenAI Chat Completions API (default model `gpt-4o`) | Yes |
| `anthropic` | Anthropic Messages API (default model `claude-sonnet-5-5`) | Yes |

Set the provider in the YAML file (`provider: openai`) or override it with `-p`. Pass the key with `-k`:

```bash
java -jar target/paragon-cli-0.1.0-jar-with-dependencies.jar -f tests.yaml -p openai -k "$OPENAI_API_KEY"
```

If `-k` is not given, Paragon reads the key from the environment: `OPENAI_API_KEY` for `openai` and `ANTHROPIC_API_KEY` for `anthropic`. A key passed with `-k` takes precedence.

```bash
export OPENAI_API_KEY="..."
java -jar target/paragon-cli-0.1.0-jar-with-dependencies.jar -f tests.yaml -p openai
```

If neither `-k` nor the environment variable is set, the run fails with `<Provider> API key not provided`.

---

## Use Cases

- **Regression testing** when LLM provider upgrades
- **Prompt iteration** with confidence (changes won't break systems)
- **Output validation** (JSON, XML, CSV structures guaranteed)
- **Multi-provider fallback** testing
- **Cost monitoring** (test with free mock before calling expensive APIs)

---

## Contributing

We welcome contributions! See [CONTRIBUTING.md](CONTRIBUTING.md) for how to get started.

**Code of Conduct:** See [CODE_OF_CONDUCT.md](CODE_OF_CONDUCT.md)

---

## License

Paragon is licensed under the [Apache License 2.0](LICENSE).

---

## Roadmap

- **v0.1.0** (Current): CLI, YAML tests, 5 assertion types, mock/OpenAI/Anthropic providers, response caching, console + JUnit-XML + HTML reports, CI integration
- **v0.2.0** (Planned): More providers, more assertion types, higher test coverage
- **v0.3.0+** (Future): Web dashboard, test history, Docker image, Maven Central release

---

## Contact & Support

- **GitHub Issues:** [Report bugs or request features](https://github.com/agrawalisha1703-spec/paragon/issues)
- **Discussions:** [Ask questions or discuss ideas](https://github.com/agrawalisha1703-spec/paragon/discussions)

---

**Made with ❤️ for the AI/ML community**
