import java.util.ArrayList;

/** Indexes active houses by price, descending size, and insertion order. */
public class HouseAVLTree {
    private static class Node {
        House house;
        Node left;
        Node right;

        int height;
        int subtreeMinSize;
        int subtreeMaxSize;

        int subtreeMinPrice;
        int subtreeMaxPrice;
        long subtreePriceSum;

        Node(House house) {
            this.house = house;
            this.height = 0;

            this.subtreeMinSize = house.size;
            this.subtreeMaxSize = house.size;

            this.subtreeMinPrice = house.price;
            this.subtreeMaxPrice = house.price;
            this.subtreePriceSum = house.price;
        }
    }

    private Node root;

    private int height(Node node) {
        return node == null ? -1 : node.height;
    }

    // Recompute cached bounds and sum after a structural change.
    private void updateMetadata(Node node) {
        node.height = 1 + Math.max(
            height(node.left),
            height(node.right)
        );

        node.subtreeMinSize = node.house.size;
        node.subtreeMaxSize = node.house.size;

        node.subtreeMinPrice = node.house.price;
        node.subtreeMaxPrice = node.house.price;
        node.subtreePriceSum = node.house.price;

        if (node.left != null) {
            node.subtreeMinSize = Math.min(
                node.subtreeMinSize,
                node.left.subtreeMinSize
            );

            node.subtreeMaxSize = Math.max(
                node.subtreeMaxSize,
                node.left.subtreeMaxSize
            );

            node.subtreeMinPrice = Math.min(
                node.subtreeMinPrice,
                node.left.subtreeMinPrice
            );

            node.subtreeMaxPrice = Math.max(
                node.subtreeMaxPrice,
                node.left.subtreeMaxPrice
            );

            node.subtreePriceSum += node.left.subtreePriceSum;
        }

        if (node.right != null) {
            node.subtreeMinSize = Math.min(
                node.subtreeMinSize,
                node.right.subtreeMinSize
            );

            node.subtreeMaxSize = Math.max(
                node.subtreeMaxSize,
                node.right.subtreeMaxSize
            );

            node.subtreeMinPrice = Math.min(
                node.subtreeMinPrice,
                node.right.subtreeMinPrice
            );

            node.subtreeMaxPrice = Math.max(
                node.subtreeMaxPrice,
                node.right.subtreeMaxPrice
            );

            node.subtreePriceSum += node.right.subtreePriceSum;
        }
    }

    private int balanceFactor(Node node) {
        return height(node.left) - height(node.right);
    }

    private int compare(House first, House second) {
        if (first.price != second.price) {
            return Integer.compare(first.price, second.price);
        }

        if (first.size != second.size) {
            return Integer.compare(second.size, first.size);
        }

        return Long.compare(
            first.insertionOrder,
            second.insertionOrder
        );
    }

    private Node rotateRight(Node top) {
        Node newTop = top.left;
        Node middle = newTop.right;

        newTop.right = top;
        top.left = middle;

        updateMetadata(top);
        updateMetadata(newTop);

        return newTop;
    }

    private Node rotateLeft(Node top) {
        Node newTop = top.right;
        Node middle = newTop.left;

        newTop.left = top;
        top.right = middle;

        updateMetadata(top);
        updateMetadata(newTop);

        return newTop;
    }

    private Node rebalance(Node node) {
        updateMetadata(node);

        int balance = balanceFactor(node);

        if (balance > 1) {
            // Left-right case: straighten the child first.
            if (balanceFactor(node.left) < 0) {
                node.left = rotateLeft(node.left);
            }

            return rotateRight(node);
        }

        if (balance < -1) {
            // Right-left case: straighten the child first.
            if (balanceFactor(node.right) > 0) {
                node.right = rotateRight(node.right);
            }

            return rotateLeft(node);
        }

        return node;
    }

    public void insert(House house) {
        root = insert(root, house);
    }

