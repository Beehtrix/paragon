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

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Provider Factory Tests")
class ProviderFactoryTest {
    
    @Test
    @DisplayName("Should create MockProvider by default")
    void testCreateMockProvider() {
        LlmProvider provider = ProviderFactory.create("mock", null);
        
        assertNotNull(provider);
        assertInstanceOf(MockProvider.class, provider);
    }
    
    @Test
    @DisplayName("Should create OpenAiProvider when specified")
    void testCreateOpenAiProvider() {
        LlmProvider provider = ProviderFactory.create("openai", "test-key");
        
        assertNotNull(provider);
        assertInstanceOf(OpenAiProvider.class, provider);
    }
    
    @Test
    @DisplayName("Should create AnthropicProvider when specified")
    void testCreateAnthropicProvider() {
        LlmProvider provider = ProviderFactory.create("anthropic", "test-key");
        
        assertNotNull(provider);
        assertInstanceOf(AnthropicProvider.class, provider);
    }
    
    @Test
    @DisplayName("Should wrap provider with cache when enabled")
    void testCreateWithCache() {
        LlmProvider provider = ProviderFactory.create("mock", null, true);
        
        assertNotNull(provider);
        assertInstanceOf(CachedLlmProvider.class, provider);
    }
    
    @Test
    @DisplayName("Should handle case-insensitive provider names")
    void testCaseInsensitiveProvider() {
        LlmProvider provider1 = ProviderFactory.create("MOCK", null);
        LlmProvider provider2 = ProviderFactory.create("Mock", null);
        
        assertInstanceOf(MockProvider.class, provider1);
        assertInstanceOf(MockProvider.class, provider2);
    }
    
    @Test
    @DisplayName("Should create provider from environment variables")
    void testCreateWithConfig() {
        // This will use env vars if available
        LlmProvider provider = ProviderFactory.createWithConfig("mock", false);
        
        assertNotNull(provider);
    }

    @Test
    @DisplayName("Should use OPENAI_API_KEY when no key is given")
    void testResolveApiKey_openAiEnvFallback_usesEnvValue() {
        String key = ProviderFactory.resolveApiKey("openai", null,
                name -> "OPENAI_API_KEY".equals(name) ? "fake-openai-env-key" : null);

        assertEquals("fake-openai-env-key", key);
    }

    @Test
    @DisplayName("Should use ANTHROPIC_API_KEY when no key is given")
    void testResolveApiKey_anthropicEnvFallback_usesEnvValue() {
        String key = ProviderFactory.resolveApiKey("Anthropic", "",
                name -> "ANTHROPIC_API_KEY".equals(name) ? "fake-anthropic-env-key" : null);

        assertEquals("fake-anthropic-env-key", key);
    }

    @Test
    @DisplayName("Explicit key should win over environment variable")
    void testResolveApiKey_explicitKey_overridesEnv() {
        String key = ProviderFactory.resolveApiKey("openai", "fake-cli-key", name -> "fake-openai-env-key");

        assertEquals("fake-cli-key", key);
    }

    @Test
    @DisplayName("Should not read another provider's environment variable")
    void testResolveApiKey_wrongProviderEnv_returnsNull() {
        String key = ProviderFactory.resolveApiKey("openai", null,
                name -> "ANTHROPIC_API_KEY".equals(name) ? "fake-anthropic-env-key" : null);

        assertNull(key);
    }

    @Test
    @DisplayName("Should return null for mock provider even if env vars are set")
    void testResolveApiKey_mockProvider_ignoresEnv() {
        assertNull(ProviderFactory.resolveApiKey("mock", null, name -> "fake-key"));
    }

    @Test
    @DisplayName("Provider created from env fallback should receive the env key")
    void testCreate_envFallback_providerReceivesEnvKey() throws Exception {
        LlmProvider openAi = ProviderFactory.create("openai", null, false, name -> "fake-openai-env-key");
        LlmProvider anthropic = ProviderFactory.create("anthropic", null, false, name -> "fake-anthropic-env-key");

        assertEquals("fake-openai-env-key", readApiKey(openAi));
        assertEquals("fake-anthropic-env-key", readApiKey(anthropic));
    }

    @Test
    @DisplayName("Provider created with explicit key should receive that key, not the env key")
    void testCreate_explicitKey_providerReceivesExplicitKey() throws Exception {
        LlmProvider provider = ProviderFactory.create("openai", "fake-cli-key", false, name -> "fake-openai-env-key");

        assertEquals("fake-cli-key", readApiKey(provider));
    }

    private static String readApiKey(LlmProvider provider) throws Exception {
        Field field = provider.getClass().getDeclaredField("apiKey");
        field.setAccessible(true);
        return (String) field.get(provider);
    }

    @Test
    @DisplayName("Missing key and env should still fail with 'API key not provided'")
    void testCreate_noKeyNoEnv_failsOnCall() {
        LlmProvider openAi = ProviderFactory.create("openai", null, false, name -> null);
        LlmProvider anthropic = ProviderFactory.create("anthropic", "", false, name -> "");

        Exception e1 = assertThrows(IllegalArgumentException.class, () -> openAi.call("hi"));
        Exception e2 = assertThrows(IllegalArgumentException.class, () -> anthropic.call("hi"));
        assertEquals("OpenAI API key not provided", e1.getMessage());
        assertEquals("Anthropic API key not provided", e2.getMessage());
    }
}
