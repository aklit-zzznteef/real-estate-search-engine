import java.util.ArrayList;

/** An open search session whose result indices remain unchanged. */
public class SearchSession {
    final String id;
    final ArrayList<SearchEntry> results = new ArrayList<>();

    public SearchSession(String id) {
        this.id = id;
    }
}
