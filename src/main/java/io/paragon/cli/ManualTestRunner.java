/*
 * Copyright 2026 Isha Agrawal
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package io.paragon.cli;

import io.paragon.cli.loader.YamlLoader;
import io.paragon.cli.model.TestSuite;
import io.paragon.cli.report.ConsoleReporter;
import io.paragon.cli.report.HtmlReporter;
import io.paragon.cli.runner.TestRunner;
import io.paragon.cli.provider.ProviderFactory;

/**
 * Manual test runner to verify the working of the Paragon CLI infrastructure.
 * Supports multiple providers (mock, openai, anthropic) and response caching.
 */
public class ManualTestRunner {
    public static void main(String[] args) {
        try {
            // Parse command-line arguments
            String testFilePath = "sample-tests/invoice-generation.yaml";
            String apiKey = null;
            boolean enableCache = false;
            String providerOverride = null;
            String htmlPath = null;
            String baseUrl = null;
            String model = null;

            for (int i = 0; i < args.length; i++) {
                if (args[i].equals("-f") || args[i].equals("--file")) {
                    testFilePath = args[++i];
                } else if (args[i].equals("-k") || args[i].equals("--api-key")) {
                    apiKey = args[++i];
                } else if (args[i].equals("-c") || args[i].equals("--cache")) {
                    enableCache = true;
                } else if (args[i].equals("-p") || args[i].equals("--provider")) {
                    providerOverride = args[++i];
                } else if (args[i].equals("-u") || args[i].equals("--base-url")) {
                    baseUrl = args[++i];
                } else if (args[i].equals("-m") || args[i].equals("--model")) {
                    model = args[++i];
                } else if (args[i].equals("-o") || args[i].equals("--html")) {
                    // Optional path argument; defaults to paragon-report.html
                    if (i + 1 < args.length && !args[i + 1].startsWith("-")) {
                        htmlPath = args[++i];
                    } else {
                        htmlPath = "paragon-report.html";
                    }
                } else if (!args[i].startsWith("-")) {
                    testFilePath = args[i];
                }
            }
            
            System.out.println("╔════════════════════════════════════════════════════════════════╗");
            System.out.println("║                      Paragon - Test Runner                      ║");
            System.out.println("╚════════════════════════════════════════════════════════════════╝\n");
            
            System.out.println("📂 Loading test suite: " + testFilePath);
            
            // Step 1: Load YAML
            YamlLoader loader = new YamlLoader();
            TestSuite testSuite = loader.loadTestSuite(testFilePath);
            
            // Use override provider if provided, otherwise use suite's provider
            String providerName = providerOverride != null ? providerOverride : testSuite.getProvider();
            System.out.println("✅ Loaded test suite: " + providerName + " provider");
            System.out.println("   Total tests: " + testSuite.getTests().size());
            if (model != null) {
                System.out.println("   Model: " + model);
            }
            if (baseUrl != null) {
                System.out.println("   Endpoint: " + baseUrl);
            }
            if (enableCache) {
                System.out.println("   Caching: enabled");
            }
            System.out.println();

            // Step 2: Create runner with provider and run tests
            System.out.println("🏃 Running tests...\n");
            var llmProvider = ProviderFactory.create(providerName, apiKey, enableCache, baseUrl, model);
            TestRunner runner = new TestRunner(llmProvider);
            TestRunner.TestRunResult result = runner.runTests(testSuite);

            // Ask the real AI for a tailored fix suggestion on each failed test.
            // Skipped for the mock; any error here is ignored so the report
            // simply falls back to the built-in tips.
            if (!"mock".equalsIgnoreCase(providerName)) {
                for (TestRunner.TestCaseResult tc : result.getTestCaseResults()) {
                    if (!tc.isPassed() && tc.getError() == null) {
                        try {
                            tc.setSuggestion(llmProvider.call(buildSuggestionPrompt(tc)).trim());
                        } catch (Exception ignore) {
                            // leave null -> report uses the built-in tip
                        }
                    }
                }
            }
            
            // Step 3: Report results
            System.out.println("\n📊 Test Results:\n");
            ConsoleReporter reporter = new ConsoleReporter();
            reporter.report(result);

            // Optional: write an HTML report
            if (htmlPath != null) {
                HtmlReporter htmlReporter = new HtmlReporter(htmlPath).withMeta(providerName, model).withSource(testFilePath);
                htmlReporter.report(result);
                System.out.println("\n📄 HTML report written to: " + htmlPath);
            }

            // Step 4: Summary
            System.out.println("\n╔════════════════════════════════════════════════════════════════╗");
            System.out.println("║                         SUMMARY                                ║");
            System.out.println("╚════════════════════════════════════════════════════════════════╝");
            System.out.println("Total Tests: " + result.getTotalCount());
            System.out.println("Passed: " + result.getPassedCount());
            System.out.println("Failed: " + (result.getTotalCount() - result.getPassedCount()));
            System.out.println("Overall: " + (result.allPassed() ? "✅ PASSED" : "❌ FAILED"));
            System.out.println("\nExit Code: " + result.getExitCode());
            
            System.exit(result.getExitCode());
            
        } catch (Exception e) {
            System.err.println("❌ Error: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }

    /** Builds a short meta-prompt asking the AI how to fix a failed test. */
    private static String buildSuggestionPrompt(TestRunner.TestCaseResult tc) {
        StringBuilder failed = new StringBuilder();
        for (TestRunner.AssertionResult a : tc.getAssertionResults()) {
            if (!a.isPassed()) {
                if (failed.length() > 0) failed.append("; ");
                failed.append(a.getType());
                if (a.getDescription() != null && !a.getDescription().isEmpty()) {
                    failed.append(" (").append(a.getDescription()).append(")");
                }
            }
        }
        String reply = tc.getOutput() == null ? "" : tc.getOutput();
        if (reply.length() > 500) {
            reply = reply.substring(0, 500) + "...";
        }
        return "You are helping improve an LLM prompt that failed an automated test. "
                + "Original prompt: \"" + tc.getPrompt() + "\". "
                + "The AI's reply was: \"" + reply + "\". "
                + "It failed these checks: " + failed + ". "
                + "In 1-2 short, practical sentences, suggest how to change the original prompt "
                + "so the reply passes these checks. Reply with only the suggestion.";
    }
}
