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
import org.junit.jupiter.api.BeforeEach;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Cached LLM Provider Tests")
class CachedLlmProviderTest {
    private CachedLlmProvider cachedProvider;
    private MockProvider mockProvider;
    
    @BeforeEach
    void setUp() {
        mockProvider = new MockProvider();
        cachedProvider = new CachedLlmProvider(mockProvider);
    }
    
    @Test
    @DisplayName("Should cache response on first call")
    void testCachingOnFirstCall() throws Exception {
        String response = cachedProvider.call("test prompt");
        
        assertTrue(response.contains("test prompt"));
        assertEquals(1, cachedProvider.size());
    }
    
    @Test
    @DisplayName("Should reuse cached response on second call")
    void testCachingOnSecondCall() throws Exception {
        cachedProvider.call("same prompt");
        cachedProvider.call("same prompt");
        
        // Should have only one entry for same prompt
        assertEquals(1, cachedProvider.size());
    }
    
    @Test
    @DisplayName("Should disable caching when disabled")
    void testDisableCaching() throws Exception {
        cachedProvider.disable();
        
        cachedProvider.call("prompt");
        
        assertEquals(0, cachedProvider.size());
    }
    
    @Test
    @DisplayName("Should clear cache on explicit call")
    void testClearCache() throws Exception {
        cachedProvider.call("prompt1");
        cachedProvider.call("prompt2");
        
        assertEquals(2, cachedProvider.size());
        
        cachedProvider.clear();
        
        assertEquals(0, cachedProvider.size());
    }
    
    @Test
    @DisplayName("Should handle different prompts separately")
    void testDifferentPrompts() throws Exception {
        cachedProvider.call("prompt1");
        cachedProvider.call("prompt2");
        cachedProvider.call("prompt3");
        
        assertEquals(3, cachedProvider.size());
    }
}
