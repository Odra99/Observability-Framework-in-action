package com.observability.config;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.util.CollectionUtils;
import org.springframework.web.client.RestTemplate;

import com.observability.logging.OutboundLoggingInterceptor;
import com.observability.logging.StructuredLogger;
import com.observability.metrics.OutboundMetricsInterceptor;
import com.observability.tracing.OutboundTracingInterceptor;

import io.opentelemetry.api.metrics.Meter;

@Configuration
@EnableAspectJAutoProxy(proxyTargetClass = true)
@EnableConfigurationProperties(ObservabilityProperties.class)
public class OutboundAutoConfiguration {

    private final ObservabilityProperties properties;
    private final StructuredLogger logger;
    private final Meter meter;
    private static final Logger log = LoggerFactory.getLogger(OutboundAutoConfiguration.class);

    public OutboundAutoConfiguration(ObservabilityProperties properties, StructuredLogger logger, Meter meter) {
        this.properties = properties;
        this.logger = logger;
        this.meter = meter;
        log.info("Configuring Outbound");
    }

    @Bean
    RestTemplate restTemplate() {
        RestTemplate restTemplate = new RestTemplate();

        List<ClientHttpRequestInterceptor> interceptors = restTemplate.getInterceptors();
        if (CollectionUtils.isEmpty(interceptors)) {
            interceptors = new ArrayList<>();
        }
        if (properties.getTracing().isEnabled())
            interceptors.add(new OutboundTracingInterceptor());
        if (properties.getLogging().isEnabled())
            interceptors.add(new OutboundLoggingInterceptor(logger));
        if (properties.getMetrics().isEnabled())
            interceptors.add(new OutboundMetricsInterceptor(meter));
        restTemplate.setInterceptors(interceptors);
        return restTemplate;
    }
}
