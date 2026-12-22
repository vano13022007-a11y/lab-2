package ru.edu.wikisearch;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

/** Отправляет поисковые запросы к MediaWiki API русской Википедии. */
public class WikipediaClient {
    private static final String API_URL = "https://ru.wikipedia.org/w/api.php";
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10)).build();

    public String search(String query) throws IOException, InterruptedException {
        String encodedQuery = URLEncoder.encode(query, StandardCharsets.UTF_8);
        URI uri = URI.create(API_URL
                + "?action=query&list=search&utf8=1&format=json&srlimit=10&srsearch="
                + encodedQuery);
        HttpRequest request = HttpRequest.newBuilder(uri)
                .timeout(Duration.ofSeconds(20))
                .header("Accept", "application/json")
                .header("User-Agent", "WikiSearchJava/1.0 (educational console app)")
                .GET().build();

        HttpResponse<String> response = httpClient.send(
                request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new IOException("сервер вернул код HTTP " + response.statusCode());
        }
        return response.body();
    }
}