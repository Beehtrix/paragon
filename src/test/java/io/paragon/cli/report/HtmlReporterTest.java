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
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("HTML Reporter Tests")
class HtmlReporterTest {

    private TestRunner.AssertionResult assertion(String type, boolean passed, String error) {
        TestRunner.AssertionResult a = new TestRunner.AssertionResult(type, type + " check");
        a.setPassed(passed);
        if (error != null) a.setError(error);
        return a;
    }

    private TestRunner.TestRunResult mixedResult() {
        TestRunner.TestCaseResult pass = new TestRunner.TestCaseResult("JSON is valid");
        pass.setPrompt("Generate invoice JSON with fields: id, total, date");
        pass.setOutput("{\"id\": \"INV-001\", \"total\": 99.99}");
        pass.addAssertionResult(assertion("isValidJson", true, null));
        pass.addAssertionResult(assertion("contains", true, null));

        TestRunner.TestCaseResult fail = new TestRunner.TestCaseResult("Has id field");
        fail.setPrompt("Create the invoice for order 42");
        fail.setOutput("Sure! Here is the invoice for order 42.");
        fail.addAssertionResult(assertion("contains", false, "expected id"));

        TestRunner.TestRunResult result = new TestRunner.TestRunResult();
        result.addTestCaseResult(pass);
        result.addTestCaseResult(fail);
        return result;
    }

    @Test
    @DisplayName("Produces a complete HTML document")
    void testDocumentStructure() {
        String html = new HtmlReporter("unused.html").buildHtml(mixedResult());

        assertTrue(html.startsWith("<!DOCTYPE html>"), "should be a full HTML document");
        assertTrue(html.contains("<title>Paragon"));
        assertTrue(html.contains("</html>"));
        assertTrue(html.contains("<style>"), "CSS should be inlined");
        assertTrue(html.contains("<svg"), "should include the donut chart");
    }

    @Test
    @DisplayName("Includes prompts, AI output, assertion types and the summary")
    void testContent() {
        String html = new HtmlReporter("unused.html").buildHtml(mixedResult());

        assertTrue(html.contains("JSON is valid"));
        assertTrue(html.contains("Has id field"));
        assertTrue(html.contains("isValidJson"));
        assertTrue(html.contains("Pass rate"));
        assertTrue(html.contains("Generate invoice JSON"), "should show the prompt");
        assertTrue(html.contains("INV-001"), "should show the AI output");
        assertTrue(html.contains("SOME TESTS FAILED"), "verdict should reflect a failure");
        assertTrue(html.contains("expected id"), "failed-assertion message should be shown");
    }

    @Test
    @DisplayName("Shows the success verdict when all pass")
    void testAllPassVerdict() {
        TestRunner.TestCaseResult tc = new TestRunner.TestCaseResult("ok");
        tc.addAssertionResult(assertion("equals", true, null));
        TestRunner.TestRunResult result = new TestRunner.TestRunResult();
        result.addTestCaseResult(tc);

        String html = new HtmlReporter("unused.html").buildHtml(result);
        assertTrue(html.contains("ALL TESTS PASSED"));
        assertTrue(html.contains("100%"));
    }

    @Test
    @DisplayName("Escapes HTML special characters from test data")
    void testHtmlEscaping() {
        TestRunner.TestCaseResult tc = new TestRunner.TestCaseResult("<script>alert('x')</script>");
        tc.addAssertionResult(assertion("equals", true, null));
        TestRunner.TestRunResult result = new TestRunner.TestRunResult();
        result.addTestCaseResult(tc);

        String html = new HtmlReporter("unused.html").buildHtml(result);
        assertTrue(html.contains("&lt;script&gt;"), "angle brackets must be escaped");
        assertFalse(html.contains("<script>alert"), "raw script tag must not appear");
    }

    @Test
    @DisplayName("Writes the report to a file")
    void testWritesFile(@TempDir Path dir) throws IOException {
        Path out = dir.resolve("paragon-report.html");
        HtmlReporter reporter = new HtmlReporter(out.toString());
        assertEquals(out.toString(), reporter.getOutputPath());

        reporter.report(mixedResult());

        assertTrue(Files.exists(out));
        String written = Files.readString(out);
        assertTrue(written.contains("<!DOCTYPE html>"));
        assertTrue(written.contains("JSON is valid"));
    }
}
