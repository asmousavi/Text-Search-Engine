import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class PatternExtractor {
    private static final Pattern EMAIL = Pattern.compile("[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}");
    private static final Pattern URL = Pattern.compile("https?://[\\w./?&=-]+", Pattern.CASE_INSENSITIVE);
    private static final Pattern PHONE = Pattern
            .compile("\\b(?:\\+?\\d{1,3}[-. ]?)?(?:\\(?\\d{3}\\)?[-. ]?)?\\d{3}[-. ]?\\d{4}\\b");

    public static List<String> extractEmails(String text) {
        return extract(text, EMAIL);
    }

    public static List<String> extractUrls(String text) {
        return extract(text, URL);
    }

    public static List<String> extractPhones(String text) {
        return extract(text, PHONE);
    }

    private static List<String> extract(String text, Pattern p) {
        List<String> out = new ArrayList<>();
        if (text == null)
            return out;
        Matcher m = p.matcher(text);
        while (m.find())
            out.add(m.group());
        return out;
    }
}