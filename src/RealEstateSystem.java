import java.util.ArrayList;

/** Processes catalogue commands and maintains house and session registries. */
public class RealEstateSystem {
    private final StringHashTable<House> housesById =
            new StringHashTable<>();

    private final StringHashTable<SearchSession> sessions =
            new StringHashTable<>();
    private final HouseAVLTree activeHouses = new HouseAVLTree();
    private int activeCount = 0;
    private long nextInsertionOrder = 0;

    public String execute(String line) {
        String[] parts = line.trim().split("\\s+");

        switch (parts[0]) {
            case "Add":
                return addHouse(
                    parts[1],
                    Integer.parseInt(parts[2]),
                    Integer.parseInt(parts[3])
                );

            case "Count":
                return "Count : " + activeCount;

            case "Remove":
                return removeHouse(parts[1]);

            case "Update":
                return updateHouse(
                    parts[1],
                    Integer.parseInt(parts[2])
                );

            case "TotalPrice":
                return totalPrice(
                    Integer.parseInt(parts[1]),
                    Integer.parseInt(parts[2])
                );

            case "Search":
                return search(
                    parts[1],
                    Integer.parseInt(parts[2]),
                    Integer.parseInt(parts[3]),
                    Integer.parseInt(parts[4])
                );

            case "Buy":
                return buyHouse(
                    parts[1],
                    Integer.parseInt(parts[2])
                );

            case "Close":
                return closeSearch(parts[1]);

            default:
                throw new IllegalArgumentException(
                    "Unknown command: " + parts[0]
                );
        }
    }

    // The registry retains inactive houses so retired IDs cannot be reused.
    private String addHouse(String id, int price, int size) {
        if (findHouse(id) != null) {
            return "ERROR";
        }

        House house = new House(id, price, size, nextInsertionOrder);
        nextInsertionOrder++;

        housesById.put(id, house);
        activeHouses.insert(house);
        activeCount++;

        return "House " + id + " Added Successfully";
    }

    private House findHouse(String id) {
        return housesById.get(id);
    }

    private String removeHouse(String id) {
        House house = findHouse(id);

        if (house == null || !house.active) {
            return "ERROR";
        }

        activeHouses.remove(house);
        house.active = false;
        activeCount--;

        return "House " + id + " Removed Successfully";
    }

    private String updateHouse(String id, int newPrice) {
        House house = findHouse(id);

        if (house == null || !house.active || house.price == newPrice) {
            return "ERROR";
        }

        // Remove using the old price and insertion order.
        activeHouses.remove(house);

        house.price = newPrice;
        house.version++;
        house.insertionOrder = nextInsertionOrder;
        nextInsertionOrder++;

        // Reinsert using the new ordering fields.
        activeHouses.insert(house);

        return "House " + id + " Updated Successfully";
    }

    private String totalPrice(int maxPrice, int minSize) {
        long total = activeHouses.totalPrice(maxPrice, minSize);
        return "TotalPrice is " + total;
    }

    private SearchSession findSession(String id) {
        return sessions.get(id);
    }

    private int getPriority(House house, int maxPrice, int minSize) {
        if (house.price <= maxPrice) {
            return house.size >= minSize ? 1 : 2;
        }

        return house.size >= minSize ? 3 : 4;
    }

    private String search(
            String searchId, int maxPrice, int minSize, int count) {

        if (findSession(searchId) != null || activeCount == 0) {
            return "ERROR";
        }

        ArrayList<House> selected =
                activeHouses.search(maxPrice, minSize, count);

        SearchSession session = new SearchSession(searchId);
        StringBuilder output = new StringBuilder();

        for (int i = 0; i < selected.size(); i++) {
            House house = selected.get(i);

            session.results.add(new SearchEntry(house));

            if (i > 0) {
                output.append(System.lineSeparator());
            }

            output.append(house.id)
                .append(" ")
                .append(house.price)
                .append(" ")
                .append(house.size)
                .append(" P")
                .append(getPriority(house, maxPrice, minSize));
        }

        sessions.put(searchId, session);
        return output.toString();
    }

    // Validate only the selected snapshot; a purchase leaves the session open.
    private String buyHouse(String searchId, int index) {
        SearchSession session = findSession(searchId);

        if (session == null) {
            return "ERROR";
        }

        if (index < 0 || index >= session.results.size()) {
            return "ERROR";
        }

        SearchEntry entry = session.results.get(index);
        House house = entry.house;

        if (!house.active || house.version != entry.savedVersion) {
            return "ERROR";
        }

        activeHouses.remove(house);
        house.active = false;
        activeCount--;

        return "House " + house.id + " Sold";
    }

    private String closeSearch(String searchId) {
        SearchSession session = findSession(searchId);

        if (session == null) {
            return "ERROR";
        }

        sessions.remove(searchId);

        return "Search " + searchId + " Closed";
    }
}
