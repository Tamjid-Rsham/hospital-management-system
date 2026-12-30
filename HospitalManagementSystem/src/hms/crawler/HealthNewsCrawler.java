package hms.crawler;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Simple web crawler: downloads a page and extracts headline links using regular expressions. */
public class HealthNewsCrawler {
    private static final int MIN_TITLE_LENGTH = 25;
    private static final Pattern LINK = Pattern.compile(
            "<a\\s+[^>]*?href\\s*=\\s*[\"']([^\"']+)[\"'][^>]*>(.*?)</a>",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL);

    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();

    public List<NewsItem> crawl(String pageUrl, String keyword, int limit)
            throws IOException, InterruptedException {
        URI base;
        try {
            base = new URI(pageUrl.trim());
        } catch (URISyntaxException e) {
            throw new IOException("Invalid URL: " + e.getMessage(), e);
        }
        String scheme = base.getScheme();
        if (scheme == null || !(scheme.equals("http") || scheme.equals("https"))) {
            throw new IOException("URL must start with http:// or https://");
        }

        HttpRequest request = HttpRequest.newBuilder(base)
                .timeout(Duration.ofSeconds(15))
                .header("User-Agent", "Mozilla/5.0 (HMS-Crawler)")
                .GET()
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new IOException("Server returned HTTP " + response.statusCode());
        }
        return extractLinks(response.body(), base, keyword.toLowerCase(), limit);
    }

    private List<NewsItem> extractLinks(String html, URI base, String keyword, int limit) {
        Map<String, NewsItem> found = new LinkedHashMap<>();
        Matcher matcher = LINK.matcher(html);
        while (matcher.find() && found.size() < limit) {
            String title = clean(matcher.group(2));
            if (title.length() < MIN_TITLE_LENGTH || !title.toLowerCase().contains(keyword)) {
                continue;
            }
            try {
                URI link = base.resolve(matcher.group(1).trim());
                String linkScheme = link.getScheme();
                if (linkScheme == null || !linkScheme.startsWith("http")) {
                    continue;
                }
                found.putIfAbsent(link.toString(), new NewsItem(title, link.toString()));
            } catch (IllegalArgumentException ignored) {
                // malformed link, skip it
            }
        }
        return new ArrayList<>(found.values());
    }

    private String clean(String html) {
        return html.replaceAll("<[^>]+>", " ")
                .replace("&amp;", "&")
                .replace("&nbsp;", " ")
                .replace("&quot;", "\"")
                .replace("&#39;", "'")
                .replaceAll("\\s+", " ")
                .trim();
    }
}
