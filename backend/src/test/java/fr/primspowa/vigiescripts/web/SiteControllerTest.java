package fr.primspowa.vigiescripts.web;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import fr.primspowa.vigiescripts.model.Site;
import fr.primspowa.vigiescripts.repo.KnownScriptRepository;
import fr.primspowa.vigiescripts.repo.ScanRepository;
import fr.primspowa.vigiescripts.service.ScanService;
import fr.primspowa.vigiescripts.service.SiteService;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class SiteControllerTest {
    private SiteService sites;
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        sites = mock(SiteService.class);
        SiteController controller = new SiteController(sites, mock(ScanService.class),
                mock(KnownScriptRepository.class), mock(ScanRepository.class));
        mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new ApiExceptionHandler()).build();
    }

    @Test
    void creationRefuseeSiUrlLocale() throws Exception {
        when(sites.create(any(), any(), any())).thenThrow(new IllegalArgumentException("Les adresses locales ou privées sont refusées"));
        mvc.perform(post("/api/sites").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"x\",\"baseUrl\":\"http://localhost\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void creationOk() throws Exception {
        when(sites.create(any(), any(), any())).thenReturn(new Site("Mon site", "https://monsite.fr", List.of("https://monsite.fr")));
        mvc.perform(post("/api/sites").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Mon site\",\"baseUrl\":\"https://monsite.fr\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Mon site"));
    }

    @Test
    void cspEnTextePlat() throws Exception {
        when(sites.csp(1L)).thenReturn("default-src 'self'");
        mvc.perform(get("/api/sites/1/csp")).andExpect(status().isOk()).andExpect(content().string("default-src 'self'"));
    }
}
