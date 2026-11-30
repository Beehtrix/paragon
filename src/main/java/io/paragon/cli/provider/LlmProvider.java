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
package io.paragon.cli.provider;

/**
 * Represents an LLM provider that generates prompt outputs.
 * Different implementations (mock, OpenAI, Anthropic, etc.) can be plugged in.
 */
public interface LlmProvider {
    /**
     * Calls the LLM with a prompt and returns the output.
     *
     * @param prompt the prompt to send to the LLM
     * @return the LLM's output
     * @throws Exception if the call fails
     */
    String call(String prompt) throws Exception;
}
