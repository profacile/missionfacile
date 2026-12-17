package be.smc.education.profacile.consultingservice.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

/**
 * Configuration for REST client communication with other microservices.
 */
@Configuration
public class RestClientConfig {

    @Value("${app.integration.timeout.connection:5000}")
    private int connectionTimeout;

    @Value("${app.integration.timeout.read:10000}")
    private int readTimeout;

    /**
     * REST template for inter-service communication.
     */
    @Bean
    public RestTemplate restTemplate() {
        RestTemplate restTemplate = new RestTemplate(clientHttpRequestFactory());
        
        // Add interceptors if needed
        // restTemplate.setInterceptors(Collections.singletonList(new LoggingInterceptor()));
        
        return restTemplate;
    }

    /**
     * HTTP request factory with configured timeouts.
     */
    private ClientHttpRequestFactory clientHttpRequestFactory() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(connectionTimeout);
        factory.setReadTimeout(readTimeout);
        return factory;
    }
}


