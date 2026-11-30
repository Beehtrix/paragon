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
package io.paragon.cli.assertion;

/**
 * Assertion that checks for exact string match.
 * Output must exactly equal the expected value.
 */
public class EqualsAssertion implements AssertionEngine {
    private final String expected;

    public EqualsAssertion(String expected) {
        this.expected = expected;
    }

    @Override
    public boolean evaluate(String output) {
        if (output == null) {
            return expected == null;
        }
        return output.equals(expected);
    }

    @Override
    public String getDescription() {
        return "Output must exactly equal: " + expected;
    }

    @Override
    public String getType() {
        return "equals";
    }

    @Override
    public String toString() {
        return "EqualsAssertion{" + "expected='" + expected + '\'' + '}';
    }
}
