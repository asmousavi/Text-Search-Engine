

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Tokenizer {
    // token regex: words (letters & internal apostrophes) and numbers
    private static final Pattern TOKEN = Pattern.compile("\\b[\\p{L}']+\\b");

    public static List<String> tokenize(String text) {
        List<String> tokens = new ArrayList<>();
        if (text == null)
            return tokens;
        Matcher m = TOKEN.matcher(text.toLowerCase());
        while (m.find()) {
            tokens.add(m.group());
        }
        return tokens;
    }
}
