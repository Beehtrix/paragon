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

@DisplayName("JUnit XML Reporter Tests")
class JunitXmlReporterTest {

    private TestRunner.AssertionResult assertion(String type, boolean passed, String error) {
        TestRunner.AssertionResult a = new TestRunner.AssertionResult(type, type + " check");
        a.setPassed(passed);
        if (error != null) a.setError(error);
        return a;
    }

    @Test
    @DisplayName("Writes well-formed XML with testsuite and testcase elements")
    void testWritesXml(@TempDir Path dir) throws IOException {
        TestRunner.TestCaseResult tc = new TestRunner.TestCaseResult("Valid JSON test");
        tc.addAssertionResult(assertion("isValidJson", true, null));
        TestRunner.TestRunResult result = new TestRunner.TestRunResult();
        result.addTestCaseResult(tc);

        Path out = dir.resolve("report.xml");
        new JunitXmlReporter(out.toString()).report(result);

        String xml = Files.readString(out);
        assertTrue(xml.startsWith("<?xml version=\"1.0\""), "should declare XML");
        assertTrue(xml.contains("<testsuites>"));
        assertTrue(xml.contains("name=\"Paragon\""));
        assertTrue(xml.contains("tests=\"1\""));
        assertTrue(xml.contains("failures=\"0\""));
        assertTrue(xml.contains("Valid JSON test"));
    }

    @Test
    @DisplayName("Records failures for failed assertions")
    void testFailureElement(@TempDir Path dir) throws IOException {
        TestRunner.TestCaseResult tc = new TestRunner.TestCaseResult("Contains id");
        tc.addAssertionResult(assertion("contains", false, "missing id"));
        TestRunner.TestRunResult result = new TestRunner.TestRunResult();
        result.addTestCaseResult(tc);

        Path out = dir.resolve("report.xml");
        new JunitXmlReporter(out.toString()).report(result);

        String xml = Files.readString(out);
        assertTrue(xml.contains("failures=\"1\""));
        assertTrue(xml.contains("<failure"));
        assertTrue(xml.contains("missing id"));
    }

    @Test
    @DisplayName("Escapes XML special characters in test names")
    void testXmlEscaping(@TempDir Path dir) throws IOException {
        TestRunner.TestCaseResult tc = new TestRunner.TestCaseResult("a < b & \"c\"");
        tc.addAssertionResult(assertion("equals", true, null));
        TestRunner.TestRunResult result = new TestRunner.TestRunResult();
        result.addTestCaseResult(tc);

        Path out = dir.resolve("report.xml");
        new JunitXmlReporter(out.toString()).report(result);

        String xml = Files.readString(out);
        assertTrue(xml.contains("a &lt; b &amp; &quot;c&quot;"));
        assertFalse(xml.contains("a < b & \"c\""), "raw special chars must not appear");
    }

    @Test
    @DisplayName("Records a case-level error element")
    void testCaseError(@TempDir Path dir) throws IOException {
        TestRunner.TestCaseResult tc = new TestRunner.TestCaseResult("Broken");
        tc.setError("provider failed");
        TestRunner.TestRunResult result = new TestRunner.TestRunResult();
        result.addTestCaseResult(tc);

        Path out = dir.resolve("report.xml");
        new JunitXmlReporter(out.toString()).report(result);

        String xml = Files.readString(out);
        assertTrue(xml.contains("<error"));
        assertTrue(xml.contains("provider failed"));
    }
}
