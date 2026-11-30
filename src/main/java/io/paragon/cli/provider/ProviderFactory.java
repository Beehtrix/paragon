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
 * Factory for creating LLM provider instances
 * Supports: mock, openai, anthropic
 */
public class ProviderFactory {
    
    public static LlmProvider create(String providerType, String apiKey) {
        return create(providerType, apiKey, false);
    }
    
    public static LlmProvider create(String providerType, String apiKey, boolean enableCache) {
        LlmProvider provider;
        
        switch (providerType.toLowerCase()) {
            case "openai":
                provider = new OpenAiProvider(apiKey);
                break;
            case "anthropic":
                provider = new AnthropicProvider(apiKey);
                break;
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
        // Load API key from environment or config file
        String apiKey = null;
        
        switch (providerType.toLowerCase()) {
            case "openai":
                apiKey = System.getenv("OPENAI_API_KEY");
                break;
            case "anthropic":
                apiKey = System.getenv("ANTHROPIC_API_KEY");
                break;
        }
        
        return create(providerType, apiKey, enableCache);
    }
}
