package ru.edu.wikisearch;

/** Результат поиска: идентификатор статьи, заголовок и краткий фрагмент текста. */
public record SearchResult(long pageId, String title, String snippet) {
}