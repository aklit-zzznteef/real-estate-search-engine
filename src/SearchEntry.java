/** A fixed search result with the house version captured at search time. */
public class SearchEntry {
    final House house;
    final long savedVersion;

    public SearchEntry(House house) {
        this.house = house;
        this.savedVersion = house.version;
    }
}
