package fr.primspowa.vigiescripts.domain;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class UrlValidatorTest {
    @Test
    void accepteUneUrlPublique() {
        assertNull(UrlValidator.validate("https://www.example.com/page"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "ftp://example.com", "file:///etc/passwd", "javascript:alert(1)",
            "http://localhost:8080", "http://127.0.0.1", "http://10.0.0.5/admin", "http://192.168.1.10",
            "http://172.16.0.1", "http://169.254.169.254/latest/meta-data", "http://intranet.local"})
    void refuseLesUrlDangereuses(String url) {
        assertNotNull(UrlValidator.validate(url), url);
    }
}
