import java.util.HashMap;
import java.util.Map;

public class DocumentStore {
    private final Map<Integer, String> docs = new HashMap<>();
    private int nextId = 1;

    public int addDocument(String text) {
        int id = nextId++;
        docs.put(id, text);
        return id;
    }

    public String getDocument(int id) {
        return docs.get(id);
    }

    public Map<Integer, String> getAll() {
        return docs;
    }
}