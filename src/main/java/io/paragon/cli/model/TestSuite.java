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

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a test suite containing multiple test cases.
 * A test suite defines which LLM provider to use and the list of tests.
 */
public class TestSuite {
    private String provider;  // mock, openai, anthropic, etc.
    private List<TestCase> tests;

    public TestSuite() {
        this.tests = new ArrayList<>();
    }

    public TestSuite(String provider) {
        this.provider = provider;
        this.tests = new ArrayList<>();
    }

    public String getProvider() {
        return provider;
    }

    public void setProvider(String provider) {
        this.provider = provider;
    }

    public List<TestCase> getTests() {
        return tests;
    }

    public void setTests(List<TestCase> tests) {
        this.tests = tests;
    }

    public void addTest(TestCase testCase) {
        this.tests.add(testCase);
    }

    @Override
    public String toString() {
        return "TestSuite{" +
                "provider='" + provider + '\'' +
                ", tests=" + tests +
                '}';
    }
}
