package be.smc.education.profacile.consultingservice.interceptor;

import be.smc.education.profacile.consultingservice.config.RateLimitingConfig;
import be.smc.education.profacile.consultingservice.core.exception.RateLimitExceededException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Rate limiting interceptor for Consulting Service
 * Adapted with B2B-specific rate limits (more permissive for companies)
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class RateLimitingInterceptor implements HandlerInterceptor {

    private final RateLimitingConfig rateLimitingConfig;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String requestURI = request.getRequestURI();
        String method = request.getMethod();

        // Apply rate limits based on endpoint
        if ("POST".equals(method)) {
            if (requestURI.contains("/api/missions")) {
                if (!rateLimitingConfig.allowMissionCreation(request)) {
                    throw new RateLimitExceededException(
                        "Too many mission creation attempts. Please try again later.");
                }
            } else if (requestURI.contains("/api/applications")) {
                if (!rateLimitingConfig.allowApplication(request)) {
                    throw new RateLimitExceededException(
                        "Too many application attempts. Please try again later.");
                }
            } else if (requestURI.contains("/api/contracts")) {
                if (!rateLimitingConfig.allowContractCreation(request)) {
                    throw new RateLimitExceededException(
                        "Too many contract creation attempts. Please try again later.");
                }
            }
        }

        return true;
    }
}