package ru.edu.wikisearch;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/** Преобразует JSON-ответ API в список результатов поиска. */
public class SearchResultParser {
    public List<SearchResult> parse(String json) throws IOException {
        try {
            JsonElement document = JsonParser.parseString(json);
            if (!document.isJsonObject()) throw new IOException("ответ сервера имеет неожиданный формат");

            JsonObject root = document.getAsJsonObject();
            if (root.has("error") && root.get("error").isJsonObject()) {
                JsonObject error = root.getAsJsonObject("error");
                String message = error.has("info") ? error.get("info").getAsString() : "ошибка MediaWiki API";
                throw new IOException(message);
            }
            if (!root.has("query") || !root.get("query").isJsonObject()) {
                throw new IOException("в ответе сервера нет результатов поиска");
            }

            JsonObject query = root.getAsJsonObject("query");
            if (!query.has("search") || !query.get("search").isJsonArray()) return List.of();

            JsonArray items = query.getAsJsonArray("search");
            List<SearchResult> results = new ArrayList<>();
            for (JsonElement item : items) {
                if (!item.isJsonObject()) continue;
                JsonObject result = item.getAsJsonObject();
                if (!result.has("pageid") || !result.has("title")) continue;
                long pageId = result.get("pageid").getAsLong();
                String title = result.get("title").getAsString();
                String snippet = result.has("snippet") ? result.get("snippet").getAsString() : "";
                results.add(new SearchResult(pageId, title, cleanSnippet(snippet)));
            }
            return results;
        } catch (JsonParseException | IllegalStateException | NumberFormatException exception) {
            throw new IOException("не удалось разобрать ответ Википедии", exception);
        }
    }

    private String cleanSnippet(String snippet) {
        return snippet.replaceAll("<[^>]*>", "")
                .replace("&quot;", "\"").replace("&#039;", "'")
                .replace("&lt;", "<").replace("&gt;", ">").replace("&amp;", "&")
                .replaceAll("\\s+", " ").trim();
    }
}