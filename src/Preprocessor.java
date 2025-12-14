import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Preprocessor {
    private static final Set<String> STOPWORDS = new HashSet<>(Arrays.asList(
        "a","an","and","are","as","at","be","but","by","for","if","in","into","is","it","no","not","of","on","or","such","that","the","their","then","there","these","they","this","to","was","will","with"
    ));

    public static List<String> preprocess(String text) {
        List<String> raw = Tokenizer.tokenize(text);
        List<String> out = new ArrayList<>();
        for (String t : raw) {
            if (STOPWORDS.contains(t)) continue;
            String s = Stemmer.stem(t);
            out.add(s);
        }
        return out;
    }
}