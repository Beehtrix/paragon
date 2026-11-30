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
 * Base interface for all assertion types.
 * Each assertion validates a specific condition on the LLM output.
 */
public interface AssertionEngine {
    /**
     * Evaluates the assertion against the output.
     *
     * @param output the LLM output to check
     * @return true if assertion passes, false otherwise
     * @throws Exception if evaluation fails
     */
    boolean evaluate(String output) throws Exception;

    /**
     * Gets a human-readable description of this assertion.
     *
     * @return description string
     */
    String getDescription();

    /**
     * Gets the assertion type name (e.g., "equals", "contains", "regex").
     *
     * @return type name
     */
    String getType();
}
