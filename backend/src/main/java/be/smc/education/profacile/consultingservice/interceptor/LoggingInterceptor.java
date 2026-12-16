package be.smc.education.profacile.consultingservice.interceptor;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;

import java.io.IOException;
import java.time.Duration;
import java.time.Instant;

/**
 * Logging interceptor for HTTP client calls
 */
@Slf4j
public class LoggingInterceptor implements ClientHttpRequestInterceptor {

    @Override
    public ClientHttpResponse intercept(HttpRequest request, byte[] body, 
                                      ClientHttpRequestExecution execution) throws IOException {
        
        Instant start = Instant.now();
        log.debug("Calling {} {}", request.getMethod(), request.getURI());
        
        try {
            ClientHttpResponse response = execution.execute(request, body);
            Duration duration = Duration.between(start, Instant.now());
            
            log.debug("Response: {} {} - Status: {} - Duration: {}ms", 
                    request.getMethod(), request.getURI(), 
                    response.getStatusCode(), duration.toMillis());
            
            return response;
        } catch (Exception e) {
            Duration duration = Duration.between(start, Instant.now());
            log.error("Error calling {} {} - Duration: {}ms - Error: {}", 
                    request.getMethod(), request.getURI(), duration.toMillis(), e.getMessage());
            throw e;
        }
    }
}