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
 * Represents a single test case within a test suite.
 * A test case consists of a name, a prompt to evaluate, and assertions to verify the output.
 */
public class TestCase {
    private String name;
    private String prompt;
    private List<Assertion> assertions;

    public TestCase() {
        this.assertions = new ArrayList<>();
    }

    public TestCase(String name, String prompt) {
        this.name = name;
        this.prompt = prompt;
        this.assertions = new ArrayList<>();
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPrompt() {
        return prompt;
    }

    public void setPrompt(String prompt) {
        this.prompt = prompt;
    }

    public List<Assertion> getAssertions() {
        return assertions;
    }

    public void setAssertions(List<Assertion> assertions) {
        this.assertions = assertions;
    }

    public void addAssertion(Assertion assertion) {
        this.assertions.add(assertion);
    }

    @Override
    public String toString() {
        return "TestCase{" +
                "name='" + name + '\'' +
                ", prompt='" + prompt + '\'' +
                ", assertions=" + assertions +
                '}';
    }
}
