package aoc;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Extracts readable text from the HTML Advent of Code returns. */
final class Html {

    private static final Pattern ARTICLE = Pattern.compile("(?is)<article\\b[^>]*>(.*?)</article>");
    private static final Pattern MAIN = Pattern.compile("(?is)<main\\b[^>]*>(.*?)</main>");
    private static final Pattern SCRIPT = Pattern.compile("(?is)<script\\b.*?</script>");
    private static final Pattern STYLE = Pattern.compile("(?is)<style\\b.*?</style>");
    private static final Pattern TAG = Pattern.compile("(?is)<[^>]+>");
    private static final Pattern DECIMAL = Pattern.compile("&#(\\d+);");
    private static final Pattern HEX = Pattern.compile("&#[xX]([0-9a-fA-F]+);");

    private Html() {
    }

    static String text(String html) {
        if (html == null || html.isBlank()) {
            return "";
        }
        String source = firstGroup(ARTICLE, html);
        if (source == null) {
            source = firstGroup(MAIN, html);
        }
        if (source == null) {
            source = html;
        }
        source = SCRIPT.matcher(source).replaceAll(" ");
        source = STYLE.matcher(source).replaceAll(" ");
        source = TAG.matcher(source).replaceAll(" ");
        source = unescape(source);
        return source.replaceAll("\\s+", " ").trim();
    }

    private static String firstGroup(Pattern pattern, String html) {
        Matcher matcher = pattern.matcher(html);
        return matcher.find() ? matcher.group(1) : null;
    }

    private static String unescape(String text) {
        String result = text
                .replace("&nbsp;", " ")
                .replace("&amp;", "&")
                .replace("&lt;", "<")
                .replace("&gt;", ">")
                .replace("&quot;", "\"")
                .replace("&#39;", "'");
        result = replaceNumeric(DECIMAL, result, 10);
        return replaceNumeric(HEX, result, 16);
    }

    private static String replaceNumeric(Pattern pattern, String text, int radix) {
        Matcher matcher = pattern.matcher(text);
        StringBuilder out = new StringBuilder();
        while (matcher.find()) {
            try {
                int codePoint = Integer.parseInt(matcher.group(1), radix);
                matcher.appendReplacement(out, Matcher.quoteReplacement(new String(Character.toChars(codePoint))));
            } catch (RuntimeException e) {
                matcher.appendReplacement(out, "");
            }
        }
        matcher.appendTail(out);
        return out.toString();
    }
}
