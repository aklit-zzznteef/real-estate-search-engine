import java.util.ArrayList;

/** A custom string-keyed hash table with AVL trees for collision buckets. */
public class StringHashTable<V> {
    private static class Entry<V> {
        String key;
        V value;
        Entry<V> left;
        Entry<V> right;
        int height;

        Entry(String key, V value) {
            this.key = key;
            this.value = value;
            this.height = 0;
        }
    }

    private ArrayList<Entry<V>> buckets;
    private int size;

    public StringHashTable() {
        buckets = createBuckets(16);
    }

    private ArrayList<Entry<V>> createBuckets(int capacity) {
        ArrayList<Entry<V>> result = new ArrayList<>(capacity);
        for (int i = 0; i < capacity; i++) {
            result.add(null);
        }
        return result;
    }

    private int bucketIndex(String key, int capacity) {
        int hash = 0;
        for (int i = 0; i < key.length(); i++) {
            hash = 31 * hash + key.charAt(i);
        }
        return Math.floorMod(hash, capacity);
    }

    private Entry<V> find(Entry<V> node, String key) {
        while (node != null) {
            int comparison = key.compareTo(node.key);
            if (comparison == 0) {
                return node;
            }
            node = comparison < 0 ? node.left : node.right;
        }
        return null;
    }

    public V get(String key) {
        Entry<V> entry = find(buckets.get(bucketIndex(key, buckets.size())), key);
        return entry == null ? null : entry.value;
    }

    public void put(String key, V value) {
        int index = bucketIndex(key, buckets.size());
        Entry<V> existing = find(buckets.get(index), key);
        if (existing != null) {
            existing.value = value;
            return;
        }

        if (size + 1 > buckets.size() * 3 / 4) {
            resize();
            index = bucketIndex(key, buckets.size());
        }

        buckets.set(index, insert(buckets.get(index), new Entry<>(key, value)));
        size++;
    }

    public V remove(String key) {
        int index = bucketIndex(key, buckets.size());
        Entry<V> existing = find(buckets.get(index), key);
        if (existing == null) {
            return null;
        }

        V removedValue = existing.value;
        buckets.set(index, delete(buckets.get(index), key));
        size--;
        return removedValue;
    }

    private int height(Entry<V> node) {
        return node == null ? -1 : node.height;
    }

    private void updateHeight(Entry<V> node) {
        node.height = 1 + Math.max(height(node.left), height(node.right));
    }

    private int balanceFactor(Entry<V> node) {
        return height(node.left) - height(node.right);
    }

    private Entry<V> rotateRight(Entry<V> top) {
        Entry<V> newTop = top.left;
        top.left = newTop.right;
        newTop.right = top;
        updateHeight(top);
        updateHeight(newTop);
        return newTop;
    }

    private Entry<V> rotateLeft(Entry<V> top) {
        Entry<V> newTop = top.right;
        top.right = newTop.left;
        newTop.left = top;
        updateHeight(top);
        updateHeight(newTop);
        return newTop;
    }

    private Entry<V> rebalance(Entry<V> node) {
        updateHeight(node);
        int balance = balanceFactor(node);
        if (balance > 1) {
            if (balanceFactor(node.left) < 0) {
                node.left = rotateLeft(node.left);
            }
            return rotateRight(node);
        }
        if (balance < -1) {
            if (balanceFactor(node.right) > 0) {
                node.right = rotateRight(node.right);
            }
            return rotateLeft(node);
        }
        return node;
    }

    private Entry<V> insert(Entry<V> node, Entry<V> entry) {
        if (node == null) {
            return entry;
        }
        int comparison = entry.key.compareTo(node.key);
        if (comparison < 0) {
            node.left = insert(node.left, entry);
        } else if (comparison > 0) {
            node.right = insert(node.right, entry);
        } else {
            node.value = entry.value;
            return node;
        }
        return rebalance(node);
    }

    private Entry<V> delete(Entry<V> node, String key) {
        if (node == null) {
            return null;
        }
        int comparison = key.compareTo(node.key);
        if (comparison < 0) {
            node.left = delete(node.left, key);
        } else if (comparison > 0) {
            node.right = delete(node.right, key);
        } else {
            if (node.left == null) {
                return node.right;
            }
            if (node.right == null) {
                return node.left;
            }
            Entry<V> successor = node.right;
            while (successor.left != null) {
                successor = successor.left;
            }
            node.key = successor.key;
            node.value = successor.value;
            node.right = delete(node.right, successor.key);
        }
        return rebalance(node);
    }

    private void resize() {
        ArrayList<Entry<V>> oldBuckets = buckets;
        buckets = createBuckets(oldBuckets.size() * 2);
        for (Entry<V> root : oldBuckets) {
            transfer(root);
        }
    }

    // Reuse entries, but rebuild their links for the new bucket assignments.
    private void transfer(Entry<V> node) {
        if (node == null) {
            return;
        }
        Entry<V> oldLeft = node.left;
        Entry<V> oldRight = node.right;
        node.left = null;
        node.right = null;
        node.height = 0;

        int index = bucketIndex(node.key, buckets.size());
        buckets.set(index, insert(buckets.get(index), node));

        transfer(oldLeft);
        transfer(oldRight);
    }
}
