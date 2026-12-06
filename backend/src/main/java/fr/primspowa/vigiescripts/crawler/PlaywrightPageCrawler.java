package fr.primspowa.vigiescripts.crawler;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.Response;
import fr.primspowa.vigiescripts.domain.HostUtil;
import fr.primspowa.vigiescripts.domain.ScriptRef;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Crawler réel : ouvre la page dans Chromium (via Playwright), enregistre chaque script chargé
 * sur le réseau (y compris ceux injectés dynamiquement par d'autres scripts) et calcule son empreinte SHA-256.
 */
@Component
public class PlaywrightPageCrawler implements PageCrawler {
    private final int timeoutMs;

    public PlaywrightPageCrawler(@Value("${vigie.scan.page-timeout-ms:30000}") int timeoutMs) {
        this.timeoutMs = timeoutMs;
    }

    @Override
    public List<ScriptRef> crawl(String pageUrl) throws CrawlException {
        try (Playwright pw = Playwright.create()) {
            Browser browser = pw.chromium().launch();
            BrowserContext ctx = browser.newContext();
            Page page = ctx.newPage();
            Map<String, Response> scripts = new ConcurrentHashMap<>();
            page.onResponse(r -> {
                if ("script".equals(r.request().resourceType())) {
                    scripts.put(r.url(), r);
                }
            });
            page.navigate(pageUrl, new Page.NavigateOptions().setTimeout(timeoutMs));
            page.waitForLoadState(com.microsoft.playwright.options.LoadState.NETWORKIDLE,
                    new Page.WaitForLoadStateOptions().setTimeout(timeoutMs));

            Map<String, ScriptRef> result = new LinkedHashMap<>();
            for (Map.Entry<String, Response> e : scripts.entrySet()) {
                String key = HostUtil.stableKey(e.getKey());
                String hash;
                try {
                    hash = sha256(e.getValue().body());
                } catch (RuntimeException ex) {
                    hash = sha256(new byte[0]); // corps indisponible (redirection, cache)
                }
                result.put(key, new ScriptRef(key, HostUtil.hostOf(e.getKey()), false, hash));
            }

            @SuppressWarnings("unchecked")
            List<String> inline = (List<String>) page.evaluate(
                    "Array.from(document.querySelectorAll('script:not([src])')).map(s => s.textContent || '')");
            if (inline != null && !inline.isEmpty()) {
                List<String> sorted = new ArrayList<>(inline);
                Collections.sort(sorted);
                String key = "inline@" + HostUtil.stableKey(pageUrl);
                result.put(key, new ScriptRef(key, HostUtil.hostOf(pageUrl), true,
                        sha256(String.join("\u0000", sorted).getBytes(StandardCharsets.UTF_8))));
            }
            browser.close();
            return new ArrayList<>(result.values());
        } catch (RuntimeException e) {
            throw new CrawlException("Échec de la visite de " + pageUrl + " : " + e.getMessage(), e);
        }
    }

    static String sha256(byte[] data) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(data));
        } catch (java.security.NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
