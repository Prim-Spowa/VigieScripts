package fr.primspowa.vigiescripts.crawler;

import fr.primspowa.vigiescripts.domain.ScriptRef;
import java.util.List;

/** Visite une page et renvoie les scripts qu'elle charge. Isolé derrière une interface pour les tests. */
public interface PageCrawler {
    List<ScriptRef> crawl(String pageUrl) throws CrawlException;

    class CrawlException extends Exception {
        public CrawlException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
