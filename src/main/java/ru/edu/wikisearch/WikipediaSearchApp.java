package ru.edu.wikisearch;

import java.io.IOException;
import java.util.List;

/** Связывает ввод, API, разбор ответа, вывод и открытие выбранной статьи. */
public class WikipediaSearchApp {
    private final ConsoleInput input = new ConsoleInput();
    private final ConsoleView view = new ConsoleView();
    private final WikipediaClient wikipediaClient = new WikipediaClient();
    private final SearchResultParser parser = new SearchResultParser();
    private final BrowserOpener browserOpener = new BrowserOpener();

    public void run() {
        while (true) {
            String query = input.readQuery();
            if (query == null) { view.showGoodbye(); return; }
            query = query.trim();
            if (query.equalsIgnoreCase("q") || query.equalsIgnoreCase("/exit")) {
                view.showGoodbye(); return;
            }
            if (query.isEmpty()) { view.showEmptyQuery(); continue; }

            List<SearchResult> results;
            try {
                results = parser.parse(wikipediaClient.search(query));
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                view.showNetworkError("запрос был прерван");
                return;
            } catch (IOException exception) {
                view.showNetworkError(exception.getMessage());
                continue;
            }

            if (results.isEmpty()) { view.showNoResults(query); continue; }
            view.showResults(query, results);
            if (!selectArticle(results)) { view.showGoodbye(); return; }
        }
    }

    private boolean selectArticle(List<SearchResult> results) {
        while (true) {
            String answer = input.readSelection();
            if (answer == null) return false;
            answer = answer.trim();
            if (answer.equalsIgnoreCase("q")) return false;
            if (answer.equals("0")) return true;

            try {
                int selection = Integer.parseInt(answer);
                if (selection < 1 || selection > results.size()) {
                    view.showInvalidSelection(results.size());
                    continue;
                }
                SearchResult selected = results.get(selection - 1);
                if (browserOpener.open(selected.pageId())) view.showArticleOpened(selected.title());
                else view.showBrowserUnavailable(browserOpener.articleUrl(selected.pageId()));
                return true;
            } catch (NumberFormatException exception) {
                view.showInvalidSelection(results.size());
            } catch (IOException | UnsupportedOperationException | SecurityException exception) {
                int selection = Integer.parseInt(answer);
                if (selection >= 1 && selection <= results.size()) {
                    SearchResult selected = results.get(selection - 1);
                    view.showBrowserUnavailable(browserOpener.articleUrl(selected.pageId()));
                    return true;
                }
                view.showInvalidSelection(results.size());
            }
        }
    }
}