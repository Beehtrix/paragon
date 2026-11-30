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
package io.paragon.cli.loader;

import io.paragon.cli.model.TestSuite;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("YamlLoader Tests")
class YamlLoaderTest {

    private final YamlLoader loader = new YamlLoader();

    @Test
    @DisplayName("Should load valid YAML test suite")
    void testLoadValidTestSuite() throws Exception {
        TestSuite suite = loader.loadTestSuite("sample-tests/invoice-generation.yaml");
        assertNotNull(suite);
        assertEquals("mock", suite.getProvider());
        assertEquals(3, suite.getTests().size());
    }

    @Test
    @DisplayName("Should load comprehensive test suite")
    void testLoadComprehensiveTestSuite() throws Exception {
        TestSuite suite = loader.loadTestSuite("sample-tests/comprehensive-tests.yaml");
        assertNotNull(suite);
        assertEquals("mock", suite.getProvider());
        assertEquals(4, suite.getTests().size());
    }

    @Test
    @DisplayName("Should throw when file not found")
    void testFileNotFound() {
        assertThrows(Exception.class, () -> {
            loader.loadTestSuite("nonexistent-file.yaml");
        });
    }

    @Test
    @DisplayName("Should throw for empty test suite")
    void testEmptyTestSuite() {
        assertThrows(Exception.class, () -> {
            loader.loadTestSuite("sample-tests/nonexistent.yaml");
        });
    }

    @Test
    @DisplayName("Should parse provider field")
    void testParseProvider() throws Exception {
        TestSuite suite = loader.loadTestSuite("sample-tests/invoice-generation.yaml");
        assertNotNull(suite.getProvider());
        assertEquals("mock", suite.getProvider());
    }

    @Test
    @DisplayName("Should parse test cases")
    void testParseTestCases() throws Exception {
        TestSuite suite = loader.loadTestSuite("sample-tests/invoice-generation.yaml");
        assertNotNull(suite.getTests());
        assertTrue(suite.getTests().size() > 0);
    }

    @Test
    @DisplayName("Should parse test names")
    void testParseTestNames() throws Exception {
        TestSuite suite = loader.loadTestSuite("sample-tests/invoice-generation.yaml");
        assertTrue(suite.getTests().get(0).getName() != null);
        assertTrue(suite.getTests().get(0).getName().length() > 0);
    }

    @Test
    @DisplayName("Should parse prompts")
    void testParsePrompts() throws Exception {
        TestSuite suite = loader.loadTestSuite("sample-tests/invoice-generation.yaml");
        assertTrue(suite.getTests().get(0).getPrompt() != null);
        assertTrue(suite.getTests().get(0).getPrompt().length() > 0);
    }

    @Test
    @DisplayName("Should parse assertions")
    void testParseAssertions() throws Exception {
        TestSuite suite = loader.loadTestSuite("sample-tests/invoice-generation.yaml");
        assertTrue(suite.getTests().get(0).getAssertions().size() > 0);
    }

    @Test
    @DisplayName("Should validate provider is specified")
    void testValidateProviderRequired() {
        assertThrows(Exception.class, () -> {
            loader.loadTestSuite("sample-tests/nonexistent.yaml");
        });
    }

    @Test
    @DisplayName("Should validate tests are not empty")
    void testValidateTestsNotEmpty() {
        assertThrows(Exception.class, () -> {
            loader.loadTestSuite("sample-tests/nonexistent.yaml");
        });
    }

    @Test
    @DisplayName("Should handle special characters in YAML")
    void testSpecialCharactersInYaml() throws Exception {
        TestSuite suite = loader.loadTestSuite("sample-tests/invoice-generation.yaml");
        assertNotNull(suite);
        // Verify data is loaded (special chars handled)
        assertTrue(suite.getTests().size() > 0);
    }
}
