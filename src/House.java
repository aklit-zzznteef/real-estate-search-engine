/** A registered property; inactive records remain reserved by ID. */
public class House {
    final String id;
    int price;
    final int size;

    boolean active;
    long version;
    long insertionOrder;

    public House(String id, int price, int size, long insertionOrder) {
        this.id = id;
        this.price = price;
        this.size = size;
        this.insertionOrder = insertionOrder;

        this.active = true;
        this.version = 0;
    }
}
