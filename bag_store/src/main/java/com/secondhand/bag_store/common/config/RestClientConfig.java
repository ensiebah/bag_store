package com.secondhand.bag_store.common.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

/**
 * Several services in this project (AiClientService, OrderToolService,
 * ProductSearchToolService, ...) ask Spring to inject a RestClient.Builder
 * and an ObjectMapper. Both are normally created for you automatically by
 * Spring Boot's auto-configuration when spring-boot-starter-web is on the
 * classpath - but on this project's Spring Boot 4.1 setup that
 * auto-configuration isn't kicking in for some reason. Rather than fight
 * it, we just declare both beans ourselves: a few lines, always works, and
 * if another auto-configured bean turns out missing later, the fix is the
 * same pattern - add one more @Bean method here.
 */
@Configuration
public class RestClientConfig {

    @Bean
    public RestClient.Builder restClientBuilder() {
        return RestClient.builder();
    }

    @Bean
    public ObjectMapper objectMapper() {

        ObjectMapper mapper = new ObjectMapper();

        // Without this, Jackson doesn't know how to serialize
        // LocalDateTime/LocalDate fields (used all over OrderToolService,
        // StoreContextService, and most Response DTOs) and throws at runtime.
        mapper.registerModule(new JavaTimeModule());

        // Write dates as "2026-09-12T18:26:29" instead of a raw
        // epoch-millis array - much easier to read in API responses/logs.
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        return mapper;
    }
}