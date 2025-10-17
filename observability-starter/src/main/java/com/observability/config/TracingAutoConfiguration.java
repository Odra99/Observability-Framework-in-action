package com.observability.config;

import io.opentelemetry.api.OpenTelemetry;
import io.opentelemetry.api.trace.Tracer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.AutoConfigureAfter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

import com.observability.tracing.TracingAspect;

@Configuration
@EnableAspectJAutoProxy(proxyTargetClass = true)
@AutoConfigureAfter(name = "io.opentelemetry.instrumentation.spring.autoconfigure.OpenTelemetryAutoConfiguration")
@ConditionalOnProperty(prefix = "observability.tracing", name = "enabled", havingValue = "true", matchIfMissing = true)
public class TracingAutoConfiguration {
    private static final Logger log = LoggerFactory.getLogger(TracingAutoConfiguration.class);

    public TracingAutoConfiguration(){
        log.info("Configuring Tracing");
    }

    @Bean
    @ConditionalOnBean(Tracer.class)
    TracingAspect tracingAspect(Tracer tracer) {
        return new TracingAspect(tracer);
    }

    @Bean
    @ConditionalOnMissingBean(Tracer.class)
    Tracer tracer(OpenTelemetry openTelemetry) {
        return openTelemetry.getTracer("com.observability.framework");
    }

    @Bean
    @ConditionalOnMissingBean(TracingAspect.class)
    TracingAspect tracingAspectFallback(Tracer tracer) {
        return new TracingAspect(tracer);
    }
}
