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

import io.paragon.cli.model.Assertion;

/**
 * Factory for creating assertion instances based on assertion type.
 * Implements the Strategy pattern for pluggable assertion engines.
 */
public class AssertionFactory {
    /**
     * Creates an AssertionEngine based on assertion configuration.
     *
     * @param assertion the assertion model
     * @return the appropriate AssertionEngine implementation
     * @throws IllegalArgumentException if assertion type is not supported
     */
    public static AssertionEngine createAssertion(Assertion assertion) throws Exception {
        if (assertion == null) {
            throw new IllegalArgumentException("Assertion cannot be null");
        }

        String type = assertion.getType();
        
        if (type == null || type.trim().isEmpty()) {
            throw new IllegalArgumentException("Assertion type is required");
        }

        type = type.toLowerCase().trim();

        switch (type) {
            case "equals":
                if (assertion.getValue() == null) {
                    throw new IllegalArgumentException("'equals' assertion requires 'value' parameter");
                }
                return new EqualsAssertion(assertion.getValue());

            case "contains":
                if (assertion.getValue() == null) {
                    throw new IllegalArgumentException("'contains' assertion requires 'value' parameter");
                }
                return new ContainsAssertion(assertion.getValue());

            case "regex":
                if (assertion.getValue() == null) {
                    throw new IllegalArgumentException("'regex' assertion requires 'value' parameter");
                }
                return new RegexAssertion(assertion.getValue());

            case "isvalidjson":
                return new IsValidJsonAssertion();

            case "jsonschema":
                if (assertion.getSchema() == null) {
                    throw new IllegalArgumentException("'jsonSchema' assertion requires 'schema' parameter");
                }
                return new JsonSchemaAssertion(assertion.getSchema());

            default:
                throw new IllegalArgumentException("Unsupported assertion type: " + type);
        }
    }
}
