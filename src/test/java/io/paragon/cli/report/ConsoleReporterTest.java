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
package io.paragon.cli.report;

import io.paragon.cli.runner.TestRunner;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Console Reporter Tests")
class ConsoleReporterTest {

    private final PrintStream originalOut = System.out;
    private ByteArrayOutputStream captured;

    @BeforeEach
    void redirectStdout() {
        captured = new ByteArrayOutputStream();
        System.setOut(new PrintStream(captured, true, StandardCharsets.UTF_8));
    }

    @AfterEach
    void restoreStdout() {
        System.setOut(originalOut);
    }

    private String output() {
        return captured.toString(StandardCharsets.UTF_8);
    }

    private TestRunner.AssertionResult assertion(String type, boolean passed, String error) {
        TestRunner.AssertionResult a = new TestRunner.AssertionResult(type, type + " check");
        a.setPassed(passed);
        if (error != null) a.setError(error);
        return a;
    }

    @Test
    @DisplayName("Reports an all-passing run with the success verdict")
    void testAllPassing() {
        TestRunner.TestCaseResult tc = new TestRunner.TestCaseResult("JSON is valid");
        tc.addAssertionResult(assertion("isValidJson", true, null));
        tc.addAssertionResult(assertion("contains", true, null));
        TestRunner.TestRunResult result = new TestRunner.TestRunResult();
        result.addTestCaseResult(tc);

        new ConsoleReporter().report(result);

        String out = output();
        assertTrue(out.contains("JSON is valid"), "should print the test name");
        assertTrue(out.contains("isValidJson"), "should print the assertion type");
        assertTrue(out.contains("ALL TESTS PASSED"), "should show the success verdict");
    }

    @Test
    @DisplayName("Reports a failing run with the failure verdict and error text")
    void testWithFailure() {
        TestRunner.TestCaseResult tc = new TestRunner.TestCaseResult("JSON output");
        tc.addAssertionResult(assertion("isValidJson", true, null));
        tc.addAssertionResult(assertion("contains", false, "expected 'id' not found"));
        TestRunner.TestRunResult result = new TestRunner.TestRunResult();
        result.addTestCaseResult(tc);

        new ConsoleReporter().report(result);

        String out = output();
        assertTrue(out.contains("JSON output"));
        assertTrue(out.contains("SOME TESTS FAILED"), "should show the failure verdict");
        assertTrue(out.contains("expected 'id' not found"), "should print the assertion error");
    }

    @Test
    @DisplayName("Reports a case-level execution error")
    void testCaseLevelError() {
        TestRunner.TestCaseResult tc = new TestRunner.TestCaseResult("Broken test");
        tc.setError("Test execution failed: provider timeout");
        TestRunner.TestRunResult result = new TestRunner.TestRunResult();
        result.addTestCaseResult(tc);

        new ConsoleReporter().report(result);

        String out = output();
        assertTrue(out.contains("Broken test"));
        assertTrue(out.contains("provider timeout"));
    }

    @Test
    @DisplayName("Handles an empty run without throwing")
    void testEmptyRun() {
        TestRunner.TestRunResult result = new TestRunner.TestRunResult();
        assertDoesNotThrow(() -> new ConsoleReporter().report(result));
        assertTrue(output().contains("SUMMARY"));
    }
}
