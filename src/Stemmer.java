public class Stemmer {
    // Simple rule-based stemmer (not a full Porter implementation) — fine for a
    // demo.
    public static String stem(String token) {
        if (token == null || token.length() <= 3)
            return token;
        // common suffixes
        String[] suffixes = { "ing", "ed", "ly", "ness", "ment", "ions", "ion", "ies", "es", "s" };
        for (String s : suffixes) {
            if (token.endsWith(s) && token.length() - s.length() >= 3) {
                // special case "ies" -> "y" (cities -> city)
                if (s.equals("ies"))
                    return token.substring(0, token.length() - 3) + "y";
                return token.substring(0, token.length() - s.length());
            }
        }
        return token;
    }
}