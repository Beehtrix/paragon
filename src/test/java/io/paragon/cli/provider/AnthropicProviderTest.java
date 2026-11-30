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

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Anthropic Provider Tests")
class AnthropicProviderTest {
    
    @Test
    @DisplayName("Should throw exception when API key is missing")
    void testMissingApiKey() {
        AnthropicProvider provider = new AnthropicProvider(null);
        
        Exception exception = assertThrows(Exception.class, () -> {
            provider.call("test prompt");
        });
        
        assertTrue(exception.getMessage().contains("API key"));
    }
    
    @Test
    @DisplayName("Should throw exception when API key is empty")
    void testEmptyApiKey() {
        AnthropicProvider provider = new AnthropicProvider("");
        
        Exception exception = assertThrows(Exception.class, () -> {
            provider.call("test prompt");
        });
        
        assertTrue(exception.getMessage().contains("API key"));
    }
    
    @Test
    @DisplayName("Should support model configuration")
    void testModelConfiguration() {
        AnthropicProvider provider = new AnthropicProvider("test-key")
            .withModel("claude-3-opus-20240229");
        
        assertNotNull(provider);
    }
}
