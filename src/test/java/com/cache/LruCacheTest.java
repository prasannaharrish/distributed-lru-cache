package com.cache;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LruCacheTest {
    @Test
    void startsEmptyAndReturnsNullForMissingKeys() {
        var cache = new LruCache<String, Integer>(2);

        assertEquals(0, cache.size());
        assertEquals(Optional.empty(),cache.get("missing"));
    }

    @Test
    void storesAndRetrievesValues() {
        var cache = new LruCache<String, Integer>(2);

        cache.put("one", 1);
        cache.put("two", 2);

        assertEquals(Optional.of(1), cache.get("one"));
        assertEquals(Optional.of(2), cache.get("two"));
        assertEquals(2, cache.size());
    }

    @Test
    void evictsTheOldestEntryWhenCapacityIsExceeded() {
        var cache = new LruCache<String, Integer>(2);

        cache.put("one", 1);
        cache.put("two", 2);
        cache.put("three", 3);

        assertEquals(Optional.empty(),cache.get("one"));
        assertEquals(Optional.of(2), cache.get("two"));
        assertEquals(Optional.of(3), cache.get("three"));
        assertEquals(2, cache.size());
    }

    @Test
    void readingAnEntryMakesItMostRecentlyUsed() {
        var cache = new LruCache<String, Integer>(2);

        cache.put("one", 1);
        cache.put("two", 2);
        assertEquals(Optional.of(1), cache.get("one"));
        cache.put("three", 3);

        assertEquals(Optional.empty(),cache.get("two"));
        assertEquals(Optional.of(1), cache.get("one"));
        assertEquals(Optional.of(3), cache.get("three"));
    }

    @Test
    void updatingAnEntryReplacesItsValueAndMakesItMostRecentlyUsed() {
        var cache = new LruCache<String, Integer>(2);

        cache.put("one", 1);
        cache.put("two", 2);
        cache.put("one", 10);
        assertEquals(2, cache.size());
        cache.put("three", 3);

        assertEquals(Optional.empty(),cache.get("two"));
        assertEquals(Optional.of(10), cache.get("one"));
        assertEquals(Optional.of(3), cache.get("three"));
        assertEquals(2, cache.size());
    }

    @Test
    void missingReadDoesNotChangeEvictionOrder() {
        var cache = new LruCache<String, Integer>(2);

        cache.put("one", 1);
        cache.put("two", 2);
        assertEquals(Optional.empty(),cache.get("missing"));
        cache.put("three", 3);

        assertEquals(Optional.empty(),cache.get("one"));
        assertEquals(Optional.of(2), cache.get("two"));
        assertEquals(Optional.of(3), cache.get("three"));
    }

    @Test
    void supportsCapacityOfOne() {
        var cache = new LruCache<String, Integer>(1);

        cache.put("one", 1);
        cache.put("one", 10);
        assertEquals(Optional.of(10), cache.get("one"));
        cache.put("two", 2);

        assertEquals(Optional.empty(),cache.get("one"));
        assertEquals(Optional.of(2), cache.get("two"));
        assertEquals(1, cache.size());
    }

    @Test
    void rejectsNonPositiveCapacity() {
        assertThrows(IllegalArgumentException.class, () -> new LruCache<>(0));
        assertThrows(IllegalArgumentException.class, () -> new LruCache<>(-1));
    }

    @Test
    void rejectsNullKeysAndValuesWithoutChangingTheCache() {
        var cache = new LruCache<String, Integer>(1);
        cache.put("one", 1);

        assertThrows(NullPointerException.class, () -> cache.get(null));
        assertThrows(NullPointerException.class, () -> cache.put(null, 2));
        assertThrows(NullPointerException.class, () -> cache.put("one", null));
        assertThrows(NullPointerException.class, () -> cache.put("two", null));

        assertEquals(1, cache.size());
        assertEquals(Optional.of(1), cache.get("one"));
        assertEquals(Optional.empty(),cache.get("two"));
    }
}
