package be.profacile.missionfacile;

import static org.junit.jupiter.api.Assertions.*;

import be.profacile.missionfacile.production.LimitationRequetes;

import org.junit.jupiter.api.Test;

import java.time.*;
import java.util.concurrent.atomic.AtomicReference;

class LimitationRequetesTest {
    @Test
    void limiteLoginParAdresseEtRenouvelleLaFenetre() {
        var instant = new AtomicReference<>(Instant.parse("2026-12-15T10:00:00Z"));
        var clock =
                new Clock() {
                    public ZoneId getZone() {
                        return ZoneOffset.UTC;
                    }

                    public Clock withZone(ZoneId zone) {
                        return this;
                    }

                    public Instant instant() {
                        return instant.get();
                    }
                };
        var limite = new LimitationRequetes(clock);
        for (int i = 0; i < 10; i++) assertTrue(limite.autoriser("adresse-a", true));
        assertFalse(limite.autoriser("adresse-a", true));
        assertTrue(limite.autoriser("adresse-b", true));
        assertTrue(limite.autoriser("adresse-a", false));
        instant.set(instant.get().plusSeconds(60));
        assertTrue(limite.autoriser("adresse-a", true));
    }

    @Test
    void repond429SansAppelerLeControleurApresLaLimite() throws Exception {
        var limite = new LimitationRequetes();
        var request =
                new org.springframework.mock.web.MockHttpServletRequest("POST", "/api/auth/login");
        request.setServletPath("/api/auth/login");
        request.setRemoteAddr("127.0.0.7");
        for (int i = 0; i < 10; i++)
            limite.doFilter(
                    request,
                    new org.springframework.mock.web.MockHttpServletResponse(),
                    (r, s) -> {});
        var response = new org.springframework.mock.web.MockHttpServletResponse();
        limite.doFilter(
                request,
                response,
                (r, s) -> {
                    throw new AssertionError("Le contrôleur ne doit pas être appelé");
                });
        assertEquals(429, response.getStatus());
        assertEquals("60", response.getHeader("Retry-After"));
    }
}
