package ru.edu.wikisearch;

import java.awt.Desktop;
import java.io.IOException;
import java.net.URI;

/** Открывает статью Википедии в браузере или формирует ссылку для ручного открытия. */
public class BrowserOpener {
    public boolean open(long pageId) throws IOException {
        if (!Desktop.isDesktopSupported()) return false;
        Desktop desktop = Desktop.getDesktop();
        if (!desktop.isSupported(Desktop.Action.BROWSE)) return false;
        desktop.browse(URI.create(articleUrl(pageId)));
        return true;
    }

    public String articleUrl(long pageId) {
        return "https://ru.wikipedia.org/w/index.php?curid=" + pageId;
    }
}