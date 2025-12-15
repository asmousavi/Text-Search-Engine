import java.util.*;

public class InvertedIndex {
    // term -> (docId -> term frequency)
    private final Map<String, Map<Integer, Integer>> index = new HashMap<>();
    private int docCount = 0;

    public void indexDocument(int docId, List<String> terms) {
        docCount++;
        Map<String, Integer> freqs = new HashMap<>();
        for (String t : terms) freqs.put(t, freqs.getOrDefault(t, 0) + 1);

        for (Map.Entry<String, Integer> e : freqs.entrySet()) {
            index.computeIfAbsent(e.getKey(), k -> new HashMap<>()).put(docId, e.getValue());
        }
    }

    public Map<Integer, Integer> getPosting(String term) {
        return index.getOrDefault(term, Collections.emptyMap());
    }

    public Set<String> vocabulary() {
        return index.keySet();
    }

    public int docFreq(String term) {
        return index.getOrDefault(term, Collections.emptyMap()).size();
    }

    public int getDocCount() { return docCount; }
}