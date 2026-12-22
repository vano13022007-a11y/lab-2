package ru.edu.wikisearch;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

/** Читает поисковые запросы и выбор статьи из консоли. */
public class ConsoleInput {
    private final BufferedReader reader = new BufferedReader(
            new InputStreamReader(System.in, StandardCharsets.UTF_8));

    public String readQuery() {
        return readLine("Введите поисковый запрос (или q для выхода): ");
    }

    public String readSelection() {
        return readLine("Номер статьи (0 — новый поиск, q — выход): ");
    }

    private String readLine(String prompt) {
        System.out.print(prompt);
        try {
            return reader.readLine();
        } catch (IOException exception) {
            System.err.println("Не удалось прочитать ввод: " + exception.getMessage());
            return null;
        }
    }
}