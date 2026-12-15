package be.profacile.missionfacile.production;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.context.annotation.Profile;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Clock;
import java.util.HashMap;
import java.util.Map;

/**
 * Limite par adresse réseau observée, sans faire confiance à X-Forwarded-For. Une limite distribuée
 * au reverse proxy complète celle-ci en multi-instance.
 */
@Component
@Profile("prod")
@Order(Ordered.HIGHEST_PRECEDENCE + 20)
public class LimitationRequetes extends OncePerRequestFilter {
    private final Map<String, Integer> compteurs = new HashMap<>();
    private final Clock horloge;
    private long fenetre = -1;

    public LimitationRequetes() {
        this(Clock.systemUTC());
    }

    public LimitationRequetes(Clock horloge) {
        this.horloge = horloge;
    }

    public synchronized boolean autoriser(String adresse, boolean connexion) {
        long minute = horloge.instant().getEpochSecond() / 60;
        if (minute != fenetre) {
            compteurs.clear();
            fenetre = minute;
        }
        String key = adresse + (connexion ? ":login" : ":api");
        if (!compteurs.containsKey(key) && compteurs.size() >= 10_000) return false;
        int actuel = compteurs.getOrDefault(key, 0);
        int maximum = connexion ? 10 : 600;
        if (actuel >= maximum) return false;
        compteurs.put(key, actuel + 1);
        return true;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        boolean api = request.getServletPath().startsWith("/api/");
        if (api
                && !"OPTIONS".equals(request.getMethod())
                && !autoriser(
                        request.getRemoteAddr(),
                        "/api/auth/login".equals(request.getServletPath()))) {
            response.setStatus(429);
            response.setHeader("Retry-After", "60");
            response.setHeader("Cache-Control", "no-store");
            response.setContentType("application/problem+json");
            response.getWriter().write("{\"title\":\"Trop de requêtes\",\"status\":429}");
            return;
        }
        chain.doFilter(request, response);
    }
}
