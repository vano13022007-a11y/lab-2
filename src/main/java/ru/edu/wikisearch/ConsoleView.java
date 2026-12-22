package ru.edu.wikisearch;

import java.util.List;

/** Выводит результаты поиска и сообщения программы в консоль. */
public class ConsoleView {
    public void showEmptyQuery() {
        System.out.println("Запрос пустой. Введите слово или фразу для поиска.");
    }

    public void showResults(String query, List<SearchResult> results) {
        System.out.println("\nРезультаты поиска для «" + query + "»:");
        for (int i = 0; i < results.size(); i++) {
            SearchResult result = results.get(i);
            System.out.printf("%d. %s%n", i + 1, result.title());
            if (!result.snippet().isBlank()) {
                String snippet = result.snippet();
                if (snippet.length() > 220) snippet = snippet.substring(0, 217) + "...";
                System.out.println("   " + snippet);
            }
        }
    }

    public void showNoResults(String query) {
        System.out.println("По запросу «" + query + "» ничего не найдено.");
    }
    public void showInvalidSelection(int resultCount) {
        System.out.println("Введите номер от 1 до " + resultCount + ", 0 или q.");
    }
    public void showNetworkError(String message) {
        System.out.println("Не удалось выполнить поиск: " + message);
    }
    public void showArticleOpened(String title) {
        System.out.println("Открываю статью «" + title + "» в браузере.");
    }
    public void showBrowserUnavailable(String articleUrl) {
        System.out.println("Не удалось открыть браузер автоматически. Ссылка на статью: " + articleUrl);
    }
    public void showGoodbye() {
        System.out.println("Работа программы завершена.");
    }
}