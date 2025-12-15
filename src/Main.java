import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class Main {
    public static void main(String[] args) throws Exception {
        DocumentStore store = new DocumentStore();
        InvertedIndex index = new InvertedIndex();

        // load sample documents from sample-data or embed your own strings
        String d1 = "The quick brown fox jumps over the lazy dog. Contact: fox@example.com";
        String d2 = "Lucene is a powerful Java search library. Visit https://lucene.apache.org for details.";
        String d3 = "Machine learning and natural language processing are core to modern search systems.";

        int id1 = store.addDocument(d1);
        int id2 = store.addDocument(d2);
        int id3 = store.addDocument(d3);

        // index documents — note: indexDocument expects preprocessed terms
        index.indexDocument(id1, Preprocessor.preprocess(d1));
        index.indexDocument(id2, Preprocessor.preprocess(d2));
        index.indexDocument(id3, Preprocessor.preprocess(d3));

        // pattern extraction example
        System.out.println("Emails in doc1: " + PatternExtractor.extractEmails(d1));
        System.out.println("URLs in doc2: " + PatternExtractor.extractUrls(d2));

        SearchEngine engine = new SearchEngine(store, index);
        engine.build();

        List<SearchEngine.ScoredDocument> results = engine.search("natural language processing", 5);
        System.out.println("Query results:\n");
        for (SearchEngine.ScoredDocument s : results) {
            System.out.printf("doc=%d score=%.4f\n  %s\n\n", s.docId, s.score, store.getDocument(s.docId));
        }
    }
}