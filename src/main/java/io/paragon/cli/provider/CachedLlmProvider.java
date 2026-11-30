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

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.concurrent.TimeUnit;

/**
 * Caching decorator for {@link LlmProvider} that avoids repeating identical
 * calls to an underlying provider. Responses are keyed by a SHA-256 digest of
 * the prompt, so distinct prompts never collide, and entries expire after a
 * configurable time-to-live (TTL).
 */
public class CachedLlmProvider implements LlmProvider {
    private static final long DEFAULT_TTL_HOURS = 1;
    private static final long MAX_ENTRIES = 1000;

    private final LlmProvider delegate;
    private Cache<String, String> cache;
    private long ttlDuration;
    private TimeUnit ttlUnit;
    private boolean enabled;

    public CachedLlmProvider(LlmProvider delegate) {
        this.delegate = delegate;
        this.ttlDuration = DEFAULT_TTL_HOURS;
        this.ttlUnit = TimeUnit.HOURS;
        this.enabled = true;
        this.cache = buildCache();
    }

    /**
     * Sets the time-to-live for cached responses. The cache is rebuilt because
     * Guava fixes its expiry policy at build time; existing entries are
     * discarded.
     *
     * @param duration the TTL duration (must be positive)
     * @param unit     the TTL time unit
     * @return this provider, for chaining
     */
    public CachedLlmProvider withTtl(long duration, TimeUnit unit) {
        if (duration <= 0) {
            throw new IllegalArgumentException("TTL duration must be positive");
        }
        this.ttlDuration = duration;
        this.ttlUnit = unit;
        this.cache = buildCache();
        return this;
    }

    public CachedLlmProvider enable() {
        this.enabled = true;
        return this;
    }

    public CachedLlmProvider disable() {
        this.enabled = false;
        return this;
    }

    public void clear() {
        cache.invalidateAll();
    }

    public long size() {
        return cache.size();
    }

    @Override
    public String call(String prompt) throws Exception {
        if (!enabled) {
            return delegate.call(prompt);
        }

        String key = hashPrompt(prompt);
        String cached = cache.getIfPresent(key);
        if (cached != null) {
            return cached;
        }

        String response = delegate.call(prompt);
        cache.put(key, response);
        return response;
    }

    private Cache<String, String> buildCache() {
        return CacheBuilder.newBuilder()
                .expireAfterWrite(ttlDuration, ttlUnit)
                .maximumSize(MAX_ENTRIES)
                .build();
    }

    /**
     * Produces a collision-resistant cache key from the prompt using SHA-256.
     * This avoids the clashes possible with {@link String#hashCode()}, which
     * returns only 32 bits and can collide for distinct prompts.
     */
    private String hashPrompt(String prompt) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(prompt.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(hash.length * 2);
            for (byte b : hash) {
                hex.append(Character.forDigit((b >> 4) & 0xF, 16));
                hex.append(Character.forDigit(b & 0xF, 16));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            // SHA-256 is guaranteed present on every JVM; fall back defensively.
            return String.valueOf(prompt.hashCode());
        }
    }
}
