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
 * Assertion that checks if output contains a substring.
 * Output must contain the specified value (case-sensitive).
 */
public class ContainsAssertion implements AssertionEngine {
    private final String value;

    public ContainsAssertion(String value) {
        this.value = value;
    }

    @Override
    public boolean evaluate(String output) {
        if (output == null || value == null) {
            return false;
        }
        return output.contains(value);
    }

    @Override
    public String getDescription() {
        return "Output must contain: " + value;
    }

    @Override
    public String getType() {
        return "contains";
    }

    @Override
    public String toString() {
        return "ContainsAssertion{" + "value='" + value + '\'' + '}';
    }
}
