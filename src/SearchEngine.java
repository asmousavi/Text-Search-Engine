import java.util.*;

public class SearchEngine {
    private final DocumentStore store;
    private final InvertedIndex index;
    // cache of document vector norms for cosine similarity
    private final Map<Integer, Double> docVectorNorm = new HashMap<>();
    private final Map<Integer, Map<String, Double>> docTfIdf = new HashMap<>();

    public SearchEngine(DocumentStore store, InvertedIndex index) {
        this.store = store;
        this.index = index;
    }

    public void build() {
        // build TF-IDF vectors and norms for each document
        Map<Integer, Map<String, Integer>> rawFreqs = new HashMap<>();
        for (Map.Entry<Integer, String> e : store.getAll().entrySet()) {
            int id = e.getKey();
            List<String> terms = Preprocessor.preprocess(e.getValue());
            Map<String, Integer> freqs = new HashMap<>();
            for (String t : terms)
                freqs.put(t, freqs.getOrDefault(t, 0) + 1);
            rawFreqs.put(id, freqs);
        }

        int N = index.getDocCount();
        for (Map.Entry<Integer, Map<String, Integer>> doc : rawFreqs.entrySet()) {
            int id = doc.getKey();
            Map<String, Integer> freqs = doc.getValue();
            Map<String, Double> vec = new HashMap<>();
            double norm = 0.0;
            for (Map.Entry<String, Integer> f : freqs.entrySet()) {
                String term = f.getKey();
                double tf = 1 + Math.log(f.getValue()); // log-TF
                int df = index.docFreq(term);
                if (df == 0)
                    continue;
                double idf = Math.log((double) N / df);
                double w = tf * idf;
                vec.put(term, w);
                norm += w * w;
            }
            norm = Math.sqrt(norm);
            docTfIdf.put(id, vec);
            docVectorNorm.put(id, norm == 0 ? 1.0 : norm);
        }
    }

    public List<ScoredDocument> search(String query, int topK) {
        List<String> qterms = Preprocessor.preprocess(query);
        Map<String, Integer> qfreq = new HashMap<>();
        for (String t : qterms)
            qfreq.put(t, qfreq.getOrDefault(t, 0) + 1);

        int N = index.getDocCount();
        Map<String, Double> qvec = new HashMap<>();
        double qnorm = 0.0;
        for (Map.Entry<String, Integer> e : qfreq.entrySet()) {
            String term = e.getKey();
            double tf = 1 + Math.log(e.getValue());
            int df = index.docFreq(term);
            double idf = df == 0 ? 0.0 : Math.log((double) N / df);
            double w = tf * idf;
            qvec.put(term, w);
            qnorm += w * w;
        }
        qnorm = Math.sqrt(qnorm);
        if (qnorm == 0)
            qnorm = 1.0;

        // score documents by cosine similarity (dot / norms)
        Map<Integer, Double> scores = new HashMap<>();
        for (String term : qvec.keySet()) {
            double qw = qvec.get(term);
            Map<Integer, Integer> posting = index.getPosting(term);
            for (Map.Entry<Integer, Integer> p : posting.entrySet()) {
                int docId = p.getKey();
                double dw = docTfIdf.getOrDefault(docId, Collections.emptyMap()).getOrDefault(term, 0.0);
                double add = qw * dw;
                scores.put(docId, scores.getOrDefault(docId, 0.0) + add);
            }
        }

        PriorityQueue<ScoredDocument> pq = new PriorityQueue<>(Comparator.comparingDouble(d -> -d.score));
        for (Map.Entry<Integer, Double> e : scores.entrySet()) {
            int docId = e.getKey();
            double dot = e.getValue();
            double denom = docVectorNorm.getOrDefault(docId, 1.0) * qnorm;
            double cos = denom == 0 ? 0.0 : dot / denom;
            pq.add(new ScoredDocument(docId, cos));
        }

        List<ScoredDocument> out = new ArrayList<>();
        for (int i = 0; i < topK && !pq.isEmpty(); i++)
            out.add(pq.poll());
        return out;
    }

    public static class ScoredDocument {
        public final int docId;
        public final double score;

        public ScoredDocument(int docId, double score) {
            this.docId = docId;
            this.score = score;
        }
    }
}