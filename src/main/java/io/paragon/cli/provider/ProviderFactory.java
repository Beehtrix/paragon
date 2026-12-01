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

import java.util.function.Function;

/**
 * Factory for creating LLM provider instances
 * Supports: mock, openai, anthropic
 */
public class ProviderFactory {

    static final String OPENAI_API_KEY_ENV = "OPENAI_API_KEY";
    static final String ANTHROPIC_API_KEY_ENV = "ANTHROPIC_API_KEY";
    
    public static LlmProvider create(String providerType, String apiKey) {
        return create(providerType, apiKey, false);
    }

    public static LlmProvider create(String providerType, String apiKey, boolean enableCache) {
        return create(providerType, apiKey, enableCache, null, null);
    }

    /**
     * Creates a provider with optional endpoint and model overrides. When {@code apiKey} is
     * null or empty, the key is read from {@code OPENAI_API_KEY} or {@code ANTHROPIC_API_KEY}
     * for the matching provider.
     *
     * @param providerType mock, openai or anthropic
     * @param apiKey       API key (ignored by mock)
     * @param enableCache  wrap the provider in a response cache
     * @param baseUrl      optional endpoint override (for OpenAI/Anthropic-compatible gateways)
     * @param model        optional model name override
     */
    public static LlmProvider create(String providerType, String apiKey, boolean enableCache,
                                     String baseUrl, String model) {
        return create(providerType, apiKey, enableCache, baseUrl, model, System::getenv);
    }

    static LlmProvider create(String providerType, String apiKey, boolean enableCache,
                              Function<String, String> envLookup) {
        return create(providerType, apiKey, enableCache, null, null, envLookup);
    }

    static LlmProvider create(String providerType, String apiKey, boolean enableCache,
                              String baseUrl, String model, Function<String, String> envLookup) {
        LlmProvider provider;
        String resolvedKey = resolveApiKey(providerType, apiKey, envLookup);

        switch (providerType.toLowerCase()) {
            case "openai": {
                OpenAiProvider p = new OpenAiProvider(resolvedKey);
                if (model != null) p.withModel(model);
                if (baseUrl != null) p.withBaseUrl(baseUrl);
                provider = p;
                break;
            }
            case "anthropic": {
                AnthropicProvider p = new AnthropicProvider(resolvedKey);
                if (model != null) p.withModel(model);
                if (baseUrl != null) p.withBaseUrl(baseUrl);
                provider = p;
                break;
            }
            case "mock":
            default:
                provider = new MockProvider();
                break;
        }

        if (enableCache) {
            return new CachedLlmProvider(provider).enable();
        }

        return provider;
    }
    
    public static LlmProvider createWithConfig(String providerType, boolean enableCache) {
        return create(providerType, null, enableCache);
    }

    /**
     * Returns the explicit key if one was given, otherwise the environment variable for the
     * provider, otherwise null.
     */
    static String resolveApiKey(String providerType, String apiKey, Function<String, String> envLookup) {
        if (apiKey != null && !apiKey.isEmpty()) {
            return apiKey;
        }

        String envName;
        switch (providerType.toLowerCase()) {
            case "openai":
                envName = OPENAI_API_KEY_ENV;
                break;
            case "anthropic":
                envName = ANTHROPIC_API_KEY_ENV;
                break;
            default:
                return apiKey;
        }

        String envValue = envLookup.apply(envName);
        return (envValue == null || envValue.isEmpty()) ? apiKey : envValue;
    }
}