    private Node insert(Node node, House house) {
        if (node == null) {
            return new Node(house);
        }

        int comparison = compare(house, node.house);

        if (comparison < 0) {
            node.left = insert(node.left, house);
        } else if (comparison > 0) {
            node.right = insert(node.right, house);
        } else {
            return node;
        }

        return rebalance(node);
    }

    public void remove(House house) {
        root = remove(root, house);
    }

    private Node remove(Node node, House house) {
        if (node == null) {
            return null;
        }

        int comparison = compare(house, node.house);

        if (comparison < 0) {
            node.left = remove(node.left, house);
        } else if (comparison > 0) {
            node.right = remove(node.right, house);
        } else {
            // No left child: return the right child, possibly null.
            if (node.left == null) {
                return node.right;
            }

            // Only a left child.
            if (node.right == null) {
                return node.left;
            }

            // Two children: replace with the in-order successor.
            Node successor = findMin(node.right);
            node.house = successor.house;
            node.right = remove(node.right, successor.house);
        }

        return rebalance(node);
    }

    private Node findMin(Node node) {
        while (node.left != null) {
            node = node.left;
        }

        return node;
    }

    // Collect each priority pool in tree order, stopping at the requested count.
    public ArrayList<House> search(int maxPrice, int minSize, int count) {
        ArrayList<House> results = new ArrayList<>();

        for (int pool = 1; pool <= 4 && results.size() < count; pool++) {
            collectPool(root, maxPrice, minSize, pool, count, results);
        }

        return results;
    }

    private void collectPool(
            Node node,
            int maxPrice,
            int minSize,
            int pool,
            int limit,
            ArrayList<House> results) {

        if (node == null || results.size() >= limit) {
            return;
        }

        // P1/P3 require size >= minSize.
        if ((pool == 1 || pool == 3)
                && node.subtreeMaxSize < minSize) {
            return;
        }

        // P2/P4 require size < minSize.
        if ((pool == 2 || pool == 4)
                && node.subtreeMinSize >= minSize) {
            return;
        }

        boolean withinBudgetPool = pool <= 2;

        // For P1/P2, this node and its right subtree are too expensive.
        if (withinBudgetPool && node.house.price > maxPrice) {
            collectPool(
                node.left, maxPrice, minSize, pool, limit, results
            );
            return;
        }

        // For P3/P4, this node and its left subtree are within budget.
        if (!withinBudgetPool && node.house.price <= maxPrice) {
            collectPool(
                node.right, maxPrice, minSize, pool, limit, results
            );
            return;
        }

        // Visit earlier-ranked houses first.
        collectPool(
            node.left, maxPrice, minSize, pool, limit, results
        );

        if (results.size() >= limit) {
            return;
        }

        boolean requiresLargeSize = pool == 1 || pool == 3;
        boolean sizeMatches;

        if (requiresLargeSize) {
            sizeMatches = node.house.size >= minSize;
        } else {
            sizeMatches = node.house.size < minSize;
        }

        if (sizeMatches) {
            results.add(node.house);
        }

        collectPool(
            node.right, maxPrice, minSize, pool, limit, results
        );
    }

    public long totalPrice(int maxPrice, int minSize) {
        return totalPrice(root, maxPrice, minSize);
    }

    private long totalPrice(Node node, int maxPrice, int minSize) {
        if (node == null) {
            return 0L;
        }

        // Every house is too expensive, or every house is too small.
        if (node.subtreeMinPrice > maxPrice
                || node.subtreeMaxSize < minSize) {
            return 0L;
        }

        // Every house satisfies both conditions.
        if (node.subtreeMaxPrice <= maxPrice
                && node.subtreeMinSize >= minSize) {
            return node.subtreePriceSum;
        }

        // Some houses may qualify: inspect this node and its children.
        long total = 0L;

        if (node.house.price <= maxPrice
                && node.house.size >= minSize) {
            total += node.house.price;
        }

        total += totalPrice(node.left, maxPrice, minSize);
        total += totalPrice(node.right, maxPrice, minSize);

        return total;
    }
}
