package com.cache;

import java.util.HashMap;
import java.util.Objects;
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
    private final HashMap<K, Node<K, V>> map = new HashMap<>();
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

        Objects.requireNonNull(key, "key must not be null");

        Node<K, V> kvNode = map.get(key);

        if (kvNode == null) {
            return Optional.empty();
        }

        moveToFirst(kvNode);
        return Optional.of(kvNode.value);
    }

    @Override
    public void put(K key, V value) {

        Objects.requireNonNull(key, "key must not be null");
        Objects.requireNonNull(value, "value must not be null");

        Node<K, V> exNode = map.get(key);

        if (exNode != null) {

            exNode.value = value;
            moveToFirst(exNode);

        } else {

            if (size == capacity) {
                Node<K, V> currTail = tail;
                detach(tail);
                map.remove(currTail.key);
                size--;

            }
            Node<K, V> node = new Node<>(key, value);
            addFirst(node);
            map.put(key, node);
            size++;
        }
    }

    private void moveToFirst(Node<K, V> exNode) {
        if (exNode == head) {
            return;
        }
        detach(exNode);
        addFirst(exNode);
    }

    private void detach(Node<K, V> node) {

        Node<K, V> prev = node.prev;
        Node<K, V> next = node.next;

        if (prev != null) {
            prev.next = next;
        } else { //when the existing code is already a head.
            head = next;
        }


        if (next != null) {
            next.prev = prev;
        } else { //when the existing node is already a tail.
            tail = prev;
        }

        node.prev = null;
        node.next = null;
    }

    private void addFirst(Node<K, V> newNode) {
        Node<K, V> prevHead = head;
        head = newNode;
        if (prevHead == null) {
            tail = newNode;  //if head is null then it is the first insertion so head and tail both points the new node
        } else {
            newNode.next = prevHead;
            prevHead.prev = newNode;
        }

    }

    @Override
    public int size() {
        return size;
    }

    private static class Node<K, V> {

        private final K key;
        private V value;
        private Node<K, V> next;
        private Node<K, V> prev;

        public Node(K key, V value) {
            this.key = key;
            this.value = value;
        }

    }
}
