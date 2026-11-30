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
package io.paragon.cli.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Domain Model Tests")
class ModelTest {

    @Test
    @DisplayName("Assertion exposes type, value and schema")
    void testAssertion() {
        Assertion a = new Assertion("contains", "id");
        assertEquals("contains", a.getType());
        assertEquals("id", a.getValue());

        a.setSchema("schema.json");
        assertEquals("schema.json", a.getSchema());

        Assertion typeOnly = new Assertion("isValidJson");
        assertEquals("isValidJson", typeOnly.getType());
        assertNull(typeOnly.getValue());

        Assertion empty = new Assertion();
        empty.setType("regex");
        empty.setValue("\\d+");
        assertEquals("regex", empty.getType());
        assertEquals("\\d+", empty.getValue());
        assertTrue(a.toString().contains("contains"));
    }

    @Test
    @DisplayName("TestCase holds name, prompt and assertions")
    void testTestCase() {
        TestCase tc = new TestCase("my test", "generate json");
        assertEquals("my test", tc.getName());
        assertEquals("generate json", tc.getPrompt());
        assertTrue(tc.getAssertions().isEmpty());

        tc.addAssertion(new Assertion("contains", "id"));
        assertEquals(1, tc.getAssertions().size());

        TestCase blank = new TestCase();
        blank.setName("other");
        blank.setPrompt("do something");
        blank.setAssertions(java.util.List.of(new Assertion("equals", "x")));
        assertEquals("other", blank.getName());
        assertEquals("do something", blank.getPrompt());
        assertEquals(1, blank.getAssertions().size());
        assertTrue(tc.toString().contains("my test"));
    }

    @Test
    @DisplayName("TestSuite holds provider and tests")
    void testTestSuite() {
        TestSuite suite = new TestSuite("mock");
        assertEquals("mock", suite.getProvider());
        assertTrue(suite.getTests().isEmpty());

        suite.addTest(new TestCase("t1", "p1"));
        assertEquals(1, suite.getTests().size());

        TestSuite blank = new TestSuite();
        blank.setProvider("openai");
        blank.setTests(java.util.List.of(new TestCase("t2", "p2")));
        assertEquals("openai", blank.getProvider());
        assertEquals(1, blank.getTests().size());
        assertTrue(suite.toString().contains("mock"));
    }
}
