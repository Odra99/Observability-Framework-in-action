package com.observability.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.observability.logging.ApiLoggingInterceptor;
import com.observability.logging.StructuredLogger;

@Configuration
@EnableConfigurationProperties(ObservabilityProperties.class)
@ConditionalOnProperty(prefix = "observability.logging", name = "enabled", havingValue = "true", matchIfMissing = true)
public class LoggingAutoConfiguration implements WebMvcConfigurer {
private static final Logger log = LoggerFactory.getLogger(LoggingAutoConfiguration.class);
    private final ObservabilityProperties properties;

    public LoggingAutoConfiguration(ObservabilityProperties properties) {
        log.info("Configuring Logging");
        this.properties = properties;
    }

    @Bean
    StructuredLogger structuredLogger() {
        return new StructuredLogger(properties.getService().getName(), properties.getLogging().getSanitizeKeys());
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new ApiLoggingInterceptor(structuredLogger())).order(Ordered.HIGHEST_PRECEDENCE);

    }

}
