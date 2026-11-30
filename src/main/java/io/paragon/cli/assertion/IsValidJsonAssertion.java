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

import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Assertion that checks if output is valid JSON.
 * Output must be parseable as valid JSON.
 */
public class IsValidJsonAssertion implements AssertionEngine {
    private final ObjectMapper objectMapper;

    public IsValidJsonAssertion() {
        this.objectMapper = new ObjectMapper();
    }

    @Override
    public boolean evaluate(String output) {
        if (output == null || output.trim().isEmpty()) {
            return false;
        }

        try {
            objectMapper.readTree(output);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public String getDescription() {
        return "Output must be valid JSON";
    }

    @Override
    public String getType() {
        return "isValidJson";
    }

    @Override
    public String toString() {
        return "IsValidJsonAssertion{}";
    }
}
