package com.cache;

import java.util.HashMap;
import java.util.Optional;

/**
 * A fixed-capacity, in-memory least-recently-used cache.
 * Successful reads and writes make an entry most recently used.
 * Keys and values must be non-null. This class is not thread-safe.
 *
 * @param <K> the key type
 * @param <V> the value type
 */
public final class LruCache<K, V> implements Cache<K, V> {

    private final int capacity;
    private HashMap<K, Node<K, V>> cache;
    private Node<K, V> head;
    private Node<K, V> tail;
    private int size;

    /**
     * @param capacity the maximum number of entries
     * @throws IllegalArgumentException if capacity is not positive
     */
    public LruCache(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be positive");
        }
        this.capacity = capacity;
    }

    @Override
    public Optional<V> get(K key) {
        return Optional.empty();
    }

    @Override
    public void put(K key, V value) {

        if (size == 0) {
            Node<K, V> node = new Node<>(key, value);
            cache.put(key, node);
            head = node;
            tail = node;
        }
        size++;

    }

    @Override
    public int size() {
        return size;
    }

    private class Node<K, V> {

        private final K key;
        private final V value;
        private Node<K, V> next;
        private Node<K, V> prev;

        public Node(K key, V value) {
            this.key = key;
            this.value = value;
        }

    }
}
